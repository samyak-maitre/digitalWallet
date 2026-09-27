package com.samyak.digital_wallet.repository;

import com.samyak.digital_wallet.model.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WalletRepository  extends JpaRepository<Wallet, Long>{
    Optional<Wallet> findByUserId(Long userId);    
}
