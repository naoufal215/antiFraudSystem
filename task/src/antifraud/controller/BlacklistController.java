package antifraud.controller;

import antifraud.dto.StatusResponse;
import antifraud.dto.StolenCardRequest;
import antifraud.dto.StolenCardResponse;
import antifraud.dto.SuspiciousIpRequest;
import antifraud.dto.SuspiciousIpResponse;
import antifraud.service.AntifraudService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(path = "/api/antifraud", produces = MediaType.APPLICATION_JSON_VALUE)
public class BlacklistController {

    private final AntifraudService antifraudService;

    public BlacklistController(AntifraudService antifraudService) {
        this.antifraudService = antifraudService;
    }

    @PostMapping(path = "/suspicious-ip", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuspiciousIpResponse> addSuspiciousIp(@RequestBody SuspiciousIpRequest request) {
        return ResponseEntity.ok(antifraudService.addSuspiciousIp(request == null ? null : request.ip()));
    }

    @DeleteMapping("/suspicious-ip/{ip}")
    public ResponseEntity<StatusResponse> deleteSuspiciousIp(@PathVariable String ip) {
        antifraudService.deleteSuspiciousIp(ip);
        return ResponseEntity.ok(new StatusResponse("IP " + ip + " successfully removed!"));
    }

    @GetMapping("/suspicious-ip")
    public List<SuspiciousIpResponse> getSuspiciousIps() {
        return antifraudService.getSuspiciousIps();
    }

    @PostMapping(path = "/stolencard", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<StolenCardResponse> addStolenCard(@RequestBody StolenCardRequest request) {
        return ResponseEntity.ok(antifraudService.addStolenCard(request == null ? null : request.number()));
    }

    @DeleteMapping("/stolencard/{number}")
    public ResponseEntity<StatusResponse> deleteStolenCard(@PathVariable String number) {
        antifraudService.deleteStolenCard(number);
        return ResponseEntity.ok(new StatusResponse("Card " + number + " successfully removed!"));
    }

    @GetMapping("/stolencard")
    public List<StolenCardResponse> getStolenCards() {
        return antifraudService.getStolenCards();
    }
}
