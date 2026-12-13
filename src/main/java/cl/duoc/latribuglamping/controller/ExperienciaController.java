package cl.duoc.latribuglamping.controller;

import cl.duoc.latribuglamping.model.Experiencia;
import cl.duoc.latribuglamping.repository.ExperienciaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/experiencias")
public class ExperienciaController {

    private final ExperienciaRepository repo;

    public ExperienciaController(ExperienciaRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Experiencia> listar() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Experiencia> obtener(@PathVariable Long id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Experiencia crear(@RequestBody Experiencia exp) {
        return repo.save(exp);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Experiencia> actualizar(@PathVariable Long id, @RequestBody Experiencia datos) {
        return repo.findById(id).map(exp -> {
            exp.setNombre(datos.getNombre());
            exp.setSubtitulo(datos.getSubtitulo());
            exp.setDescripcion(datos.getDescripcion());
            exp.setPrecio(datos.getPrecio());
            exp.setStock(datos.getStock());
            exp.setIncluyeTinaja(datos.getIncluyeTinaja());
            exp.setIncluyeDesayuno(datos.getIncluyeDesayuno());
            return ResponseEntity.ok(repo.save(exp));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
