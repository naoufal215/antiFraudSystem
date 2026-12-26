package antifraud.entity;

import jakarta.persistence.*;

import java.util.Locale;

@Entity
public class AppUser {



    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private boolean isLocked;


    public AppUser() {
    }


    public AppUser(long id, String username, String password, Role role, String name, boolean isLocked) {
        this.setId(id);
        this.setUsername(username);
        this.setPassword(password);
        this.setRole(role);
        this.setName(name);
        this.isLocked = isLocked;
    }


    public long getId() {
        return id;
    }



    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public Role getRole() {
        return role;
    }

    public String getName() {
        return name;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.username = username.toLowerCase(Locale.ROOT);
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isLocked() {
        return isLocked;
    }

    public void setLocked(boolean locked) {
        isLocked = locked;
    }
}
