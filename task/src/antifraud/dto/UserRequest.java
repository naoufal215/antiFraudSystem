package antifraud.dto;

import java.util.Locale;

public record UserRequest(String name, String username, String password) {

    public UserRequest {
        if (username != null){
            username = username.toLowerCase(Locale.ROOT);
        }
    }
}
