package com.samyak.digital_wallet.service;

import com.samyak.digital_wallet.exception.InsufficientBalanceException;
import com.samyak.digital_wallet.exception.WalletNotFoundException;
import com.samyak.digital_wallet.model.Transaction;
import com.samyak.digital_wallet.model.User;
import com.samyak.digital_wallet.model.Wallet;
import com.samyak.digital_wallet.repository.TransactionRepository;
import com.samyak.digital_wallet.repository.UserRepository;
import com.samyak.digital_wallet.repository.WalletRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public WalletService(WalletRepository walletRepository, TransactionRepository transactionRepository, UserRepository userRepository) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    @Cacheable(value = "wallets", key = "#userId")
    public Wallet getWalletByUserId(Long userId) {
        return walletRepository.findByUser_Id(userId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found for user ID: " + userId));
    }

    @Transactional
    @CacheEvict(value = "wallets", key = "#userId")
    public Wallet addFunds(Long userId, BigDecimal amount) {
        Wallet wallet = walletRepository.findByUser_Id(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(()-> new WalletNotFoundException("User not found for ID: " + userId));
                    Wallet newWallet = new Wallet();
                    newWallet.setUser(user);
                    newWallet.setBalance(BigDecimal.ZERO);
                    newWallet.setCurrency("INR");
                    return walletRepository.save(newWallet);
                });

        wallet.setBalance(wallet.getBalance().add(amount));
        walletRepository.save(wallet);

        // Record Audit Log (senderUserId is 0L or null for system deposit)
        Transaction transaction = new Transaction(0L, userId, amount, Transaction.TransactionType.DEPOSIT);
        transactionRepository.save(transaction);

        return wallet;
    }

    public List<Transaction> getTransactionHistory(Long userId) {
        return transactionRepository.findTransactionsByUserId(userId);
    }

    @Transactional
    @CacheEvict(value = "wallets", key = "{#senderUserId, #receiverUserId}")
    public void transferMoney(Long senderUserId, Long receiverUserId, BigDecimal amount) {
        if (senderUserId.equals(receiverUserId)) {
            throw new IllegalArgumentException("Sender and receiver cannot be the same user.");
        }

        // Deadlock prevention: Always lock the wallet with the smaller ID first
        Long firstLockId = Math.min(senderUserId, receiverUserId);
        Long secondLockId = Math.max(senderUserId, receiverUserId);

        // Fixed: Pass firstLockId and secondLockId instead of undefined userId variable
        Wallet firstWallet = walletRepository.findWalletByUserIdWithLock(firstLockId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found for ID: " + firstLockId));
        Wallet secondWallet = walletRepository.findWalletByUserIdWithLock(secondLockId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found for ID: " + secondLockId));

        Wallet senderWallet = (senderUserId.equals(firstLockId)) ? firstWallet : secondWallet;
        Wallet receiverWallet = (receiverUserId.equals(firstLockId)) ? firstWallet : secondWallet;

        if (senderWallet.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance in sender's wallet.");
        }

        senderWallet.setBalance(senderWallet.getBalance().subtract(amount));
        receiverWallet.setBalance(receiverWallet.getBalance().add(amount));

        walletRepository.save(senderWallet);
        walletRepository.save(receiverWallet);

        // Record Audit Log for Transfer
        Transaction transaction = new Transaction(senderUserId, receiverUserId, amount, Transaction.TransactionType.TRANSFER);
        transactionRepository.save(transaction);
    }
}