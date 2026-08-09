package com.example.auth_service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "user-service")
public interface UserClient {

  @GetMapping("/users/{id}")
    UserDTO findById(@PathVariable("id") Long id);

    /** Lookup a user by email (used in login, refresh, logout) */
    @GetMapping("/users/by-email")
    UserDTO findByEmail(@RequestParam("email") String email);

    /** Create a new user (used in register) */
    @PostMapping("/users")
    UserDTO create(@RequestBody UserCreateDTO dto);

@PutMapping("/users/{id}")
  UserDTO update(@PathVariable Long id, @RequestBody UserUpdateDTO dto);
}
  
