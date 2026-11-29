package com.healthconsult.model;

/** A user as the messaging feature needs to see them: id, display name and role. */
public class MessageUser {

    private final int id;
    private final String name;
    private final Role role;

    public MessageUser(int id, String name, Role role) {
        this.id = id;
        this.name = name;
        this.role = role;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public Role getRole() { return role; }
}
