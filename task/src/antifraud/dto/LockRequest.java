package antifraud.dto;


public record LockRequest(String username, Lock operation) {

    public enum Lock{ LOCK, UNLOCK}
}
