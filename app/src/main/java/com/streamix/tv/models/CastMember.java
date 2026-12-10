package com.streamix.tv.models;

import java.io.Serializable;

public class CastMember implements Serializable {
    private final String name;
    private final String role;
    private final String initials;
    private final String avatarUrl;

    public CastMember(String name, String role, String initials, String avatarUrl) {
        this.name = name;
        this.role = role;
        this.initials = initials;
        this.avatarUrl = avatarUrl;
    }

    public String getName() { return name; }
    public String getRole() { return role; }
    public String getInitials() { return initials; }
    public String getAvatarUrl() { return avatarUrl; }
}
