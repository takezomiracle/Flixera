package com.movielog.app.ui.recommendations;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import com.movielog.app.R;
import com.movielog.app.databinding.FragmentRecommendationsBinding;
import com.movielog.app.ui.adapter.MovieAdapter;
import java.util.ArrayList;

public class RecommendationsFragment extends Fragment {

    private FragmentRecommendationsBinding binding;
    private RecommendationsViewModel viewModel;
    private MovieAdapter adapter;
    private ArrayList<String> movieTitles;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRecommendationsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            movieTitles = getArguments().getStringArrayList("movieTitles");
        }

        setupRecyclerView();
        setupViewModels();
    }

    private void setupRecyclerView() {
        adapter = new MovieAdapter(movie -> {
            Bundle args = new Bundle();
            args.putString("movieId", movie.getImdbId());
            Navigation.findNavController(requireView()).navigate(R.id.detailFragment, args);
        });
        binding.rvRecommendations.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.rvRecommendations.setAdapter(adapter);
    }

    private void setupViewModels() {
        viewModel = new ViewModelProvider(requireActivity()).get(RecommendationsViewModel.class);

        if (movieTitles != null && !movieTitles.isEmpty()) {
            viewModel.forceGetRecommendations(movieTitles);

            if (getArguments() != null) {
                getArguments().clear();
            }
        }

        viewModel.getRecommendations().observe(getViewLifecycleOwner(), movies -> {
            if (movies != null && !movies.isEmpty()) {
                adapter.setMovies(movies);
                binding.rvRecommendations.setVisibility(View.VISIBLE);
                binding.tvNoRecommendations.setVisibility(View.GONE);
            } else if (!Boolean.TRUE.equals(viewModel.getIsLoading().getValue())) {
                // Localized Empty State
                binding.tvNoRecommendations.setText(getString(R.string.no_recommendations));
                binding.tvNoRecommendations.setVisibility(View.VISIBLE);
                binding.rvRecommendations.setVisibility(View.GONE);
            }
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading != null) {
                binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
                if (isLoading) {
                    // Localized AI Loading Message
                    binding.tvNoRecommendations.setText(getString(R.string.ai_loading_msg));
                    binding.tvNoRecommendations.setVisibility(View.VISIBLE);
                    binding.rvRecommendations.setVisibility(View.GONE);
                }
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                binding.tvNoRecommendations.setText(error);
                binding.tvNoRecommendations.setVisibility(View.VISIBLE);
                binding.rvRecommendations.setVisibility(View.GONE);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}