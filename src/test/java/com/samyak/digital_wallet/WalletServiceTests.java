package com.samyak.digital_wallet;

import com.samyak.digital_wallet.exception.InsufficientBalanceException;
import com.samyak.digital_wallet.exception.WalletNotFoundException;
import com.samyak.digital_wallet.model.Transaction;
import com.samyak.digital_wallet.model.User;
import com.samyak.digital_wallet.model.Wallet;
import com.samyak.digital_wallet.repository.TransactionRepository;
import com.samyak.digital_wallet.repository.UserRepository;
import com.samyak.digital_wallet.repository.WalletRepository;
import com.samyak.digital_wallet.service.WalletService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WalletServiceTests {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private WalletService walletService;

    @Test
    void testAddFunds_SuccessExistingWallet() {
        // Arrange
        Long userId = 1L;
        BigDecimal depositAmount = BigDecimal.valueOf(500.00);

        Wallet wallet = new Wallet();
        wallet.setId(1L);
        wallet.setBalance(BigDecimal.valueOf(100.00));

        when(walletRepository.findByUser_Id(userId)).thenReturn(Optional.of(wallet));
        when(walletRepository.save(any(Wallet.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Wallet updatedWallet = walletService.addFunds(userId, depositAmount);

        // Assert
        assertEquals(0, BigDecimal.valueOf(600.00).compareTo(updatedWallet.getBalance()));
        verify(walletRepository, times(1)).save(wallet);
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void testTransferMoney_Success() {
        // Arrange
        Long senderId = 1L;
        Long receiverId = 2L;
        BigDecimal transferAmount = BigDecimal.valueOf(200.00);

        Wallet senderWallet = new Wallet();
        senderWallet.setId(1L);
        senderWallet.setBalance(BigDecimal.valueOf(500.00));

        Wallet receiverWallet = new Wallet();
        receiverWallet.setId(2L);
        receiverWallet.setBalance(BigDecimal.valueOf(50.00));

        // Deadlock prevention locks min ID (1) then max ID (2)
        when(walletRepository.findWalletByUserIdWithLock(1L)).thenReturn(Optional.of(senderWallet));
        when(walletRepository.findWalletByUserIdWithLock(2L)).thenReturn(Optional.of(receiverWallet));
        when(walletRepository.save(any(Wallet.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        walletService.transferMoney(senderId, receiverId, transferAmount);

        // Assert
        assertEquals(0, BigDecimal.valueOf(300.00).compareTo(senderWallet.getBalance()));
        assertEquals(0, BigDecimal.valueOf(250.00).compareTo(receiverWallet.getBalance()));
        verify(walletRepository, times(2)).save(any(Wallet.class));
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void testTransferMoney_InsufficientBalance() {
        // Arrange
        Long senderId = 1L;
        Long receiverId = 2L;
        BigDecimal transferAmount = BigDecimal.valueOf(1000.00);

        Wallet senderWallet = new Wallet();
        senderWallet.setId(1L);
        senderWallet.setBalance(BigDecimal.valueOf(100.00)); // Lower than transfer amount

        Wallet receiverWallet = new Wallet();
        receiverWallet.setId(2L);
        receiverWallet.setBalance(BigDecimal.valueOf(50.00));

        when(walletRepository.findWalletByUserIdWithLock(1L)).thenReturn(Optional.of(senderWallet));
        when(walletRepository.findWalletByUserIdWithLock(2L)).thenReturn(Optional.of(receiverWallet));

        // Act & Assert
        assertThrows(InsufficientBalanceException.class, () -> {
            walletService.transferMoney(senderId, receiverId, transferAmount);
        });

        verify(walletRepository, never()).save(any(Wallet.class));
    }
}