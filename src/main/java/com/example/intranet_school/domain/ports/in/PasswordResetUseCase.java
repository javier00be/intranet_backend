package com.example.intranet_school.domain.ports.in;

public interface PasswordResetUseCase {
    void requestReset(String email);
    void confirmReset(String token, String newPassword);
}
