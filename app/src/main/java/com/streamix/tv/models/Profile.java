package com.streamix.tv.models;

import java.io.Serializable;

public class Profile implements Serializable {
    private final String id;
    private String name;
    private final String initial;
    private final String tierLabel;
    private final int avatarColorResId;
    private boolean kidsSafe;
    private boolean isAddSlot;

    public Profile(String id, String name, String initial, String tierLabel, int avatarColorResId, boolean kidsSafe, boolean isAddSlot) {
        this.id = id;
        this.name = name;
        this.initial = initial;
        this.tierLabel = tierLabel;
        this.avatarColorResId = avatarColorResId;
        this.kidsSafe = kidsSafe;
        this.isAddSlot = isAddSlot;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getInitial() { return initial; }
    public String getTierLabel() { return tierLabel; }
    public int getAvatarColorResId() { return avatarColorResId; }
    public boolean isKidsSafe() { return kidsSafe; }
    public boolean isAddSlot() { return isAddSlot; }
}
