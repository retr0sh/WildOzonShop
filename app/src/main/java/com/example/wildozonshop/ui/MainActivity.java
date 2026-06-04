package com.example.wildozonshop.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.wildozonshop.R;
import com.example.wildozonshop.models.Product;
import com.example.wildozonshop.network.ApiService;
import com.example.wildozonshop.network.RetrofitClient;
import com.example.wildozonshop.network.ProductResponse;
import com.example.wildozonshop.ui.adapters.ProductAdapter;
import com.example.wildozonshop.utils.CartManager;
import com.example.wildozonshop.utils.ThemeManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// список товаров

public class MainActivity extends AppCompatActivity {
    // UI компоненты
    private Toolbar toolbar;                    // панель инструментов
    private RecyclerView rvProducts;            // список товаров
    private ProgressBar progressBar;            // индикатор загрузки
    private TextView tvEmpty;                   // текст "Нет товаров"
    private FloatingActionButton fabCart;       // кнопка корзины
    private TextInputEditText etSearch;         // поле поиска

    // Данные и сервисы
    private ProductAdapter adapter;             // адаптер для списка товаров
    private ApiService apiService;              // сервис для запросов к API
    private SharedPreferences prefs;            // хранилище данных пользователя
    private List<Product> allProducts = new ArrayList<>();  // все товары с сервера
    private CartManager cartManager;            // менеджер корзины

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeManager.applyTheme(this);           // применение темы (светлая/темная)
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);   // загрузка layout

        initViews();                             // инициализация View
        setupToolbar();                          // настройка панели инструментов

        apiService = RetrofitClient.getApiService();  // инициализация API сервиса
        prefs = getSharedPreferences("app_data", MODE_PRIVATE);  // настройки приложения
        cartManager = new CartManager(this);     // инициализация менеджера корзины

        setupRecyclerView();                     // настройка списка товаров
        setupListeners();                        // настройка обработчиков
        loadProducts();                          // загрузка товаров с сервера
    }

    // Инициализация UI компонентов
    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        rvProducts = findViewById(R.id.rvProducts);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);
        fabCart = findViewById(R.id.fabCart);
        etSearch = findViewById(R.id.etSearch);
    }

    // Настройка панели инструментов
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("WildOzonShop");  // заголовок
        }
    }

    // Настройка RecyclerView
    private void setupRecyclerView() {
        // Создание адаптера с обработчиками кликов
        adapter = new ProductAdapter(product -> {
            // При клике на товар открываем экран с деталями
            Intent intent = new Intent(MainActivity.this, ProductDetailActivity.class);
            intent.putExtra("product", product);  // передаем товар в Intent
            startActivity(intent);
        }, cartManager);  // передаем менеджер корзины для кнопки "В корзину"

        rvProducts.setLayoutManager(new LinearLayoutManager(this));  // вертикальный список
        rvProducts.setAdapter(adapter);  // устанавливаем адаптер
    }

    // Настройка обработчиков (кнопки, поиск)
    private void setupListeners() {
        // Кнопка корзины - открытие экрана корзины
        fabCart.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, CartActivity.class));
        });

        // Поиск товаров (фильтрация при вводе текста)
        etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts(s.toString());  // фильтруем товары по тексту
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    // Фильтрация товаров по поисковому запросу
    private void filterProducts(String query) {
        // Если запрос пустой - показываем все товары
        if (query.isEmpty()) {
            adapter.setProducts(allProducts);
            return;
        }

        // Фильтруем товары по названию или категории (без учета регистра)
        List<Product> filtered = new ArrayList<>();
        for (Product p : allProducts) {
            if (p.getName().toLowerCase().contains(query.toLowerCase()) ||
                    p.getCategory().toLowerCase().contains(query.toLowerCase())) {
                filtered.add(p);
            }
        }
        adapter.setProducts(filtered);  // показываем отфильтрованный список
    }

    // Загрузка товаров с сервера
    private void loadProducts() {
        progressBar.setVisibility(View.VISIBLE);  // показываем прогресс-бар

        // Асинхронный запрос к серверу
        apiService.getProducts().enqueue(new Callback<ProductResponse>() {
            @Override
            public void onResponse(Call<ProductResponse> call, Response<ProductResponse> response) {
                progressBar.setVisibility(View.GONE);  // скрываем прогресс-бар

                // Проверяем успешность ответа
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    allProducts = response.body().products;  // сохраняем все товары
                    adapter.setProducts(allProducts);        // показываем в списке
                    tvEmpty.setVisibility(allProducts.isEmpty() ? View.VISIBLE : View.GONE);
                }
                else {
                    // Ошибка от сервера
                    tvEmpty.setVisibility(View.VISIBLE);
                    Toast.makeText(MainActivity.this, "Ошибка загрузки", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ProductResponse> call, Throwable t) {
                // Ошибка сети или другие проблемы
                progressBar.setVisibility(View.GONE);
                tvEmpty.setVisibility(View.VISIBLE);
                Toast.makeText(MainActivity.this, "Ошибка: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Создание меню (верхняя панель)
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);  // загружаем меню
        return true;
    }

    // Обработка выбора пунктов меню
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_settings) {
            // Открыть экран настроек
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }

        if (id == R.id.action_history) {
            // Открыть экран истории покупок
            startActivity(new Intent(this, PurchaseHistoryActivity.class));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}