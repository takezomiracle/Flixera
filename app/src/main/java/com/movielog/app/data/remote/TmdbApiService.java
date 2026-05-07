package com.movielog.app.data.remote;

import com.movielog.app.data.model.MovieDetail;
import com.movielog.app.data.model.SearchResponse;
import com.movielog.app.data.model.TmdbCreditsResponse;
import com.movielog.app.data.model.TmdbVideoResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface TmdbApiService {

    @GET("movie/{movie_id}/videos")
    Call<TmdbVideoResponse> getMovieVideos(
            @Path("movie_id") String movieId,
            @Query("api_key") String apiKey
    );

    @GET("movie/{movie_id}/credits")
    Call<TmdbCreditsResponse> getMovieCredits(
            @Path("movie_id") String movieId,
            @Query("api_key") String apiKey
    );

    // Text Search (With Safe Search ON)
    @GET("search/movie")
    Call<SearchResponse> searchMovies(
            @Query("api_key") String apiKey,
            @Query("query") String query,
            @Query("include_adult") boolean includeAdult
    );

    // Discover by Genre (With Safe Search ON)
    @GET("discover/movie")
    Call<SearchResponse> getMoviesByGenre(
            @Query("api_key") String apiKey,
            @Query("with_genres") String genreIds,
            @Query("include_adult") boolean includeAdult,
            @Query("sort_by") String sortBy
    );

    // Popular Movies (With Safe Search ON)
    @GET("movie/popular")
    Call<SearchResponse> getPopularMovies(
            @Query("api_key") String apiKey,
            @Query("include_adult") boolean includeAdult
    );

    // Get Movie Details directly from TMDB
    @GET("movie/{movie_id}")
    Call<MovieDetail> getMovieDetails(
            @Path("movie_id") String movieId,
            @Query("api_key") String apiKey
    );
}