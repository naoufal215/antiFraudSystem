package antifraud.service;

import antifraud.dto.StolenCardResponse;
import antifraud.dto.SuspiciousIpResponse;
import antifraud.entity.StolenCard;
import antifraud.entity.SuspiciousIp;
import antifraud.entity.WorldRegion;
import antifraud.dto.Transaction;
import antifraud.dto.TransactionResponse;
import antifraud.dto.FeedbackRequest;
import antifraud.dto.TransactionHistory;
import antifraud.entity.FraudLimit;
import antifraud.repository.StolenCardRepository;
import antifraud.repository.SuspiciousIpRepository;
import antifraud.repository.TransactionRepository;
import antifraud.repository.WorldRegionRepository;
import antifraud.repository.FraudLimitRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

@Service
public class AntifraudService {

    private final SuspiciousIpRepository suspiciousIpRepository;
    private final StolenCardRepository stolenCardRepository;
    private final TransactionRepository transactionRepository;
    private final WorldRegionRepository worldRegionRepository;
    private final FraudLimitRepository fraudLimitRepository;

    public AntifraudService(SuspiciousIpRepository suspiciousIpRepository,
                            StolenCardRepository stolenCardRepository,
                            TransactionRepository transactionRepository,
                            WorldRegionRepository worldRegionRepository,
                            FraudLimitRepository fraudLimitRepository) {
        this.suspiciousIpRepository = suspiciousIpRepository;
        this.stolenCardRepository = stolenCardRepository;
        this.transactionRepository = transactionRepository;
        this.worldRegionRepository = worldRegionRepository;
        this.fraudLimitRepository = fraudLimitRepository;
    }

    public TransactionResponse evaluate(Transaction transaction) {
        if (transaction == null || transaction.amount() == null || transaction.amount() <= 0
                || !isValidIp(transaction.ip())
                || !isValidCardNumber(transaction.number())
                || transaction.region() == null
                || transaction.date() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid transaction data");
        }

        WorldRegion region = worldRegionRepository.findByCode(transaction.region())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid region"));

        boolean stolenCard = isStolenCard(transaction.number());
        boolean suspiciousIp = isSuspiciousIp(transaction.ip());
        long maxAllowed = getLimit("ALLOWED");
        long maxManual = getLimit("MANUAL");
        Set<String> differentRegions = transactionRepository.findAllRegionsOfPreviousHourByNumberAndDiffRegion(transaction.number(), region.getId(), transaction.date());
        Set<String> differentIps = transactionRepository.findAllIpsOfPreviousHourByNumberAndDiffIp(transaction.number(),transaction.ip(), transaction.date());

        TreeSet<String> reasons = new TreeSet<>();
        if (transaction.amount() > maxManual
                || (transaction.amount() > maxAllowed && !stolenCard && !suspiciousIp)) {
            reasons.add("amount");
        }
        if (stolenCard) {
            reasons.add("card-number");
        }
        if (suspiciousIp) {
            reasons.add("ip");
        }

        boolean regionManual = differentRegions.size() == 2;
        boolean regionProhibited = differentRegions.size() > 2;
        boolean ipManual = differentIps.size() == 2;
        boolean ipProhibited = differentIps.size() > 2;

        if (regionManual) {
            reasons.add("region-correlation");
        } else if (regionProhibited) {
            reasons.add("region-correlation");
        }
        if (ipManual) {
            reasons.add("ip-correlation");
        } else if (ipProhibited) {
            reasons.add("ip-correlation");
        }

        TransactionResponse.TransactionStatus result;
        if (stolenCard || suspiciousIp || transaction.amount() > maxManual
                || regionProhibited || ipProhibited) {
            result = TransactionResponse.TransactionStatus.PROHIBITED;
        } else if (transaction.amount() > maxAllowed || regionManual || ipManual) {
            result = TransactionResponse.TransactionStatus.MANUAL_PROCESSING;
        } else {
            result = TransactionResponse.TransactionStatus.ALLOWED;
        }

        antifraud.entity.Transaction saved = new antifraud.entity.Transaction(
                transaction.amount(), transaction.ip(), transaction.number(), region,
                transaction.date(), result);
        transactionRepository.save(saved);

        String info = result == TransactionResponse.TransactionStatus.ALLOWED
                ? "none"
                : String.join(", ", reasons);
        return new TransactionResponse(result, info);
    }

