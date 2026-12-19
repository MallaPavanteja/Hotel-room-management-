package com.demo.util;
import java.util.UUID;
import javax.servlet.http.*;

public final class SessionUtil {
    private SessionUtil(){}
    public static void prepare(HttpServletRequest req,HttpServletResponse resp)throws java.io.UnsupportedEncodingException{
        req.setCharacterEncoding("UTF-8");resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Cache-Control","no-store");resp.setHeader("X-Content-Type-Options","nosniff");resp.setHeader("X-Frame-Options","DENY");
        HttpSession s=req.getSession();
        synchronized(s){if(s.getAttribute("csrfToken")==null)s.setAttribute("csrfToken",UUID.randomUUID().toString());}
    }
    public static boolean validCsrf(HttpServletRequest req){return req.getSession().getAttribute("csrfToken").equals(req.getParameter("csrfToken"));}
    public static String home(HttpSession s){return "ADMIN".equals(s.getAttribute("role"))?"/rooms":"/customer/rooms";}
    public static void flash(HttpServletRequest req,String message){req.getSession().setAttribute("flash",message);}
    public static void takeFlash(HttpServletRequest req){Object message=req.getSession().getAttribute("flash");if(message!=null){req.setAttribute("success",message);req.getSession().removeAttribute("flash");}}
}
