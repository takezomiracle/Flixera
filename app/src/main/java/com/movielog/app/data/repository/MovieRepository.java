package com.movielog.app.data.repository;

import com.movielog.app.BuildConfig;
import com.movielog.app.data.model.MovieDetail;
import com.movielog.app.data.model.SearchResponse;
import com.movielog.app.data.model.TmdbCreditsResponse;
import com.movielog.app.data.model.TmdbVideoResponse;
import com.movielog.app.data.remote.TmdbApiService;
import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MovieRepository {

    private static final String TMDB_BASE_URL = "https://api.themoviedb.org/3/";
    private final TmdbApiService tmdbApiService;

    public MovieRepository() {
        Retrofit tmdbRetrofit = new Retrofit.Builder()
                .baseUrl(TMDB_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        tmdbApiService = tmdbRetrofit.create(TmdbApiService.class);
    }

    // Used by AI Recommendations and Search Bar
    public Call<SearchResponse> searchMovies(String query) {
        return tmdbApiService.searchMovies(BuildConfig.TMDB_API_KEY, query, false);
    }

    // Used by Category Browsing
    public Call<SearchResponse> browseByCategory(String query, String type) {
        return tmdbApiService.searchMovies(BuildConfig.TMDB_API_KEY, query, false);
    }

    // Used by HomeViewModel for Genre scrolling
    public Call<SearchResponse> getMoviesByGenre(String genreId) {
        return tmdbApiService.getMoviesByGenre(BuildConfig.TMDB_API_KEY, genreId, false, "popularity.desc");
    }

    // Used for the Popular section
    public Call<SearchResponse> getPopularMovies() {
        return tmdbApiService.getPopularMovies(BuildConfig.TMDB_API_KEY, false);
    }

    // Used for the Detail Screen
    public Call<MovieDetail> getMovieDetail(String movieId) {
        return tmdbApiService.getMovieDetails(movieId, BuildConfig.TMDB_API_KEY);
    }

    // Used for the Trailer
    public Call<TmdbVideoResponse> getMovieTrailer(String movieId) {
        return tmdbApiService.getMovieVideos(movieId, BuildConfig.TMDB_API_KEY);
    }

    // Used for the Cast/Crew
    public Call<TmdbCreditsResponse> getMovieCredits(String movieId) {
        return tmdbApiService.getMovieCredits(movieId, BuildConfig.TMDB_API_KEY);
    }
}