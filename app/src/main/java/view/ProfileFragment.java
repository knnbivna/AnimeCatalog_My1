package com.example.animecatalog.view;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.example.animecatalog.AppDatabase;
import com.example.animecatalog.R;
import com.example.animecatalog.adapter.FavoriteAdapter;
import com.example.animecatalog.db.WatchedAnime;
import com.example.animecatalog.model.FavoriteAnime;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class ProfileFragment extends Fragment {

    private TextView tvUserName;
    private TextView tvWatchedCount;
    private TextView tvUserRank;
    private RecyclerView rvWatched;

    private SharedPreferences sharedPreferences;
    private AppDatabase db;

    private static final String PREFS_NAME = "profile_prefs";
    private static final String KEY_USER_NAME = "user_name";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        try {
            // Инициализация SharedPreferences
            sharedPreferences = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

            // Инициализация базы данных
            db = Room.databaseBuilder(requireContext(), AppDatabase.class, "anime-db")
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration()
                    .build();

            // Инициализация views
            tvUserName = view.findViewById(R.id.tvUserName);
            tvWatchedCount = view.findViewById(R.id.tvWatchedCount);
            tvUserRank = view.findViewById(R.id.tvUserRank);
            rvWatched = view.findViewById(R.id.rvWatched);

            ImageView btnEditNameInline = view.findViewById(R.id.btnEditNameInline);
            MaterialButton btnTheme = view.findViewById(R.id.btnTheme);
            MaterialButton btnAbout = view.findViewById(R.id.btnAbout);

            // Загружаем имя и статистику
            loadUserName();
            updateStats();

            // Редактирование имени
            btnEditNameInline.setOnClickListener(v -> showEditNameDialog());

            // Смена темы
            btnTheme.setOnClickListener(v -> {
                int currentMode = AppCompatDelegate.getDefaultNightMode();
                if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                    Toast.makeText(getContext(), "Светлая тема", Toast.LENGTH_SHORT).show();
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                    Toast.makeText(getContext(), "Темная тема", Toast.LENGTH_SHORT).show();
                }
            });

            // Информация
            btnAbout.setOnClickListener(v -> {
                new AlertDialog.Builder(requireContext())
                        .setTitle("AnimeCatalog")
                        .setMessage("Твой личный список аниме в нежном дизайне.\nВерсия 1.7")
                        .setPositiveButton("Понятно", null)
                        .show();
            });

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Ошибка: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }

        return view;
    }

    private void loadUserName() {
        if (sharedPreferences != null && tvUserName != null) {
            String userName = sharedPreferences.getString(KEY_USER_NAME, "Аниме-фанат");
            tvUserName.setText(userName);
        }
    }

    private void showEditNameDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Изменить имя");

        EditText input = new EditText(requireContext());
        input.setText(tvUserName.getText().toString());
        input.setSelection(input.getText().length());
        builder.setView(input);

        builder.setPositiveButton("Сохранить", (dialog, which) -> {
            String newName = input.getText().toString().trim();
            if (!newName.isEmpty()) {
                sharedPreferences.edit().putString(KEY_USER_NAME, newName).apply();
                tvUserName.setText(newName);
                Toast.makeText(getContext(), "Имя сохранено", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private void updateStats() {
        if (db != null) {
            List<WatchedAnime> watchedList = db.watchedAnimeDao().getAllWatched();
            int count = watchedList.size();
            tvWatchedCount.setText(String.valueOf(count));

            // Обновляем ранг пользователя на основе количества просмотренных
            if (count == 0) {
                tvUserRank.setText("⭐ Новичок");
            } else if (count < 5) {
                tvUserRank.setText("⭐ Любитель аниме");
            } else if (count < 15) {
                tvUserRank.setText("⭐⭐ Настоящий отаку");
            } else {
                tvUserRank.setText("⭐⭐⭐ Сенсей");
            }

            // Обновляем RecyclerView с просмотренными аниме
            if (rvWatched != null) {
                rvWatched.setLayoutManager(new LinearLayoutManager(getContext()));
                FavoriteAdapter adapter = new FavoriteAdapter(convertToFavoriteList(watchedList), db);
                rvWatched.setAdapter(adapter);
            }
        }
    }

    private List<FavoriteAnime> convertToFavoriteList(List<WatchedAnime> watchedAnimes) {
        List<FavoriteAnime> favoriteList = new ArrayList<>();
        for (WatchedAnime w : watchedAnimes) {
            List<String> emptyGenres = new ArrayList<>();
            favoriteList.add(new FavoriteAnime(
                    w.animeId,
                    w.title != null ? w.title : "Аниме #" + w.animeId,
                    w.imageUrl,
                    0.0,
                    emptyGenres,
                    0.0f
            ));
        }
        return favoriteList;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Обновляем статистику при возвращении на фрагмент
        updateStats();
    }
}