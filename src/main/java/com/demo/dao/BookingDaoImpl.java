package com.demo.dao;

import java.sql.*;
import java.math.BigDecimal;
import java.util.*;
import com.demo.model.Booking;
import com.demo.model.Room;
import com.demo.exceptions.HotelException;
import com.demo.util.DBConnection;

public class BookingDaoImpl implements BookingDao {
    private static final String SELECT="SELECT b.id,b.room_number,b.room_type,b.price,b.status,b.created_at,u.name,u.email FROM bookings b JOIN users u ON b.customer_id=u.id";
    @Override public List<Booking> findForCustomer(int userId)throws SQLException{return list(userId);}
    @Override public List<Booking> findAll()throws SQLException{return list(null);}
    private List<Booking> list(Integer userId)throws SQLException{
        List<Booking> list=new ArrayList<>();
        try(Connection c=DBConnection.getConnection();PreparedStatement s=c.prepareStatement(SELECT+(userId==null?"":" WHERE b.customer_id=?")+" ORDER BY b.id DESC")){
            if(userId!=null)s.setInt(1,userId);
            try(ResultSet r=s.executeQuery()){while(r.next())list.add(new Booking(r.getInt("id"),r.getString("room_number"),r.getString("room_type"),r.getString("name"),r.getString("email"),r.getBigDecimal("price"),r.getString("status"),r.getTimestamp("created_at")));}
        }
        return list;
    }
    @Override public void book(int roomId,int userId)throws SQLException,HotelException{
        try(Connection c=DBConnection.getConnection()){
            c.setAutoCommit(false);
            try{
                lockCustomer(c,userId);
                Room room=RoomLocks.lock(c,roomId);
                if(room==null||!room.isAvailable()||RoomLocks.hasActive(c,roomId))throw new HotelException("This room is no longer available. Please choose another.");
                reserve(c,room,userId);
                c.commit();
            }catch(SQLException|HotelException e){RoomLocks.rollback(c,e);throw e;}
        }
    }
    /** Reserve the whole requested group in one transaction or none of it. */
    @Override public void bookGroup(String type,BigDecimal price,int quantity,int userId)throws SQLException,HotelException{
        if(quantity<1)throw new HotelException("Choose at least one room.");
        try(Connection c=DBConnection.getConnection()){
            c.setAutoCommit(false);
            try{
                lockCustomer(c,userId);
                List<Room> selected=new ArrayList<>();
                try(PreparedStatement s=c.prepareStatement(
                        "SELECT id,room_number,room_type,price,available FROM rooms WHERE room_type=? AND price=? AND available=TRUE ORDER BY id LIMIT ? FOR UPDATE")){
                    s.setString(1,type);s.setBigDecimal(2,price);s.setInt(3,quantity);
                    try(ResultSet r=s.executeQuery()){
                        while(r.next())selected.add(new Room(r.getInt(1),r.getString(2),r.getString(3),r.getBigDecimal(4),r.getBoolean(5)));
                    }
                }
                if(selected.size()!=quantity)throw new HotelException("Only "+selected.size()+" room(s) are available at this rate now. Please return to Available rooms and choose again.");
                for(Room room:selected){
                    if(RoomLocks.hasActive(c,room.getId()))throw new HotelException("A selected room is no longer available. Please choose again.");
                    reserve(c,room,userId);
                }
                c.commit();
            }catch(SQLException|HotelException e){RoomLocks.rollback(c,e);throw e;}
        }
    }
    private void lockCustomer(Connection c,int userId)throws SQLException,HotelException{
        try(PreparedStatement s=c.prepareStatement("SELECT id FROM users WHERE id=? AND role='CUSTOMER' AND deleted_at IS NULL FOR UPDATE")){
            s.setInt(1,userId);try(ResultSet r=s.executeQuery()){
                if(!r.next())throw new HotelException("Your account is no longer active. Sign in or create a new account.");
            }
        }
    }
    private void reserve(Connection c,Room room,int userId)throws SQLException{
        int roomId=room.getId();
        try(PreparedStatement s=c.prepareStatement("INSERT INTO bookings (room_id,customer_id,room_number,room_type,price,status,active_room_id) VALUES (?,?,?,?,?,'BOOKED',?)")){
            s.setInt(1,roomId);s.setInt(2,userId);s.setString(3,room.getRoomNumber());s.setString(4,room.getRoomType());s.setBigDecimal(5,room.getPrice());s.setInt(6,roomId);s.executeUpdate();
        }
        RoomLocks.availability(c,roomId,false);
    }
    @Override public void finish(int bookingId,int userId,boolean admin)throws SQLException,HotelException{
        try(Connection c=DBConnection.getConnection()){
            // Look up room ID outside the transaction; lock order is always room then booking.
            int roomId;
            try(PreparedStatement s=c.prepareStatement("SELECT room_id FROM bookings WHERE id=? AND status='BOOKED'"+(admin?"":" AND customer_id=?"))){
                s.setInt(1,bookingId);if(!admin)s.setInt(2,userId);
                try(ResultSet r=s.executeQuery()){if(!r.next()||(roomId=r.getInt(1))<=0)throw new HotelException("Active booking was not found.");}
            }
            c.setAutoCommit(false);
            try{
                if(RoomLocks.lock(c,roomId)==null)throw new HotelException("Room was not found.");
                try(PreparedStatement s=c.prepareStatement("UPDATE bookings SET status=?, active_room_id=NULL, closed_at=CURRENT_TIMESTAMP WHERE id=? AND room_id=? AND status='BOOKED'"+(admin?"":" AND customer_id=?"))){
                    s.setString(1,admin?"COMPLETED":"CANCELLED");s.setInt(2,bookingId);s.setInt(3,roomId);if(!admin)s.setInt(4,userId);
                    if(s.executeUpdate()!=1)throw new HotelException("Active booking was not found.");
                }
                RoomLocks.availability(c,roomId,true);c.commit();
            }catch(SQLException|HotelException e){RoomLocks.rollback(c,e);throw e;}
        }
    }
}
