package com.example.animecatalog.view;

import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.animecatalog.AnimeDetailFragment;
import com.example.animecatalog.R;
import com.example.animecatalog.GenreSectionAdapter;
import com.example.animecatalog.model.GenreSection;
import com.example.animecatalog.model.Anime;
import com.example.animecatalog.network.RetrofitClient;
import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private RecyclerView recyclerView;
    private GenreSectionAdapter adapter;
    private Chip chipPopular, chipNew, chipTopRated;
    private ExtendedFloatingActionButton fabRandom;

    // Элементы для фактов
    private LinearLayout bellContainer;
    private ImageView btnBell;
    private LinearLayout factPopupLayout;
    private TextView tvFactPopup;
    private Handler handler = new Handler();
    private JSONArray factsArray;

    private List<Anime> allAnimeList = new ArrayList<>();
    private List<GenreSection> allSections = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        recyclerView = view.findViewById(R.id.rvTopAnime);
        chipPopular = view.findViewById(R.id.chipPopular);
        chipNew = view.findViewById(R.id.chipNew);
        chipTopRated = view.findViewById(R.id.chipTopRated);
        fabRandom = view.findViewById(R.id.fabRandom);

        // Инициализация элементов для фактов
        bellContainer = view.findViewById(R.id.bellContainer);
        btnBell = view.findViewById(R.id.btnBell);
        factPopupLayout = view.findViewById(R.id.factPopupLayout);
        tvFactPopup = view.findViewById(R.id.tvFactPopup);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));

        setupChipListeners();
        setupFabListener();
        setupBellListener();

        // Загружаем факты
        loadFactsFromJson();

        fetchDataAndGroup();

        return view;
    }

    private void setupChipListeners() {
        chipPopular.setOnCheckedChangeListener((buttonView, isChecked) -> applyFilters());
        chipNew.setOnCheckedChangeListener((buttonView, isChecked) -> applyFilters());
        chipTopRated.setOnCheckedChangeListener((buttonView, isChecked) -> applyFilters());
    }

    private void setupFabListener() {
        fabRandom.setOnClickListener(v -> {
            if (!allAnimeList.isEmpty()) {
                Random random = new Random();
                Anime randomAnime = allAnimeList.get(random.nextInt(allAnimeList.size()));
                openAnimeDetail(randomAnime);
            } else {
                Toast.makeText(getContext(), "Загрузка данных...", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupBellListener() {
        // Вешаем обработчик на контейнер
        bellContainer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d("HomeFragment", "Колокольчик нажат!");
                showRandomFact();
            }
        });

        // Дополнительно вешаем на саму иконку
        btnBell.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d("HomeFragment", "Иконка нажата!");
                showRandomFact();
            }
        });

        // При нажатии на popup скрываем его
        factPopupLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideFactPopup();
            }
        });
    }

    // Загрузка фактов из JSON
    private void loadFactsFromJson() {
        try {
            InputStream inputStream = getActivity().getAssets().open("anime_facts.json");
            int size = inputStream.available();
            byte[] buffer = new byte[size];
            inputStream.read(buffer);
            inputStream.close();

            String jsonString = new String(buffer, "UTF-8");
            JSONObject jsonObject = new JSONObject(jsonString);
            factsArray = jsonObject.getJSONArray("facts");

            Log.d("HomeFragment", "Загружено фактов: " + factsArray.length());
        } catch (IOException | JSONException e) {
            e.printStackTrace();
            factsArray = new JSONArray();
            Log.e("HomeFragment", "Ошибка загрузки фактов: " + e.getMessage());
        }
    }

    // Показать случайный факт
    private void showRandomFact() {
        Log.d("HomeFragment", "showRandomFact() вызван");

        if (factsArray != null && factsArray.length() > 0) {
            try {
                Random random = new Random();
                int index = random.nextInt(factsArray.length());
                JSONObject factObject = factsArray.getJSONObject(index);
                String factText = factObject.getString("text");

                // Показываем факт
                tvFactPopup.setText(factText);
                factPopupLayout.setVisibility(View.VISIBLE);

                Log.d("HomeFragment", "Факт показан: " + factText);

                // Автоматически скрыть через 5 секунд
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (factPopupLayout.getVisibility() == View.VISIBLE) {
                            hideFactPopup();
                        }
                    }
                }, 5000);

            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(getActivity(), "Ошибка загрузки факта", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(getActivity(), "Факты временно недоступны", Toast.LENGTH_SHORT).show();
            Log.e("HomeFragment", "factsArray пуст или равен null");
        }
    }

    // Скрыть popup с фактом
    private void hideFactPopup() {
        factPopupLayout.setVisibility(View.GONE);
        handler.removeCallbacksAndMessages(null);
    }

    private void openAnimeDetail(Anime anime) {
        AnimeDetailFragment fragment = new AnimeDetailFragment();
        Bundle args = new Bundle();
        args.putSerializable("anime", anime);
        fragment.setArguments(args);

        ((AppCompatActivity) requireContext()).getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }

    private void applyFilters() {
        List<Anime> filteredList = new ArrayList<>(allAnimeList);

        // Фильтр: Популярные (score >= 8.0)
        if (chipPopular.isChecked()) {
            filteredList = filteredList.stream()
                    .filter(anime -> anime.getScore() >= 8.0)
                    .collect(Collectors.toList());
        }

        // Фильтр: Новинки (year >= 2020)
        if (chipNew.isChecked()) {
            filteredList = filteredList.stream()
                    .filter(anime -> anime.getYear() >= 2020)
                    .collect(Collectors.toList());
        }

        // Фильтр: Высокий рейтинг (score >= 8.5)
        if (chipTopRated.isChecked()) {
            filteredList = filteredList.stream()
                    .filter(anime -> anime.getScore() >= 8.5)
                    .collect(Collectors.toList());
        }

        List<GenreSection> filteredSections = groupAnimeByGenre(filteredList);
        adapter = new GenreSectionAdapter(filteredSections);
        recyclerView.setAdapter(adapter);
    }

    private void fetchDataAndGroup() {
        RetrofitClient.getApiService().getAnimeList().enqueue(new Callback<List<Anime>>() {
            @Override
            public void onResponse(Call<List<Anime>> call, Response<List<Anime>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allAnimeList = response.body();
                    allSections = groupAnimeByGenre(allAnimeList);

                    adapter = new GenreSectionAdapter(allSections);
                    recyclerView.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<List<Anime>> call, Throwable t) {
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private List<GenreSection> groupAnimeByGenre(List<Anime> animeList) {
        Map<String, List<Anime>> genreMap = new HashMap<>();

        for (Anime anime : animeList) {
            if (anime.getGenres() != null) {
                for (String genre : anime.getGenres()) {
                    if (!genreMap.containsKey(genre)) {
                        genreMap.put(genre, new ArrayList<>());
                    }
                    genreMap.get(genre).add(anime);
                }
            }
        }

        List<GenreSection> sections = new ArrayList<>();
        for (Map.Entry<String, List<Anime>> entry : genreMap.entrySet()) {
            sections.add(new GenreSection(entry.getKey(), entry.getValue()));
        }

        return sections;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacksAndMessages(null);
    }
}