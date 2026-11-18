package com.samyak.digital_wallet;

import com.samyak.digital_wallet.model.User;
import com.samyak.digital_wallet.model.Wallet;
import com.samyak.digital_wallet.repository.UserRepository;
import com.samyak.digital_wallet.repository.WalletRepository;
import com.samyak.digital_wallet.service.WalletService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
class WalletIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private WalletService walletService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WalletRepository walletRepository;

    @Test
    void contextLoads() {
        assertNotNull(walletService);
        assertNotNull(userRepository);
        assertNotNull(walletRepository);
    }

    @Test
    void testAddFundsIntegration() {
        // Arrange: Create and save a user in the test database container
        User user = new User();
        user.setName("Test User");
        user.setEmail("testuser@example.com");
        User savedUser = userRepository.save(user);

        // Act: Add funds using the service layer (which auto-initializes a wallet if missing)
        Wallet wallet = walletService.addFunds(savedUser.getId(), BigDecimal.valueOf(250.00));

        // Assert
        assertNotNull(wallet);
        assertEquals(0, BigDecimal.valueOf(250.00).compareTo(wallet.getBalance()));
        assertEquals("INR", wallet.getCurrency());
        assertEquals(savedUser.getId(), wallet.getUser().getId());
    }
}