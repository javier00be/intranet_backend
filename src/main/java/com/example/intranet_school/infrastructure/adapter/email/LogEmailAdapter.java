package com.example.intranet_school.infrastructure.adapter.email;

import com.example.intranet_school.domain.ports.out.EmailPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile({"dev", "test"})
public class LogEmailAdapter implements EmailPort {

    @Override
    public void sendPasswordResetEmail(String to, String resetLink) {
        log.info("""
                ╔══════════════════════════════════════════════════╗
                ║         PASSWORD RESET — DEV MODE               ║
                ╠══════════════════════════════════════════════════╣
                ║  Para: {}
                ║  Link: {}
                ╚══════════════════════════════════════════════════╝
                """, to, resetLink);
    }
}
