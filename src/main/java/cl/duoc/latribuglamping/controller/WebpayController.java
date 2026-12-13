package cl.duoc.latribuglamping.controller;

import cl.duoc.latribuglamping.model.Experiencia;
import cl.duoc.latribuglamping.model.Reserva;
import cl.duoc.latribuglamping.repository.ExperienciaRepository;
import cl.duoc.latribuglamping.repository.ReservaRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/webpay")
public class WebpayController {

    public record IniciarWebpayRequest(Reserva reserva, String returnUrl) {}
    public record ConfirmarWebpayRequest(String tokenWs, String tbkToken) {}
    public record MensajeDTO(String mensaje) {}

    @Value("${webpay.ambiente}")
    private String ambiente;

    @Value("${webpay.commerce.code}")
    private String commerceCode;

    @Value("${webpay.api.key}")
    private String apiKey;

    private final ReservaRepository reservaRepo;
    private final ExperienciaRepository experienciaRepo;
    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public WebpayController(ReservaRepository reservaRepo, ExperienciaRepository experienciaRepo) {
        this.reservaRepo = reservaRepo;
        this.experienciaRepo = experienciaRepo;
    }

    private String getBaseUrl() {
        if ("PRODUCCION".equalsIgnoreCase(ambiente)) {
            return "https://webpay3g.transbank.cl/rswebpaytransaction/api/webpay/v1.2/transactions";
        }
        return "https://webpay3gint.transbank.cl/rswebpaytransaction/api/webpay/v1.2/transactions";
    }

    @PostMapping("/iniciar")
    public ResponseEntity<?> iniciarTransaccion(@RequestBody IniciarWebpayRequest req) {
        Reserva nueva = req.reserva();
        if (nueva == null || nueva.getCheckIn() == null || nueva.getCheckOut() == null ||
                !nueva.getCheckOut().isAfter(nueva.getCheckIn())) {
            return ResponseEntity.badRequest()
                    .body(new MensajeDTO("Las fechas de Check-in y Check-out no son válidas."));
        }

        Experiencia exp = experienciaRepo.findById(nueva.getExperienciaId()).orElse(null);
        int stockCarpas = (exp != null && exp.getStock() != null) ? exp.getStock() : 3;

        List<Reserva> traslapes = reservaRepo.findByEstadoAndCheckInLessThanAndCheckOutGreaterThan(
                "PAGADA", nueva.getCheckOut(), nueva.getCheckIn());

        if (traslapes.size() >= stockCarpas) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new MensajeDTO("Lo sentimos, ya no quedan carpas disponibles para esas fechas."));
        }

        long noches = ChronoUnit.DAYS.between(nueva.getCheckIn(), nueva.getCheckOut());
        nueva.setNoches((int) noches);
        if (exp != null) {
            nueva.setNombreExperiencia(exp.getNombre());
            nueva.setPrecioNoche(exp.getPrecio());
            nueva.setTotal((int) (exp.getPrecio() * noches));
        }

        String codigoOrden = "RES-" + (System.currentTimeMillis() % 1000000);
        nueva.setCodigoReserva(codigoOrden);
        nueva.setMetodoPago("WEBPAY");
        nueva.setEstado("PENDIENTE_PAGO");
        Reserva guardada = reservaRepo.save(nueva);

        try {
            String payloadTransbank = mapper.writeValueAsString(Map.of(
                    "buy_order", codigoOrden,
                    "session_id", "SES-" + guardada.getId(),
                    "amount", guardada.getTotal(),
                    "return_url", req.returnUrl()
            ));

            HttpRequest httpReq = HttpRequest.newBuilder()
                    .uri(URI.create(getBaseUrl()))
                    .header("Tbk-Api-Key-Id", commerceCode)
                    .header("Tbk-Api-Key-Secret", apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payloadTransbank))
                    .build();

            HttpResponse<String> httpRes = httpClient.send(httpReq, HttpResponse.BodyHandlers.ofString());
            JsonNode json = mapper.readTree(httpRes.body());

            if (httpRes.statusCode() >= 200 && httpRes.statusCode() < 300 && json.has("token")) {
                String token = json.get("token").asText();
                String url = json.get("url").asText();
                guardada.setTokenWebpay(token);
                reservaRepo.save(guardada);

                return ResponseEntity.ok(Map.of(
                        "token", token,
                        "url", url,
                        "codigoReserva", codigoOrden
                ));
            } else {
                guardada.setEstado("RECHAZADA");
                reservaRepo.save(guardada);
                return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                        .body(new MensajeDTO("Error al conectar con Transbank Webpay: " + httpRes.body()));
            }
        } catch (Exception e) {
            guardada.setEstado("RECHAZADA");
            reservaRepo.save(guardada);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MensajeDTO("Error de comunicación con Webpay: " + e.getMessage()));
        }
    }

    @PostMapping("/confirmar")
    public ResponseEntity<?> confirmarTransaccion(@RequestBody ConfirmarWebpayRequest req) {
        if (req.tbkToken() != null && !req.tbkToken().isBlank()) {
            var optAnulada = reservaRepo.findByTokenWebpay(req.tbkToken());
            if (optAnulada.isPresent()) {
                Reserva r = optAnulada.get();
                r.setEstado("RECHAZADA");
                reservaRepo.save(r);
                return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body(r);
            }
            return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED)
                    .body(new MensajeDTO("Pago anulado por el usuario en Webpay."));
        }

        if (req.tokenWs() == null || req.tokenWs().isBlank()) {
            return ResponseEntity.badRequest().body(new MensajeDTO("Token Webpay no recibido."));
        }

        var optReserva = reservaRepo.findByTokenWebpay(req.tokenWs());
        if (optReserva.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new MensajeDTO("Reserva asociada al token no encontrada."));
        }

        Reserva reserva = optReserva.get();
        if ("PAGADA".equals(reserva.getEstado())) {
            return ResponseEntity.ok(reserva);
        }

        try {
            HttpRequest httpReq = HttpRequest.newBuilder()
                    .uri(URI.create(getBaseUrl() + "/" + req.tokenWs()))
                    .header("Tbk-Api-Key-Id", commerceCode)
                    .header("Tbk-Api-Key-Secret", apiKey)
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> httpRes = httpClient.send(httpReq, HttpResponse.BodyHandlers.ofString());
            JsonNode json = mapper.readTree(httpRes.body());

            int responseCode = json.path("response_code").asInt(-1);
            String status = json.path("status").asText("");

            if (httpRes.statusCode() == 200 && responseCode == 0 && "AUTHORIZED".equalsIgnoreCase(status)) {
                reserva.setEstado("PAGADA");
                reserva.setCodigoAutorizacion(json.path("authorization_code").asText(""));
                reserva.setTipoPagoWebpay(json.path("payment_type_code").asText(""));
                reserva.setUltimosDigitosTarjeta(json.path("card_detail").path("card_number").asText(""));
                reservaRepo.save(reserva);
                return ResponseEntity.ok(reserva);
            } else {
                reserva.setEstado("RECHAZADA");
                reservaRepo.save(reserva);
                return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body(reserva);
            }
        } catch (Exception e) {
            reserva.setEstado("RECHAZADA");
            reservaRepo.save(reserva);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(reserva);
        }
    }
}
