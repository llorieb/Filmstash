package com.llorieb.filmstash;

import java.util.Calendar;

public class Film {
    private int id;
    private String manufacturer;
    private String brand;
    private int iso;
    private String format; // 35mm, 120, etc.
    private String expiryDate; // Formato MM/yyyy
    private int stock;

    // Constructor, Getters y Setters
    public Film(int id, String manufacturer, String brand, int iso, String format, String expiryDate, int stock) {
        this.id = id;
        this.manufacturer = manufacturer;
        this.brand = brand;
        this.iso = iso;
        this.format = format;
        this.expiryDate = expiryDate;
        this.stock = stock;
    }

    public boolean isExpired() {
        try {
            String[] parts = expiryDate.split("/");
            int month = Integer.parseInt(parts[0]);
            int year = Integer.parseInt(parts[1]);

            Calendar expiry = Calendar.getInstance();
            expiry.set(year, month - 1, 1);

            Calendar now = Calendar.getInstance();
            now.set(Calendar.DAY_OF_MONTH, 1);

            return expiry.before(now) || (expiry.get(Calendar.MONTH) == now.get(Calendar.MONTH) && expiry.get(Calendar.YEAR) == now.get(Calendar.YEAR));
        } catch (Exception e) {
            return false;
        }
    }

    // Getters
    public int getId() { return id; }
    public String getManufacturer() { return manufacturer; }
    public String getBrand() { return brand; }
    public int getIso() { return iso; }
    public String getFormat() { return format; }
    public String getExpiryDate() { return expiryDate; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
}