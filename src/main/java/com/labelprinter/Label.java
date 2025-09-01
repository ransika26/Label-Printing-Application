package com.labelprinter;


public class Label {
    private int position; // Overall serial index (1-based)
    private String barcode; // e.g., "BC001"
    private boolean printed;
    private String customerCode;
    private String date; // Formatted string
    private int page; // Which page this label is on

    public Label(int position, String barcode, int page) {
        this.position = position;
        this.barcode = barcode;
        this.printed = false;
        this.page = page;
    }

    public int getPosition() {
        return position;
    }
    public String getBarcode() {
        return barcode;
    }
    public boolean isPrinted() {
        return printed;
    }
    public void setPrinted(boolean printed) {
        this.printed = printed;
    }
    public String getCustomerCode() {
        return customerCode;
    }
    public void setCustomerCode(String customerCode) {
        this.customerCode = customerCode;
    }
    public String getDate() {
        return date;
    }
    public void setDate(String date) {
        this.date = date;
    }
    public int getPage() {
        return page;
    }
}