package com.demo.dao;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.List;
import com.demo.model.Booking;
import com.demo.exceptions.HotelException;
public interface BookingDao {
    List<Booking> findForCustomer(int userId)throws SQLException;
    List<Booking> findAll()throws SQLException;
    void book(int roomId,int userId)throws SQLException,HotelException;
    void bookGroup(String type,BigDecimal price,int quantity,int userId)throws SQLException,HotelException;
    void finish(int bookingId,int userId,boolean admin)throws SQLException,HotelException;
}
