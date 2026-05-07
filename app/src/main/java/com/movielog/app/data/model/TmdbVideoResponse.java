package com.movielog.app.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TmdbVideoResponse {
    @SerializedName("id")
    private int id;

    @SerializedName("results")
    private List<TmdbVideo> results;

    public List<TmdbVideo> getResults() {
        return results;
    }

    public static class TmdbVideo {
        @SerializedName("id")
        private String id;

        @SerializedName("key")
        private String key;

        @SerializedName("site")
        private String site;

        @SerializedName("type")
        private String type;

        public String getKey() {
            return key;
        }

        public String getSite() {
            return site;
        }

        public String getType() {
            return type;
        }
    }
}
