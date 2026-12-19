package com.demo.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import com.demo.dao.UserDao;
import com.demo.dao.UserDaoImpl;
import com.demo.model.User;
import com.demo.model.RoomGroup;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import com.demo.exceptions.HotelException;
import com.demo.service.BookingService;
import com.demo.util.SessionUtil;

@WebServlet(urlPatterns={"/customer/*","/admin/*"},loadOnStartup=1)
public class BookingServlet extends HttpServlet {
    private static final long serialVersionUID=1L;
    private final BookingService service=new BookingService();
    private final UserDao users=new UserDaoImpl();
    private ScheduledExecutorService cleanupExecutor;
    private boolean automaticCleanup(){
        return "true".equalsIgnoreCase(System.getenv("HOTEL_CUSTOMER_AUTO_CLEANUP"));
    }
    @Override public void init(){
        if(!automaticCleanup())return;
        cleanupExecutor=Executors.newSingleThreadScheduledExecutor(r->{Thread t=new Thread(r,"hotel-customer-cleanup");t.setDaemon(true);return t;});
        cleanupExecutor.scheduleWithFixedDelay(()->{
            try {
                for(int id:users.findExpiredCustomers()){
                    try{users.deleteCustomer(id,true);}
                    catch(HotelException ignored){/* Active reservations always protect the customer. */}
                }
            } catch(Exception e){getServletContext().log("Customer cleanup failed; will retry.",e);}
        },30,86400,TimeUnit.SECONDS);
    }
    @Override public void destroy(){
        if(cleanupExecutor!=null)cleanupExecutor.shutdownNow();
        super.destroy();
    }
    private boolean admin(HttpServletRequest req){return "/admin".equals(req.getServletPath());}
    private int userId(HttpServletRequest req){return (Integer)req.getSession().getAttribute("userId");}
    private void view(HttpServletRequest req,HttpServletResponse resp,String view)throws IOException,ServletException{req.getRequestDispatcher("/WEB-INF/views/"+view+".jsp").forward(req,resp);}
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws IOException,ServletException{
        try{
            SessionUtil.takeFlash(req);
            String path=req.getPathInfo();
            if(admin(req)&&"/customers".equals(path)){showCustomers(req,resp,null);return;}
            if(admin(req)&&"/customers/delete".equals(path)){resp.sendError(405);return;}
            if(!admin(req)&&(path==null||"/".equals(path)||"/rooms".equals(path))){
                List<RoomGroup> groups=service.roomGroups();
                req.setAttribute("groups",groups);
                req.setAttribute("totalAvailable",groups.stream().mapToInt(RoomGroup::getCount).sum());
                view(req,resp,"customer-rooms");
            }else if("/bookings".equals(path)){
                req.setAttribute("bookings",service.list(userId(req),admin(req)));view(req,resp,"bookings");
            }else resp.sendError(404);
        }catch(SQLException e){dbError(req,resp,e);}
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws IOException,ServletException{
        String path=req.getPathInfo();boolean admin=admin(req);
        String redirect=admin?"/admin/bookings":"/customer/bookings";
        if(admin&&"/customers/delete".equals(path)){deleteCustomer(req,resp);return;}
        try{
            if(!admin&&"/book".equals(path)){
                int quantity=Integer.parseInt(req.getParameter("quantity"));
                if(quantity<=0)throw new NumberFormatException();
                service.bookGroup(req.getParameter("roomType"),req.getParameter("price"),quantity,userId(req));
                SessionUtil.flash(req,quantity==1?"Room booked successfully.":quantity+" rooms booked successfully.");
            }else if((admin&&"/complete".equals(path))||(!admin&&"/cancel".equals(path))){
                int id=Integer.parseInt(req.getParameter("id"));
                if(id<=0)throw new NumberFormatException();
                service.finish(id,userId(req),admin);SessionUtil.flash(req,admin?"Booking completed. Room is available again.":"Booking cancelled. Room is available again.");
            }else{resp.sendError(404);return;}
            resp.sendRedirect(req.getContextPath()+redirect);
        }catch(NumberFormatException e){resp.sendError(400,"Invalid room quantity or booking ID.");}
        catch(HotelException e){req.setAttribute("message",e.getMessage());req.setAttribute("statusCode",409);resp.setStatus(409);view(req,resp,"error");}
        catch(SQLException e){dbError(req,resp,e);}
    }
    private void showCustomers(HttpServletRequest req,HttpServletResponse res,String error)throws IOException,ServletException{
        try{
            List<User> all=users.findCustomers();
            String q=req.getParameter("q");q=q==null?"":q.trim();if(q.length()>120)q=q.substring(0,120);
            final String search=q.toLowerCase(Locale.ROOT);
            String status=req.getParameter("status");if(status==null)status="";
            final String selected=status;
            List<User> rows=all.stream().filter(c->(search.isEmpty()||
                (c.getName()+" "+c.getEmail()).toLowerCase(Locale.ROOT).contains(search))&&
                (!"active".equals(selected)||c.getActiveBookings()>0)&&(!"eligible".equals(selected)||c.getActiveBookings()==0)).toList();
            req.setAttribute("customers",rows);req.setAttribute("totalCustomers",all.size());
            req.setAttribute("activeCustomers",all.stream().filter(c->c.getActiveBookings()>0).count());
            req.setAttribute("eligibleCustomers",all.stream().filter(c->c.getActiveBookings()==0).count());
            req.setAttribute("automaticCleanup",automaticCleanup());
            req.setAttribute("q",q);req.setAttribute("selectedStatus",selected);req.setAttribute("error",error);
            SessionUtil.takeFlash(req);
            req.setAttribute("customerManagement",true);view(req,res,"bookings");
        }catch(SQLException e){getServletContext().log("Customer list error",e);res.sendError(503,"Database unavailable. Run the upgrade section in hotel_db.sql if upgrading.");}
    }
    private void deleteCustomer(HttpServletRequest req,HttpServletResponse res)throws IOException,ServletException{
        try{
            int id=Integer.parseInt(req.getParameter("id"));if(id<1)throw new NumberFormatException();
            if(!users.deleteCustomer(id,false)){res.setStatus(404);showCustomers(req,res,"Customer not found or already deleted.");return;}
            SessionUtil.flash(req,"Customer account deleted. Booking history retained.");
            res.sendRedirect(req.getContextPath()+"/admin/customers");
        }catch(NumberFormatException e){res.sendError(400,"Invalid customer ID.");}
        catch(HotelException e){res.setStatus(409);showCustomers(req,res,e.getMessage());}
        catch(SQLException e){getServletContext().log("Customer deletion error",e);res.sendError(503,"Unable to delete customer.");}
    }
    private void dbError(HttpServletRequest req,HttpServletResponse resp,SQLException e)throws IOException,ServletException{
        getServletContext().log("Booking database error",e);
        req.setAttribute("databaseError",true);req.setAttribute("statusCode",503);req.setAttribute("message","Unable to complete the MySQL operation.");resp.setStatus(503);view(req,resp,"error");
    }
}
