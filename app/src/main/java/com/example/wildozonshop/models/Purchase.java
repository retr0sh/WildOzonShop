package com.example.wildozonshop.models;

import com.google.gson.annotations.SerializedName;

public class Purchase {
    @SerializedName("id")   // уникальный ID
    private int id;

    @SerializedName("product_name")     // название товара
    private String productName;

    @SerializedName("price")        // цена товара (без комиссии)
    private double price;

    @SerializedName("commission")   // сумма комиссии
    private double commission;

    @SerializedName("commission_percent")   // процент комиссии
    private double commissionPercent;

    @SerializedName("total")        // итоговая сумма
    private double total;

    @SerializedName("date")         // дата покупки (формат: "YYYY-MM-DD HH:MM:SS")
    private String date;

    @SerializedName("imageUrl")     // URL изображения товара
    private String imageUrl;

    @SerializedName("product_id")   // ID товара
    private int productId;

    // Конструктор
    public Purchase(int id, String productName, double price, double commission, double commissionPercent, double total, String date, String imageUrl, int productId) {
        this.id = id;
        this.productName = productName;
        this.price = price;
        this.commission = commission;
        this.commissionPercent = commissionPercent;
        this.total = total;
        this.date = date;
        this.imageUrl = imageUrl;
        this.productId = productId;
    }

    // Геттеры
    public int getId() { return id; }
    public String getProductName() { return productName; }
    public double getPrice() { return price; }
    public double getCommission() { return commission; }
    public double getCommissionPercent() { return commissionPercent; }
    public double getTotal() { return total; }
    public String getDate() { return date; }
    public String getImageUrl() { return imageUrl; }
    public int getProductId() { return productId; }
}