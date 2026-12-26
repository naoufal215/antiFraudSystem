package antifraud.controller;

import antifraud.dto.*;
import antifraud.entity.AppUser;
import antifraud.mapper.AppUserMapper;
import antifraud.service.AppUserDetailsService;
import org.apache.logging.log4j.util.Strings;
import org.hibernate.internal.util.StringHelper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import javax.management.openmbean.KeyAlreadyExistsException;
import javax.management.relation.InvalidRoleValueException;
import java.util.List;

@Controller
@RequestMapping("/api/auth")
@Transactional(readOnly = true)
public class AuthController {

    private AppUserDetailsService userDetailsService;

    AppUserMapper userMapper;


    public AuthController(AppUserDetailsService userDetailsService, AppUserMapper appUserMapper) {
        this.userDetailsService = userDetailsService;
        this.userMapper = appUserMapper;
    }


    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @PostMapping(path = "/user", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserResponse> auth(@RequestBody UserRequest userDto){
        if (userDto == null || StringHelper.isBlank(userDto.username()) || Strings.isBlank(userDto.password())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "wrong data");
        }
        try {
            AppUser appUser = userDetailsService.addUser(userMapper.toUser(userDto));
            return new ResponseEntity<>(userMapper.toResponse(appUser),HttpStatus.CREATED);
        }catch (RuntimeException ex){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"user already exists");
        }

    }

    @GetMapping(path ="/list", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<UserResponse>> getList(){
        return new ResponseEntity<>(userMapper.toResponseList(userDetailsService.getAll()),HttpStatus.OK);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @DeleteMapping("/user/{username}")
    public ResponseEntity<DeleteResponse> deleteUser(@PathVariable("username") String username){
        if (username == null || StringHelper.isBlank(username) || !userDetailsService.userExists(username)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "user don't exists");
        }
        userDetailsService.deleteUserByUsername(username);
        return new ResponseEntity<>(new DeleteResponse(username,"Deleted successfully!"), HttpStatus.OK);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @PutMapping("/role")
    public ResponseEntity<UserResponse> changeRole(@RequestBody ChangeRoleRequest request){

        try{
            AppUser appUser = userDetailsService.changeRole(request.username(),request.role());
            return new ResponseEntity<>(userMapper.toResponse(appUser),HttpStatus.OK);
        }catch (UsernameNotFoundException ex){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }catch (KeyAlreadyExistsException ex){
            throw new ResponseStatusException(HttpStatus.CONFLICT, ex.getMessage());
        }catch (DuplicateKeyException ex){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }

    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @PutMapping(path = "/access")
    public ResponseEntity<String> changeLock(@RequestBody LockRequest request){

        try{
            userDetailsService.changeLock(request.username(),request.operation());

            String result =  """
                {
                "status":"User %S %Sed!"
                }
                """.formatted(request.username(), request.operation().name());
            return new ResponseEntity<>(result, HttpStatus.OK);
        }catch (InvalidRoleValueException ex){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,ex.getMessage());
        }catch (UsernameNotFoundException ex){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }


    }
}
