package com.llorieb.filmstash;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class FilmAdapter extends RecyclerView.Adapter<FilmAdapter.ViewHolder> {

    private List<Film> films;
    private DatabaseHelper db;
    private Context context;

    public FilmAdapter(Context context, List<Film> films, DatabaseHelper db) {
        this.context = context;
        this.films = films;
        this.db = db;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_film, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Film film = films.get(position);

        // Datos básicos
        holder.tvBrand.setText(film.getManufacturer() + " " + film.getBrand());
        holder.tvDetails.setText(film.getFormat() + " | ISO " + film.getIso());
        holder.tvExpiry.setText("Vence: " + film.getExpiryDate());
        holder.tvStock.setText(String.valueOf(film.getStock()));

        // Regla: Si venció, texto en ROJO para Vencimiento y Stock
        if (film.isExpired()) {
            holder.tvExpiry.setTextColor(Color.RED);
            holder.tvStock.setTextColor(Color.RED);
        } else {
            holder.tvExpiry.setTextColor(Color.GRAY);
            holder.tvStock.setTextColor(Color.parseColor("#4CAF50")); // Verde si está ok
        }

        // Modificar stock directamente
        holder.btnPlus.setOnClickListener(v -> {
            int newStock = film.getStock() + 1;
            db.updateStock(film.getId(), newStock);
            film.setStock(newStock);
            notifyItemChanged(position);
        });

        holder.btnMinus.setOnClickListener(v -> {
            if (film.getStock() > 0) {
                int newStock = film.getStock() - 1;
                db.updateStock(film.getId(), newStock);
                film.setStock(newStock);
                notifyItemChanged(position);
            }
        });
    }

    @Override
    public int getItemCount() { return films.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBrand, tvDetails, tvExpiry, tvStock;
        ImageButton btnPlus, btnMinus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBrand = itemView.findViewById(R.id.tvBrand);
            tvDetails = itemView.findViewById(R.id.tvDetails);
            tvExpiry = itemView.findViewById(R.id.tvExpiry);
            tvStock = itemView.findViewById(R.id.tvStock);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMinus = itemView.findViewById(R.id.btnMinus);
        }
    }
}