package com.movielog.app.ui.favorites;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.PopupMenu;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.snackbar.Snackbar;
import com.movielog.app.R;
import com.movielog.app.data.model.FavoriteMovie;
import com.movielog.app.data.model.UserList;
import com.movielog.app.databinding.FragmentFavoritesBinding;
import com.movielog.app.ui.adapter.FavoriteAdapter;
import com.movielog.app.ui.adapter.UserListAdapter;
import com.movielog.app.util.SessionManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FavoritesFragment extends Fragment {

    private FragmentFavoritesBinding binding;
    private FavoritesViewModel viewModel;
    private FavoriteAdapter favoriteAdapter;
    private UserListAdapter listAdapter;
    private int currentSortMode = 0;
    private List<FavoriteMovie> latestFavorites = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFavoritesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupRecyclerViews();
        setupViewModel();
        setupButtons();
    }

    private void setupRecyclerViews() {
        // UPDATED: Added click and long-click logic
        listAdapter = new UserListAdapter(new UserListAdapter.OnListClickListener() {
            @Override
            public void onListClick(UserList list) {
                // Navigate to the list content
                Bundle args = new Bundle();
                args.putInt("listId", list.getId());
                args.putString("listName", list.getName());
                Navigation.findNavController(requireView()).navigate(R.id.listDetailFragment, args);
            }

            @Override
            public void onListLongClick(UserList list) {
                // Show professional delete confirmation AlertDialog
                new AlertDialog.Builder(requireContext())
                        .setTitle(R.string.delete_list_title) // FIXED
                        .setMessage(getString(R.string.delete_list_message) + " '" + list.getName() + "'?") // FIXED format
                        .setPositiveButton(R.string.action_delete, (dialog, which) -> { // FIXED
                            viewModel.deleteList(list);
                            Snackbar.make(requireView(), list.getName() + " deleted", Snackbar.LENGTH_SHORT).show();
                        })
                        .setNegativeButton(R.string.cancel, null)
                        .show();
            }
        });

        binding.rvUserLists.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvUserLists.setAdapter(listAdapter);

        favoriteAdapter = new FavoriteAdapter(new FavoriteAdapter.OnFavoriteClickListener() {
            @Override
            public void onFavoriteClick(FavoriteMovie movie) {
                navigateToDetail(movie);
            }
            @Override
            public void onFavoriteDelete(FavoriteMovie movie) {
                viewModel.delete(movie);
            }
        });
        binding.rvFavorites.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.rvFavorites.setAdapter(favoriteAdapter);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(FavoritesViewModel.class);
        int userId = new SessionManager(requireContext()).getUserId();

        viewModel.getAllFavorites().observe(getViewLifecycleOwner(), favorites -> {
            latestFavorites = favorites != null ? new ArrayList<>(favorites) : new ArrayList<>();
            showSorted();
        });

        viewModel.getUserLists(userId).observe(getViewLifecycleOwner(), lists -> {
            if (lists != null) {
                listAdapter.setLists(lists);
            }
        });
    }

    private void setupButtons() {
        binding.btnSort.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(requireContext(), v);
            popup.getMenu().add(0, 0, 0, getString(R.string.sort_default));
            popup.getMenu().add(0, 1, 1, getString(R.string.sort_az));
            popup.getMenu().add(0, 2, 2, getString(R.string.sort_za));
            popup.setOnMenuItemClickListener(item -> {
                currentSortMode = item.getItemId();
                showSorted();
                return true;
            });
            popup.show();
        });

        binding.fabAddList.setOnClickListener(v -> showCreateListDialog());
    }

    private void showCreateListDialog() {
        EditText et = new EditText(requireContext());
        et.setHint(R.string.enter_list_name);
        et.setPadding(60, 40, 60, 40);

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.create_new_list)
                .setView(et)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String name = et.getText().toString().trim();
                    if (!name.isEmpty()) {
                        int userId = new SessionManager(requireContext()).getUserId();
                        viewModel.createNewList(name, userId);
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void showSorted() {
        if (latestFavorites.isEmpty()) {
            binding.tvNoFavorites.setVisibility(View.VISIBLE);
            binding.rvFavorites.setVisibility(View.GONE);
            return;
        }
        List<FavoriteMovie> sorted = new ArrayList<>(latestFavorites);
        if (currentSortMode == 1) Collections.sort(sorted, (a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()));
        else if (currentSortMode == 2) Collections.sort(sorted, (a, b) -> b.getTitle().compareToIgnoreCase(a.getTitle()));

        favoriteAdapter.setFavorites(sorted);
        binding.tvNoFavorites.setVisibility(View.GONE);
        binding.rvFavorites.setVisibility(View.VISIBLE);
    }

    private void navigateToDetail(FavoriteMovie movie) {
        Bundle args = new Bundle();
        args.putString("movieId", movie.getImdbId());
        Navigation.findNavController(requireView()).navigate(R.id.detailFragment, args);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}