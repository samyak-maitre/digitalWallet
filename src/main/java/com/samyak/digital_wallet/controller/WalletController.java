package com.samyak.digital_wallet.controller;

import com.samyak.digital_wallet.model.Transaction;
import com.samyak.digital_wallet.dto.TransferRequest;
import com.samyak.digital_wallet.model.Wallet;
import com.samyak.digital_wallet.service.WalletService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController 
@RequestMapping("/api/wallets")
public class WalletController {
    private final WalletService walletService;

    public WalletController(WalletService walletService){
        this.walletService = walletService;
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Wallet> getWalletByUserId(@PathVariable Long userId) {
        Wallet wallet = walletService.getWalletByUserId(userId);
        return ResponseEntity.ok(wallet);
    }

    @PostMapping("/{userId}/add")
    public ResponseEntity<Wallet> addFunds(
            @PathVariable Long userId,
            @RequestParam BigDecimal amount) {
        Wallet updatedWallet = walletService.addFunds(userId, amount);
        return ResponseEntity.ok(updatedWallet);
    }

    @PostMapping("/transfer")
    public ResponseEntity<Map<String, String>> transferMoney(@RequestBody TransferRequest request){
        walletService.transferMoney(request.getSenderUserId(), request.getReceiverUserId(), request.getAmount());
        return ResponseEntity.ok(Map.of("message", "Transfer successful!"));
    }

    @GetMapping("/{userId}/transactions")
    public ResponseEntity<List<Transaction>> getTransactionHistory(@PathVariable Long userId) {
        List<Transaction> history = walletService.getTransactionHistory(userId);
        return ResponseEntity.ok(history);
    }
}