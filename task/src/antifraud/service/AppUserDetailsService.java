package antifraud.service;

import antifraud.dto.ChangeRoleRequest;
import antifraud.dto.LockRequest;
import antifraud.entity.AppUser;
import antifraud.entity.Role;
import antifraud.repository.AppUserRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import javax.management.openmbean.KeyAlreadyExistsException;
import javax.management.relation.InvalidRoleValueException;
import java.util.List;
import java.util.Optional;

@Component
public class AppUserDetailsService implements UserDetailsService {

    AppUserRepository repository;

    PasswordEncoder passwordEncoder;


    public AppUserDetailsService(AppUserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        AppUser user = repository.findByUsername(username).orElseThrow(()->new UsernameNotFoundException("user "+username+" not found"));

        return User.builder()
                .username(username)
                .password(user.getPassword())
                .roles(user.getRole().name())
                .accountLocked(user.isLocked())
                .build();

    }

    public AppUser addUser(AppUser appUser){

        if(repository.existsByUsername(appUser.getUsername())){
            throw new RuntimeException("user already exists");
        }
        Role role;
        boolean shouldBeLocked;
        if (repository.count() == 0){
            role = Role.ADMINISTRATOR;
            shouldBeLocked = false;
        }else{
            role = Role.MERCHANT;
            shouldBeLocked = true;
        }


        AppUser appUserModified = new AppUser(0,appUser.getUsername(),
                passwordEncoder.encode(appUser.getPassword()),
                role, appUser.getName(),shouldBeLocked);
        return repository.save(appUserModified);
    }

    public List<AppUser> getAll(){
        return repository.findAllByOrderByIdAsc();
    }

    public void deleteUserByUsername(String username){
        repository.deleteByUsername(username);
    }

    public boolean userExists(String username){
        return repository.existsByUsername(username);
    }

    public AppUser changeRole(String username, Role role) {
        AppUser appUser = repository.findByUsername(username)
                                    .orElseThrow(()->new UsernameNotFoundException("user does not exists!"));

        if (role == appUser.getRole()){
            throw new KeyAlreadyExistsException("Role already exists");
        }
        if (Role.ADMINISTRATOR == role && repository.existsByRole(Role.ADMINISTRATOR)){
            throw new DuplicateKeyException("Administrator already exists");
        }
        appUser.setRole(role);
        return repository.save(appUser);
    }

    public void changeLock(String username, LockRequest.Lock lock) throws InvalidRoleValueException {
        AppUser appUser = repository.findByUsername(username)
                .orElseThrow(()->new UsernameNotFoundException("user does not exists!"));

        if(Role.ADMINISTRATOR.equals(appUser.getRole())){
            throw new InvalidRoleValueException("Administrator can not be blocked");
        }
        appUser.setLocked(LockRequest.Lock.LOCK  == lock);
        repository.save(appUser);


    }
}
