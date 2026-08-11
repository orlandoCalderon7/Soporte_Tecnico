package com.example.support.controller;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/util")
public class UtilController {
    
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    
    @GetMapping("/hash/{password}")
    public String generateHash(@PathVariable String password) {
        return encoder.encode(password);
    }
}
