package com.example.wildozonshop.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.wildozonshop.R;
import com.example.wildozonshop.models.Purchase;
import java.util.ArrayList;
import java.util.List;

// Адаптер для отображения истории покупок
public class PurchaseHistoryAdapter extends RecyclerView.Adapter<PurchaseHistoryAdapter.PurchaseViewHolder> {

    private List<Purchase> purchases = new ArrayList<>();  // список покупок

    // Обновление списка покупок
    public void setPurchases(List<Purchase> purchases) {
        this.purchases = purchases;
        notifyDataSetChanged();  // перерисовка всего списка
    }

    // Создание ViewHolder (вызывается при создании нового элемента)
    @NonNull
    @Override
    public PurchaseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Инфлейтим layout для одного элемента списка
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_purchase, parent, false);
        return new PurchaseViewHolder(view);
    }

    // Привязка данных к ViewHolder (заполнение элемента данными)
    @Override
    public void onBindViewHolder(@NonNull PurchaseViewHolder holder, int position) {
        Purchase purchase = purchases.get(position);
        holder.bind(purchase);  // заполняем элемент данными покупки
    }

    // Количество элементов в списке
    @Override
    public int getItemCount() {
        return purchases.size();
    }

    // ViewHolder - хранит ссылки на View одного элемента списка
    static class PurchaseViewHolder extends RecyclerView.ViewHolder {
        // UI компоненты элемента списка
        private final ImageView ivProductImage;   // изображение товара
        private final TextView tvProductName;     // название товара
        private final TextView tvPrice;           // цена товара
        private final TextView tvCommission;      // комиссия
        private final TextView tvTotal;           // итоговая сумма (с комиссией)
        private final TextView tvDate;            // дата покупки

        // Конструктор - находим все View по ID
        PurchaseViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProductImage = itemView.findViewById(R.id.ivProductImage);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvCommission = itemView.findViewById(R.id.tvCommission);
            tvTotal = itemView.findViewById(R.id.tvTotal);
            tvDate = itemView.findViewById(R.id.tvDate);
        }

        // Заполнение элемента данными покупки
        void bind(Purchase purchase) {
            // Название товара
            tvProductName.setText(purchase.getProductName());

            // Цена товара
            tvPrice.setText(String.format("Товар: %.0f ₽", purchase.getPrice()));

            // Комиссия (процент от цены)
            double percent = purchase.getCommissionPercent();  // например 5%
            tvCommission.setText(String.format("Комиссия (%.0f%%): %.0f ₽", percent, purchase.getCommission()));

            // Итоговая сумма (товар + комиссия)
            tvTotal.setText(String.format("Итого: %.0f ₽", purchase.getTotal()));

            // Дата покупки
            tvDate.setText(purchase.getDate());

            // Формирование URL для загрузки изображения товара
            String baseUrl = "http://10.0.2.2:5000";          // базовый URL сервера
            String imageUrl = baseUrl + purchase.getImageUrl(); // полный URL изображения

            // Загрузка изображения через библиотеку Glide
            Glide.with(itemView.getContext())
                    .load(imageUrl)                           // URL изображения
                    .placeholder(R.drawable.ic_logo)          // заглушка на время загрузки
                    .error(R.drawable.ic_logo)                // заглушка при ошибке
                    .into(ivProductImage);                    // куда загружать
        }
    }
}