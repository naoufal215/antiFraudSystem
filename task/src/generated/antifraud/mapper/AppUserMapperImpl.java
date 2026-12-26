package antifraud.mapper;

import antifraud.dto.UserRequest;
import antifraud.dto.UserResponse;
import antifraud.entity.AppUser;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-21T20:57:33+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 23.0.2 (Eclipse Adoptium)"
)
@Component
public class AppUserMapperImpl implements AppUserMapper {

    @Override
    public UserResponse toResponse(AppUser appUser) {
        if ( appUser == null ) {
            return null;
        }

        Long id = null;
        String name = null;
        String username = null;
        String role = null;

        id = appUser.getId();
        name = appUser.getName();
        username = appUser.getUsername();
        if ( appUser.getRole() != null ) {
            role = appUser.getRole().name();
        }

        UserResponse userResponse = new UserResponse( id, name, username, role );

        return userResponse;
    }

    @Override
    public AppUser toUser(UserRequest dto) {
        if ( dto == null ) {
            return null;
        }

        AppUser appUser = new AppUser();

        appUser.setPassword( dto.password() );
        appUser.setUsername( dto.username() );
        appUser.setName( dto.name() );

        return appUser;
    }

    @Override
    public List<UserResponse> toResponseList(List<AppUser> appUsers) {
        if ( appUsers == null ) {
            return null;
        }

        List<UserResponse> list = new ArrayList<UserResponse>( appUsers.size() );
        for ( AppUser appUser : appUsers ) {
            list.add( toResponse( appUser ) );
        }

        return list;
    }
}
