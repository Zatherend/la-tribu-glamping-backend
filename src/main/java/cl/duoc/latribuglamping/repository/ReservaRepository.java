package cl.duoc.latribuglamping.repository;

import cl.duoc.latribuglamping.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    List<Reserva> findByEstado(String estado);
    List<Reserva> findByClienteCorreoIgnoreCaseOrderByIdDesc(String correo);
    List<Reserva> findByEstadoAndCheckInLessThanAndCheckOutGreaterThan(
            String estado, LocalDate checkOut, LocalDate checkIn);
    Optional<Reserva> findByTokenWebpay(String tokenWebpay);
}
