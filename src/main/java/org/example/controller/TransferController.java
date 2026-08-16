package org.example.controller;

import org.example.model.FraudLog;
import org.example.repository.AccountRepository;
import org.example.repository.FraudLogRepository;
import org.example.service.TransferService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TransferController {

    @Autowired
    private TransferService transferService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private FraudLogRepository fraudLogRepository;

    // 1. Money Transfer API
    @PostMapping("/transfer")
    public String transferMoney(
            @RequestParam String fromAcc,
            @RequestParam String toAcc,
            @RequestParam Double amount,
            @RequestParam(required = false) String pin) {

        return transferService.processTransfer(fromAcc, toAcc, amount, pin);
    }

    // 2. Balance Check API
    @GetMapping("/balance/{accountNumber}")
    public ResponseEntity<String> getBalance(@PathVariable String accountNumber) {
        return accountRepository.findById(accountNumber)
                .map(account -> ResponseEntity.ok("Balance: ₹" + account.getBalance() + " | Status: " + account.getStatus()))
                .orElse(ResponseEntity.status(404).body("Account Not Found!"));
    }

    // 3. FEATURE 1: Unfreeze / Activate Account API (Updated with Active status check)
    @PostMapping("/unfreeze/{accountNumber}")
    public ResponseEntity<String> unfreezeAccount(@PathVariable String accountNumber) {
        return accountRepository.findById(accountNumber).map(acc -> {
            // Account already active-ah irundha indha alert varum
            if ("ACTIVE".equalsIgnoreCase(acc.getStatus())) {
                return ResponseEntity.ok("Account " + accountNumber + " is already ACTIVE!");
            }

            // Freeze-ah irundha ACTIVE-ku maathum
            acc.setStatus("ACTIVE");
            accountRepository.save(acc);
            return ResponseEntity.ok("Account " + accountNumber + " Unfrozen & Reactivated Successfully!");
        }).orElse(ResponseEntity.status(404).body("Account Not Found!"));
    }

    // 4. FEATURE 2: Get All Security Fraud Logs
    @GetMapping("/fraud-logs")
    public List<FraudLog> getFraudLogs() {
        return fraudLogRepository.findAll();
    }
}