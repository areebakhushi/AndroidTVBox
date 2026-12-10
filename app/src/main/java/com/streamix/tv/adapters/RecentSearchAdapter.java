package com.streamix.tv.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.streamix.tv.R;

import java.util.ArrayList;
import java.util.List;

public class RecentSearchAdapter extends RecyclerView.Adapter<RecentSearchAdapter.ViewHolder> {

    public interface OnRecentSearchListener {
        void onSelectQuery(String query);
        void onRemoveQuery(String query);
    }

    private final List<String> queries = new ArrayList<>();
    private final OnRecentSearchListener listener;

    public RecentSearchAdapter(List<String> initial, OnRecentSearchListener listener) {
        if (initial != null) queries.addAll(initial);
        this.listener = listener;
    }

    public void updateQueries(List<String> updated) {
        queries.clear();
        if (updated != null) queries.addAll(updated);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recent_search_chip, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String q = queries.get(position);
        holder.tvQuery.setText(q);
        holder.itemView.setOnClickListener(v -> listener.onSelectQuery(q));
        holder.btnRemove.setOnClickListener(v -> listener.onRemoveQuery(q));
    }

    @Override
    public int getItemCount() {
        return queries.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvQuery;
        final ImageView btnRemove;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvQuery = itemView.findViewById(R.id.tvQueryChip);
            btnRemove = itemView.findViewById(R.id.btnRemoveChip);
        }
    }
}
