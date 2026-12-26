package antifraud.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import antifraud.dto.TransactionResponse.TransactionStatus;

@Entity
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    private long amount;

    private String number;

    private String ip;

    @ManyToOne
    @JoinColumn(name = "region_id")
    private WorldRegion region;

    private LocalDateTime date;

    @Enumerated(EnumType.STRING)
    private TransactionStatus result;

    private String feedback = "";


    public Transaction() {
    }


    public Transaction(long amount, String ip, String number, WorldRegion region, LocalDateTime date) {
        this.amount = amount;
        this.ip = ip;
        this.number = number;
        this.region = region;
        this.date = date;
    }

    public Transaction(long amount, String ip, String number, WorldRegion region,
                       LocalDateTime date, TransactionStatus result) {
        this.amount = amount;
        this.ip = ip;
        this.number = number;
        this.region = region;
        this.date = date;
        this.result = result;
        this.feedback = "";
    }

    public long getId() {
        return id;
    }

    public long getAmount() {
        return amount;
    }

    public String getIp() {
        return ip;
    }

    public String getNumber() {
        return number;
    }

    public WorldRegion getRegion() {
        return region;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public TransactionStatus getResult() {
        return result;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }
}
