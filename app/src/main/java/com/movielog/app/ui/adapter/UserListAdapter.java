package com.movielog.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.movielog.app.data.model.UserList;
import com.movielog.app.databinding.ItemListBinding;
import java.util.ArrayList;
import java.util.List;

public class UserListAdapter extends RecyclerView.Adapter<UserListAdapter.ListViewHolder> {

    private List<UserList> lists = new ArrayList<>();
    private final OnListClickListener listener;

    public interface OnListClickListener {
        void onListClick(UserList list);
        void onListLongClick(UserList list); // NEW: For deletion
    }

    public UserListAdapter(OnListClickListener listener) {
        this.listener = listener;
    }

    public void setLists(List<UserList> lists) {
        this.lists = lists;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemListBinding binding = ItemListBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ListViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ListViewHolder holder, int position) {
        UserList list = lists.get(position);
        holder.binding.tvListName.setText(list.getName());

        // Regular click to enter the list
        holder.itemView.setOnClickListener(v -> listener.onListClick(list));

        // NEW: Long click to delete the list
        holder.itemView.setOnLongClickListener(v -> {
            listener.onListLongClick(list);
            return true; // Tells Android we handled the click
        });
    }

    @Override
    public int getItemCount() { return lists.size(); }

    static class ListViewHolder extends RecyclerView.ViewHolder {
        ItemListBinding binding;
        ListViewHolder(ItemListBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}