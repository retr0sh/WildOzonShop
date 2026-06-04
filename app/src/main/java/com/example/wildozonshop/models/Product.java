package com.example.wildozonshop.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

// Модель товара

public class Product implements Serializable {

    @SerializedName("id")           // уникальный ID
    private int id;

    @SerializedName("name")         // название товара
    private String name;

    @SerializedName("description")      // описание товара
    private String description;

    @SerializedName("price")            // цена товара
    private double price;

    @SerializedName("category")         // категория товара
    private String category;

    @SerializedName("imageUrl")
    private String imageUrl;         // URL для получения изображения (например: "/api/images/1")

    // Конструктор для создания нового товара
    public Product(int id, String name, String description, double price, String category, String imageUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.imageUrl = imageUrl;
    }

    // Пустой конструктор для Gson
    public Product() {
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}