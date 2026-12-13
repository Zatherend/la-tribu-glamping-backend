package cl.duoc.latribuglamping.controller;

import cl.duoc.latribuglamping.model.Experiencia;
import cl.duoc.latribuglamping.model.Reserva;
import cl.duoc.latribuglamping.repository.ExperienciaRepository;
import cl.duoc.latribuglamping.repository.ReservaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.temporal.ChronoUnit;
import java.util.List;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    public record FechaOcupadaDTO(String checkIn, String checkOut, String nombreExperiencia) {}
    public record MensajeDTO(String mensaje) {}

    private final ReservaRepository reservaRepo;
    private final ExperienciaRepository experienciaRepo;

    public ReservaController(ReservaRepository reservaRepo, ExperienciaRepository experienciaRepo) {
        this.reservaRepo = reservaRepo;
        this.experienciaRepo = experienciaRepo;
    }

    @GetMapping("/ocupadas")
    public List<FechaOcupadaDTO> listarFechasOcupadas() {
        return reservaRepo.findByEstado("PAGADA").stream()
                .map(r -> new FechaOcupadaDTO(
                        r.getCheckIn().toString(),
                        r.getCheckOut().toString(),
                        r.getNombreExperiencia()
                ))
                .toList();
    }

    @GetMapping
    public List<Reserva> listarTodas() {
        return reservaRepo.findAll();
    }

    @GetMapping("/cliente/{correo}")
    public List<Reserva> listarPorCliente(@PathVariable String correo) {
        return reservaRepo.findByClienteCorreoIgnoreCaseOrderByIdDesc(correo);
    }

    @PostMapping
    public ResponseEntity<?> crearReserva(@RequestBody Reserva nueva) {
        if (nueva.getCheckIn() == null || nueva.getCheckOut() == null ||
                !nueva.getCheckOut().isAfter(nueva.getCheckIn())) {
            return ResponseEntity.badRequest()
                    .body(new MensajeDTO("El Check-out debe ser posterior al Check-in"));
        }

        Experiencia exp = experienciaRepo.findById(nueva.getExperienciaId()).orElse(null);
        int stockCarpas = (exp != null && exp.getStock() != null) ? exp.getStock() : 3;

        List<Reserva> traslapes = reservaRepo.findByEstadoAndCheckInLessThanAndCheckOutGreaterThan(
                "PAGADA", nueva.getCheckOut(), nueva.getCheckIn());

        if (traslapes.size() >= stockCarpas) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new MensajeDTO("No quedan carpas glamping disponibles para esas fechas"));
        }

        long noches = ChronoUnit.DAYS.between(nueva.getCheckIn(), nueva.getCheckOut());
        nueva.setNoches((int) noches);
        if (exp != null) {
            nueva.setNombreExperiencia(exp.getNombre());
            nueva.setPrecioNoche(exp.getPrecio());
            nueva.setTotal((int) (exp.getPrecio() * noches));
        }
        if (nueva.getCodigoReserva() == null || nueva.getCodigoReserva().isBlank()) {
            nueva.setCodigoReserva("RES-" + (System.currentTimeMillis() % 1000000));
        }
        nueva.setEstado("PAGADA");

        return ResponseEntity.status(HttpStatus.CREATED).body(reservaRepo.save(nueva));
    }

    @PutMapping("/{id}/cancelar")
    public ResponseEntity<Reserva> cancelarReserva(@PathVariable Long id) {
        return reservaRepo.findById(id).map(r -> {
            r.setEstado("CANCELADA");
            return ResponseEntity.ok(reservaRepo.save(r));
        }).orElse(ResponseEntity.notFound().build());
    }
}
