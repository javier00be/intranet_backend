package com.example.intranet_school.domain.ports.out;

public interface EmailPort {
    void sendPasswordResetEmail(String to, String resetLink);
}
