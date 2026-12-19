package gim.microservicio.service;

import gim.microservicio.dto.*;
import gim.microservicio.entity.HistorialPeso;
import gim.microservicio.entity.Persona;
import gim.microservicio.exception.custom.DuplicateEmailException;
import gim.microservicio.exception.custom.InvalidCredentialsException;
import gim.microservicio.exception.custom.InvalidInviteCodeException;
import gim.microservicio.exception.custom.PasswordIncorrectaException;
import gim.microservicio.exception.custom.PersonaNotFoundException;
import gim.microservicio.repository.HistorialPesoRepository;
import gim.microservicio.repository.PersonaRepository;
import gim.microservicio.security.JWTService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.List;

@Service
public class PersonaService {


    private PersonaRepository personaRepository;
    private HistorialPesoRepository pesoRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JWTService jwtService;
    private final String trainerInviteCode;




    public PersonaService(PersonaRepository personaRepository, HistorialPesoRepository pesoRepository,
                          BCryptPasswordEncoder passwordEncoder, JWTService jwtService,
                          @Value("${trainer.invite-code:}") String trainerInviteCode){
        this.personaRepository = personaRepository;
        this.pesoRepository = pesoRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.trainerInviteCode = trainerInviteCode == null ? "" : trainerInviteCode.trim();
    }

    public List<PersonaPerfilDTO> obtenerPersonas(){
        List<Persona> personas = personaRepository.findAll();
        return personas.stream()
                .map(PersonaPerfilDTO:: new)
                .toList();
    }
    public PersonaPerfilDTO obtenerPerfil(Long id){
        Persona personaPerfil = personaRepository.findById(id)
                .orElseThrow(() -> new PersonaNotFoundException("No existe persona con ese ID"));

        return new PersonaPerfilDTO(personaPerfil);
    }

    public PersonaPerfilDTO actualizarPerfil(Long id, ActualizarPerfilDTO datos){
        Persona persona = personaRepository.findById(id)
                .orElseThrow(() -> new PersonaNotFoundException("No existe persona con ese ID"));

        if(datos.getPesoInicial() != null) {
            persona.setPesoInicial(datos.getPesoInicial());
        }
        if(datos.getNombre() !=null)
            persona.setNombre(datos.getNombre());

        if(datos.getApellido() != null)
            persona.setApellido(datos.getApellido());

        if(datos.getAltura() != null)
            persona.setAltura(datos.getAltura());

        if (datos.getPesoActual() != null && !datos.getPesoActual().equals(persona.getPesoActual())) {
            persona.setPesoActual(datos.getPesoActual());
            // El primer parámetro es null porque la base de datos autogenera el ID
            HistorialPeso nuevoRegistro = new HistorialPeso(null, datos.getPesoActual(), LocalDate.now(), persona);
            pesoRepository.save(nuevoRegistro);
        }
        if(datos.getPesoMeta() != null)
            persona.setPesoMeta(datos.getPesoMeta());

        if(datos.getObjetivo() != null)
            persona.setObjetivo(datos.getObjetivo());

        if(datos.getFotoPerfil() != null)
            persona.setFotoPerfil(datos.getFotoPerfil());
        // aca lo guardo en variable pero no es necesario (para ver la diferencia a RutinaService)
        Persona pActualizada = personaRepository.save(persona);
        return new PersonaPerfilDTO(pActualizada);
    }
    public void cambiarContrasena(Long usuarioId, CambiarPasswordDTO dto) {
        Persona persona = personaRepository.findById(usuarioId)
                .orElseThrow(() -> new PersonaNotFoundException("Usuario no encontrado"));

        // 1. Verificamos que la contraseña actual coincida con la almacenada (BCrypt)
        if (!passwordEncoder.matches(dto.getContrasenaActual(), persona.getPassword())) {
            throw new PasswordIncorrectaException("La contraseña actual es incorrecta");
        }

        // 2. Encriptamos la nueva contraseña antes de guardarla
        persona.setPassword(passwordEncoder.encode(dto.getNuevaContrasena()));
        personaRepository.save(persona);
    }
    public void eliminarPersona(Long id){
        if(personaRepository.existsById(id))
            personaRepository.deleteById(id);
        else {
            throw new PersonaNotFoundException("No existe la persona con el id que se intenta eliminar ");
        }
    }

