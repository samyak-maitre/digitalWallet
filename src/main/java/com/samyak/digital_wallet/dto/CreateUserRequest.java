package com.samyak.digital_wallet.dto;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter
public class CreateUserRequest {
    private String name;
    private String email;
}
