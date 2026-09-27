package com.samyak.digital_wallet.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class TransferRequest {
    private Long senderUserId;
    private Long receiverUserId;
    private BigDecimal amount;
}
