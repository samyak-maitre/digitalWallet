package com.samyak.digital_wallet.controller;

import com.samyak.digital_wallet.dto.TransferRequest;
import com.samyak.digital_wallet.model.Wallet;
import com.samyak.digital_wallet.service.WalletService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController 
@RequestMapping("/api/wallets")

public class WalletController {
    private final WalletService walletService;

    public WalletController(WalletService walletService){
        this.walletService = walletService;
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Wallet> getWallet(@PathVariable Long userId){
        return ResponseEntity.ok(walletService.getWalletByUserId(userId));
    }

    @PostMapping("/add-funds")
    public ResponseEntity<Wallet> addFunds(@RequestParam Long userId, @RequestParam BigDecimal amount){
        return ResponseEntity.ok(walletService.addFunds(userId, amount));
    }

    @PostMapping("/transfer")
    public ResponseEntity<Map<String, String>> transferMoney(@RequestBody TransferRequest request){
        walletService.transferMoney(request.getSenderUserId(), request.getReceiverUserId(), request.getAmount());
        return ResponseEntity.ok(Map.of("message", "Transfer successful!"));
    }
}
