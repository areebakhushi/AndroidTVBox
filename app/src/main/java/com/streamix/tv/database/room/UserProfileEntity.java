package com.streamix.tv.database.room;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class UserProfileEntity {
    @PrimaryKey
    @NonNull
    private String id;
    private String name;
    private String initial;
    private String tierLabel;
    private int avatarColorResId;
    private boolean isKids;
    private boolean isAddSlot;

    public UserProfileEntity(@NonNull String id, String name, String initial, String tierLabel, int avatarColorResId, boolean isKids, boolean isAddSlot) {
        this.id = id;
        this.name = name;
        this.initial = initial;
        this.tierLabel = tierLabel;
        this.avatarColorResId = avatarColorResId;
        this.isKids = isKids;
        this.isAddSlot = isAddSlot;
    }

    @NonNull
    public String getId() { return id; }
    public void setId(@NonNull String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getInitial() { return initial; }
    public void setInitial(String initial) { this.initial = initial; }

    public String getTierLabel() { return tierLabel; }
    public void setTierLabel(String tierLabel) { this.tierLabel = tierLabel; }

    public int getAvatarColorResId() { return avatarColorResId; }
    public void setAvatarColorResId(int avatarColorResId) { this.avatarColorResId = avatarColorResId; }

    public boolean isKids() { return isKids; }
    public void setKids(boolean kids) { isKids = kids; }

    public boolean isAddSlot() { return isAddSlot; }
    public void setAddSlot(boolean addSlot) { isAddSlot = addSlot; }
}
