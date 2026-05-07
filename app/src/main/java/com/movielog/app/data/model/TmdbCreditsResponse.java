package com.movielog.app.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TmdbCreditsResponse {
    @SerializedName("id")
    private int id;

    @SerializedName("cast")
    private List<TmdbCast> cast;

    public List<TmdbCast> getCast() {
        return cast;
    }

    public static class TmdbCast {
        @SerializedName("id")
        private int id;

        @SerializedName("name")
        private String name;

        @SerializedName("character")
        private String character;

        @SerializedName("profile_path")
        private String profilePath;

        public String getName() {
            return name;
        }

        public String getCharacter() {
            return character;
        }

        public String getProfilePath() {
            return profilePath;
        }
        
        public String getFullProfilePath() {
            if (profilePath == null || profilePath.isEmpty()) return null;
            return "https://image.tmdb.org/t/p/w185" + profilePath;
        }
    }
}
