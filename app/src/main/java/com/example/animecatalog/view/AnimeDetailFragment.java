package com.example.animecatalog;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.browser.customtabs.CustomTabColorSchemeParams;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.animecatalog.db.WatchedAnime;
import com.example.animecatalog.model.Anime;
import com.example.animecatalog.model.FavoriteAnime;
import com.google.android.material.button.MaterialButton;

public class AnimeDetailFragment extends Fragment {

    private Anime anime;
    private AppDatabase db;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            anime = (Anime) getArguments().getSerializable("anime");
        }
        // Используем singleton базы данных
        db = DatabaseInstance.get(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_anime_detail, container, false);

        if (anime == null) return view;

        // UI элементы
        TextView title = view.findViewById(R.id.tvDetailTitle);
        TextView desc = view.findViewById(R.id.tvDetailDescription);
        RatingBar ratingBar = view.findViewById(R.id.ratingBar);
        MaterialButton btnFav = view.findViewById(R.id.btnAddToFavorites);
        MaterialButton btnMarkAsWatched = view.findViewById(R.id.btnMarkAsWatched);
        MaterialButton btnShare = view.findViewById(R.id.btnShare);
        MaterialButton btnTrailer = view.findViewById(R.id.btnTrailer);
        ImageView poster = view.findViewById(R.id.ivDetailPoster);

        // Заполняем данные
        title.setText(anime.getTitle());
        desc.setText(anime.getDescription());
        Glide.with(this).load(anime.getImageUrl()).centerCrop().into(poster);

        // Проверяем, уже просмотрено ли аниме
        WatchedAnime alreadyWatched = db.watchedAnimeDao().getWatchedById(anime.getId());
        if (alreadyWatched != null) {
            btnMarkAsWatched.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
            btnMarkAsWatched.setText("Просмотрено ✓");
        }

        // Кнопка поделиться
        btnShare.setOnClickListener(v -> {
            Intent sendIntent = new Intent(Intent.ACTION_SEND);
            sendIntent.setType("text/plain");
            String message = "Смотрю аниме \"" + anime.getTitle() + "\" в приложении AnimeCatalog!";
            sendIntent.putExtra(Intent.EXTRA_TEXT, message);
            if (sendIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
                requireActivity().startActivity(Intent.createChooser(sendIntent, "Поделиться через"));
            } else {
                Toast.makeText(getContext(), "Нет приложений для отправки", Toast.LENGTH_SHORT).show();
            }
        });

        // Кнопка ТРЕЙЛЕР через Chrome Custom Tabs
        btnTrailer.setOnClickListener(v -> {
            String url = "https://www.youtube.com/results?search_query=" + Uri.encode(anime.getTitle() + " трейлер");

            int toolbarColor = ContextCompat.getColor(requireContext(), R.color.teal_700);

            CustomTabColorSchemeParams colorParams = new CustomTabColorSchemeParams.Builder()
                    .setToolbarColor(toolbarColor)
                    .build();

            CustomTabsIntent customTabsIntent = new CustomTabsIntent.Builder()
                    .setDefaultColorSchemeParams(colorParams)
                    .setShowTitle(true)
                    .build();

            customTabsIntent.launchUrl(requireContext(), Uri.parse(url));
        });

        // Кнопка НАЗАД
        view.findViewById(R.id.btnBack).setOnClickListener(v -> getParentFragmentManager().popBackStack());

        // Рейтинг и избранное
        FavoriteAnime existing = db.animeDao().getFavoriteById(anime.getId());
        if (existing != null) ratingBar.setRating(existing.getUserRating());
        updateFavUI(btnFav);

        btnFav.setOnClickListener(v -> {
            FavoriteAnime current = db.animeDao().getFavoriteById(anime.getId());
            if (current == null) {
                db.animeDao().insert(new FavoriteAnime(anime.getId(), anime.getTitle(), anime.getImageUrl(), anime.getScore(), anime.getGenres(), 0.0f));
            } else {
                db.animeDao().delete(current);
                ratingBar.setRating(0);
            }
            updateFavUI(btnFav);
        });

        ratingBar.setOnRatingBarChangeListener((bar, rating, fromUser) -> {
            if (fromUser) {
                FavoriteAnime fav = db.animeDao().getFavoriteById(anime.getId());
                if (fav != null) {
                    fav.setUserRating(rating);
                    db.animeDao().insert(fav);
                    Toast.makeText(getContext(), "Оценка сохранена!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "Сначала добавьте в избранное!", Toast.LENGTH_SHORT).show();
                    bar.setRating(0);
                }
            }
        });

        // Кнопка ПРОСМОТРЕНО
        btnMarkAsWatched.setOnClickListener(v -> {
            WatchedAnime watched = db.watchedAnimeDao().getWatchedById(anime.getId());
            if (watched == null) {
                // Добавляем в просмотренное
                WatchedAnime newWatched = new WatchedAnime(anime.getId(), anime.getTitle(), anime.getImageUrl());
                db.watchedAnimeDao().insert(newWatched);
                btnMarkAsWatched.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                btnMarkAsWatched.setText("Просмотрено ✓");
                Toast.makeText(getContext(), "Добавлено в просмотренное!", Toast.LENGTH_SHORT).show();
            } else {
                // Убираем из просмотренного
                db.watchedAnimeDao().delete(watched);
                btnMarkAsWatched.setBackgroundTintList(null);
                btnMarkAsWatched.setText("Отметить просмотренным");
                Toast.makeText(getContext(), "Удалено из просмотренного", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    private void updateFavUI(MaterialButton btn) {
        if (anime == null) return;
        FavoriteAnime fav = db.animeDao().getFavoriteById(anime.getId());
        btn.setText(fav != null ? "В избранном" : "Хочу посмотреть");
        btn.setIconResource(fav != null ? android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off);
    }
}