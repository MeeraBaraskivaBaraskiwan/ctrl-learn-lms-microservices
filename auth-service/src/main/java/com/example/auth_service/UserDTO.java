package com.example.auth_service;

import lombok.Data;

@Data
public class UserDTO {
  private Long id;
  private String email;
  private String firstName;
  private String lastName;
   private String password;
  private String roleName;
}
