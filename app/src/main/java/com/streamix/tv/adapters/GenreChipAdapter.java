package com.streamix.tv.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.streamix.tv.R;
import com.streamix.tv.models.GenreFilter;

import java.util.List;

public class GenreChipAdapter extends RecyclerView.Adapter<GenreChipAdapter.ChipViewHolder> {

    public interface OnGenreSelectedListener {
        void onGenreSelected(GenreFilter filter);
    }

    private final List<GenreFilter> filters;
    private final OnGenreSelectedListener listener;
    private String selectedId;

    public GenreChipAdapter(List<GenreFilter> filters, String initialSelectedId, OnGenreSelectedListener listener) {
        this.filters = filters;
        this.selectedId = initialSelectedId;
        this.listener = listener;
    }

    public void setSelectedId(String selectedId) {
        this.selectedId = selectedId;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ChipViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_genre_chip, parent, false);
        return new ChipViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChipViewHolder holder, int position) {
        GenreFilter filter = filters.get(position);
        holder.tvChip.setText(filter.getLabel());
        holder.tvChip.setSelected(filter.getId().equals(selectedId));
        holder.tvChip.setOnClickListener(v -> {
            selectedId = filter.getId();
            notifyDataSetChanged();
            if (listener != null) listener.onGenreSelected(filter);
        });
    }

    @Override
    public int getItemCount() {
        return filters.size();
    }

    static class ChipViewHolder extends RecyclerView.ViewHolder {
        final TextView tvChip;

        ChipViewHolder(@NonNull View itemView) {
            super(itemView);
            tvChip = itemView.findViewById(R.id.tvGenreChip);
        }
    }
}
