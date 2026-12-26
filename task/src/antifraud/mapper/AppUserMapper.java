package antifraud.mapper;

import antifraud.dto.UserRequest;
import antifraud.dto.UserResponse;
import antifraud.entity.AppUser;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AppUserMapper {

    UserResponse toResponse(AppUser appUser);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = false)
    @Mapping(target = "role", ignore = true)
    AppUser toUser(UserRequest dto);

    List<UserResponse> toResponseList(List<AppUser> appUsers);
}
