package com.movielog.app.ui.listdetail;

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
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.movielog.app.R;
import com.movielog.app.data.model.Movie;
import com.movielog.app.databinding.FragmentListDetailBinding;
import com.movielog.app.ui.adapter.HorizontalMovieAdapter;
import com.movielog.app.ui.listdetail.ListDetailViewModel;

import java.util.ArrayList;
import java.util.List;

public class ListDetailFragment extends Fragment {

    private FragmentListDetailBinding binding;
    private ListDetailViewModel viewModel;
    private List<Movie> currentMovies = new ArrayList<>(); // Keep track of current movies

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentListDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            int listId = getArguments().getInt("listId");
            String listName = getArguments().getString("listName");
            binding.tvListNameTitle.setText(listName);

            setupRecyclerView(listId);
        }

        binding.btnBack.setOnClickListener(v -> Navigation.findNavController(v).popBackStack());
    }

    private void setupRecyclerView(int listId) {
        viewModel = new ViewModelProvider(this).get(ListDetailViewModel.class);

        HorizontalMovieAdapter adapter = new HorizontalMovieAdapter(movie -> {
            Bundle bundle = new Bundle();
            bundle.putString("movieId", movie.getImdbId());
            Navigation.findNavController(requireView()).navigate(R.id.detailFragment, bundle);
        });

        binding.rvListMovies.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.rvListMovies.setAdapter(adapter);

        // --- NEW: SWIPE TO DELETE LOGIC ---
        ItemTouchHelper.SimpleCallback swipeCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false; // We don't want drag-and-drop, only swiping
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Movie movieToDelete = currentMovies.get(position); // Get the movie that was swiped

                // Tell the database to remove it
                viewModel.removeMovieFromList(listId, movieToDelete.getImdbId());

                Snackbar.make(requireView(), movieToDelete.getTitle() + " removed from list", Snackbar.LENGTH_SHORT).show();
            }
        };
        new ItemTouchHelper(swipeCallback).attachToRecyclerView(binding.rvListMovies);
        // ----------------------------------

        viewModel.getMoviesInList(listId).observe(getViewLifecycleOwner(), movies -> {
            if (movies == null || movies.isEmpty()) {
                binding.tvEmptyMessage.setVisibility(View.VISIBLE);
                binding.rvListMovies.setVisibility(View.GONE);
                currentMovies.clear();
                adapter.setMovies(currentMovies);
            } else {
                binding.tvEmptyMessage.setVisibility(View.GONE);
                binding.rvListMovies.setVisibility(View.VISIBLE);
                currentMovies = movies; // Update our local tracking list
                adapter.setMovies(movies);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}