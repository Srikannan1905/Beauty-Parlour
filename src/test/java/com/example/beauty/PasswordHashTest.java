package com.example.beauty;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashTest {
    @Test
    public void generateHashes() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        System.out.println("adminpass: " + encoder.encode("adminpass"));
        System.out.println("stylistpass: " + encoder.encode("stylistpass"));  
        System.out.println("customer: " + encoder.encode("customer"));
    }
}
