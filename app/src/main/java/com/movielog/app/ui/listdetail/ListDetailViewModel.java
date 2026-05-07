package com.movielog.app.ui.listdetail;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.movielog.app.data.model.Movie;
import com.movielog.app.data.repository.UserListRepository;
import java.util.List;

public class ListDetailViewModel extends AndroidViewModel {
    private final UserListRepository repository;

    public ListDetailViewModel(Application application) {
        super(application);
        repository = new UserListRepository(application);
    }

    public LiveData<List<Movie>> getMoviesInList(int listId) {
        return repository.getMoviesInList(listId);
    }

    // NEW: Tells the repository to break the link
    public void removeMovieFromList(int listId, String movieId) {
        repository.removeMovieFromList(listId, movieId);
    }
}