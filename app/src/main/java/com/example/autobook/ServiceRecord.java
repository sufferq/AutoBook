package com.example.autobook;

public class ServiceRecord {
    private int id;
    private int userId;
    private String date;
    private int mileage;
    private String serviceType;
    private double cost;
    private String notes;

    public ServiceRecord(int id, int userId, String date, int mileage,
                         String serviceType, double cost, String notes) {
        this.id = id;
        this.userId = userId;
        this.date = date;
        this.mileage = mileage;
        this.serviceType = serviceType;
        this.cost = cost;
        this.notes = notes;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getDate() { return date; }
    public int getMileage() { return mileage; }
    public String getServiceType() { return serviceType; }
    public double getCost() { return cost; }
    public String getNotes() { return notes; }
}