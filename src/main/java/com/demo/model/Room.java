package com.demo.model;

import java.math.BigDecimal;

/** JavaBean representing a single hotel room. */
public class Room {
    private int id;
    private String roomNumber;
    private String roomType;
    private BigDecimal price;
    private boolean available;

    public Room() {
    }

    public Room(int id, String roomNumber, String roomType, BigDecimal price, boolean available) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.price = price;
        this.available = available;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}
