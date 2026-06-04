package com.example.wildozonshop.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.bumptech.glide.Glide;
import com.example.wildozonshop.R;
import com.example.wildozonshop.models.Product;
import com.example.wildozonshop.network.RetrofitClient;
import com.example.wildozonshop.network.DeliveryRequest;
import com.example.wildozonshop.network.DeliveryResponse;
import com.example.wildozonshop.network.PurchaseRequest;
import com.example.wildozonshop.network.PurchaseResponse;
import com.example.wildozonshop.utils.CartManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// информация о товаре

public class ProductDetailActivity extends AppCompatActivity {

    // UI компоненты
    private Toolbar toolbar;                    // панель инструментов
    private ImageView ivProductImage;           // изображение товара
    private TextView tvName;                    // название товара
    private TextView tvCategory;                // категория товара
    private TextView tvPrice;                   // цена товара
    private TextView tvDescription;             // описание товара
    private TextView tvDeliveryInfo;            // информация о доставке
    private Button btnBuy;                      // кнопка "Купить сейчас"
    private Button btnAddToCart;                // кнопка "В корзину"

    // Данные
    private SharedPreferences prefs;            // хранилище данных пользователя
    private CartManager cartManager;            // менеджер корзины
    private Product product;                    // текущий товар

    private double deliveryPrice = 0;            // стоимость доставки

    private TextView tvCommission;               // комиссия
    private TextView tvTotalWithCommission;      // общая стоимость с комиссией
    private double commission = 0;              // комиссия
    private double commissionPercent = 0;        // процент комиссии


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        initViews();                             // инициализация View
        setupToolbar();                          // настройка панели инструментов

        prefs = getSharedPreferences("app_data", MODE_PRIVATE);  // настройки
        cartManager = new CartManager(this);     // инициализация менеджера корзины

        // Получаем товар из Intent (передан с предыдущего экрана)
        product = (Product) getIntent().getSerializableExtra("product");

        if (product != null) {
            displayProduct();                    // отображаем данные товара
            loadImage();                         // загружаем изображение
            calculateDelivery();                 // рассчитываем доставку через сервер
        }

