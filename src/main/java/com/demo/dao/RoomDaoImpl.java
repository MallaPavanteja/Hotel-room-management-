package com.demo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.demo.model.Room;
import com.demo.exceptions.HotelException;
import com.demo.util.DBConnection;

/** All database access is performed through JDBC prepared statements. */
public class RoomDaoImpl implements RoomDao {
    private static final String COLUMNS = "id, room_number, room_type, price, available";

    @Override
    public List<Room> findAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM rooms ORDER BY room_number";
        List<Room> rooms = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                rooms.add(mapRoom(result));
            }
        }
        return rooms;
    }

    @Override
    public Room findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM rooms WHERE id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapRoom(result) : null;
            }
        }
    }

    @Override
    public void insert(Room room) throws SQLException {
        String sql = "INSERT INTO rooms (room_number, room_type, price, available) VALUES (?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindRoom(statement, room);
            statement.executeUpdate();
        }
    }

    @Override
    public boolean update(Room room) throws SQLException, HotelException {
        try(Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                if(RoomLocks.lock(c, room.getId()) == null) { c.rollback(); return false; }
                if(room.isAvailable() && RoomLocks.hasActive(c,room.getId()))
                    throw new HotelException("A booked room cannot be marked available. Complete the booking first.");
                try(PreparedStatement s=c.prepareStatement("UPDATE rooms SET room_number=?, room_type=?, price=?, available=? WHERE id=?")){
                    bindRoom(s,room);s.setInt(5,room.getId());s.executeUpdate();
                }
                c.commit();return true;
            } catch(SQLException|HotelException e){ RoomLocks.rollback(c,e);throw e; }
        }
    }

    @Override
    public boolean delete(int id) throws SQLException, HotelException {
        try(Connection c=DBConnection.getConnection()){
            c.setAutoCommit(false);
            try {
                if(RoomLocks.lock(c,id)==null){c.rollback();return false;}
                if(RoomLocks.hasActive(c,id))throw new HotelException("A booked room cannot be deleted. Complete the booking first.");
                try(PreparedStatement s=c.prepareStatement("DELETE FROM rooms WHERE id=?")){s.setInt(1,id);s.executeUpdate();}
                c.commit();return true;
            }catch(SQLException|HotelException e){RoomLocks.rollback(c,e);throw e;}
        }
    }

    private void bindRoom(PreparedStatement statement, Room room) throws SQLException {
        statement.setString(1, room.getRoomNumber());
        statement.setString(2, room.getRoomType());
        statement.setBigDecimal(3, room.getPrice());
        statement.setBoolean(4, room.isAvailable());
    }

    private Room mapRoom(ResultSet result) throws SQLException {
        return new Room(result.getInt("id"), result.getString("room_number"),
                result.getString("room_type"), result.getBigDecimal("price"),
                result.getBoolean("available"));
    }
}
