package com.healthconsult.model;

/** A professional and how many appointments they completed. */
public final class ProfessionalStat {

    private final String name;
    private final int completed;

    public ProfessionalStat(String name, int completed) {
        this.name = name;
        this.completed = completed;
    }

    public String getName() { return name; }
    public int getCompleted() { return completed; }
}
