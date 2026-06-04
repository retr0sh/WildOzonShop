package com.example.wildozonshop.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import com.example.wildozonshop.R;

// загрузочный экран

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Задержка 2 секунды перед переходом
        new Handler().postDelayed(() -> {
            // Проверяем, есть ли сохраненный пользователь
            SharedPreferences prefs = getSharedPreferences("app_data", MODE_PRIVATE);
            String clientId = prefs.getString("client_id", null);

            if (clientId != null) {
                // Уже авторизован - идем в MainActivity
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
            }
            else {
                // Не авторизован - идем на экран входа
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            }
            finish();  // закрываем SplashActivity
        }, 2000);
    }
}