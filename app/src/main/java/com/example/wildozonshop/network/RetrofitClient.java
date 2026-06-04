package com.example.wildozonshop.network;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.util.concurrent.TimeUnit;

// настройка Retrofit

public class RetrofitClient {

    // Базовый URL для эмулятора (10.0.2.2 = localhost эмулятора)
    private static final String BASE_URL = "http://10.0.2.2:5000/";

    // Для реального устройства нужно указать IP компьютера
    // private static final String BASE_URL = "http://192.168.1.211:5000/";

    private static Retrofit retrofit = null;

    // Получение экземпляра Retrofit
    public static Retrofit getClient() {
        if (retrofit == null) {
            // Логирование запросов и ответов
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);  // логируем тело ответа

            // Настройка HTTP клиента
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)                    // добавляем логирование
                    .connectTimeout(30, TimeUnit.SECONDS)       // таймаут подключения 30 сек
                    .readTimeout(30, TimeUnit.SECONDS)          // таймаут чтения 30 сек
                    .build();

            // Создание Retrofit
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)                          // базовый URL
                    .addConverterFactory(GsonConverterFactory.create())  // парсинг JSON
                    .client(client)                             // HTTP клиент
                    .build();
        }
        return retrofit;
    }

    // Получение реализации ApiService
    public static ApiService getApiService() {
        return getClient().create(ApiService.class);
    }
}