package com.streamix.tv.adapters;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.streamix.tv.R;
import com.streamix.tv.models.Profile;
import com.streamix.tv.utils.TvFocusHelper;

import java.util.List;

public class ProfileAdapter extends RecyclerView.Adapter<ProfileAdapter.ProfileViewHolder> {

    public interface OnProfileClickListener {
        void onProfileClicked(Profile profile);
    }

    private final List<Profile> profiles;
    private String activeProfileId;
    private boolean editMode = false;
    private final OnProfileClickListener listener;

    public ProfileAdapter(List<Profile> profiles, String activeProfileId, OnProfileClickListener listener) {
        this.profiles = profiles;
        this.activeProfileId = activeProfileId;
        this.listener = listener;
    }

    public void setEditMode(boolean editMode) {
        this.editMode = editMode;
        notifyDataSetChanged();
    }

    public void updateProfiles(List<Profile> updated, String activeId) {
        profiles.clear();
        profiles.addAll(updated);
        this.activeProfileId = activeId;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProfileViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_profile_card, parent, false);
        TvFocusHelper.attachFocusScale(view, 1.07f);
        return new ProfileViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProfileViewHolder holder, int position) {
        Profile profile = profiles.get(position);
        holder.tvProfileName.setText(profile.getName());

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(ContextCompat.getColor(holder.itemView.getContext(), profile.getAvatarColorResId()));
        holder.avatarCircle.setBackground(circle);

        if (profile.isAddSlot()) {
            holder.itemView.setBackgroundResource(R.drawable.bg_add_profile_dashed);
            holder.tvInitial.setVisibility(View.GONE);
            holder.ivAddIcon.setVisibility(View.VISIBLE);
            holder.tvProfileBadge.setVisibility(View.GONE);
            holder.itemView.setSelected(false);
        } else {
            holder.itemView.setBackgroundResource(R.drawable.bg_tv_focus_card);
            holder.tvInitial.setVisibility(View.VISIBLE);
            holder.tvInitial.setText(profile.getInitial());
            holder.ivAddIcon.setVisibility(View.GONE);
            holder.tvProfileBadge.setVisibility(View.VISIBLE);

            boolean isActive = profile.getId().equals(activeProfileId);
            holder.itemView.setSelected(isActive);
            if (editMode) {
                holder.tvProfileBadge.setText("Tap to rename");
                holder.tvProfileBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.dark_primary));
            } else if (isActive) {
                holder.tvProfileBadge.setText("Active");
                holder.tvProfileBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.dark_primary));
            } else {
                holder.tvProfileBadge.setText(profile.getTierLabel());
                holder.tvProfileBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.dark_on_surface_variant));
            }
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onProfileClicked(profile);
        });
    }

    @Override
    public int getItemCount() {
        return profiles.size();
    }

    static class ProfileViewHolder extends RecyclerView.ViewHolder {
        final FrameLayout avatarCircle;
        final TextView tvInitial;
        final ImageView ivAddIcon;
        final TextView tvProfileName;
        final TextView tvProfileBadge;

        ProfileViewHolder(@NonNull View itemView) {
            super(itemView);
            avatarCircle = itemView.findViewById(R.id.avatarCircle);
            tvInitial = itemView.findViewById(R.id.tvInitial);
            ivAddIcon = itemView.findViewById(R.id.ivAddIcon);
            tvProfileName = itemView.findViewById(R.id.tvProfileName);
            tvProfileBadge = itemView.findViewById(R.id.tvProfileBadge);
        }
    }
}
