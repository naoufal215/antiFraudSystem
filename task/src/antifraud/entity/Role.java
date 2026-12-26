package antifraud.entity;

public enum Role {
    MERCHANT("merchant"),
    ADMINISTRATOR("administrator"),
    SUPPORT("support");

    public final String value;

    Role(String value){
        this.value = value;
    }
}
