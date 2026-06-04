package com.example.wildozonshop.network;

import com.example.wildozonshop.models.Product;
import com.example.wildozonshop.network.*;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    // Товары
    @GET("api/products")
    Call<ProductResponse> getProducts();

    @GET("api/products/{id}")
    Call<Product> getProduct(@Path("id") int id);

    // Auth
    @POST("api/register")
    Call<RegisterResponse> register(@Body RegisterRequest request);

    @POST("api/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    // Покупки
    @POST("api/purchase")
    Call<PurchaseResponse> makePurchase(@Body PurchaseRequest request);

    @GET("api/purchases")
    Call<PurchaseHistoryResponse> getPurchases(@Query("client_id") String clientId);

    // Доставка
    @POST("api/calculate_delivery")
    Call<DeliveryResponse> calculateDelivery(@Body DeliveryRequest request);
}