package com.streamix.tv.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.streamix.tv.R;
import com.streamix.tv.models.CastMember;
import com.streamix.tv.utils.TvFocusHelper;

import java.util.List;

public class CastAdapter extends RecyclerView.Adapter<CastAdapter.CastViewHolder> {

    private final List<CastMember> castList;

    public CastAdapter(List<CastMember> castList) {
        this.castList = castList;
    }

    @NonNull
    @Override
    public CastViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cast_card, parent, false);
        TvFocusHelper.attachFocusScale(view);
        return new CastViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CastViewHolder holder, int position) {
        CastMember member = castList.get(position);
        holder.tvInitials.setText(member.getInitials());
        holder.tvName.setText(member.getName());
        holder.tvRole.setText(member.getRole());
    }

    @Override
    public int getItemCount() {
        return castList.size();
    }

    static class CastViewHolder extends RecyclerView.ViewHolder {
        final TextView tvInitials;
        final TextView tvName;
        final TextView tvRole;

        CastViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInitials = itemView.findViewById(R.id.tvCastInitials);
            tvName = itemView.findViewById(R.id.tvCastName);
            tvRole = itemView.findViewById(R.id.tvCastRole);
        }
    }
}
