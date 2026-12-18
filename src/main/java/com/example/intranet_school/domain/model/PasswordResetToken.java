package com.example.intranet_school.domain.model;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PasswordResetToken {
    private Long id;
    private String token;
    private String email;
    private LocalDateTime expiresAt;
    private boolean usado;

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
}
