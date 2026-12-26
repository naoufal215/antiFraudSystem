package antifraud.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;

@Entity
@Table(name = "fraud_limit")
public class FraudLimit {

    @Id
    private String name;

    @Column(name = "limit_value")
    private long value;

    public FraudLimit() {
    }

    public FraudLimit(String name, long value) {
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public long getValue() {
        return value;
    }

    public void setValue(long value) {
        this.value = value;
    }
}
