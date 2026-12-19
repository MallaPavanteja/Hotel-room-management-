package com.demo.model;

import java.sql.Timestamp;

public class User {
    private final int id;
    private final String name, email, role, passwordHash;
    private final long bookings, activeBookings;
    private final Timestamp latestClosedAt, cleanupAt;
    public User(int id, String name, String email, String role, String passwordHash) {
        this(id,name,email,role,passwordHash,0,0,null,null);
    }
    public User(int id,String name,String email,String role,String passwordHash,long bookings,long activeBookings,
                Timestamp latestClosedAt,Timestamp cleanupAt) {
        this.id=id; this.name=name; this.email=email; this.role=role; this.passwordHash=passwordHash;
        this.bookings=bookings;this.activeBookings=activeBookings;this.latestClosedAt=latestClosedAt;this.cleanupAt=cleanupAt;
    }
    public int getId(){return id;}
    public String getName(){return name;}
    public String getEmail(){return email;}
    public String getRole(){return role;}
    public String getPasswordHash(){return passwordHash;}
    public long getBookings(){return bookings;}
    public long getActiveBookings(){return activeBookings;}
    public Timestamp getLatestClosedAt(){return latestClosedAt;}
    public Timestamp getCleanupAt(){return cleanupAt;}
}
