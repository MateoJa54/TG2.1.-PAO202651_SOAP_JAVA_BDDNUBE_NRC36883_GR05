package ec.edu.monster.pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.datos.IAgenciaDAO;
import ec.edu.monster.modelos.AgenciaDTO;
import ec.edu.monster.modelos.RespuestaAgencias;
import ec.edu.monster.seguridad.TokenServicio;
import ec.edu.monster.servicios.ServicioAgencias;
import ec.edu.monster.utilidades.Codigos;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de la operacion {@code listarAgencias} (contrato v2.0, operacion 10).
 */
class ServicioAgenciasTest {

    private ServicioAgencias servicio;
    private TokenServicio tokens;
    private String token;

    @BeforeEach
    void preparar() {
        IAgenciaDAO agencias = () -> List.of(
                new AgenciaDTO("001", "Sipan", "Chiclayo", "Av. Balta 1456", null,
                        "Lunes a viernes 09:00-17:00", "Cajeros", new BigDecimal("-6.7714000"),
                        new BigDecimal("-79.8409000")),
                new AgenciaDTO("002", "Chan Chan", "Trujillo", "Jr. Independencia 456", null,
                        "Lunes a viernes 09:00-17:00", "Cajeros", new BigDecimal("-8.1116000"),
                        new BigDecimal("-79.0288000")));
        tokens = new TokenServicio(Duration.ofMinutes(30),
                Clock.fixed(Instant.parse("2026-12-07T15:00:00Z"), ZoneOffset.UTC));
        token = tokens.generarToken("0001");
        servicio = new ServicioAgencias(agencias, tokens);
    }

    @Test
    void listaLasAgenciasConSuUbicacion() {
        RespuestaAgencias respuesta = servicio.listarAgencias(token);
        assertEquals("OK", respuesta.getEstado());
        assertEquals("200", respuesta.getCodigo());
        assertEquals(Codigos.MENSAJE_AGENCIAS_OK, respuesta.getMensaje());
        assertEquals(2, respuesta.getAgencias().size());
        assertEquals("Sipan", respuesta.getAgencias().get(0).getNombre());
        assertEquals(new BigDecimal("-6.7714000"), respuesta.getAgencias().get(0).getLatitud());
    }

    @Test
    void sinTokenValidoNoDevuelveAgencias() {
        RespuestaAgencias respuesta = servicio.listarAgencias("token-falso");
        assertEquals("ERROR", respuesta.getEstado());
        assertEquals("AUTH-003", respuesta.getCodigo());
        assertTrue(respuesta.getAgencias() == null);
    }
}
