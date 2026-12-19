package com.demo.service;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.*;
import com.demo.dao.*;
import com.demo.model.*;
import com.demo.exceptions.HotelException;

public class BookingService {
    private final BookingDao bookings;
    private final RoomDao rooms;
    public BookingService(){this(new BookingDaoImpl(),new RoomDaoImpl());}
    public BookingService(BookingDao bookings,RoomDao rooms){this.bookings=bookings;this.rooms=rooms;}
    public List<RoomGroup> roomGroups()throws SQLException{
        Map<String,RoomGroup> groups=new LinkedHashMap<>();
        for(Room room:rooms.findAll()){
            String key=room.getRoomType()+"|"+room.getPrice().stripTrailingZeros().toPlainString();
            groups.computeIfAbsent(key,k->new RoomGroup(room.getRoomType(),room.getPrice())).add(room);
        }
        return new ArrayList<>(groups.values());
    }
    public void bookGroup(String type,String rate,int quantity,int userId)throws SQLException,HotelException{
        if(!RoomServiceImpl.TYPES.contains(type==null?"":type) || rate==null ||
                !rate.matches("[0-9]{1,8}(\\.[0-9]{1,2})?") || quantity<1){
            throw new HotelException("Choose a valid room type, nightly price and quantity.");
        }
        BigDecimal price=new BigDecimal(rate);
        if(price.signum()<=0)throw new HotelException("Choose a valid nightly price.");
        bookings.bookGroup(type,price,quantity,userId);
    }
    public List<Booking> list(int userId,boolean admin)throws SQLException{return admin?bookings.findAll():bookings.findForCustomer(userId);}
    public void book(int id,int userId)throws SQLException,HotelException{bookings.book(id,userId);}
    public void finish(int id,int userId,boolean admin)throws SQLException,HotelException{bookings.finish(id,userId,admin);}
}
