package com.demo.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.demo.exceptions.HotelException;
import com.demo.exceptions.RoomNotFoundException;
import com.demo.model.Room;
import com.demo.service.RoomService;
import com.demo.service.RoomServiceImpl;

@WebServlet("/rooms/*")
public class RoomServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final RoomService service = new RoomServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        prepare(request, response);
        try {
            switch (action(request)) {
                case "/":
                    showList(request, response);
                    break;
                case "/add":
                    showForm(request, response, false, 0, "", "Single", "", "true", null);
                    break;
                case "/edit":
                    Room room = service.getRoom(id(request));
                    showForm(request, response, true, room.getId(), room.getRoomNumber(),
                            room.getRoomType(), room.getPrice().toPlainString(),
                            String.valueOf(room.isAvailable()), null);
                    break;
                default:
                    showError(request, response, 404, "Page not found.");
            }
        } catch (RoomNotFoundException e) {
            showError(request, response, 404, e.getMessage());
        } catch (HotelException e) {
            showError(request, response, 400, e.getMessage());
        } catch (SQLException e) {
            databaseError(request, response, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        prepare(request, response);
        if (!request.getSession().getAttribute("csrfToken").equals(request.getParameter("csrfToken"))) {
            showError(request, response, 403, "Your form expired. Open the room page and try again.");
            return;
        }
        String action = action(request);
        try {
            switch (action) {
                case "/add":
                case "/edit":
                    save(request, response, "/edit".equals(action));
                    break;
                case "/delete":
                    service.deleteRoom(id(request));
                    redirect(request, response, "Room deleted successfully.");
                    break;
                default:
                    showError(request, response, 404, "Page not found.");
            }
        } catch (RoomNotFoundException e) {
            showError(request, response, 404, e.getMessage());
        } catch (HotelException e) {
            showError(request, response, 400, e.getMessage());
        } catch (SQLException e) {
            databaseError(request, response, e);
        }
    }

    private void save(HttpServletRequest request, HttpServletResponse response, boolean edit)
            throws IOException, ServletException, SQLException, HotelException {
        int roomId = edit ? id(request) : 0;
        String number = request.getParameter("roomNumber");
        String type = request.getParameter("roomType");
        String price = request.getParameter("price");
        String availability = request.getParameter("availability");
        try {
            Room room = service.parseRoom(roomId, number, type, price, availability);
            if (edit) {
                service.updateRoom(room);
            } else {
                service.addRoom(room);
            }
        } catch (RoomNotFoundException e) {
            throw e;
        } catch (HotelException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            showForm(request, response, edit, roomId, number, type, price, availability, e.getMessage());
            return;
        }
        redirect(request, response, edit ? "Room updated successfully." : "Room added successfully.");
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        List<Room> all = service.getAllRooms();
        String query = value(request, "q").trim();
        String roomType = value(request, "type");
        String availability = value(request, "availability");
        if (!RoomServiceImpl.TYPES.contains(roomType)) {
            roomType = "";
        }
        if (!"true".equals(availability) && !"false".equals(availability)) {
            availability = "";
        }
        final String searchTerm = query.toLowerCase(Locale.ROOT);
        final String selectedType = roomType;
        final String selectedAvailability = availability;
        List<Room> filtered = all.stream()
                .filter(room -> room.getRoomNumber().toLowerCase(Locale.ROOT).contains(searchTerm))
                .filter(room -> selectedType.isEmpty() || selectedType.equals(room.getRoomType()))
                .filter(room -> selectedAvailability.isEmpty()
                        || room.isAvailable() == Boolean.parseBoolean(selectedAvailability))
                .collect(Collectors.toList());

        long available = all.stream().filter(Room::isAvailable).count();
        request.setAttribute("rooms", filtered);
        request.setAttribute("totalRooms", all.size());
        request.setAttribute("availableRooms", available);
        request.setAttribute("unavailableRooms", all.size() - available);
        request.setAttribute("q", query);
        request.setAttribute("selectedType", roomType);
        request.setAttribute("selectedAvailability", availability);
        Object flash = request.getSession().getAttribute("flash");
        if (flash != null) {
            request.setAttribute("success", flash);
            request.getSession().removeAttribute("flash");
        }
        view(request, response, "room-list");
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, boolean edit,
            int id, String number, String type, String price, String availability, String error)
            throws ServletException, IOException {
        request.setAttribute("edit", edit);
        request.setAttribute("roomId", id);
        request.setAttribute("roomNumber", number);
        request.setAttribute("roomType", type);
        request.setAttribute("price", price);
        request.setAttribute("availability", availability);
        request.setAttribute("error", error);
        view(request, response, "room-form");
    }

    private void prepare(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
        HttpSession session = request.getSession();
        synchronized (session) {
            if (session.getAttribute("csrfToken") == null) {
                session.setAttribute("csrfToken", UUID.randomUUID().toString());
            }
        }
        request.setAttribute("types", RoomServiceImpl.TYPES);
    }

    private String action(HttpServletRequest request) {
        String path = request.getPathInfo();
        return path == null ? "/" : path;
    }

    private int id(HttpServletRequest request) throws HotelException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            if (id <= 0) {
                throw new NumberFormatException();
            }
            return id;
        } catch (NumberFormatException e) {
            throw new HotelException("Invalid room ID.");
        }
    }

    private String value(HttpServletRequest request, String field) {
        String value = request.getParameter(field);
        return value == null ? "" : value;
    }

    private void redirect(HttpServletRequest request, HttpServletResponse response, String message)
            throws IOException {
        request.getSession().setAttribute("flash", message);
        response.sendRedirect(request.getContextPath() + "/rooms");
    }

    private void view(HttpServletRequest request, HttpServletResponse response, String name)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/" + name + ".jsp").forward(request, response);
    }

    private void databaseError(HttpServletRequest request, HttpServletResponse response, SQLException e)
            throws ServletException, IOException {
        getServletContext().log("Hotel database operation failed.", e);
        request.setAttribute("databaseError", true);
        showError(request, response, 503, "Unable to connect to or complete the operation in MySQL.");
    }

    private void showError(HttpServletRequest request, HttpServletResponse response, int status, String message)
            throws ServletException, IOException {
        response.setStatus(status);
        request.setAttribute("statusCode", status);
        request.setAttribute("message", message);
        view(request, response, "error");
    }
}
