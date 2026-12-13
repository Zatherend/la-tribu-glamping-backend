package cl.duoc.latribuglamping.config;

import cl.duoc.latribuglamping.model.Experiencia;
import cl.duoc.latribuglamping.model.Usuario;
import cl.duoc.latribuglamping.repository.ExperienciaRepository;
import cl.duoc.latribuglamping.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepo;
    private final ExperienciaRepository experienciaRepo;
    private final PasswordEncoder encoder;

    public DataInitializer(UsuarioRepository usuarioRepo,
                           ExperienciaRepository experienciaRepo,
                           PasswordEncoder encoder) {
        this.usuarioRepo = usuarioRepo;
        this.experienciaRepo = experienciaRepo;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepo.count() == 0) {
            Usuario admin = new Usuario();
            admin.setRun("19011022K");
            admin.setNombre("Administración");
            admin.setApellidos("La Tribu Glamping");
            admin.setCorreo("admin@latribuglamping.cl");
            admin.setPassword(encoder.encode("TribuAdmin2026"));
            admin.setRegion("Región Metropolitana de Santiago");
            admin.setComuna("San José de Maipo");
            admin.setDireccion("Camino al Volcán, Cajón del Maipo");
            admin.setRol("ADMIN");

            Usuario vendedor = new Usuario();
            vendedor.setRun("184567892");
            vendedor.setNombre("Recepción");
            vendedor.setApellidos("La Tribu");
            vendedor.setCorreo("recepcion@latribuglamping.cl");
            vendedor.setPassword(encoder.encode("TribuStaff2026"));
            vendedor.setRegion("Región Metropolitana de Santiago");
            vendedor.setComuna("San José de Maipo");
            vendedor.setDireccion("Camino al Volcán, Cajón del Maipo");
            vendedor.setRol("VENDEDOR");

            usuarioRepo.saveAll(List.of(admin, vendedor));
        }

        if (experienciaRepo.count() == 0) {
            Experiencia e1 = new Experiencia();
            e1.setCodigo("GLAMP-01");
            e1.setNombre("Experiencia Natural");
            e1.setCategoria("Estadía Base");
            e1.setSubtitulo("Estadía glamping + Piscina + Áreas verdes");
            e1.setDescripcion("Disfruta de un espacio de descanso rodeado de naturaleza en el Cajón del Maipo, con acceso a piscina, terraza, fogón, reposeras y asadera. Tarifa diseñada para 2 personas.");
            e1.setPrecio(35000);
            e1.setCapacidadPersonas(2);
            e1.setStock(3);
            e1.setIncluyeTinaja(false);
            e1.setIncluyeDesayuno(false);
            e1.setImagen("https://images.unsplash.com/photo-1504280390367-361c6d9f38f4?auto=format&fit=crop&w=800&q=80");

            Experiencia e2 = new Experiencia();
            e2.setCodigo("GLAMP-02");
            e2.setNombre("Experiencia Relajo");
            e2.setCategoria("Estadía + Tinaja");
            e2.setSubtitulo("Estadía glamping + Piscina + Áreas verdes + Tinaja");
            e2.setDescripcion("Una experiencia de desconexión que incorpora el uso privado de tinaja de agua caliente al aire libre, ideal para relajarse en pareja bajo las estrellas. Tarifa para 2 personas.");
            e2.setPrecio(65000);
            e2.setCapacidadPersonas(2);
            e2.setStock(3);
            e2.setIncluyeTinaja(true);
            e2.setIncluyeDesayuno(false);
            e2.setImagen("https://images.unsplash.com/photo-1542718610-a1d656d1884c?auto=format&fit=crop&w=800&q=80");

            Experiencia e3 = new Experiencia();
            e3.setCodigo("GLAMP-03");
            e3.setNombre("Experiencia Completa");
            e3.setCategoria("Todo Incluido");
            e3.setSubtitulo("Estadía glamping + Piscina + Áreas verdes + Tinaja + Desayuno continental");
            e3.setDescripcion("La alternativa más completa para disfrutar de la montaña, refrescarse en la piscina, relajarse en la tinaja caliente y comenzar el día con un desayuno continental para 2 personas.");
            e3.setPrecio(80000);
            e3.setCapacidadPersonas(2);
            e3.setStock(3);
            e3.setIncluyeTinaja(true);
            e3.setIncluyeDesayuno(true);
            e3.setImagen("https://images.unsplash.com/photo-1537905569824-f89f14cceb68?auto=format&fit=crop&w=800&q=80");

            experienciaRepo.saveAll(List.of(e1, e2, e3));
        }
    }
}