        setupButtons();                          // настройка кнопок
    }

    // Инициализация UI компонентов
    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        ivProductImage = findViewById(R.id.ivProductImage);
        tvName = findViewById(R.id.tvName);
        tvCategory = findViewById(R.id.tvCategory);
        tvPrice = findViewById(R.id.tvPrice);
        tvDescription = findViewById(R.id.tvDescription);
        tvDeliveryInfo = findViewById(R.id.tvDeliveryInfo);
        btnBuy = findViewById(R.id.btnBuy);
        btnAddToCart = findViewById(R.id.btnAddToCart);
        tvCommission = findViewById(R.id.tvCommission);
        tvTotalWithCommission = findViewById(R.id.tvTotalWithCommission);
    }

    // Настройка панели инструментов
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);  // кнопка "Назад"
            getSupportActionBar().setTitle("Детали товара");
        }
    }

    // Отображение информации о товаре
    private void displayProduct() {
        tvName.setText(product.getName());
        tvCategory.setText(product.getCategory());
        tvPrice.setText(String.format("%.0f ₽", product.getPrice()));

        // Комиссия 5%
        double commission = product.getPrice() * 0.05;
        tvCommission.setText(String.format("Комиссия: %.0f ₽", commission));
        tvTotalWithCommission.setText(String.format("Итого с комиссией: %.0f ₽", product.getPrice() + commission));

        tvDescription.setText(product.getDescription());
    }

    // Загрузка изображения товара через Glide
    private void loadImage() {
        String baseUrl = "http://10.0.2.2:5000";          // базовый URL сервера
        String imageUrl = baseUrl + product.getImageUrl(); // полный URL изображения

        Glide.with(this)
                .load(imageUrl)                           // URL изображения
                .placeholder(R.drawable.ic_logo)          // заглушка на время загрузки
                .error(R.drawable.ic_logo)                // заглушка при ошибке
                .into(ivProductImage);                    // куда загружать
    }

    // Расчет доставки через сервер
    private void calculateDelivery() {
        tvDeliveryInfo.setText("Доставка: расчет...");  // Временный текст

        // Создаем запрос с ценой товара
        DeliveryRequest request = new DeliveryRequest(product.getPrice());

        // Отправляем запрос к серверу
        RetrofitClient.getApiService().calculateDelivery(request).enqueue(new Callback<DeliveryResponse>() {

            // при успешном ответе от сервера
            @Override
            public void onResponse(Call<DeliveryResponse> call, Response<DeliveryResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    // Получаем данные от сервера
                    deliveryPrice = response.body().delivery_price;        // стоимость доставки
                    commission = response.body().commission;              // сумма комиссии
                    commissionPercent = response.body().commission_percent; // процент комиссии

                    updateDeliveryInfo();        // обновляем информацию о доставке
                    updatePriceWithCommission(); // обновляем отображение с комиссией
                } else {
                    // Ошибка от сервера - используем локальный расчет
                    useLocalCalculation();
                }
            }

            // Вызывается при ошибке сети (нет соединения с сервером)
            @Override
            public void onFailure(Call<DeliveryResponse> call, Throwable t) {
                // Проблемы с соединением - используем локальный расчет
                useLocalCalculation();
            }
        });
    }

    // Обновление отображения цены с учетом комиссии
    private void updatePriceWithCommission() {
        // Рассчитываем итоговую сумму (товар + комиссия)
        double totalWithCommission = product.getPrice() + commission;

        // Отображаем комиссию
        tvCommission.setText(String.format("Комиссия (%.0f%%): %.0f ₽", commissionPercent, commission));

        // Отображаем итоговую сумму с комиссией
        tvTotalWithCommission.setText(String.format("Итого с комиссией: %.0f ₽", totalWithCommission));
    }

    //Обновление отображения информации о доставке
    private void updateDeliveryInfo() {
        // Проверяем, бесплатная ли доставка
        if (deliveryPrice == 0) {
            tvDeliveryInfo.setText("Доставка: Бесплатно");
        } else {
            tvDeliveryInfo.setText(String.format("Доставка: %.0f ₽", deliveryPrice));
        }
    }

    // Локальный расчет доставки (если сервер недоступен)
    private void useLocalCalculation() {
        double subtotal = product.getPrice();  // цена товара

        // Бесплатная доставка от 5000 ₽
        if (subtotal >= 5000) {
            deliveryPrice = 0;
            tvDeliveryInfo.setText("Доставка: Бесплатно");
        }
        else {
            deliveryPrice = 500;  // базовая стоимость доставки
            tvDeliveryInfo.setText(String.format("Доставка: %.0f ₽", deliveryPrice));
        }
    }

    // Настройка обработчиков кнопок
    private void setupButtons() {
        btnBuy.setOnClickListener(v -> buyProduct());         // покупка сейчас
        btnAddToCart.setOnClickListener(v -> addToCart());    // добавление в корзину
    }

    // Добавление товара в корзину
    private void addToCart() {
        cartManager.addToCart(product);  // добавляем товар в корзину
        Toast.makeText(this, "Товар добавлен в корзину", Toast.LENGTH_SHORT).show();
    }

    // Мгновенная покупка товара (без корзины)
    private void buyProduct() {
        // Получаем client_id из SharedPreferences
        String clientId = prefs.getString("client_id", null);

        // Проверка наличия client_id
        if (clientId == null) {
            Toast.makeText(this, "Ошибка: не найден ID клиента", Toast.LENGTH_SHORT).show();
            return;
        }

        btnBuy.setEnabled(false);  // блокируем кнопку повторного нажатия

        // Создаем запрос на покупку
        PurchaseRequest request = new PurchaseRequest(
                clientId,           // ID клиента
                product.getId(),    // ID товара
                product.getName(),  // название товара
                product.getPrice()  // цена
        );

        // Отправляем запрос на сервер
        RetrofitClient.getApiService().makePurchase(request).enqueue(new Callback<PurchaseResponse>() {
            @Override
            public void onResponse(Call<PurchaseResponse> call, Response<PurchaseResponse> response) {
                btnBuy.setEnabled(true);  // разблокируем кнопку
                // Успешная покупка
                Toast.makeText(ProductDetailActivity.this, "Заказ оформлен! Спасибо за покупку!", Toast.LENGTH_LONG).show();
                finish();  // закрываем активность и возвращаемся назад
            }

            @Override
            public void onFailure(Call<PurchaseResponse> call, Throwable t) {
                btnBuy.setEnabled(true);  // разблокируем кнопку
                // Ошибка при покупке
                Toast.makeText(ProductDetailActivity.this, "Ошибка: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Обработка кнопки "Назад" на панели инструментов
    @Override
    public boolean onSupportNavigateUp() {
        finish();  // закрываем текущую активность
        return true;
    }
}