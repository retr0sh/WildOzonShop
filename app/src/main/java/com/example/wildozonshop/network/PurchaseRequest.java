package com.example.wildozonshop.network;

public class PurchaseRequest {
    public String client_id;
    public int product_id;
    public String product_name;
    public double price;

    public PurchaseRequest(String clientId, int productId, String productName, double price) {
        this.client_id = clientId;
        this.product_id = productId;
        this.product_name = productName;
        this.price = price;
    }
}