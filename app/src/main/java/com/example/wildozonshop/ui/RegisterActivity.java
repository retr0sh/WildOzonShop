package com.example.wildozonshop.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.wildozonshop.R;
import com.example.wildozonshop.network.ApiService;
import com.example.wildozonshop.network.RegisterRequest;
import com.example.wildozonshop.network.RegisterResponse;
import com.example.wildozonshop.network.RetrofitClient;
import com.example.wildozonshop.utils.ThemeManager;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// экран регистрации

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilUsername, tilPassword, tilConfirmPassword;
    private TextInputEditText etUsername, etPassword, etConfirmPassword;
    private Button btnRegister;
    private TextView tvLoginHint;
    private ProgressBar progressBar;

    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeManager.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        initViews();
        apiService = RetrofitClient.getApiService();

        btnRegister.setOnClickListener(v -> register());
        tvLoginHint.setOnClickListener(v -> finish());  // возврат на экран входа
    }

    private void initViews() {
        tilUsername = findViewById(R.id.tilUsername);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvLoginHint = findViewById(R.id.tvLoginHint);
        progressBar = findViewById(R.id.progressBar);
    }

    private void register() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // Валидация
        if (username.length() < 3) {
            tilUsername.setError("Минимум 3 символа");
            return;
        }
        tilUsername.setError(null);

        if (password.length() < 4) {
            tilPassword.setError("Минимум 4 символа");
            return;
        }
        tilPassword.setError(null);

        if (!password.equals(confirmPassword)) {
            tilConfirmPassword.setError("Пароли не совпадают");
            return;
        }
        tilConfirmPassword.setError(null);

        progressBar.setVisibility(View.VISIBLE);
        btnRegister.setEnabled(false);

        // Отправка запроса на сервер
        apiService.register(new RegisterRequest(username, password)).enqueue(new Callback<RegisterResponse>() {
            @Override
            public void onResponse(Call<RegisterResponse> call, Response<RegisterResponse> response) {
                progressBar.setVisibility(View.GONE);
                btnRegister.setEnabled(true);

                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    Toast.makeText(RegisterActivity.this, "Регистрация успешна! Войдите в аккаунт.", Toast.LENGTH_LONG).show();
                    finish();  // возврат на экран входа
                }
                else {
                    String msg = response.body() != null ? response.body().message : "Ошибка регистрации";
                    Toast.makeText(RegisterActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<RegisterResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnRegister.setEnabled(true);
                Toast.makeText(RegisterActivity.this, "Ошибка: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}