package cl.duoc.latribuglamping.controller;

import cl.duoc.latribuglamping.model.Usuario;
import cl.duoc.latribuglamping.repository.UsuarioRepository;
import cl.duoc.latribuglamping.security.JwtUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public record LoginRequest(String correo, String password) {}
    public record GoogleLoginRequest(String credential) {}
    public record LoginResponse(String token, Usuario usuario) {}
    public record MensajeDTO(String mensaje) {}

    @Value("${google.client.id:}")
    private String googleClientId;

    private final UsuarioRepository usuarioRepo;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;
    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public AuthController(UsuarioRepository usuarioRepo, PasswordEncoder encoder, JwtUtil jwtUtil) {
        this.usuarioRepo = usuarioRepo;
        this.encoder = encoder;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest body) {
        var opt = usuarioRepo.findByCorreoIgnoreCase(body.correo());
        if (opt.isEmpty() || !encoder.matches(body.password(), opt.get().getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MensajeDTO("Correo o contraseña incorrectos."));
        }

        Usuario u = opt.get();
        String token = jwtUtil.generarToken(u.getCorreo(), u.getRol());
        u.setPassword(null);

        return ResponseEntity.ok(new LoginResponse(token, u));
    }

    @PostMapping("/google")
    public ResponseEntity<?> loginConGoogle(@RequestBody GoogleLoginRequest body) {
        if (body.credential() == null || body.credential().isBlank()) {
            return ResponseEntity.badRequest().body(new MensajeDTO("Token de Google no recibido."));
        }

        try {
            String encodedToken = URLEncoder.encode(body.credential(), StandardCharsets.UTF_8);
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create("https://oauth2.googleapis.com/tokeninfo?id_token=" + encodedToken))
                    .GET()
                    .build();

            HttpResponse<String> res = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MensajeDTO("No se pudo verificar la cuenta de Google."));
            }

            JsonNode info = mapper.readTree(res.body());
            String email = info.path("email").asText("");
            boolean emailVerified = "true".equalsIgnoreCase(info.path("email_verified").asText("false"));
            String aud = info.path("aud").asText("");

            if (email.isBlank() || !emailVerified) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MensajeDTO("El correo de Google no está verificado."));
            }

            if (googleClientId != null && !googleClientId.isBlank()
                    && !googleClientId.startsWith("TU_CLIENT_ID")
                    && !googleClientId.equals(aud)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MensajeDTO("Client ID de Google no coincide."));
            }

            String nombre = info.path("given_name").asText("Huésped");
            String apellidos = info.path("family_name").asText("Google");

            Usuario usuario = usuarioRepo.findByCorreoIgnoreCase(email).orElseGet(() -> {
                Usuario nuevo = new Usuario();
                nuevo.setRun("GOOGLE");
                nuevo.setNombre(nombre);
                nuevo.setApellidos(apellidos);
                nuevo.setCorreo(email);
                nuevo.setPassword(encoder.encode(UUID.randomUUID().toString()));
                nuevo.setRegion("Región Metropolitana de Santiago");
                nuevo.setComuna("San José de Maipo");
                nuevo.setDireccion("Registrado con Google");
                nuevo.setRol("CLIENTE");
                return usuarioRepo.save(nuevo);
            });

            String token = jwtUtil.generarToken(usuario.getCorreo(), usuario.getRol());
            usuario.setPassword(null);

            return ResponseEntity.ok(new LoginResponse(token, usuario));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MensajeDTO("Error al autenticar con Google: " + e.getMessage()));
        }
    }

    @PostMapping("/registro")
    public ResponseEntity<?> registro(@RequestBody Usuario nuevo) {
        if (usuarioRepo.existsByCorreoIgnoreCase(nuevo.getCorreo())) {
            return ResponseEntity.badRequest().body(new MensajeDTO("El correo ya está registrado."));
        }
        nuevo.setRol("CLIENTE");
        nuevo.setPassword(encoder.encode(nuevo.getPassword()));
        Usuario guardado = usuarioRepo.save(nuevo);
        guardado.setPassword(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }
}
