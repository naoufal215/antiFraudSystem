package antifraud.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record TransactionHistory(Long transactionId,
                                 Long amount,
                                 String ip,
                                 String number,
                                 String region,
                                 @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
                                 LocalDateTime date,
                                 String result,
                                 String feedback) {
}
