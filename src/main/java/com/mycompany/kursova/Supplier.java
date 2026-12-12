package com.mycompany.kursova;

public class Supplier {
    private String supplierID;
    private String name;
    private String supplierType;
    private String city;

    public Supplier(String supplierID, String name, String supplierType, String city) {
        this.supplierID = supplierID;
        this.name = name;
        this.supplierType = supplierType;
        this.city = city;
    }

    public String getSupplierID() {
        return supplierID;
    }

    public String getName() {
        return name;
    }

    public String getSupplierType() {
        return supplierType;
    }

    public String getCity() {
        return city;
    }

    @Override
    public String toString() {
        return name + " (" + city + ")";
    }
}
