package com.demo.exceptions;

public class RoomNotFoundException extends HotelException {
    private static final long serialVersionUID = 1L;
    public RoomNotFoundException() {
        super("The room no longer exists.");
    }
}
