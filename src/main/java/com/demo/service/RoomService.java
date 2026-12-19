package com.demo.service;

import java.sql.SQLException;
import java.util.List;

import com.demo.exceptions.HotelException;
import com.demo.model.Room;

public interface RoomService {
    List<Room> getAllRooms() throws SQLException;
    Room getRoom(int id) throws SQLException, HotelException;
    void addRoom(Room room) throws SQLException, HotelException;
    void updateRoom(Room room) throws SQLException, HotelException;
    void deleteRoom(int id) throws SQLException, HotelException;
    Room parseRoom(int id, String number, String type, String price, String availability)
            throws HotelException;
}
