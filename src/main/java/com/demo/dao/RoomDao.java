package com.demo.dao;

import java.sql.SQLException;
import java.util.List;
import com.demo.model.Room;
import com.demo.exceptions.HotelException;

public interface RoomDao {
    List<Room> findAll() throws SQLException;
    Room findById(int id) throws SQLException;
    void insert(Room room) throws SQLException;
    boolean update(Room room) throws SQLException, HotelException;
    boolean delete(int id) throws SQLException, HotelException;
}
