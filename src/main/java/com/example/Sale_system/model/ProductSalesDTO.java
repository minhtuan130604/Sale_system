package com.example.Sale_system.model;

public class ProductSalesDTO {
    private String productName;
    private int quantitySold;

    public ProductSalesDTO(String productName, int quantitySold) {
        this.productName = productName;
        this.quantitySold = quantitySold;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantitySold() {
        return quantitySold;
    }
}
