package com.example.wildozonshop.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.wildozonshop.R;
import com.example.wildozonshop.models.Product;
import com.example.wildozonshop.network.RetrofitClient;
import com.example.wildozonshop.network.DeliveryRequest;
import com.example.wildozonshop.network.DeliveryResponse;
import com.example.wildozonshop.network.PurchaseRequest;
import com.example.wildozonshop.network.PurchaseResponse;
import com.example.wildozonshop.ui.adapters.CartAdapter;
import com.example.wildozonshop.utils.CartManager;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// корзина пользователя

public class CartActivity extends AppCompatActivity {
    // UI компоненты
    private Toolbar toolbar;                    // панель инструментов
    private RecyclerView rvCart;                // список товаров в корзине
    private TextView tvSubtotal;                // сумма товаров
    private TextView tvDelivery;                // стоимость доставки
    private TextView tvCommission;              // комиссия сервиса
    private TextView tvTotal;                   // итоговая сумма
    private TextView tvEmpty;                   // текст "Корзина пуста"
    private Button btnCheckout;                 // кнопка оформления заказа
    private View deliveryPanel;                 // панель с информацией о доставке

    // данные
    private CartAdapter adapter;                // адаптер для списка корзины
    private CartManager cartManager;            // менеджер корзины
    private SharedPreferences prefs;            // хранилище данных пользователя
    private List<Product> cartItems;            // список товаров в корзине
    private double subtotal = 0;                // сумма товаров
    private double deliveryPrice = 0;           // стоимость доставки
    private double commission = 0;              // сумма комиссии
    private double commissionPercent = 0;       // процент комиссии
    private double total = 0;                   // итого (товары + доставка + комиссия)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        initViews();                             // инициализация View
        setupToolbar();                          // настройка панели инструментов

        cartManager = new CartManager(this);     // инициализация менеджера корзины
        prefs = getSharedPreferences("app_data", MODE_PRIVATE);  // настройки

