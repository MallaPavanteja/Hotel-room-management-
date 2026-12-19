package com.demo.service;
import java.sql.SQLException;
import java.util.Locale;
import com.demo.dao.UserDao;
import com.demo.dao.UserDaoImpl;
import com.demo.model.User;
import com.demo.exceptions.HotelException;
import com.demo.util.PasswordUtil;

public class AuthService {
    private final UserDao dao;
    public AuthService(){this(new UserDaoImpl());}
    public AuthService(UserDao dao){this.dao=dao;}
    public User login(String email,String password) throws SQLException,HotelException{
        email=email==null?"":email.trim().toLowerCase(Locale.ROOT);
        User user=dao.findByEmail(email);
        if(user==null||!("ADMIN".equals(user.getRole())||"CUSTOMER".equals(user.getRole()))||!PasswordUtil.verify(password,user.getPasswordHash()))throw new HotelException("Invalid email or password.");
        return user;
    }
    public void register(String name,String email,String password,String confirm) throws SQLException,HotelException{
        name=name==null?"":name.trim();
        email=email==null?"":email.trim().toLowerCase(Locale.ROOT);
        if(name.isEmpty()||name.length()>100)throw new HotelException("Enter your name (up to 100 characters).");
        if(email.length()>120||!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))throw new HotelException("Enter a valid email address.");
        if(password==null||password.length()<8||password.length()>128)throw new HotelException("Password must contain 8–128 characters.");
        if(!password.equals(confirm))throw new HotelException("Passwords do not match.");
        try {dao.insertCustomer(name,email,PasswordUtil.hash(password));}
        catch(SQLException e){if(e.getErrorCode()==1062)throw new HotelException("This email is already registered.");throw e;}
    }
}
