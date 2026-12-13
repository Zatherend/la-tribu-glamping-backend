package cl.duoc.latribuglamping.controller;

import cl.duoc.latribuglamping.model.Usuario;
import cl.duoc.latribuglamping.repository.UsuarioRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public UsuarioController(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    @GetMapping
    public List<Usuario> listar() {
        List<Usuario> lista = repo.findAll();
        lista.forEach(u -> u.setPassword(null));
        return lista;
    }

    @PostMapping
    public Usuario crear(@RequestBody Usuario u) {
        if (u.getPassword() == null || u.getPassword().isBlank()) {
            u.setPassword(encoder.encode("tribu123"));
        } else {
            u.setPassword(encoder.encode(u.getPassword()));
        }
        Usuario guardado = repo.save(u);
        guardado.setPassword(null);
        return guardado;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
