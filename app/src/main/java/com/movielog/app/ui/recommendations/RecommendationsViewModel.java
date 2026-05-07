package com.movielog.app.ui.recommendations;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.movielog.app.BuildConfig;
import com.movielog.app.data.model.Movie;
import com.movielog.app.data.model.SearchResponse;
import com.movielog.app.data.repository.MovieRepository;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class RecommendationsViewModel extends AndroidViewModel {

    private MovieRepository movieRepository;
    private MutableLiveData<List<Movie>> recommendations = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private MutableLiveData<String> error = new MutableLiveData<>();

    private static final String PREF_NAME = "ai_prefs";
    private static final String KEY_CACHED_TITLES = "cached_ai_titles";

    public RecommendationsViewModel(Application application) {
        super(application);
        movieRepository = new MovieRepository();
    }

    private int getCurrentUserId() {
        SharedPreferences prefs = getApplication().getSharedPreferences("movielog_prefs", Context.MODE_PRIVATE);
        return prefs.getInt("user_id", -1);
    }

    private void saveCachedTitles(List<String> titles) {
        int userId = getCurrentUserId();
        SharedPreferences prefs = getApplication().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < titles.size(); i++) {
            sb.append(titles.get(i));
            if (i < titles.size() - 1) sb.append(",");
        }
        prefs.edit().putString(KEY_CACHED_TITLES + "_" + userId, sb.toString()).apply();
    }

    private List<String> getCachedTitles() {
        int userId = getCurrentUserId();
        SharedPreferences prefs = getApplication().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String cached = prefs.getString(KEY_CACHED_TITLES + "_" + userId, null);
        if (cached == null || cached.isEmpty()) {
            return new ArrayList<>();
        }
        return Arrays.asList(cached.split(","));
    }

    // --- NEW: The Kill-Switch ---
    public void clearAIRecommendations() {
        // 1. Wipe the RAM
        recommendations.setValue(new ArrayList<>());
        // 2. Wipe the Storage Cache for this specific user
        int userId = getCurrentUserId();
        SharedPreferences prefs = getApplication().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().remove(KEY_CACHED_TITLES + "_" + userId).apply();
    }

    // --- UPDATED: Safe load that never forces a fetch ---
    public void loadCachedRecommendations() {
        if (recommendations.getValue() != null && !recommendations.getValue().isEmpty()) {
            return;
        }
        if (Boolean.TRUE.equals(isLoading.getValue())) {
            return;
        }

        List<String> cachedTitles = getCachedTitles();
        if (!cachedTitles.isEmpty()) {
            fetchMoviesFromTitles(cachedTitles, false);
        }
        // If empty, do NOTHING. We wait for the user to press the red button.
    }

    public void forceGetRecommendations(List<String> movieTitles) {
        if (movieTitles == null || movieTitles.isEmpty()) {
            error.setValue("no_movies_provided");
            return;
        }

        recommendations.setValue(new ArrayList<>());
        isLoading.setValue(true);

        StringBuilder titlesString = new StringBuilder();
        for (String title : movieTitles) {
            titlesString.append(title).append(", ");
        }

        new Thread(() -> {
            try {
                String prompt = "I have watched and liked these movies/series: " + titlesString +
                        ". Based on these, recommend exactly 10 DIFFERENT, highly-rated similar movies or TV series that I would enjoy. " +
                        "Provide 10 options to ensure variety. (Random Seed: " + UUID.randomUUID().toString() + ") " +
                        "You MUST return the result ONLY in JSON format as an object containing a single array named 'titles'. " +
                        "Example: {\"titles\": [\"Title 1\", \"Title 2\", \"Title 3\", \"Title 4\", \"Title 5\", \"Title 6\", \"Title 7\", \"Title 8\", \"Title 9\", \"Title 10\"]}";

                String groqResponse = callGroqApi(prompt);

                try {
                    JSONObject responseObj = new JSONObject(groqResponse);
                    if (responseObj.has("error")) {
                        String errMsg = responseObj.getJSONObject("error").optString("message", "Unknown Groq error");
                        error.postValue("AI Error: " + errMsg);
                        isLoading.postValue(false);
                        return;
                    }
                } catch (Exception ignored) {}

                List<String> recommendedTitles = parseAIResponse(groqResponse);
                fetchMoviesFromTitles(recommendedTitles, true);

            } catch (Exception e) {
                error.postValue("Recommendation error: " + e.getMessage());
                isLoading.postValue(false);
            }
        }).start();
    }

    private void fetchMoviesFromTitles(List<String> titles, boolean isNewAiFetch) {
        new Thread(() -> {
            isLoading.postValue(true);
            try {
                List<Movie> recommendedMovies = new ArrayList<>();
                List<String> successfulTitles = new ArrayList<>();

                for (String title : titles) {
                    if (recommendedMovies.size() >= 6) break;

                    retrofit2.Response<SearchResponse> response =
                            movieRepository.searchMovies(title).execute();

                    if (response.isSuccessful() && response.body() != null
                            && response.body().getMovies() != null
                            && !response.body().getMovies().isEmpty()) {

                        recommendedMovies.add(response.body().getMovies().get(0));
                        successfulTitles.add(title);
                    }
                }

                if (isNewAiFetch && !successfulTitles.isEmpty()) {
                    saveCachedTitles(successfulTitles);
                }

                if (!recommendedMovies.isEmpty()) {
                    recommendations.postValue(recommendedMovies);
                } else {
                    error.postValue("No recommendations found.");
                }
            } catch (Exception e) {
                error.postValue("Error fetching movies: " + e.getMessage());
            } finally {
                isLoading.postValue(false);
            }
        }).start();
    }

    private String callGroqApi(String prompt) throws IOException {
        OkHttpClient client = new OkHttpClient();
        String url = "https://api.groq.com/openai/v1/chat/completions";

        try {
            JSONObject systemMessage = new JSONObject();
            systemMessage.put("role", "system");
            systemMessage.put("content", "You are a movie recommendation assistant. You strictly output JSON.");

            JSONObject userMessage = new JSONObject();
            userMessage.put("role", "user");
            userMessage.put("content", prompt);

            JSONArray messages = new JSONArray();
            messages.put(systemMessage);
            messages.put(userMessage);

            JSONObject responseFormat = new JSONObject();
            responseFormat.put("type", "json_object");

            JSONObject requestBody = new JSONObject();
            requestBody.put("model", "llama-3.1-8b-instant");
            requestBody.put("messages", messages);
            requestBody.put("response_format", responseFormat);
            requestBody.put("temperature", 0.9);

            RequestBody body = RequestBody.create(
                    MediaType.parse("application/json"),
                    requestBody.toString()
            );

            Request request = new Request.Builder()
                    .url(url)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Authorization", "Bearer " + BuildConfig.GROQ_API_KEY)
                    .post(body)
                    .build();

            Response response = client.newCall(request).execute();
            if (response.body() != null) {
                return response.body().string();
            } else {
                throw new IOException("Empty response from Groq API");
            }
        } catch (Exception e) {
            throw new IOException(e.getMessage());
        }
    }

    private List<String> parseAIResponse(String response) {
        List<String> titles = new ArrayList<>();
        try {
            JSONObject json = new JSONObject(response);
            String contentString = json.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content");

            JSONObject contentJson = new JSONObject(contentString);
            JSONArray arr = contentJson.getJSONArray("titles");

            for (int i = 0; i < arr.length(); i++) {
                titles.add(arr.getString(i));
            }
        } catch (Exception e) {
            android.util.Log.e("PARSE_ERROR", "Error parsing Groq response", e);
        }
        return titles;
    }

    public LiveData<List<Movie>> getRecommendations() { return recommendations; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getError() { return error; }
}