package com.example.auth_service;

import lombok.Data;

@Data
public class UserUpdateDTO {
  private String firstName;
  private String lastName;
  private String roleName;
}
