package com.samyak.digital_wallet.service;

import com.samyak.digital_wallet.model.Wallet;
import com.samyak.digital_wallet.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class WalletService {
    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository){
        this.walletRepository = walletRepository;
    }

    public Wallet getWalletByUserId(Long userId){
        return walletRepository.findByUserId(userId).orElseThrow(() -> new RuntimeException("Wallet not found for user ID: " + userId));
    }

    @Transactional
    public Wallet addFunds(Long userId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount to add must be positive!");
        }

        Wallet wallet = getWalletByUserId(userId);
        wallet.setBalance(wallet.getBalance().add(amount));
        return WalletRepository.save(wallet);
    }

    @Transactional
    public void transferMoney(Long senderUserId, Long receiverUserId, BigDecimal amount){
        if(amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Transfer amount must be greater than zero!");
        }

        if(senderUserId.equals(receiverUserId)){
            throw new IllegalArgumentException("Cannot transfer money to yourself!");
        }

        Wallet senderWallet = getWalletByUserId(senderUserId);
        Wallet receiverWallet = getWalletByUserId(receiverUserId);

        //CHECK FOR ENOUGH BALANCE
        if(senderWallet.getBalance().compareTo(amount)<0){
            throw new RuntimeException("Insufficient balance in sender's wallet!");
        }

        //DEDUCT FROM SENDER
        senderWallet.setBalance(senderWallet.getBalance().subtract(amount));

        //ADD TO RECEIVER
        receiverWallet.setBalance(receiverWallet.getBalance().add(amount));

        walletRepository.save(receiverWallet);
        walletRepository.save(senderWallet);
    }
}
