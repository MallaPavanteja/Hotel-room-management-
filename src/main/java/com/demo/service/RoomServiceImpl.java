package com.demo.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import com.demo.dao.RoomDao;
import com.demo.dao.RoomDaoImpl;
import com.demo.exceptions.HotelException;
import com.demo.exceptions.RoomNotFoundException;
import com.demo.model.Room;

public class RoomServiceImpl implements RoomService {
    public static final List<String> TYPES = List.of("Single", "Double", "Deluxe", "Suite");
    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999.99");

    private final RoomDao dao;

    public RoomServiceImpl() {
        this(new RoomDaoImpl());
    }

    public RoomServiceImpl(RoomDao dao) {
        this.dao = Objects.requireNonNull(dao);
    }

    @Override
    public List<Room> getAllRooms() throws SQLException {
        return dao.findAll();
    }

    @Override
    public Room getRoom(int id) throws SQLException, HotelException {
        Room room = dao.findById(id);
        if (room == null) {
            throw new RoomNotFoundException();
        }
        return room;
    }

    @Override
    public Room parseRoom(int id, String number, String type, String price, String availability)
            throws HotelException {
        BigDecimal amount;
        try {
            String value = price == null ? "" : price.trim();
            if (!value.matches("[0-9]{1,8}(\\.[0-9]{1,2})?")) {
                throw new NumberFormatException();
            }
            amount = new BigDecimal(value);
        } catch (NumberFormatException e) {
            throw new HotelException("Enter a valid price with up to two decimal places (maximum 99999999.99).");
        }
        if (!"true".equals(availability) && !"false".equals(availability)) {
            throw new HotelException("Select the room availability.");
        }
        Room room = new Room(id, number, type, amount, Boolean.parseBoolean(availability));
        validate(room);
        return room;
    }

    private void validate(Room room) throws HotelException {
        String number = room.getRoomNumber() == null ? "" : room.getRoomNumber().trim();
        if (!number.matches("[A-Za-z0-9][A-Za-z0-9-]{0,14}")) {
            throw new HotelException("Room number must be 1–15 letters, digits or hyphens.");
        }
        room.setRoomNumber(number.toUpperCase(Locale.ROOT));
        if (room.getRoomType() == null || !TYPES.contains(room.getRoomType())) {
            throw new HotelException("Select a valid room type.");
        }
        BigDecimal price = room.getPrice();
        if (price == null || price.signum() <= 0 || price.scale() > 2 || price.compareTo(MAX_PRICE) > 0) {
            throw new HotelException("Price must be greater than zero, with at most two decimal places.");
        }
    }

    @Override
    public void addRoom(Room room) throws SQLException, HotelException {
        validate(room);
        try {
            dao.insert(room);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new HotelException("That room number already exists. Choose a unique number.");
            }
            throw e;
        }
    }

    @Override
    public void updateRoom(Room room) throws SQLException, HotelException {
        validate(room);
        try {
            if (!dao.update(room)) {
                throw new RoomNotFoundException();
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new HotelException("That room number already exists. Choose a unique number.");
            }
            throw e;
        }
    }

    @Override
    public void deleteRoom(int id) throws SQLException, HotelException {
        if (!dao.delete(id)) {
            throw new RoomNotFoundException();
        }
    }
}
