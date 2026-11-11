package com.samyak.digital_wallet.service;

import com.samyak.digital_wallet.model.User;
import com.samyak.digital_wallet.model.Wallet;
import com.samyak.digital_wallet.repository.UserRepository;
import com.samyak.digital_wallet.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.*;

@Service
public class UserService {
    
    private final UserRepository userRepository;
    private final WalletRepository walletRepository;

    public UserService(UserRepository userRepository, WalletRepository walletRepository){
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
    }

    @Transactional
    public User creatUser(String name, String email){
        if(userRepository.findByEmail(email).isPresent()){
            throw new RuntimeException("User with email " + email + " already exists!");
        }

        // CREATE USER
        User user = new User();
        user.setName(name);
        user.setEmail(email);

        // CREATE CORRESPONDING WALLET
        Wallet wallet = new Wallet();
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setCurrency("INR");
        // wallet.setUser(user);
        wallet.setUser(user);

        user.setWallet(wallet);

        //SAVE USER (JPA CASCADE SAVES WALLET AUTOMATICALLY)
        return userRepository.save(user);
    }

    public Optional<User> getUserByEmail(String email){
        return userRepository.findByEmail(email);
    }

    public Optional<User> getUserByID(Long id){
        return userRepository.findById(id);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
