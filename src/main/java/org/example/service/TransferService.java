package org.example.service;

import org.example.model.Account;
import org.example.model.FraudLog;
import org.example.model.Transaction;
import org.example.repository.AccountRepository;
import org.example.repository.FraudLogRepository;
import org.example.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class TransferService {

    @Autowired
    private AccountRepository accountRepo;

    @Autowired
    private TransactionRepository transRepo;

    @Autowired
    private FraudLogRepository fraudRepo;

    @Transactional
    public String processTransfer(String fromAcc, String toAcc, Double amount, String enteredPin) {
        Account sender = accountRepo.findById(fromAcc).orElse(null);
        Account receiver = accountRepo.findById(toAcc).orElse(null);

        if (sender == null || receiver == null) {
            return "ERROR: Invalid Account Details!";
        }

        // 1. Check Account Status
        if ("FROZEN".equalsIgnoreCase(sender.getStatus())) {
            return "ERROR: Account is FROZEN due to suspicious activity!";
        }

        // 2. Check Balance
        if (sender.getBalance() < amount) {
            return "ERROR: Insufficient Balance!";
        }

        // 3. FRAUD RULE: Amount > 50,000 Security Check
        if (amount > 50000) {
            if (enteredPin == null || enteredPin.trim().isEmpty()) {
                return "REQUIRES_PIN: High amount transfer! Please verify with Transaction PIN.";
            }

            // PIN Verification
            if (!sender.getUser().getTransactionPin().equals(enteredPin)) {
                // Wrong PIN -> Freeze Account & Log Fraud
                sender.setStatus("FROZEN");
                accountRepo.save(sender);

                FraudLog log = new FraudLog();
                log.setAccountNumber(fromAcc);
                log.setReason("Failed PIN Verification for High-Value Transfer (>50,000)");
                log.setFlaggedAt(LocalDateTime.now());
                fraudRepo.save(log);

                return "BLOCKED: Incorrect PIN! Account frozen for safety.";
            }
        }

        // 4. Money Transfer Execution
        sender.setBalance(sender.getBalance() - amount);
        receiver.setBalance(receiver.getBalance() + amount);

        accountRepo.save(sender);
        accountRepo.save(receiver);

        Transaction trans = new Transaction();
        trans.setFromAccount(fromAcc);
        trans.setToAccount(toAcc);
        trans.setAmount(amount);
        trans.setStatus("SUCCESS");
        trans.setTimestamp(LocalDateTime.now());
        transRepo.save(trans);

        return "SUCCESS: Transfer Completed Successfully!";
    }
}