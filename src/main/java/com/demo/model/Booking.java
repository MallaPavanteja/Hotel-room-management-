package com.demo.model;
import java.math.BigDecimal;
import java.sql.Timestamp;

public class Booking {
    private final int id;
    private final String roomNumber,roomType,customerName,customerEmail,status;
    private final BigDecimal price;
    private final Timestamp createdAt;
    public Booking(int id,String number,String type,String name,String email,BigDecimal price,String status,Timestamp createdAt){
        this.id=id;this.roomNumber=number;this.roomType=type;this.customerName=name;this.customerEmail=email;this.price=price;this.status=status;this.createdAt=createdAt;
    }
    public int getId(){return id;}
    public String getRoomNumber(){return roomNumber;}
    public String getRoomType(){return roomType;}
    public String getCustomerName(){return customerName;}
    public String getCustomerEmail(){return customerEmail;}
    public BigDecimal getPrice(){return price;}
    public String getStatus(){return status;}
    public Timestamp getCreatedAt(){return createdAt;}
}
