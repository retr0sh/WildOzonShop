package com.example.wildozonshop.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.bumptech.glide.Glide;
import com.example.wildozonshop.R;
import com.example.wildozonshop.utils.CartManager;
import com.example.wildozonshop.utils.ThemeManager;
import com.google.android.material.switchmaterial.SwitchMaterial;
import java.io.File;

// настройки приложения

public class SettingsActivity extends AppCompatActivity {

    private SwitchMaterial switchDarkMode;
    private Button btnClearCache, btnLogout;
    private SharedPreferences appDataPrefs;
    private CartManager cartManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeManager.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Настройки");
        }

        appDataPrefs = getSharedPreferences("app_data", MODE_PRIVATE);
        cartManager = new CartManager(this);

        switchDarkMode = findViewById(R.id.switchDarkMode);
        btnClearCache = findViewById(R.id.btnClearCache);
        btnLogout = findViewById(R.id.btnLogout);

        // Установка состояния переключателя темы
        switchDarkMode.setChecked(ThemeManager.isDarkMode(this));

        // Переключение темы
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            ThemeManager.saveTheme(this, isChecked);
            recreate();  // пересоздаем Activity для применения темы
        });

        // Очистка кэша
        btnClearCache.setOnClickListener(v -> showClearCacheDialog());

        // Выход из аккаунта
        btnLogout.setOnClickListener(v -> logout());
    }

    private void showClearCacheDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Очистка кэша")
                .setMessage("Вы уверены, что хотите очистить кэш приложения?\n\nБудут удалены:\n• Временные файлы изображений\n• Данные корзины")
                .setPositiveButton("Очистить", (dialog, which) -> clearCache())
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void clearCache() {
        try {
            // Очистка кэша Glide (изображения)
            new Thread(() -> {
                Glide.get(getApplicationContext()).clearDiskCache();
                runOnUiThread(() -> {
                    Toast.makeText(this, "Кэш изображений очищен", Toast.LENGTH_SHORT).show();
                });
            }).start();

            // Очистка кэша в памяти
            Glide.get(this).clearMemory();

            // Очистка корзины
            cartManager.clearCart();

            // Очистка временных файлов приложения
            clearAppCache();

            Toast.makeText(this, "Кэш успешно очищен!\nКорзина очищена", Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            Toast.makeText(this, "Ошибка при очистке кэша: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // Очистка временной директории приложения
    private void clearAppCache() {
        try {
            File cacheDir = getCacheDir();
            deleteDir(cacheDir);

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                File externalCacheDir = getExternalCacheDir();
                if (externalCacheDir != null) {
                    deleteDir(externalCacheDir);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // удаление директории
    private boolean deleteDir(File dir) {
        if (dir != null && dir.isDirectory()) {
            String[] children = dir.list();
            if (children != null) {
                for (String child : children) {
                    boolean success = deleteDir(new File(dir, child));
                    if (!success) {
                        return false;
                    }
                }
            }
            return dir.delete();
        }
        else if (dir != null && dir.isFile()) {
            return dir.delete();
        }
        return false;
    }

    // Выход из аккаунта
    private void logout() {
        new AlertDialog.Builder(this)
                .setTitle("Выход из аккаунта")
                .setMessage("Вы уверены, что хотите выйти?")
                .setPositiveButton("Выйти", (dialog, which) -> {
                    SharedPreferences.Editor editor = appDataPrefs.edit();
                    editor.clear();  // очистка всех сохраненных данных
                    editor.apply();

                    cartManager.clearCart();  // очистка корзины

                    Toast.makeText(this, "Вы вышли из аккаунта", Toast.LENGTH_SHORT).show();

                    // Переход на экран входа
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}