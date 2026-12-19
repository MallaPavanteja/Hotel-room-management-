package com.demo.controller;

import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.exceptions.HotelException;
import com.demo.util.SessionUtil;

@WebServlet({"/login","/register","/logout"})
public class AuthServlet extends HttpServlet {
    private static final long serialVersionUID=1L;
    private final AuthService service=new AuthService();
    private boolean registration(HttpServletRequest req){return "/register".equals(req.getServletPath());}
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse res)throws IOException,ServletException{
        SessionUtil.prepare(req,res);
        if(req.getSession().getAttribute("role")!=null){res.sendRedirect(req.getContextPath()+SessionUtil.home(req.getSession()));return;}
        if("/logout".equals(req.getServletPath())){res.sendRedirect(req.getContextPath()+"/login");return;}
        form(req,res,null);
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse res)throws IOException,ServletException{
        SessionUtil.prepare(req,res);
        if(!SessionUtil.validCsrf(req)){res.sendError(403,"Form expired. Reopen the login page.");return;}
        if("/logout".equals(req.getServletPath())){
            req.getSession().invalidate();res.sendRedirect(req.getContextPath()+"/login");return;
        }
        if(req.getSession().getAttribute("role")!=null){res.sendRedirect(req.getContextPath()+SessionUtil.home(req.getSession()));return;}
        try{
            if(registration(req)){
                service.register(req.getParameter("name"),req.getParameter("email"),req.getParameter("password"),req.getParameter("confirm"));
                SessionUtil.flash(req,"Account created. Sign in with your email and password.");
                res.sendRedirect(req.getContextPath()+"/login");
            }else{
                User user=service.login(req.getParameter("email"),req.getParameter("password"));
                req.getSession().invalidate();
                SessionUtil.prepare(req,res);
                HttpSession s=req.getSession();
                s.setAttribute("userId",user.getId());s.setAttribute("userName",user.getName());s.setAttribute("role",user.getRole());
                res.sendRedirect(req.getContextPath()+SessionUtil.home(s));
            }
        }catch(HotelException e){res.setStatus(400);form(req,res,e.getMessage());}
        catch(SQLException e){getServletContext().log("Authentication database error",e);res.setStatus(503);form(req,res,"Database unavailable. Check your MySQL connection and run hotel_db.sql.");}
    }
    private void form(HttpServletRequest req,HttpServletResponse res,String error)throws ServletException,IOException{
        req.setAttribute("registration",registration(req));
        req.setAttribute("error",error);req.setAttribute("email",req.getParameter("email"));req.setAttribute("name",req.getParameter("name"));
        SessionUtil.takeFlash(req);
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req,res);
    }
}
