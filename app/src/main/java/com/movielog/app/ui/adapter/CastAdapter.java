package com.movielog.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.movielog.app.R;
import com.movielog.app.data.model.TmdbCreditsResponse;
import java.util.List;

public class CastAdapter extends RecyclerView.Adapter<CastAdapter.CastViewHolder> {

    private List<TmdbCreditsResponse.TmdbCast> castList;

    public CastAdapter(List<TmdbCreditsResponse.TmdbCast> castList) {
        this.castList = castList;
    }

    @NonNull
    @Override
    public CastViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cast, parent, false);
        return new CastViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CastViewHolder holder, int position) {
        TmdbCreditsResponse.TmdbCast cast = castList.get(position);
        holder.bind(cast);
    }

    @Override
    public int getItemCount() {
        return castList != null ? castList.size() : 0;
    }

    static class CastViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProfile;
        TextView tvName;
        TextView tvCharacter;

        public CastViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProfile = itemView.findViewById(R.id.iv_cast_profile);
            tvName = itemView.findViewById(R.id.tv_cast_name);
            tvCharacter = itemView.findViewById(R.id.tv_cast_character);
        }

        public void bind(TmdbCreditsResponse.TmdbCast cast) {
            tvName.setText(cast.getName());
            tvCharacter.setText(cast.getCharacter());

            Glide.with(itemView.getContext())
                    .load(cast.getFullProfilePath())
                    .placeholder(R.drawable.ic_launcher_background) // Using a generic placeholder since ic_cast_placeholder might not exist
                    .error(R.drawable.ic_launcher_background)
                    .into(ivProfile);
        }
    }
}
