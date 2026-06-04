package com.example.wildozonshop.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.wildozonshop.R;
import com.example.wildozonshop.network.ApiService;
import com.example.wildozonshop.network.LoginRequest;
import com.example.wildozonshop.network.LoginResponse;
import com.example.wildozonshop.network.RetrofitClient;
import com.example.wildozonshop.utils.ThemeManager;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// экран входа

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilUsername, tilPassword;
    private TextInputEditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvRegister;
    private ProgressBar progressBar;

    private ApiService apiService;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeManager.applyTheme(this);  // применяем тему
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initViews();  // инициализация UI

        apiService = RetrofitClient.getApiService();
        prefs = getSharedPreferences("app_data", MODE_PRIVATE);

        // Автовход если есть сохраненный client_id
        String savedClientId = prefs.getString("client_id", null);
        if (savedClientId != null) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }

        btnLogin.setOnClickListener(v -> login());
        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    private void initViews() {
        tilUsername = findViewById(R.id.tilUsername);
        tilPassword = findViewById(R.id.tilPassword);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        progressBar = findViewById(R.id.progressBar);
    }

    private void login() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Валидация полей
        if (username.isEmpty()) {
            tilUsername.setError("Введите логин");
            return;
        }
        tilUsername.setError(null);

        if (password.isEmpty()) {
            tilPassword.setError("Введите пароль");
            return;
        }
        tilPassword.setError(null);

        progressBar.setVisibility(View.VISIBLE);
        btnLogin.setEnabled(false);

        // Отправка запроса на сервер
        apiService.login(new LoginRequest(username, password)).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                progressBar.setVisibility(View.GONE);
                btnLogin.setEnabled(true);

                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    // Сохраняем данные пользователя
                    prefs.edit()
                            .putString("client_id", response.body().client_id)
                            .putString("username", response.body().username)
                            .apply();

                    Toast.makeText(LoginActivity.this, "Вход выполнен!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    finish();
                }
                else {
                    String msg = response.body() != null ? response.body().message : "Ошибка входа";
                    Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnLogin.setEnabled(true);
                Toast.makeText(LoginActivity.this, "Ошибка: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}