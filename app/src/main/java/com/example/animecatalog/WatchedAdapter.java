package com.example.animecatalog.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.animecatalog.R;
import com.example.animecatalog.model.FavoriteAnime;

import java.util.List;

public class WatchedAdapter extends RecyclerView.Adapter<WatchedAdapter.ViewHolder> {

    private List<FavoriteAnime> animeList;

    public WatchedAdapter(List<FavoriteAnime> animeList) {
        this.animeList = animeList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_watched_anime, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FavoriteAnime anime = animeList.get(position);
        holder.tvTitle.setText(anime.getTitle());

        // Загрузка изображения
        if (anime.getImageUrl() != null && !anime.getImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(anime.getImageUrl())
                    .placeholder(R.drawable.ic_placeholder)
                    .error(R.drawable.ic_error)
                    .into(holder.ivImage);
        }
    }

    @Override
    public int getItemCount() {
        return animeList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvTitle;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.ivAnimeImage);
            tvTitle = itemView.findViewById(R.id.tvAnimeTitle);
        }
    }
}