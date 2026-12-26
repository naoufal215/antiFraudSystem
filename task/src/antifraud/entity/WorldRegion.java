package antifraud.entity;

import jakarta.persistence.*;

@Entity
public class WorldRegion {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;
    @Column(unique = true)
    private String code;
    private String description;



    public WorldRegion(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public WorldRegion() {
    }

    public long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}
