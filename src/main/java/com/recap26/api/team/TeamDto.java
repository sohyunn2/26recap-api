package com.recap26.api.team;

public record TeamDto(String name, String fullName) {
    public static TeamDto from(Team t) {
        return new TeamDto(t.getShortName(), t.getFullName());
    }
}