        setupRecyclerView();                     // настройка списка корзины
        loadCart();                              // загрузка товаров из корзины
        setupListeners();                        // настройка обработчиков
    }

    // Инициализация UI компонентов
    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        rvCart = findViewById(R.id.rvCart);
        tvSubtotal = findViewById(R.id.tvSubtotal);
        tvDelivery = findViewById(R.id.tvDelivery);
        tvCommission = findViewById(R.id.tvCommission);
        tvTotal = findViewById(R.id.tvTotal);
        tvEmpty = findViewById(R.id.tvEmpty);
        btnCheckout = findViewById(R.id.btnCheckout);
        deliveryPanel = findViewById(R.id.deliveryPanel);
    }

    // Настройка панели инструментов
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);  // кнопка "Назад"
            getSupportActionBar().setTitle("Корзина");
        }
    }

    // Настройка RecyclerView
    private void setupRecyclerView() {
        // Создание адаптера с обработчиком удаления товара
        adapter = new CartAdapter(product -> {
            cartManager.removeFromCart(product);  // удаляем из корзины
            loadCart();                           // обновляем отображение
            Toast.makeText(this, "Товар удален из корзины", Toast.LENGTH_SHORT).show();
        });
        rvCart.setLayoutManager(new LinearLayoutManager(this));
        rvCart.setAdapter(adapter);
    }

    // Загрузка товаров из корзины и обновление UI
    private void loadCart() {
        cartItems = cartManager.getCart();  // получаем товары из корзины

        // Проверка на пустую корзину
        if (cartItems == null || cartItems.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);      // показываем "Корзина пуста"
            rvCart.setVisibility(View.GONE);          // скрываем список
            deliveryPanel.setVisibility(View.GONE);   // скрываем панель доставки
            btnCheckout.setEnabled(false);             // отключаем кнопку оформления
        } else {
            tvEmpty.setVisibility(View.GONE);          // скрываем "Корзина пуста"
            rvCart.setVisibility(View.VISIBLE);        // показываем список
            deliveryPanel.setVisibility(View.VISIBLE); // показываем панель доставки
            adapter.setCartItems(cartItems);           // обновляем адаптер
            calculateTotals();                          // рассчитываем итоги
        }
    }

    // Расчет общей суммы товаров
    private void calculateTotals() {
        subtotal = 0;
        // Суммируем цены всех товаров
        for (Product p : cartItems) {
            subtotal += p.getPrice();
        }
        calculateDelivery(subtotal);  // рассчитываем доставку и комиссию
    }

    // Расчет доставки и комиссии через сервер
    private void calculateDelivery(double subtotal) {
        DeliveryRequest request = new DeliveryRequest(subtotal);  // создаем запрос

        // Отправляем запрос на сервер
        RetrofitClient.getApiService().calculateDelivery(request).enqueue(new Callback<DeliveryResponse>() {
            @Override
            public void onResponse(Call<DeliveryResponse> call, Response<DeliveryResponse> response) {
                // Успешный ответ от сервера
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    deliveryPrice = response.body().delivery_price;      // цена доставки от сервера
                    commission = response.body().commission;             // сумма комиссии от сервера
                    commissionPercent = response.body().commission_percent;  // процент комиссии
                    total = response.body().total;                        // итого от сервера
                    updatePriceDisplay();                                 // обновляем отображение
                } else {
                    useLocalCalculation(subtotal);  // используем локальный расчет
                }
            }

            @Override
            public void onFailure(Call<DeliveryResponse> call, Throwable t) {
                useLocalCalculation(subtotal);  // при ошибке используем локальный расчет
            }
        });
    }

    // Локальный расчет доставки и комиссии (если сервер недоступен)
    private void useLocalCalculation(double subtotal) {
        // Расчет доставки
        deliveryPrice = 500;  // базовая стоимость доставки
        if (subtotal >= 5000) {  // бесплатная доставка от 5000 ₽
            deliveryPrice = 0;
        }

        // Расчет комиссии (5% от суммы товаров)
        commission = subtotal * 0.05;
        commissionPercent = 5;

        // Итоговая сумма
        total = subtotal + deliveryPrice + commission;

        updatePriceDisplay();  // обновляем отображение
    }

    // Обновление отображения цен
    private void updatePriceDisplay() {
        // Сумма товаров
        tvSubtotal.setText(String.format("Товары: %.0f ₽", subtotal));

        // Стоимость доставки
        if (deliveryPrice == 0) {
            tvDelivery.setText("Доставка: Бесплатно");
        } else {
            tvDelivery.setText(String.format("Доставка: %.0f ₽", deliveryPrice));
        }

        // Комиссия сервиса
        tvCommission.setText(String.format("Комиссия (%.0f%%): %.0f ₽", commissionPercent, commission));

        // Итоговая сумма
        tvTotal.setText(String.format("Итого: %.0f ₽", total));
    }

    // Настройка обработчиков кнопок
    private void setupListeners() {
        btnCheckout.setOnClickListener(v -> processCheckout());  // оформление заказа
    }

    // Оформление заказа
    private void processCheckout() {
        // Получаем client_id из SharedPreferences
        String clientId = prefs.getString("client_id", null);

        // Проверка наличия client_id
        if (clientId == null) {
            Toast.makeText(this, "Ошибка: не найден ID клиента", Toast.LENGTH_SHORT).show();
            return;
        }

        // Проверка на пустую корзину
        if (cartItems == null || cartItems.isEmpty()) {
            Toast.makeText(this, "Корзина пуста", Toast.LENGTH_SHORT).show();
            return;
        }

        btnCheckout.setEnabled(false);  // блокируем кнопку повторного нажатия

        // Отправляем запрос на покупку для каждого товара
        for (Product product : cartItems) {
            PurchaseRequest request = new PurchaseRequest(
                    clientId,           // ID клиента
                    product.getId(),    // ID товара
                    product.getName(),  // название товара
                    product.getPrice()  // цена
            );

            // Асинхронный запрос к серверу
            RetrofitClient.getApiService().makePurchase(request).enqueue(new Callback<PurchaseResponse>() {
                @Override
                public void onResponse(Call<PurchaseResponse> call, Response<PurchaseResponse> response) {
                    // Успешно - ничего не делаем, просто продолжаем
                }

                @Override
                public void onFailure(Call<PurchaseResponse> call, Throwable t) {
                    // Ошибка при покупке
                    btnCheckout.setEnabled(true);
                    Toast.makeText(CartActivity.this, "Ошибка: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }

        // Очищаем корзину после оформления заказа
        cartManager.clearCart();
        loadCart();                       // обновляем отображение
        btnCheckout.setEnabled(true);     // разблокируем кнопку

        Toast.makeText(this, "Заказ оформлен! Спасибо за покупку!", Toast.LENGTH_LONG).show();
    }

    // Обработка кнопки "Назад" на панели инструментов
    @Override
    public boolean onSupportNavigateUp() {
        finish();  // закрываем текущую активность
        return true;
    }
}