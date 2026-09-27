package com.samyak.digital_wallet.controller;

import com.samyak.digital_wallet.dto.CreateUserRequest;
import com.samyak.digital_wallet.model.User;
import com.samyak.digital_wallet.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")

public class UserController{
    private final UserService userService;

    public UserController(UserService userService)
    {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody CreateUserRequest request){
        User createdUser = userService.creatUser(request.getName(), request.getEmail());
        return ResponseEntity.ok(createdUser);
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id){
        return userService.getUserByID(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
