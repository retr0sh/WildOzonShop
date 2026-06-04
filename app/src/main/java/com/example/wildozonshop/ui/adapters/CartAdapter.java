package com.example.wildozonshop.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.wildozonshop.R;
import com.example.wildozonshop.models.Product;
import java.util.ArrayList;
import java.util.List;

// адаптер для отображения товаров в корзине

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private List<Product> cartItems = new ArrayList<>();  // список товаров в корзине
    private OnRemoveClickListener removeListener;         // обработчик удаления товара

    // Интерфейс для обработки удаления товара из корзины
    public interface OnRemoveClickListener {
        void onRemoveClick(Product product);
    }

    // Конструктор адаптера
    public CartAdapter(OnRemoveClickListener listener) {
        this.removeListener = listener;
    }

    // Обновление списка товаров в корзине
    public void setCartItems(List<Product> items) {
        this.cartItems = items;
        notifyDataSetChanged();  // перерисовка всего списка
    }

    // Создание ViewHolder
    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    // Привязка данных к ViewHolder
    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        Product product = cartItems.get(position);
        holder.bind(product);
    }

    // Количество элементов в корзине
    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    // ViewHolder для элемента корзины
    class CartViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivProductImage;   // изображение товара
        private final TextView tvName;            // название товара
        private final TextView tvPrice;           // цена
        private final ImageButton btnRemove;      // кнопка удаления

        CartViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProductImage = itemView.findViewById(R.id.ivProductImage);
            tvName = itemView.findViewById(R.id.tvName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }

        // Заполнение элемента данными
        void bind(Product product) {
            // Установка текста
            tvName.setText(product.getName());
            tvPrice.setText(String.format("%.0f ₽", product.getPrice()));

            // Формирование URL изображения
            String baseUrl = "http://10.0.2.2:5000";
            String imageUrl = baseUrl + product.getImageUrl();

            // Загрузка изображения
            Glide.with(itemView.getContext())
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_logo)
                    .error(R.drawable.ic_logo)
                    .into(ivProductImage);

            // Обработчик кнопки удаления
            btnRemove.setOnClickListener(v -> {
                if (removeListener != null) {
                    removeListener.onRemoveClick(product);  // вызываем callback удаления
                }
            });
        }
    }
}