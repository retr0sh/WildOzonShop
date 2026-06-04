package com.example.wildozonshop.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.wildozonshop.R;
import com.example.wildozonshop.models.Product;
import com.example.wildozonshop.utils.CartManager;
import java.util.ArrayList;
import java.util.List;

// адаптер для отображения товаров

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<Product> products = new ArrayList<>();  // список товаров
    private OnProductClickListener listener;              // обработчик клика по товару
    private CartManager cartManager;                      // менеджер корзины

    // Интерфейс для обработки клика по товару
    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    // Конструктор адаптера
    public ProductAdapter(OnProductClickListener listener, CartManager cartManager) {
        this.listener = listener;
        this.cartManager = cartManager;
    }

    // Обновление списка товаров
    public void setProducts(List<Product> products) {
        this.products = products;
        notifyDataSetChanged();  // перерисовка всего списка
    }

    // Создание ViewHolder (вызывается при создании нового элемента)
    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    // Привязка данных к ViewHolder (заполнение элемента данными)
    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = products.get(position);
        holder.bind(product);
    }

    // Количество элементов в списке
    @Override
    public int getItemCount() {
        return products.size();
    }

    // ViewHolder - хранит ссылки на View одного элемента списка
    class ProductViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivProductImage;     // изображение товара
        private final TextView tvName;              // название
        private final TextView tvCategory;          // категория
        private final TextView tvPrice;             // цена
        private final Button btnAddToCart;          // кнопка "В корзину"

        ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProductImage = itemView.findViewById(R.id.ivProductImage);
            tvName = itemView.findViewById(R.id.tvName);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            btnAddToCart = itemView.findViewById(R.id.btnAddToCart);

            // Обработчик клика по всему элементу (открытие деталей)
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onProductClick(products.get(position));
                }
            });
        }

        // Заполнение элемента данными товара
        void bind(Product product) {
            // Установка текста
            tvName.setText(product.getName());
            tvCategory.setText(product.getCategory());
            tvPrice.setText(String.format("%.0f ₽", product.getPrice()));

            // Формирование полного URL для изображения
            String baseUrl = "http://10.0.2.2:5000";
            String imageUrl = baseUrl + product.getImageUrl();

            // Загрузка изображения через библиотеку Glide
            Glide.with(itemView.getContext())
                    .load(imageUrl)                     // URL изображения
                    .placeholder(R.drawable.ic_logo)    // заглушка во время загрузки
                    .error(R.drawable.ic_logo)          // заглушка при ошибке
                    .into(ivProductImage);              // куда загружать

            // Обработчик кнопки "В корзину"
            btnAddToCart.setOnClickListener(v -> {
                cartManager.addToCart(product);         // добавляем товар в корзину
                Toast.makeText(itemView.getContext(), "Товар добавлен в корзину", Toast.LENGTH_SHORT).show();
            });
        }
    }
}