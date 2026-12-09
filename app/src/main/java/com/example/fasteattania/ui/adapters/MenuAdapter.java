package com.example.fasteattania.ui.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.fasteattania.R;
import com.example.fasteattania.data.model.MenuItem;
import com.example.fasteattania.databinding.ItemMenuCardBinding;

import java.util.Locale;

public class MenuAdapter extends ListAdapter<MenuItem, MenuAdapter.MenuViewHolder> {

    public interface OnAddToCartClickListener {
        void onAddToCartClick(MenuItem item);
    }

    private final OnAddToCartClickListener onAddToCartClick;

    public MenuAdapter(OnAddToCartClickListener onAddToCartClick) {
        super(DIFF_CALLBACK);
        this.onAddToCartClick = onAddToCartClick;
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMenuCardBinding binding = ItemMenuCardBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new MenuViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    public class MenuViewHolder extends RecyclerView.ViewHolder {
        private final ItemMenuCardBinding binding;

        public MenuViewHolder(@NonNull ItemMenuCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(MenuItem item) {
            binding.tvNombre.setText(item.getNombre());
            binding.tvDescripcion.setText(item.getDescripcion());
            binding.tvPrecio.setText(String.format(Locale.getDefault(), "$%.2f", item.getPrecio()));
            binding.tvCategoria.setText(item.getCategoria());

            if (item.getFoto_url() != null && !item.getFoto_url().isEmpty()) {
                Glide.with(binding.imgPlatillo.getContext())
                        .load(item.getFoto_url())
                        .placeholder(R.drawable.ic_launcher_background)
                        .error(R.drawable.ic_launcher_background)
                        .centerCrop()
                        .into(binding.imgPlatillo);
            }

            if (item.isDisponible()) {
                binding.tvDisponibilidad.setText("Disponible");
                binding.tvDisponibilidad.setTextColor(Color.parseColor("#2E7D32"));
                binding.btnAgregarCarrito.setEnabled(true);
                binding.btnAgregarCarrito.setText("Agregar + ");
            } else {
                binding.tvDisponibilidad.setText("Agotado");
                binding.tvDisponibilidad.setTextColor(Color.parseColor("#D32F2F"));
                binding.btnAgregarCarrito.setEnabled(false);
                binding.btnAgregarCarrito.setText("Agotado");
            }

            binding.btnAgregarCarrito.setOnClickListener(v -> {
                if (item.isDisponible() && onAddToCartClick != null) {
                    onAddToCartClick.onAddToCartClick(item);
                }
            });
        }
    }

    private static final DiffUtil.ItemCallback<MenuItem> DIFF_CALLBACK = new DiffUtil.ItemCallback<MenuItem>() {
        @Override
        public boolean areItemsTheSame(@NonNull MenuItem oldItem, @NonNull MenuItem newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull MenuItem oldItem, @NonNull MenuItem newItem) {
            return oldItem.equals(newItem);
        }
    };
}
