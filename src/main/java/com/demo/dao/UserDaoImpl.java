package com.demo.dao;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.demo.model.User;
import com.demo.exceptions.HotelException;
import com.demo.util.DBConnection;

public class UserDaoImpl implements UserDao {
    @Override public User findByEmail(String email) throws SQLException {
        try(Connection c=DBConnection.getConnection();PreparedStatement s=c.prepareStatement("SELECT id,name,email,role,password_hash FROM users WHERE email=? AND deleted_at IS NULL")){
            s.setString(1,email);
            try(ResultSet r=s.executeQuery()){
                return r.next()?new User(r.getInt("id"),r.getString("name"),r.getString("email"),r.getString("role"),r.getString("password_hash")):null;
            }
        }
    }
    @Override public void insertCustomer(String name,String email,String passwordHash) throws SQLException{
        try(Connection c=DBConnection.getConnection();PreparedStatement s=c.prepareStatement("INSERT INTO users (name,email,password_hash,role) VALUES (?,?,?,'CUSTOMER')")){
            s.setString(1,name);s.setString(2,email);s.setString(3,passwordHash);s.executeUpdate();
        }
    }
    @Override public boolean isActiveAccount(int id,String role)throws SQLException{
        try(Connection c=DBConnection.getConnection();PreparedStatement s=c.prepareStatement("SELECT id FROM users WHERE id=? AND role=? AND deleted_at IS NULL")){
            s.setInt(1,id);s.setString(2,role);
            try(ResultSet r=s.executeQuery()){return r.next();}
        }
    }
    @Override public List<User> findCustomers()throws SQLException{
        String sql="SELECT u.id,u.name,u.email,COUNT(b.id) AS total_bookings,"+
          "SUM(CASE WHEN b.status='BOOKED' THEN 1 ELSE 0 END) AS active_bookings,"+
          "MAX(b.closed_at) AS latest_closed,DATE_ADD(MAX(b.closed_at),INTERVAL 1 MONTH) AS cleanup_at "+
          "FROM users u LEFT JOIN bookings b ON b.customer_id=u.id WHERE u.role='CUSTOMER' AND u.deleted_at IS NULL "+
          "GROUP BY u.id,u.name,u.email ORDER BY u.id DESC";
        List<User> result=new ArrayList<>();
        try(Connection c=DBConnection.getConnection();PreparedStatement s=c.prepareStatement(sql);ResultSet r=s.executeQuery()){
            while(r.next())result.add(new User(r.getInt("id"),r.getString("name"),r.getString("email"),"CUSTOMER",null,
              r.getLong("total_bookings"),r.getLong("active_bookings"),r.getTimestamp("latest_closed"),r.getTimestamp("cleanup_at")));
        }
        return result;
    }
    @Override public boolean deleteCustomer(int id,boolean dueOnly)throws SQLException,HotelException{
        try(Connection c=DBConnection.getConnection()){
            c.setAutoCommit(false);
            try{
                // The same account row is locked before every reservation, so deletion cannot race a new booking.
                try(PreparedStatement s=c.prepareStatement("SELECT id FROM users WHERE id=? AND role='CUSTOMER' AND deleted_at IS NULL FOR UPDATE")){
                    s.setInt(1,id);try(ResultSet r=s.executeQuery()){
                        if(!r.next()){c.rollback();return false;}
                    }
                }
                try(PreparedStatement s=c.prepareStatement("SELECT id FROM bookings WHERE customer_id=? AND status='BOOKED' LIMIT 1 FOR UPDATE")){
                    s.setInt(1,id);try(ResultSet r=s.executeQuery()){
                        if(r.next())throw new HotelException("Complete or cancel this customer's active bookings before deleting the account.");
                    }
                }
                if(dueOnly){
                    try(PreparedStatement s=c.prepareStatement("SELECT customer_id FROM bookings WHERE customer_id=? GROUP BY customer_id HAVING DATE_ADD(MAX(closed_at),INTERVAL 1 MONTH)<=CURRENT_TIMESTAMP")){
                        s.setInt(1,id);try(ResultSet r=s.executeQuery()){if(!r.next()){c.rollback();return false;}}
                    }
                }
                try(PreparedStatement s=c.prepareStatement("UPDATE users SET name='Deleted customer',email=NULL,password_hash='!deleted',deleted_at=CURRENT_TIMESTAMP WHERE id=? AND role='CUSTOMER' AND deleted_at IS NULL")){
                    s.setInt(1,id);if(s.executeUpdate()!=1){c.rollback();return false;}
                }
                c.commit();return true;
            }catch(SQLException|HotelException e){RoomLocks.rollback(c,e);throw e;}
        }
    }
    @Override public List<Integer> findExpiredCustomers()throws SQLException{
        String sql="SELECT u.id FROM users u JOIN bookings b ON b.customer_id=u.id WHERE u.role='CUSTOMER' AND u.deleted_at IS NULL "+
          "GROUP BY u.id HAVING SUM(CASE WHEN b.status='BOOKED' THEN 1 ELSE 0 END)=0 AND DATE_ADD(MAX(b.closed_at),INTERVAL 1 MONTH)<=CURRENT_TIMESTAMP";
        List<Integer> ids=new ArrayList<>();
        try(Connection c=DBConnection.getConnection();PreparedStatement s=c.prepareStatement(sql);ResultSet r=s.executeQuery()){while(r.next())ids.add(r.getInt(1));}
        return ids;
    }
}
