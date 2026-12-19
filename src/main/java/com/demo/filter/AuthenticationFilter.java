package com.demo.filter;
import java.io.IOException;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;
import com.demo.util.SessionUtil;
import com.demo.dao.UserDaoImpl;
import java.sql.SQLException;

@WebFilter(urlPatterns={"/rooms/*","/customer/*","/admin/*"})
public class AuthenticationFilter implements Filter {
    @Override public void doFilter(ServletRequest request,ServletResponse response,FilterChain chain)throws IOException,ServletException{
        HttpServletRequest req=(HttpServletRequest)request;HttpServletResponse res=(HttpServletResponse)response;
        SessionUtil.prepare(req,res);
        String servlet=req.getServletPath();
        String required=servlet.equals("/customer")||servlet.startsWith("/customer/")?"CUSTOMER":"ADMIN";
        Object role=req.getSession().getAttribute("role");
        if(role==null){res.sendRedirect(req.getContextPath()+"/login");return;}
        if(!required.equals(role)){res.sendError(403,"You do not have permission to access this page.");return;}
        try{
            Object id=req.getSession().getAttribute("userId");
            if(!(id instanceof Integer)||!new UserDaoImpl().isActiveAccount((Integer)id,required)){
                req.getSession().invalidate();res.sendRedirect(req.getContextPath()+"/login");return;
            }
        }catch(SQLException e){req.getServletContext().log("Account verification failed",e);res.sendError(503,"Database unavailable. Run the upgrade section in hotel_db.sql if upgrading.");return;}
        if("POST".equalsIgnoreCase(req.getMethod())&&!SessionUtil.validCsrf(req)){res.sendError(403,"Form expired. Reopen the page and try again.");return;}
        chain.doFilter(request,response);
    }
}
