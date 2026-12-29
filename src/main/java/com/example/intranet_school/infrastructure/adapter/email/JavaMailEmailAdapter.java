package com.example.intranet_school.infrastructure.adapter.email;

import com.example.intranet_school.domain.ports.out.EmailPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("prod")
@RequiredArgsConstructor
public class JavaMailEmailAdapter implements EmailPort {

    private final JavaMailSender mailSender;

    @org.springframework.beans.factory.annotation.Value("${app.colegio.nombre:Colegio}")
    private String nombreColegio;

    @Override
    public void sendPasswordResetEmail(String to, String resetLink) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("Restablecer contraseña — Intranet " + nombreColegio);
            message.setText("""
                    Recibiste este correo porque solicitaste restablecer tu contraseña.

                    Hacé clic en el siguiente enlace para continuar (válido por 15 minutos):

                    %s

                    Si no solicitaste este cambio, ignorá este mensaje.
                    """.formatted(resetLink));
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Error enviando email de reset a {}: {}", to, e.getMessage());
        }
    }
}
