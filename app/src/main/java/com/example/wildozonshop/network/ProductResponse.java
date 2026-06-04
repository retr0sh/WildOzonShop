package com.example.wildozonshop.network;

import com.example.wildozonshop.models.Product;
import java.util.List;

public class ProductResponse {
    public boolean success;
    public List<Product> products;
    public int count;
}