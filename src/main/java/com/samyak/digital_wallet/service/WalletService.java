package com.samyak.digital_wallet.service;

import com.samyak.digital_wallet.exception.InsufficientBalanceException;
import com.samyak.digital_wallet.exception.WalletNotFoundException;
import com.samyak.digital_wallet.model.Wallet;
import com.samyak.digital_wallet.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;

@Service
public class WalletService {
    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository){
        this.walletRepository = walletRepository;
    }

    @Cacheable(value = "wallets", key = "#userId")
    public Wallet getWalletByUserId(Long userId){
        return walletRepository.findByUserId(userId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found for User ID: " + userId));
    }

    @Transactional
    @CacheEvict(value = "wallets", key = "#userId")
    public Wallet addFunds(Long userId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount to add must be positive!");
        }

        Wallet wallet = getWalletByUserId(userId);
        wallet.setBalance(wallet.getBalance().add(amount));
        return walletRepository.save(wallet);
    }

    @Transactional
    @Caching(evict = {
        @CacheEvict(value = "wallets", key = "#senderUserId"),
        @CacheEvict(value = "wallets", key = "#receiverUserId")
    })
    public void transferMoney(Long senderUserId, Long receiverUserId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero!");
        }

        if (senderUserId.equals(receiverUserId)) {
            throw new IllegalArgumentException("Cannot transfer money to yourself!");
        }

        // Deadlock Prevention: Acquire locks in a deterministic order based on ID
        Long primaryLockId = senderUserId < receiverUserId ? senderUserId : receiverUserId;
        Long secondaryLockId = senderUserId < receiverUserId ? receiverUserId : senderUserId;

        // Lock first wallet row
        walletRepository.findByUserIdWithLock(primaryLockId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found for User ID: " + primaryLockId));

        // Lock second wallet row
        walletRepository.findByUserIdWithLock(secondaryLockId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found for User ID: " + secondaryLockId));

        // Now re-fetch standard entities within the locked transaction context
        Wallet senderWallet = walletRepository.findByUserId(senderUserId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found for User ID: " + senderUserId));
        Wallet receiverWallet = walletRepository.findByUserId(receiverUserId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found for User ID: " + receiverUserId));

        if (senderWallet.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance in sender's wallet");
        }

        senderWallet.setBalance(senderWallet.getBalance().subtract(amount));
        receiverWallet.setBalance(receiverWallet.getBalance().add(amount));

        walletRepository.save(senderWallet);
        walletRepository.save(receiverWallet);
    }
}