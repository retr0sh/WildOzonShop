package com.example.wildozonshop.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.wildozonshop.R;
import com.example.wildozonshop.models.Purchase;
import com.example.wildozonshop.network.RetrofitClient;
import com.example.wildozonshop.network.PurchaseHistoryResponse;
import com.example.wildozonshop.ui.adapters.PurchaseHistoryAdapter;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// отображение истории покупок
public class PurchaseHistoryActivity extends AppCompatActivity {

    // UI компоненты
    private Toolbar toolbar;                    // панель инструментов
    private RecyclerView rvPurchases;           // список покупок
    private ProgressBar progressBar;            // индикатор загрузки
    private TextView tvEmpty;                   // текст "Нет покупок"
    private TextView tvTotalSpent;              // общая сумма товаров
    private TextView tvTotalCommission;         // общая сумма комиссии
    private TextView tvTotalWithCommission;     // итоговая сумма (товары + комиссия)

    // Данные
    private PurchaseHistoryAdapter adapter;     // адаптер для списка покупок
    private SharedPreferences prefs;            // хранилище данных пользователя
    private List<Purchase> purchases = new ArrayList<>();  // список покупок

    private double totalSpent = 0;              // общая сумма товаров
    private double totalCommission = 0;         // общая сумма комиссии

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_purchase_history);

        initViews();                             // инициализация View
        setupToolbar();                          // настройка панели инструментов
        setupRecyclerView();                     // настройка списка покупок

        prefs = getSharedPreferences("app_data", MODE_PRIVATE);  // настройки

        loadPurchaseHistory();                   // загрузка истории покупок
    }

    // Инициализация UI компонентов
    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        rvPurchases = findViewById(R.id.rvPurchases);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvTotalSpent = findViewById(R.id.tvTotalSpent);
        tvTotalCommission = findViewById(R.id.tvTotalCommission);
        tvTotalWithCommission = findViewById(R.id.tvTotalWithCommission);
    }

    // Настройка панели инструментов
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);  // кнопка "Назад"
            getSupportActionBar().setTitle("История покупок");
        }
    }

    // Настройка RecyclerView (список покупок)
    private void setupRecyclerView() {
        adapter = new PurchaseHistoryAdapter();                      // создаем адаптер
        rvPurchases.setLayoutManager(new LinearLayoutManager(this)); // вертикальный список
        rvPurchases.setAdapter(adapter);                             // устанавливаем адаптер
    }

    // Загрузка истории покупок с сервера
    private void loadPurchaseHistory() {
        // Получаем client_id из SharedPreferences
        String clientId = prefs.getString("client_id", null);

        // Проверка наличия client_id
        if (clientId == null) {
            tvEmpty.setVisibility(View.VISIBLE);
            tvEmpty.setText("Ошибка: не найден ID клиента");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);  // показываем прогресс-бар

        // Асинхронный запрос к серверу
        RetrofitClient.getApiService().getPurchases(clientId).enqueue(new Callback<PurchaseHistoryResponse>() {
            @Override
            public void onResponse(Call<PurchaseHistoryResponse> call, Response<PurchaseHistoryResponse> response) {
                progressBar.setVisibility(View.GONE);  // скрываем прогресс-бар

                // Проверяем успешность ответа
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    purchases = response.body().purchases;           // список покупок
                    totalSpent = response.body().total_spent;        // общая сумма товаров
                    totalCommission = response.body().total_commission; // общая сумма комиссии

                    updateTotalsDisplay();  // обновляем отображение сумм

                    // Проверяем, есть ли покупки
                    if (purchases != null && !purchases.isEmpty()) {
                        adapter.setPurchases(purchases);             // показываем покупки
                        rvPurchases.setVisibility(View.VISIBLE);
                        tvEmpty.setVisibility(View.GONE);
                    } else {
                        // Нет покупок
                        rvPurchases.setVisibility(View.GONE);
                        tvEmpty.setVisibility(View.VISIBLE);
                        tvEmpty.setText("У вас пока нет покупок");
                    }
                } else {
                    // Ошибка от сервера
                    rvPurchases.setVisibility(View.GONE);
                    tvEmpty.setVisibility(View.VISIBLE);
                    tvEmpty.setText("Ошибка загрузки истории");
                }
            }

            @Override
            public void onFailure(Call<PurchaseHistoryResponse> call, Throwable t) {
                // Ошибка сети или другие проблемы
                progressBar.setVisibility(View.GONE);
                rvPurchases.setVisibility(View.GONE);
                tvEmpty.setVisibility(View.VISIBLE);
                tvEmpty.setText("Ошибка: " + t.getMessage());
            }
        });
    }

    // Обновление отображения итоговых сумм
    private void updateTotalsDisplay() {
        // Отображаем сумму товаров
        tvTotalSpent.setText(String.format("Товары: %.0f ₽", totalSpent));

        // Отображаем сумму комиссии
        tvTotalCommission.setText(String.format("Комиссия: %.0f ₽", totalCommission));

        // Отображаем итоговую сумму (товары + комиссия)
        tvTotalWithCommission.setText(String.format("Итого с комиссией: %.0f ₽", totalSpent + totalCommission));
    }

    // Обработка кнопки "Назад" на панели инструментов
    @Override
    public boolean onSupportNavigateUp() {
        finish();  // закрываем текущую активность
        return true;
    }
}