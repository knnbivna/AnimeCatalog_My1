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

import com.example.animecatalog.AppDatabase;
import com.example.animecatalog.DatabaseInstance;
import com.example.animecatalog.R;
import com.example.animecatalog.db.WatchedAnime;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class ProfileFragment extends Fragment {

    private TextView tvUserName, tvWatchedCount, tvUserRank;
    private SharedPreferences sharedPreferences;
    private AppDatabase db;

    private static final String PREFS_NAME = "profile_prefs";
    private static final String KEY_USER_NAME = "user_name";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        try {
            sharedPreferences = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            db = DatabaseInstance.get(requireContext());

            tvUserName = view.findViewById(R.id.tvUserName);
            tvWatchedCount = view.findViewById(R.id.tvWatchedCount);
            tvUserRank = view.findViewById(R.id.tvUserRank);

            ImageView btnEditNameInline = view.findViewById(R.id.btnEditNameInline);
            MaterialButton btnTheme = view.findViewById(R.id.btnTheme);
            MaterialButton btnAbout = view.findViewById(R.id.btnAbout);

            loadUserName();
            updateStats();

            btnEditNameInline.setOnClickListener(v -> showEditNameDialog());

            btnTheme.setOnClickListener(v -> {
                int mode = (AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES)
                        ? AppCompatDelegate.MODE_NIGHT_NO : AppCompatDelegate.MODE_NIGHT_YES;
                AppCompatDelegate.setDefaultNightMode(mode);
            });

            btnAbout.setOnClickListener(v -> {
                new AlertDialog.Builder(requireContext())
                        .setTitle("AnimeCatalog")
                        .setMessage("Список просмотренного аниме.\nВерсия 1.7")
                        .setPositiveButton("Ок", null).show();
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
        return view;
    }

    public void updateStats() {
        if (db == null) return;

        List<WatchedAnime> watchedList = db.watchedAnimeDao().getAllWatched();
        int count = watchedList.size();

        tvWatchedCount.setText(String.valueOf(count));

        // Логика рангов
        if (count == 0) tvUserRank.setText("⭐ Новичок");
        else if (count < 5) tvUserRank.setText("⭐ Любитель");
        else if (count < 15) tvUserRank.setText("⭐⭐ Отаку");
        else tvUserRank.setText("⭐⭐⭐ Сенсей");
    }

    private void loadUserName() {
        tvUserName.setText(sharedPreferences.getString(KEY_USER_NAME, "Аниме-фанат"));
    }

    private void showEditNameDialog() {
        EditText input = new EditText(requireContext());
        input.setText(tvUserName.getText().toString());
        new AlertDialog.Builder(requireContext())
                .setTitle("Изменить имя")
                .setView(input)
                .setPositiveButton("Сохранить", (d, w) -> {
                    String name = input.getText().toString().trim();
                    if (!name.isEmpty()) {
                        sharedPreferences.edit().putString(KEY_USER_NAME, name).apply();
                        tvUserName.setText(name);
                    } else {
                        Toast.makeText(getContext(), "Имя не может быть пустым", Toast.LENGTH_SHORT).show();
                    }
                }).show();
    }

    @Override
    public void onResume() {
        super.onResume();
        updateStats();
    }
}