package com.demo.dao;
import java.sql.*;
import com.demo.model.Room;

final class RoomLocks {
    private RoomLocks(){}
    static Room lock(Connection c,int id)throws SQLException {
        try(PreparedStatement s=c.prepareStatement("SELECT id,room_number,room_type,price,available FROM rooms WHERE id=? FOR UPDATE")){
            s.setInt(1,id);
            try(ResultSet r=s.executeQuery()){return r.next()?new Room(r.getInt(1),r.getString(2),r.getString(3),r.getBigDecimal(4),r.getBoolean(5)):null;}
        }
    }
    static boolean hasActive(Connection c,int roomId)throws SQLException{
        try(PreparedStatement s=c.prepareStatement("SELECT id FROM bookings WHERE room_id=? AND status='BOOKED' FOR UPDATE")){
            s.setInt(1,roomId);try(ResultSet r=s.executeQuery()){return r.next();}
        }
    }
    static void availability(Connection c,int roomId,boolean available)throws SQLException{
        try(PreparedStatement s=c.prepareStatement("UPDATE rooms SET available=? WHERE id=?")){
            s.setBoolean(1,available);s.setInt(2,roomId);s.executeUpdate();
        }
    }
    static void rollback(Connection c,Exception original){
        try{c.rollback();}catch(SQLException e){original.addSuppressed(e);}
    }
}
