package antifraud.dto;

public record TransactionResponse(TransactionStatus result, String info){
    public enum TransactionStatus {
        ALLOWED, MANUAL_PROCESSING, PROHIBITED
    }
}