    public SuspiciousIpResponse addSuspiciousIp(String ip) {
        if (!isValidIp(ip)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid IP address");
        }
        if (suspiciousIpRepository.existsByIp(ip)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "IP already exists");
        }
        SuspiciousIp saved = suspiciousIpRepository.save(new SuspiciousIp(ip));
        return new SuspiciousIpResponse(saved.getId(), saved.getIp());
    }

    public void deleteSuspiciousIp(String ip) {
        if (!isValidIp(ip)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid IP address");
        }
        SuspiciousIp suspiciousIp = suspiciousIpRepository.findByIp(ip)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "IP not found"));
        suspiciousIpRepository.delete(suspiciousIp);
    }

    public List<SuspiciousIpResponse> getSuspiciousIps() {
        return suspiciousIpRepository.findAllByOrderByIdAsc().stream()
                .map(ip -> new SuspiciousIpResponse(ip.getId(), ip.getIp()))
                .toList();
    }

    public StolenCardResponse addStolenCard(String number) {
        if (!isValidCardNumber(number)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid card number");
        }
        if (stolenCardRepository.existsByNumber(number)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Card already exists");
        }
        StolenCard saved = stolenCardRepository.save(new StolenCard(number));
        return new StolenCardResponse(saved.getId(), saved.getNumber());
    }

    public void deleteStolenCard(String number) {
        if (!isValidCardNumber(number)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid card number");
        }
        StolenCard stolenCard = stolenCardRepository.findByNumber(number)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Card not found"));
        stolenCardRepository.delete(stolenCard);
    }

    public List<StolenCardResponse> getStolenCards() {
        return stolenCardRepository.findAllByOrderByIdAsc().stream()
                .map(card -> new StolenCardResponse(card.getId(), card.getNumber()))
                .toList();
    }

    public boolean isSuspiciousIp(String ip) {
        return suspiciousIpRepository.existsByIp(ip);
    }

    public boolean isStolenCard(String number) {
        return stolenCardRepository.existsByNumber(number);
    }

    private long getLimit(String name) {
        return fraudLimitRepository.findById(name)
                .map(FraudLimit::getValue)
                .orElse(name.equals("ALLOWED") ? 200L : 1500L);
    }

    public List<TransactionHistory> getHistory() {
        return transactionRepository.findAllByOrderByIdAsc().stream()
                .map(this::toHistory)
                .toList();
    }

    public List<TransactionHistory> getHistoryByNumber(String number) {
        if (!isValidCardNumber(number)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid card number");
        }
        List<antifraud.entity.Transaction> history =
                transactionRepository.findByNumberOrderByIdAsc(number);
        if (history.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Transactions not found");
        }
        return history.stream().map(this::toHistory).toList();
    }

    @Transactional
    public TransactionHistory addFeedback(FeedbackRequest request) {
        if (request == null || request.transactionId() == null
                || request.feedback() == null
                || !(request.feedback().equals("ALLOWED")
                || request.feedback().equals("MANUAL_PROCESSING")
                || request.feedback().equals("PROHIBITED"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid feedback");
        }

        antifraud.entity.Transaction transaction = transactionRepository.findById(request.transactionId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));

        if (transaction.getFeedback() != null && !transaction.getFeedback().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Feedback already exists");
        }

        String result = transaction.getResult().name();
        String feedback = request.feedback();
        if (result.equals(feedback)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Feedback exception");
        }

        if (result.equals("ALLOWED") && feedback.equals("MANUAL_PROCESSING")) {
            increaseLimit("ALLOWED", transaction.getAmount());
        } else if (result.equals("ALLOWED") && feedback.equals("PROHIBITED")) {
            decreaseLimit("ALLOWED", transaction.getAmount());
            decreaseLimit("MANUAL", transaction.getAmount());
        } else if (result.equals("MANUAL_PROCESSING") && feedback.equals("ALLOWED")) {
            increaseLimit("ALLOWED", transaction.getAmount());
        } else if (result.equals("MANUAL_PROCESSING") && feedback.equals("PROHIBITED")) {
            decreaseLimit("MANUAL", transaction.getAmount());
        } else if (result.equals("PROHIBITED") && feedback.equals("ALLOWED")) {
            increaseLimit("ALLOWED", transaction.getAmount());
            increaseLimit("MANUAL", transaction.getAmount());
        } else if (result.equals("PROHIBITED") && feedback.equals("MANUAL_PROCESSING")) {
            increaseLimit("MANUAL", transaction.getAmount());
        }

        transaction.setFeedback(feedback);
        transactionRepository.save(transaction);
        return toHistory(transaction);
    }

    private void increaseLimit(String name, long amount) {
        FraudLimit limit = fraudLimitRepository.findById(name)
                .orElseThrow(() -> new IllegalStateException("Limit not initialized"));
        limit.setValue((long) Math.ceil((4.0 * limit.getValue() + amount) / 5.0));
        fraudLimitRepository.save(limit);
    }

    private void decreaseLimit(String name, long amount) {
        FraudLimit limit = fraudLimitRepository.findById(name)
                .orElseThrow(() -> new IllegalStateException("Limit not initialized"));
        limit.setValue((long) Math.ceil((4.0 * limit.getValue() - amount) / 5.0));
        fraudLimitRepository.save(limit);
    }

    private TransactionHistory toHistory(antifraud.entity.Transaction transaction) {
        return new TransactionHistory(
                transaction.getId(),
                transaction.getAmount(),
                transaction.getIp(),
                transaction.getNumber(),
                transaction.getRegion() == null ? null : transaction.getRegion().getCode(),
                transaction.getDate(),
                transaction.getResult() == null ? "" : transaction.getResult().name(),
                transaction.getFeedback() == null ? "" : transaction.getFeedback());
    }

    public static boolean isValidIp(String ip) {
        if (ip == null) {
            return false;
        }
        String[] parts = ip.split("\\.", -1);
        if (parts.length != 4) {
            return false;
        }
        for (String part : parts) {
            if (!part.matches("[0-9]{1,3}")) {
                return false;
            }
            try {
                if (Integer.parseInt(part) > 255) {
                    return false;
                }
            } catch (NumberFormatException exception) {
                return false;
            }
        }
        return true;
    }

    public static boolean isValidCardNumber(String number) {
        if (number == null || !number.matches("\\d{16}")) {
            return false;
        }
        int sum = 0;
        for (int i = 0; i < number.length(); i++) {
            int digit = number.charAt(number.length() - 1 - i) - '0';
            if (i % 2 == 1) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
        }
        return sum % 10 == 0;
    }
}
