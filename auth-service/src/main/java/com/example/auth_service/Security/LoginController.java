package com.example.auth_service.Security;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class LoginController {
    @GetMapping("/login")
    public String showLogin() {
        return "login"; 
    }
}
