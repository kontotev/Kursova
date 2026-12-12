package com.mycompany.kursova;

public class Article {
    private String articleID;
    private String articleGroup;
    private String name;
    private String barcode;
    private double unitPrice;
    private String supplierID;
    private String supplierName;

    public Article(String articleID, String articleGroup, String name,
            String barcode, double unitPrice, String supplierID, String supplierName) {
        this.articleID = articleID;
        this.articleGroup = articleGroup;
        this.name = name;
        this.barcode = barcode;
        this.unitPrice = unitPrice;
        this.supplierID = supplierID;
        this.supplierName = supplierName;
    }

    public Article(String articleID, String articleGroup, String name,
            String barcode, double unitPrice, String supplierID) {
        this(articleID, articleGroup, name, barcode, unitPrice, supplierID, "");
    }

    public String getArticleID() {
        return articleID;
    }

    public void setArticleID(String articleID) {
        this.articleID = articleID;
    }

    public String getArticleGroup() {
        return articleGroup;
    }

    public void setArticleGroup(String articleGroup) {
        this.articleGroup = articleGroup;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public String getSupplierID() {
        return supplierID;
    }

    public void setSupplierID(String supplierID) {
        this.supplierID = supplierID;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    @Override
    public String toString() {
        return name + " (" + String.format("%.2f", unitPrice) + " лв.)";
    }

    // обектът си връща данните под формата на масив за addRow на таблицата
    public Object[] getProperties() {
        return new Object[] {
            articleID, articleGroup, name, barcode,
            String.format("%.2f", unitPrice), supplierName
        };
    }
}
