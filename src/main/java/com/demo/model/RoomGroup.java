package com.demo.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** An inventory group at one room type and nightly rate; only available room numbers are counted. */
public final class RoomGroup {
    private final String roomType;
    private final BigDecimal price;
    private final List<String> numbers = new ArrayList<>();

    public RoomGroup(String roomType, BigDecimal price) {
        this.roomType = roomType;
        this.price = price.setScale(2);
    }
    public void add(Room room) { if (room.isAvailable()) numbers.add(room.getRoomNumber()); }
    public String getRoomType() { return roomType; }
    public BigDecimal getPrice() { return price; }
    public int getCount() { return numbers.size(); }
    public String getRoomNumbers() { return String.join(", ", numbers); }
}
