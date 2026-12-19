package com.demo.dao;
import java.sql.SQLException;
import java.util.List;
import com.demo.model.User;
import com.demo.exceptions.HotelException;
public interface UserDao {
    User findByEmail(String email) throws SQLException;
    void insertCustomer(String name,String email,String passwordHash) throws SQLException;
    boolean isActiveAccount(int id,String role) throws SQLException;
    List<User> findCustomers() throws SQLException;
    boolean deleteCustomer(int id,boolean dueOnly) throws SQLException,HotelException;
    List<Integer> findExpiredCustomers() throws SQLException;
}
