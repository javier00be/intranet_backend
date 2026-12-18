package com.example.intranet_school.domain.service;

import com.example.intranet_school.application.dto.AlumnoMatriculaRequest;
import com.example.intranet_school.application.dto.MatriculaCreateRequest;
import com.example.intranet_school.application.dto.RematriculaRequest;
import com.example.intranet_school.domain.model.*;
import com.example.intranet_school.domain.ports.in.MatriculaUseCase;
import com.example.intranet_school.domain.ports.out.*;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class MatriculaServiceImpl implements MatriculaUseCase {

    private final MatriculaRepositoryPort matriculaRepositoryPort;
    private final EstudianteRepositoryPort estudianteRepositoryPort;
    private final PadreRepositoryPort padreRepositoryPort;
    private final UsuarioRepositoryPort usuarioRepositoryPort;
    private final PasswordEncryptorPort passwordEncryptorPort;
    private final MensualidadRepositoryPort mensualidadRepositoryPort;

    @Override
    public List<Matricula> getAllMatriculas() {
        return matriculaRepositoryPort.findAll();
    }

    @Override
    public Optional<Matricula> getMatriculaById(Long id) {
        return matriculaRepositoryPort.findById(id);
    }

    @Override
    public List<Matricula> crearMatriculas(MatriculaCreateRequest request) {
        if (request.getAlumnos() == null || request.getAlumnos().isEmpty()) {
            throw new IllegalArgumentException("Debe incluir al menos un alumno");
        }

        // Si el correo ya es de un alumno, es una rematrícula: se reutiliza su cuenta.
        // Si es de otra cuenta (padre, profesor, director), no se puede usar.
        for (AlumnoMatriculaRequest alumno : request.getAlumnos()) {
            if (usuarioRepositoryPort.existsByEmail(alumno.getEmail())
                    && estudianteRepositoryPort.findByUsuarioEmail(alumno.getEmail()).isEmpty()) {
                throw new IllegalArgumentException(
                        "El correo ya pertenece a una cuenta que no es de alumno: " + alumno.getEmail());
            }
        }

        Padre padre = resolverPadre(request);

        List<Matricula> resultado = new ArrayList<>();
        for (AlumnoMatriculaRequest alumnoReq : request.getAlumnos()) {
            Optional<Estudiante> existente = estudianteRepositoryPort.findByUsuarioEmail(alumnoReq.getEmail());
            if (existente.isPresent()) {
                Estudiante estudiante = existente.get();
                vincularAlPadre(padre, estudiante);
                resultado.add(rematricularEstudiante(estudiante,
                        alumnoReq.getAnio(), alumnoReq.getNivel(), alumnoReq.getGrado(), alumnoReq.getSeccion(),
                        alumnoReq.getMontoMatricula(), alumnoReq.getMontoMensualidad(), request.getDiaPago()));
            } else {
                resultado.add(crearAlumnoYMatricula(alumnoReq, padre, request.getDiaPago()));
            }
        }
        return resultado;
    }

    @Override
    public Matricula rematricular(RematriculaRequest request) {
        Estudiante estudiante = estudianteRepositoryPort.findById(request.getEstudianteId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Alumno no encontrado: " + request.getEstudianteId()));
        return rematricularEstudiante(estudiante,
                request.getAnio(), request.getNivel(), request.getGrado(), request.getSeccion(),
                request.getMontoMatricula(), request.getMontoMensualidad(), request.getDiaPago());
    }

    /**
     * Matricula a un alumno que ya tiene cuenta en un nuevo año. No crea usuario ni
     * estudiante: actualiza su grado, nivel y sección, cierra la matrícula anterior
     * y crea la nueva.
     */
    private Matricula rematricularEstudiante(Estudiante estudiante, Integer anio, String nivel,
                                             Integer grado, String seccion,
                                             Double montoMatricula, Double montoMensualidad,
                                             Integer diaPago) {
        int año = anio != null ? anio : LocalDateTime.now().getYear();

        List<Matricula> anteriores = matriculaRepositoryPort.findByEstudianteId(estudiante.getId());
        if (anteriores == null) anteriores = List.of();
        boolean yaMatriculado = anteriores.stream()
                .anyMatch(m -> m.getAño() != null && m.getAño() == año
                        && m.getEstado() != Matricula.Estado.INACTIVA);
        if (yaMatriculado) {
            throw new IllegalStateException("El alumno ya tiene una matrícula para el año " + año);
        }

        // Cerrar la matrícula activa anterior, para que el alumno tenga una sola activa
        for (Matricula anterior : anteriores) {
            if (anterior.getEstado() == Matricula.Estado.ACTIVA) {
                anterior.setEstado(Matricula.Estado.FINALIZADA);
                matriculaRepositoryPort.save(anterior);
            }
        }

        // Mismo alumno, nuevo grado
        if (grado != null) estudiante.setGrado(grado);
        if (nivel != null && !nivel.isBlank()) {
            estudiante.setNivel(Estudiante.NivelEducativo.valueOf(nivel));
        }
        if (seccion != null && !seccion.isBlank()) estudiante.setSeccion(seccion);
        estudiante = estudianteRepositoryPort.save(estudiante);

        Matricula matricula = new Matricula();
        matricula.setEstudiante(estudiante);
        matricula.setAño(año);
        matricula.setGrado(estudiante.getGrado());
        if (estudiante.getNivel() != null) {
            matricula.setNivel(Matricula.NivelEducativo.valueOf(estudiante.getNivel().name()));
        }
        matricula.setEstado(Matricula.Estado.ACTIVA);
        matricula.setEstadoPago(Matricula.EstadoPago.PENDIENTE);
        matricula.setMontoMatricula(montoMatricula);
        matricula.setMontoMensualidad(montoMensualidad);
        matricula.setDiaPago(diaPago != null ? diaPago : 15);
        return matriculaRepositoryPort.save(matricula);
    }

    private void vincularAlPadre(Padre padre, Estudiante estudiante) {
        if (padre == null) return;
        if (padre.getHijos() == null) padre.setHijos(new ArrayList<>());
        boolean yaVinculado = padre.getHijos().stream()
                .anyMatch(h -> h.getId() != null && h.getId().equals(estudiante.getId()));
        if (!yaVinculado) {
            padre.getHijos().add(estudiante);
            padreRepositoryPort.save(padre);
        }
    }

    private Padre resolverPadre(MatriculaCreateRequest request) {
        if (request.getPadreEmail() == null || request.getPadreEmail().isBlank()) return null;

        Optional<Usuario> existente = usuarioRepositoryPort.findByEmail(request.getPadreEmail());
        if (existente.isPresent()) {
            return padreRepositoryPort.findByUsuarioId(existente.get().getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "El correo del padre ya pertenece a una cuenta que no es de padre: "
                                    + request.getPadreEmail()));
        }

        Usuario padreUsuario = new Usuario();
        padreUsuario.setEmail(request.getPadreEmail());
        padreUsuario.setPassword(passwordEncryptorPort.encode(request.getPadrePassword()));
        padreUsuario.setNombre(request.getPadreNombre());
        padreUsuario.setApellido(request.getPadreApellidoPaterno());
        padreUsuario.setApellidoMaterno(request.getPadreApellidoMaterno());
        padreUsuario.setRol(Usuario.Rol.PADRE);
        padreUsuario.setAvatar("https://ui-avatars.com/api/?name="
                + request.getPadreNombre() + "+" + request.getPadreApellidoPaterno() + "&background=random");
        padreUsuario = usuarioRepositoryPort.save(padreUsuario);

        Padre padre = new Padre();
        padre.setUsuario(padreUsuario);
        padre.setDni(request.getPadreDni());
        padre.setTelefono(request.getPadreTelefono());
        padre.setActivo(true);
        padre.setHijos(new ArrayList<>());
        return padreRepositoryPort.save(padre);
    }

    private Matricula crearAlumnoYMatricula(AlumnoMatriculaRequest req, Padre padre, Integer diaPago) {
        // Crear usuario del alumno
        Usuario alumnoUsuario = new Usuario();
        alumnoUsuario.setEmail(req.getEmail());
        alumnoUsuario.setPassword(passwordEncryptorPort.encode(req.getPassword()));
        alumnoUsuario.setNombre(req.getNombre());
        alumnoUsuario.setApellido(req.getApellidoPaterno());
        alumnoUsuario.setApellidoMaterno(req.getApellidoMaterno());
        alumnoUsuario.setRol(Usuario.Rol.ESTUDIANTE);
        alumnoUsuario.setAvatar("https://ui-avatars.com/api/?name="
                + req.getNombre() + "+" + req.getApellidoPaterno() + "&background=random");
        alumnoUsuario = usuarioRepositoryPort.save(alumnoUsuario);

        // Crear perfil Estudiante
        Estudiante estudiante = new Estudiante();
        estudiante.setUsuario(alumnoUsuario);
        estudiante.setDni(req.getDni());
        estudiante.setFechaNacimiento(req.getFechaNacimiento());
        estudiante.setGrado(req.getGrado());
        estudiante.setSeccion(req.getSeccion());
        if (req.getNivel() != null) {
            estudiante.setNivel(Estudiante.NivelEducativo.valueOf(req.getNivel()));
        }
        estudiante = estudianteRepositoryPort.save(estudiante);

        // Vincular al padre
        vincularAlPadre(padre, estudiante);

        // Crear matrícula (una por alumno)
        Matricula matricula = new Matricula();
        matricula.setEstudiante(estudiante);
        matricula.setAño(req.getAnio() != null ? req.getAnio() : LocalDateTime.now().getYear());
        matricula.setGrado(req.getGrado());
        if (req.getNivel() != null) {
            matricula.setNivel(Matricula.NivelEducativo.valueOf(req.getNivel()));
        }
        matricula.setEstado(Matricula.Estado.ACTIVA);
        matricula.setEstadoPago(Matricula.EstadoPago.PENDIENTE);
        matricula.setMontoMatricula(req.getMontoMatricula());
        matricula.setMontoMensualidad(req.getMontoMensualidad());
        matricula.setDiaPago(diaPago != null ? diaPago : 15);

        return matriculaRepositoryPort.save(matricula);
    }

    @Override
    public Matricula pagarMatricula(Long id) {
        Matricula matricula = matriculaRepositoryPort.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Matrícula no encontrada: " + id));

        if (matricula.getEstadoPago() == Matricula.EstadoPago.PAGADO) {
            throw new IllegalStateException("La matrícula ya fue pagada");
        }

        matricula.setEstadoPago(Matricula.EstadoPago.PAGADO);
        Matricula saved = matriculaRepositoryPort.save(matricula);

        mensualidadRepositoryPort.saveAll(generarMensualidades(saved));

        return saved;
    }

    private List<Mensualidad> generarMensualidades(Matricula matricula) {
        Mensualidad.Mes[] meses = {
            Mensualidad.Mes.MARZO, Mensualidad.Mes.ABRIL, Mensualidad.Mes.MAYO,
            Mensualidad.Mes.JUNIO, Mensualidad.Mes.JULIO, Mensualidad.Mes.AGOSTO,
            Mensualidad.Mes.SEPTIEMBRE, Mensualidad.Mes.OCTUBRE, Mensualidad.Mes.NOVIEMBRE,
            Mensualidad.Mes.DICIEMBRE
        };

        int diaPago = matricula.getDiaPago() != null ? matricula.getDiaPago() : 15;

        List<Mensualidad> resultado = new ArrayList<>();
        for (Mensualidad.Mes mes : meses) {
            YearMonth ym = YearMonth.of(matricula.getAño(), mes.numero());
            int diaReal = Math.min(diaPago, ym.lengthOfMonth());

            Mensualidad m = new Mensualidad();
            m.setMatricula(matricula);
            m.setMes(mes);
            m.setAño(matricula.getAño());
            m.setMonto(matricula.getMontoMensualidad());
            m.setEstadoPago(Mensualidad.EstadoPago.PENDIENTE);
            m.setFechaVencimiento(LocalDate.of(matricula.getAño(), mes.numero(), diaReal));
            resultado.add(m);
        }
        return resultado;
    }

    @Override
    public Optional<Matricula> getMiMatricula(String email) {
        return matriculaRepositoryPort.findActivaByUsuarioEmail(email);
    }

    @Override
    public void deleteMatricula(Long id) {
        matriculaRepositoryPort.deleteById(id);
    }
}
