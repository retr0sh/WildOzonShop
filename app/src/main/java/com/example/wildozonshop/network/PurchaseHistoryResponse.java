package com.example.wildozonshop.network;

import com.example.wildozonshop.models.Purchase;
import java.util.List;

public class PurchaseHistoryResponse {
    public boolean success;
    public String client_id;
    public List<Purchase> purchases;
    public int count;
    public double total_spent;
    public double total_commission;
}