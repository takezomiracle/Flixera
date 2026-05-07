package com.movielog.app.ui.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.movielog.app.data.model.Movie;
import com.movielog.app.data.model.SearchResponse;
import com.movielog.app.data.repository.MovieRepository;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeViewModel extends ViewModel {

    private final MovieRepository repository;

    private final MutableLiveData<List<Movie>> featuredMovies = new MutableLiveData<>();
    private final MutableLiveData<List<Movie>> topPicksMovies = new MutableLiveData<>();
    private final MutableLiveData<List<Movie>> popularShowsMovies = new MutableLiveData<>();
    private final MutableLiveData<List<Movie>> actionMovies = new MutableLiveData<>();
    private final MutableLiveData<List<Movie>> comedyMovies = new MutableLiveData<>();
    private final MutableLiveData<List<Movie>> dramaMovies = new MutableLiveData<>();
    private final MutableLiveData<List<Movie>> horrorMovies = new MutableLiveData<>();
    private final MutableLiveData<List<Movie>> sciFiMovies = new MutableLiveData<>();
    private final MutableLiveData<List<Movie>> adventureMovies = new MutableLiveData<>();
    private final MutableLiveData<List<Movie>> romanceMovies = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public HomeViewModel() {
        repository = new MovieRepository();
        loadAllSections();
    }

    public void loadAllSections() {
        isLoading.setValue(true);

        // TMDB IDs: 28=Action, 12=Adventure, 35=Comedy, 18=Drama, 27=Horror, 878=SciFi, 10749=Romance, 53=Thriller
        loadPopularShows();
        loadCategory("53", featuredMovies);    // Thriller for the top banner
        loadCategory("14", topPicksMovies);    // Fantasy for Top Picks

        loadCategory("28", actionMovies);
        loadCategory("35", comedyMovies);
        loadCategory("18", dramaMovies);
        loadCategory("27", horrorMovies);
        loadCategory("878", sciFiMovies);
        loadCategory("12", adventureMovies);
        loadCategory("10749", romanceMovies); // Switching back to REAL Romance ID
    }

    public void loadByFilter(String filter) {
        isLoading.setValue(true);
        // This ensures the sections refresh properly when you click the top chips (All/TV/etc)
        loadAllSections();
    }

    private void loadPopularShows() {
        repository.getPopularMovies().enqueue(new Callback<SearchResponse>() {
            @Override
            public void onResponse(Call<SearchResponse> call, Response<SearchResponse> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    popularShowsMovies.setValue(response.body().getMovies());
                }
            }

            @Override
            public void onFailure(Call<SearchResponse> call, Throwable t) {
                isLoading.setValue(false);
                error.setValue(t.getMessage());
            }
        });
    }

    private void loadCategory(String genreId, MutableLiveData<List<Movie>> targetLiveData) {
        repository.getMoviesByGenre(genreId).enqueue(new Callback<SearchResponse>() {
            @Override
            public void onResponse(Call<SearchResponse> call, Response<SearchResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    targetLiveData.setValue(response.body().getMovies());
                }
            }

            @Override
            public void onFailure(Call<SearchResponse> call, Throwable t) {
                error.setValue(t.getMessage());
            }
        });
    }

    public LiveData<List<Movie>> getFeaturedMovies() { return featuredMovies; }
    public LiveData<List<Movie>> getTopPicksMovies() { return topPicksMovies; }
    public LiveData<List<Movie>> getPopularShowsMovies() { return popularShowsMovies; }
    public LiveData<List<Movie>> getActionMovies() { return actionMovies; }
    public LiveData<List<Movie>> getComedyMovies() { return comedyMovies; }
    public LiveData<List<Movie>> getDramaMovies() { return dramaMovies; }
    public LiveData<List<Movie>> getHorrorMovies() { return horrorMovies; }
    public LiveData<List<Movie>> getSciFiMovies() { return sciFiMovies; }
    public LiveData<List<Movie>> getAdventureMovies() { return adventureMovies; }
    public LiveData<List<Movie>> getRomanceMovies() { return romanceMovies; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getError() { return error; }
}