    public AuthResponseDTO login(LoginDTO datos){

        Persona persona = personaRepository.findByEmail(datos.getEmail())
                .orElseThrow(() ->
                        new InvalidCredentialsException("Credenciales inválidas"));

        if(!passwordEncoder.matches(datos.getPassword(), persona.getPassword())){
            throw new InvalidCredentialsException("Credenciales inválidas");
        }

        String token = jwtService.generarToken(persona) ;

        PersonaPerfilDTO perfil = new PersonaPerfilDTO(persona);

        return new AuthResponseDTO(token, perfil);
    }

    public PersonaPerfilDTO registrar(RegistrarDTO datos){
        if(personaRepository.existsByEmail(datos.getEmail())){
            throw new DuplicateEmailException("Error: Email ya registrado, intente con otro");
        }

        Persona persona = new Persona();
        persona.setNombre(datos.getNombre());
        persona.setApellido(datos.getApellido());
        persona.setEmail(datos.getEmail());
        //hashing
        persona.setPassword(passwordEncoder.encode(datos.getPassword()));
        persona.setPesoInicial(datos.getPesoInicial());
        persona.setPesoActual(datos.getPesoInicial());
        persona.setAltura(datos.getAltura());
        persona.setObjetivo(datos.getObjetivo());

        persona.setFechaRegistro(LocalDate.now());
        persona.setRol(rolSegunInvitacion(datos.getCodigoInvitacion()));

        personaRepository.save(persona);

        return new PersonaPerfilDTO(persona);
    }

    /**
     * Crea un alumno (rol USER) vinculado al profesor que lo da de alta.
     */
    public PersonaPerfilDTO crearAlumno(Long entrenadorId, CrearAlumnoDTO datos) {
        if (personaRepository.existsByEmail(datos.getEmail())) {
            throw new DuplicateEmailException("Error: Email ya registrado, intente con otro");
        }

        Persona alumno = new Persona();
        alumno.setNombre(datos.getNombre());
        alumno.setApellido(datos.getApellido());
        alumno.setEmail(datos.getEmail());
        alumno.setPassword(passwordEncoder.encode(datos.getPassword()));
        alumno.setPesoInicial(datos.getPesoInicial());
        alumno.setPesoActual(datos.getPesoInicial());
        alumno.setPesoMeta(datos.getPesoMeta());
        alumno.setAltura(datos.getAltura());
        alumno.setObjetivo(datos.getObjetivo());
        alumno.setFechaRegistro(LocalDate.now());
        alumno.setRol("USER");
        alumno.setEntrenadorId(entrenadorId);

        return new PersonaPerfilDTO(personaRepository.save(alumno));
    }

    public List<PersonaPerfilDTO> obtenerAlumnos(Long entrenadorId) {
        return personaRepository.findByEntrenadorIdOrderByNombreAsc(entrenadorId)
                .stream()
                .map(PersonaPerfilDTO::new)
                .toList();
    }

    public boolean esAlumnoDe(Long entrenadorId, Long alumnoId) {
        if (entrenadorId == null || alumnoId == null) {
            return false;
        }
        return personaRepository.existsByIdAndEntrenadorId(alumnoId, entrenadorId);
    }

    private String rolSegunInvitacion(String codigoInvitacion) {
        if (codigoInvitacion == null || codigoInvitacion.isBlank()) {
            return "USER";
        }

        String codigo = codigoInvitacion.trim();
        boolean codigoValido = !trainerInviteCode.isEmpty()
                && MessageDigest.isEqual(
                        codigo.getBytes(StandardCharsets.UTF_8),
                        trainerInviteCode.getBytes(StandardCharsets.UTF_8));

        if (!codigoValido) {
            throw new InvalidInviteCodeException("El código de invitación de profesor no es válido");
        }
        return "TRAINER";
    }
}
