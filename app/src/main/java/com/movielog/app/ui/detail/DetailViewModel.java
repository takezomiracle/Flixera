package com.movielog.app.ui.detail;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.movielog.app.data.model.FavoriteMovie;
import com.movielog.app.data.model.Movie;
import com.movielog.app.data.model.MovieDetail;
import com.movielog.app.data.model.SearchResponse;
import com.movielog.app.data.model.TmdbCreditsResponse;
import com.movielog.app.data.model.TmdbVideoResponse;
import com.movielog.app.data.model.UserList;
import com.movielog.app.data.repository.FavoriteRepository;
import com.movielog.app.data.repository.MovieRepository;
import com.movielog.app.data.repository.UserListRepository;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetailViewModel extends AndroidViewModel {

    private final MovieRepository movieRepository;
    private final FavoriteRepository favoriteRepository;
    private final UserListRepository userListRepository;

    private final MutableLiveData<MovieDetail> movieDetail = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isFavorite = new MutableLiveData<>();
    private final MutableLiveData<String> trailerVideoId = new MutableLiveData<>();
    private final MutableLiveData<List<TmdbCreditsResponse.TmdbCast>> movieCast = new MutableLiveData<>();
    private final MutableLiveData<List<Movie>> similarMovies = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public DetailViewModel(Application application) {
        super(application);
        movieRepository = new MovieRepository();
        favoriteRepository = new FavoriteRepository(application);
        userListRepository = new UserListRepository(application);
    }

    // --- HELPER TO GET CURRENT USER ID ---
    private int getCurrentUserId() {
        SharedPreferences prefs = getApplication().getSharedPreferences("movielog_prefs", Context.MODE_PRIVATE);
        return prefs.getInt("user_id", -1);
    }

    public void loadMovieDetail(String imdbId) {
        isLoading.setValue(true);
        movieRepository.getMovieDetail(imdbId).enqueue(new Callback<MovieDetail>() {
            @Override
            public void onResponse(Call<MovieDetail> call, Response<MovieDetail> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    MovieDetail detail = response.body();
                    movieDetail.setValue(detail);
                    checkIsFavorite(imdbId);
                    loadTrailer(imdbId);
                    loadCredits(imdbId);
                    if (detail.getGenre() != null && !detail.getGenre().isEmpty()) {
                        String firstGenre = detail.getGenre().split(",")[0].trim();
                        loadSimilarMovies(firstGenre);
                    }
                }
            }

            @Override
            public void onFailure(Call<MovieDetail> call, Throwable t) {
                isLoading.setValue(false);
                error.setValue(t.getMessage());
            }
        });
    }

    public LiveData<List<UserList>> getUserLists(int userId) {
        return userListRepository.getUserLists(userId);
    }

    public void addMovieToList(int listId, MovieDetail detail) {
        if (detail != null) {
            Movie movie = new Movie();
            movie.setImdbId(detail.getImdbId());
            movie.setTitle(detail.getTitle());
            movie.setYear(detail.getYear());
            movie.setPoster(detail.getPoster());
            userListRepository.addMovieToList(listId, movie);
        }
    }

    private void loadTrailer(String imdbId) {
        movieRepository.getMovieTrailer(imdbId).enqueue(new Callback<TmdbVideoResponse>() {
            @Override
            public void onResponse(Call<TmdbVideoResponse> call, Response<TmdbVideoResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (TmdbVideoResponse.TmdbVideo video : response.body().getResults()) {
                        if ("YouTube".equals(video.getSite()) && "Trailer".equals(video.getType())) {
                            trailerVideoId.setValue(video.getKey());
                            return;
                        }
                    }
                    for (TmdbVideoResponse.TmdbVideo video : response.body().getResults()) {
                        if ("YouTube".equals(video.getSite())) {
                            trailerVideoId.setValue(video.getKey());
                            return;
                        }
                    }
                }
            }
            @Override
            public void onFailure(Call<TmdbVideoResponse> call, Throwable t) {}
        });
    }

    private void loadSimilarMovies(String genre) {
        movieRepository.browseByCategory(genre, "movie").enqueue(new Callback<SearchResponse>() {
            @Override
            public void onResponse(Call<SearchResponse> call, Response<SearchResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    similarMovies.setValue(response.body().getMovies());
                }
            }
            @Override
            public void onFailure(Call<SearchResponse> call, Throwable t) {}
        });
    }

    private void loadCredits(String imdbId) {
        movieRepository.getMovieCredits(imdbId).enqueue(new Callback<TmdbCreditsResponse>() {
            @Override
            public void onResponse(Call<TmdbCreditsResponse> call, Response<TmdbCreditsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    movieCast.setValue(response.body().getCast());
                }
            }
            @Override
            public void onFailure(Call<TmdbCreditsResponse> call, Throwable t) {}
        });
    }

    private void checkIsFavorite(String imdbId) {
        // UPDATED: Now passes the userId
        favoriteRepository.isFavorite(imdbId, getCurrentUserId(), isFavorite::postValue);
    }

    public void toggleFavorite(MovieDetail movie) {
        int userId = getCurrentUserId();
        // UPDATED: Now passes the userId to check and to create
        favoriteRepository.isFavorite(movie.getImdbId(), userId, isFav -> {
            FavoriteMovie favoriteMovie = new FavoriteMovie(
                    movie.getImdbId(),
                    userId, // Attach the movie to THIS specific user!
                    movie.getTitle(),
                    movie.getYear(),
                    movie.getPoster(),
                    movie.getGenre(),
                    movie.getImdbRating()
            );
            if (isFav) {
                favoriteRepository.delete(favoriteMovie);
                isFavorite.postValue(false);
            } else {
                favoriteRepository.insert(favoriteMovie);
                isFavorite.postValue(true);
            }
        });
    }

    public LiveData<MovieDetail> getMovieDetail() { return movieDetail; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<Boolean> getIsFavorite() { return isFavorite; }
    public LiveData<String> getTrailerVideoId() { return trailerVideoId; }
    public LiveData<List<TmdbCreditsResponse.TmdbCast>> getMovieCast() { return movieCast; }
    public LiveData<List<Movie>> getSimilarMovies() { return similarMovies; }
    public LiveData<String> getError() { return error; }
}