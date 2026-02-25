package com.example.animecatalog;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

public class FactHelper {
    private static final String TAG = "FactHelper";
    private static final String PREFS_NAME = "anime_facts_prefs";
    private static final String KEY_LAST_FACT_ID = "last_fact_id";
    private static final String KEY_LAST_FACT_DATE = "last_fact_date";
    private static final String KEY_LAST_FACT_TEXT = "last_fact_text";

    private Context context;
    private SharedPreferences preferences;
    private JSONArray factsArray;

    public FactHelper(Context context) {
        this.context = context;
        this.preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        loadFactsFromJson();
    }

    private void loadFactsFromJson() {
        try {
            InputStream inputStream = context.getAssets().open("anime_facts.json");
            int size = inputStream.available();
            byte[] buffer = new byte[size];
            inputStream.read(buffer);
            inputStream.close();

            String jsonString = new String(buffer, "UTF-8");
            JSONObject jsonObject = new JSONObject(jsonString);
            factsArray = jsonObject.getJSONArray("facts");

            Log.d(TAG, "Loaded " + factsArray.length() + " facts");
        } catch (IOException | JSONException e) {
            Log.e(TAG, "Error loading facts: " + e.getMessage());
            factsArray = new JSONArray();
        }
    }

    public String getDailyFact() {
        String today = getCurrentDate();
        String lastDate = preferences.getString(KEY_LAST_FACT_DATE, "");

        // Если сегодня уже показывали факт, возвращаем его
        if (today.equals(lastDate)) {
            String lastText = preferences.getString(KEY_LAST_FACT_TEXT, "");
            if (!lastText.isEmpty()) {
                return lastText;
            }
        }

        // Если нет фактов в JSON
        if (factsArray.length() == 0) {
            return "Сегодня нет нового факта :(";
        }

        // Выбираем случайный факт
        try {
            Random random = new Random();
            int index = random.nextInt(factsArray.length());
            JSONObject factObject = factsArray.getJSONObject(index);
            String factText = factObject.getString("text");
            int factId = factObject.getInt("id");

            // Сохраняем в preferences
            SharedPreferences.Editor editor = preferences.edit();
            editor.putString(KEY_LAST_FACT_DATE, today);
            editor.putInt(KEY_LAST_FACT_ID, factId);
            editor.putString(KEY_LAST_FACT_TEXT, factText);
            editor.apply();

            return factText;
        } catch (JSONException e) {
            Log.e(TAG, "Error parsing fact: " + e.getMessage());
            return "Ошибка загрузки факта";
        }
    }

    private String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(new Date());
    }
}