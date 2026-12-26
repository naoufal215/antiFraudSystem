package antifraud.controller;

import antifraud.dto.Transaction;
import antifraud.dto.TransactionResponse;
import antifraud.dto.FeedbackRequest;
import antifraud.dto.TransactionHistory;
import antifraud.service.AntifraudService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController()
@RequestMapping("api/antifraud")
public class TransactionController {

    private final AntifraudService antifraudService;

    public TransactionController(AntifraudService antifraudService) {
        this.antifraudService = antifraudService;
    }

    @PostMapping(path = "/transaction", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TransactionResponse> checkTransaction(@RequestBody Transaction transaction){
        return ResponseEntity.ok(antifraudService.evaluate(transaction));
    }

    @PutMapping(path = "/transaction", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TransactionHistory> addFeedback(@RequestBody FeedbackRequest request) {
        return ResponseEntity.ok(antifraudService.addFeedback(request));
    }

    @GetMapping("/history")
    public ResponseEntity<List<TransactionHistory>> getHistory() {
        return ResponseEntity.ok(antifraudService.getHistory());
    }

    @GetMapping("/history/{number}")
    public ResponseEntity<List<TransactionHistory>> getHistoryByNumber(@PathVariable String number) {
        return ResponseEntity.ok(antifraudService.getHistoryByNumber(number));
    }
}
