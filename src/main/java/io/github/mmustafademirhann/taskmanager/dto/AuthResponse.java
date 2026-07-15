package io.github.mmustafademirhann.taskmanager.dto;

public record AuthResponse(
    String token,
    String tokenType,
    String email,
    String name
) {

    public static AuthResponse bearer(
            String token, String email, String name) {
        return new AuthResponse(token, "Bearer", email, name);
    }
}
