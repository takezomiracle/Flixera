package com.movielog.app.ui.detail;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.bumptech.glide.Glide;
import com.google.android.material.chip.Chip;
import com.google.android.material.snackbar.Snackbar;
import com.movielog.app.R;
import com.movielog.app.data.model.MovieDetail;
import com.movielog.app.data.model.UserList;
import com.movielog.app.databinding.FragmentDetailBinding;
import com.movielog.app.ui.adapter.CastAdapter;
import com.movielog.app.ui.adapter.HorizontalMovieAdapter;
import com.movielog.app.util.SessionManager;

public class DetailFragment extends Fragment {

    private FragmentDetailBinding binding;
    private DetailViewModel viewModel;
    private String movieId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (getArguments() != null) {
            movieId = getArguments().getString("movieId");
        }
        setupViewModel();
        setupButtons();
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(DetailViewModel.class);
        if (movieId != null) {
            viewModel.loadMovieDetail(movieId);
        }

        viewModel.getMovieDetail().observe(getViewLifecycleOwner(), movie -> {
            if (movie != null) {
                binding.tvTitle.setText(movie.getTitle());
                binding.tvRating.setText("⭐ " + movie.getImdbRating());
                binding.tvYear.setText("📅 " + movie.getYear());
                binding.tvDirector.setText("🎬 " + movie.getDirector());
                binding.tvSummary.setText(movie.getPlot());

                binding.cgGenres.removeAllViews();
                if (movie.getGenre() != null) {
                    for (String genre : movie.getGenre().split(",")) {
                        Chip chip = new Chip(requireContext());
                        chip.setText(genre.trim());
                        chip.setCheckable(false);
                        binding.cgGenres.addView(chip);
                    }
                }

                Glide.with(requireContext())
                        .load(movie.getPoster())
                        .placeholder(R.drawable.ic_launcher_background)
                        .into(binding.ivPoster);
            }
        });

        viewModel.getTrailerVideoId().observe(getViewLifecycleOwner(), videoId -> {
            if (videoId != null && !videoId.isEmpty()) {
                binding.flTrailerContainer.setVisibility(View.VISIBLE);
                String thumbnailUrl = "https://img.youtube.com/vi/" + videoId + "/hqdefault.jpg";
                Glide.with(requireContext()).load(thumbnailUrl).placeholder(R.drawable.ic_launcher_background).into(binding.ivTrailerThumb);
                binding.flTrailerContainer.setOnClickListener(v -> {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=" + videoId));
                    startActivity(intent);
                });
            }
        });

        viewModel.getMovieCast().observe(getViewLifecycleOwner(), castList -> {
            if (castList != null && !castList.isEmpty()) {
                CastAdapter castAdapter = new CastAdapter(castList);
                binding.rvCast.setAdapter(castAdapter);
            }
        });

        viewModel.getSimilarMovies().observe(getViewLifecycleOwner(), movies -> {
            if (movies != null && !movies.isEmpty()) {
                binding.tvSimilarTitle.setVisibility(View.VISIBLE);
                binding.rvSimilarMovies.setVisibility(View.VISIBLE);
                HorizontalMovieAdapter adapter = new HorizontalMovieAdapter(selectedMovie -> {
                    Bundle bundle = new Bundle();
                    bundle.putString("movieId", selectedMovie.getImdbId());
                    Navigation.findNavController(requireView()).navigate(R.id.detailFragment, bundle);
                });
                adapter.setMovies(movies);
                binding.rvSimilarMovies.setAdapter(adapter);
            }
        });

        // --- UPDATED ICON LOGIC ---
        viewModel.getIsFavorite().observe(getViewLifecycleOwner(), isFavorite -> {
            // This instantly changes the icon when the database updates!
            if (isFavorite) {
                binding.fabFavorite.setImageResource(R.drawable.ic_star_filled);
            } else {
                binding.fabFavorite.setImageResource(R.drawable.ic_star_outline);
            }
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.ivPoster.setVisibility(isLoading ? View.GONE : View.VISIBLE);
        });
    }

    private void setupButtons() {
        binding.btnBack.setOnClickListener(v -> Navigation.findNavController(requireView()).popBackStack());

        // --- UPDATED CLICK LISTENER & SNACKBAR LOGIC ---
        binding.fabFavorite.setOnClickListener(v -> {
            if (viewModel.getMovieDetail().getValue() != null) {
                // 1. Tell the ViewModel to add/remove the movie in the database
                viewModel.toggleFavorite(viewModel.getMovieDetail().getValue());

                // 2. Check the current state to show the right pop-up message
                Boolean isCurrentlyFav = viewModel.getIsFavorite().getValue();

                if (isCurrentlyFav != null && isCurrentlyFav) {
                    // If it was already a favorite, we just removed it
                    Snackbar.make(requireView(), R.string.msg_removed_favorite, Snackbar.LENGTH_SHORT).show();
                } else {
                    // If it wasn't a favorite, we just added it
                    Snackbar.make(requireView(), R.string.msg_added_favorite, Snackbar.LENGTH_SHORT).show();
                }
            }
        });

        SessionManager sessionManager = new SessionManager(requireContext());
        int userId = sessionManager.getUserId();

        binding.fabAddToList.setOnClickListener(v -> {
            MovieDetail currentMovie = viewModel.getMovieDetail().getValue();
            if (currentMovie == null) {
                Snackbar.make(requireView(), R.string.loading, Snackbar.LENGTH_SHORT).show();
                return;
            }

            viewModel.getUserLists(userId).observe(getViewLifecycleOwner(), lists -> {
                if (lists == null || lists.isEmpty()) {
                    Snackbar.make(requireView(), R.string.create_new_list, Snackbar.LENGTH_LONG).show();
                    return;
                }

                PopupMenu popup = new PopupMenu(requireContext(), v);
                for (UserList list : lists) {
                    popup.getMenu().add(0, list.getId(), 0, list.getName());
                }

                popup.setOnMenuItemClickListener(item -> {
                    viewModel.addMovieToList(item.getItemId(), currentMovie);
                    Snackbar.make(requireView(), getString(R.string.msg_added_to_list), Snackbar.LENGTH_SHORT).show();
                    return true;
                });
                popup.show();
            });
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}