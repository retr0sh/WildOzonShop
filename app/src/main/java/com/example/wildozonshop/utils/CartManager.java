
package com.example.wildozonshop.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.wildozonshop.models.Product;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

// управление корзиной

public class CartManager {

    private static final String PREF_NAME = "cart";        // имя файла настроек
    private static final String KEY_CART = "cart_items";   // ключ для списка товаров

    private final SharedPreferences prefs;
    private final Gson gson;

    public CartManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    // Добавление товара в корзину
    public void addToCart(Product product) {
        List<Product> cart = getCart();
        cart.add(product);
        saveCart(cart);
    }

    // Удаление товара из корзины
    public void removeFromCart(Product product) {
        List<Product> cart = getCart();
        cart.removeIf(p -> p.getId() == product.getId());  // удаляем по ID
        saveCart(cart);
    }

    // Получение списка товаров в корзине
    public List<Product> getCart() {
        String json = prefs.getString(KEY_CART, "[]");  // по умолчанию пустой массив
        Type type = new TypeToken<List<Product>>(){}.getType();  // тип для десериализации
        return gson.fromJson(json, type);
    }

    // Очистка корзины
    public void clearCart() {
        saveCart(new ArrayList<>());
    }

    // Сохранение корзины
    private void saveCart(List<Product> cart) {
        String json = gson.toJson(cart);  // сериализация в JSON
        prefs.edit().putString(KEY_CART, json).apply();
    }
}