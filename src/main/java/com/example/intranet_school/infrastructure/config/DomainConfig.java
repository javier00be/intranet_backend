package com.example.intranet_school.infrastructure.config;

import com.example.intranet_school.domain.ports.in.*;
import com.example.intranet_school.domain.ports.out.*;
import org.springframework.beans.factory.annotation.Value;
import com.example.intranet_school.domain.service.*;
import com.example.intranet_school.domain.service.HorarioServiceImpl;
import com.example.intranet_school.domain.service.ComunicadoServiceImpl;
import com.example.intranet_school.domain.service.PasswordResetServiceImpl;
import com.example.intranet_school.domain.service.NotificacionServiceImpl;
import com.example.intranet_school.domain.service.EventoCalendarioServiceImpl;
import com.example.intranet_school.domain.service.ReportesServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainConfig {

    @Value("${app.frontend.url:http://localhost:4200}")
    private String frontendUrl;

    @Value("${app.reset-password.expiry-minutes:15}")
    private int resetPasswordExpiryMinutes;

    @Bean
    public AuthUseCase authUseCase(UsuarioRepositoryPort usuarioRepositoryPort,
                                   JwtPort jwtPort,
                                   PasswordEncryptorPort passwordEncryptorPort) {
        return new AuthServiceImpl(usuarioRepositoryPort, jwtPort, passwordEncryptorPort);
    }

    @Bean
    public CursoUseCase cursoUseCase(CursoRepositoryPort cursoRepositoryPort,
                                     ProfesorRepositoryPort profesorRepositoryPort) {
        return new CursoServiceImpl(cursoRepositoryPort, profesorRepositoryPort);
    }

    @Bean
    public PagoUseCase pagoUseCase(PagoRepositoryPort pagoRepositoryPort,
                                   EventPublisherPort eventPublisherPort) {
        return new PagoServiceImpl(pagoRepositoryPort, eventPublisherPort);
    }

    @Bean
    public ProfesorUseCase profesorUseCase(ProfesorRepositoryPort profesorRepositoryPort) {
        return new ProfesorServiceImpl(profesorRepositoryPort);
    }

    @Bean
    public DashboardUseCase dashboardUseCase(EstudianteRepositoryPort estudianteRepositoryPort,
                                             ProfesorRepositoryPort profesorRepositoryPort,
                                             CursoRepositoryPort cursoRepositoryPort,
                                             PagoRepositoryPort pagoRepositoryPort,
                                             TareaRepositoryPort tareaRepositoryPort,
                                             CalificacionRepositoryPort calificacionRepositoryPort) {
        return new DashboardServiceImpl(estudianteRepositoryPort, profesorRepositoryPort,
                cursoRepositoryPort, pagoRepositoryPort, tareaRepositoryPort, calificacionRepositoryPort);
    }

    @Bean
    public PadreUseCase padreUseCase(PadreRepositoryPort padreRepositoryPort,
                                     EstudianteRepositoryPort estudianteRepositoryPort) {
        return new PadreServiceImpl(padreRepositoryPort, estudianteRepositoryPort);
    }

    @Bean
    public ChatUseCase chatUseCase(ConversacionRepositoryPort conversacionRepositoryPort,
                                   MensajeRepositoryPort mensajeRepositoryPort) {
        return new ChatServiceImpl(conversacionRepositoryPort, mensajeRepositoryPort);
    }

    @Bean
    public MensualidadUseCase mensualidadUseCase(MensualidadRepositoryPort mensualidadRepositoryPort) {
        return new MensualidadServiceImpl(mensualidadRepositoryPort);
    }

    @Bean
    public EstudianteUseCase estudianteUseCase(EstudianteRepositoryPort estudianteRepositoryPort) {
        return new EstudianteServiceImpl(estudianteRepositoryPort);
    }

    @Bean
    public CalificacionUseCase calificacionUseCase(CalificacionRepositoryPort calificacionRepositoryPort) {
        return new CalificacionServiceImpl(calificacionRepositoryPort);
    }

    @Bean
    public AsistenciaUseCase asistenciaUseCase(AsistenciaRepositoryPort asistenciaRepositoryPort) {
        return new AsistenciaServiceImpl(asistenciaRepositoryPort);
    }

    @Bean
    public TareaUseCase tareaUseCase(TareaRepositoryPort tareaRepositoryPort) {
        return new TareaServiceImpl(tareaRepositoryPort);
    }

    @Bean
    public EventoCalendarioUseCase eventoCalendarioUseCase(EventoCalendarioRepositoryPort eventoCalendarioRepositoryPort) {
        return new EventoCalendarioServiceImpl(eventoCalendarioRepositoryPort);
    }

    @Bean
    public ReportesUseCase reportesUseCase(CalificacionRepositoryPort calificacionRepositoryPort,
                                           AsistenciaRepositoryPort asistenciaRepositoryPort,
                                           PagoRepositoryPort pagoRepositoryPort) {
        return new ReportesServiceImpl(calificacionRepositoryPort, asistenciaRepositoryPort, pagoRepositoryPort);
    }

    @Bean
    public HorarioUseCase horarioUseCase(HorarioRepositoryPort horarioRepositoryPort) {
        return new HorarioServiceImpl(horarioRepositoryPort);
    }

    @Bean
    public NotificacionUseCase notificacionUseCase(NotificacionRepositoryPort notificacionRepositoryPort) {
        return new NotificacionServiceImpl(notificacionRepositoryPort);
    }

    @Bean
    public ComunicadoUseCase comunicadoUseCase(ComunicadoRepositoryPort comunicadoRepositoryPort,
                                               EventPublisherPort eventPublisherPort) {
        return new ComunicadoServiceImpl(comunicadoRepositoryPort, eventPublisherPort);
    }

    @Bean
    public PasswordResetUseCase passwordResetUseCase(
            UsuarioRepositoryPort usuarioRepositoryPort,
            PasswordResetTokenRepositoryPort passwordResetTokenRepositoryPort,
            PasswordEncryptorPort passwordEncryptorPort,
            EmailPort emailPort) {
        return new PasswordResetServiceImpl(
                usuarioRepositoryPort,
                passwordResetTokenRepositoryPort,
                passwordEncryptorPort,
                emailPort,
                frontendUrl,
                resetPasswordExpiryMinutes);
    }

    @Bean
    public AnioLectivoUseCase anioLectivoUseCase(AnioLectivoRepositoryPort anioLectivoRepositoryPort) {
        return new AnioLectivoServiceImpl(anioLectivoRepositoryPort);
    }
}
