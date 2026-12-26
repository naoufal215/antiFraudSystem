package antifraud.dto;

import antifraud.entity.Role;

public record ChangeRoleRequest(String username, Role role) {
}
