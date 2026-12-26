package antifraud.dto;

import java.util.Locale;

public record UserResponse(Long id, String name, String username, String role) {

    public UserResponse {
        if (username != null){
            username = username.toLowerCase(Locale.ROOT);
        }
    }
}
