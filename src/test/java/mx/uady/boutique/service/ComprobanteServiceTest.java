package mx.uady.boutique.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import mx.uady.boutique.dao.PedidoDAO;
import mx.uady.boutique.model.DetallePedido;
import mx.uady.boutique.model.Pedido;
import mx.uady.boutique.model.Sucursal;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias del servicio de comprobantes.
 *
 * Verifica la generación de comprobantes en texto (RF-16): número de pedido
 * personal, ID global, renglones, total y los datos de la sucursal elegida
 * (dirección, enlace de Google Maps, horario y pagos). No usa la base de datos real.
 */
class ComprobanteServiceTest {

    private static DetallePedido detalle(String nombre, String talla, int cantidad, double precio) {
        DetallePedido d = new DetallePedido();
        d.setNombre(nombre);
        d.setTalla(talla);
        d.setCantidad(cantidad);
        d.setPrecioUnitario(precio);
        return d;
    }

    private static Sucursal fmat() {
        Sucursal s = new Sucursal(1, "FMAT");
        s.setCampus("Campus de Ciencias Exactas e Ingenierías");
        s.setDireccion("Facultad de Matemáticas, Anillo Periférico Norte");
        s.setUrlMapa("https://maps.app.goo.gl/tStfmBvd8eegBhac8");
        s.setHorario("Lunes a viernes de 9:00 a 17:00 horas");
        return s;
    }

    private static Pedido pedido(int id, int numero, String sucursal, double total, List<DetallePedido> detalles) {
        Pedido p = new Pedido();
        p.setIdPedido(id);
        p.setNumeroUsuario(numero);
        p.setCliente("Angel Daniel");
        p.setSucursal(sucursal);
        p.setFecha(Timestamp.valueOf(LocalDateTime.of(2026, 11, 12, 22, 10)));
        p.setTotal(total);
        p.setEstado("pendiente");
        p.setDetalles(detalles);
        return p;
    }

    /**
     * Tipo de caso: NORMAL.
     * Requisito: RF-16.
     *
     * Verifica que el comprobante muestre el número de pedido personal y el ID
     * global por separado, los renglones con y sin talla con dos decimales y el total.
     *
     * Resultado esperado: el texto contiene "Pedido No.: 3", "ID de pedido: 15",
     * los renglones formateados y "TOTAL: $280.00 MXN".
     */
    @Test
    void generaTextoConNumeroPersonalIdYRenglones() {
        Pedido p = pedido(15, 3, "FMAT", 280.0, List.of(
                detalle("Playera deportiva UADY", "S", 1, 220.0),
                detalle("Llavero escudo", "", 1, 60.0)));

        String texto = new ComprobanteService().generarTexto(p);

        assertTrue(texto.contains("Pedido No.:    3\n"));
        assertTrue(texto.contains("ID de pedido:  15\n"));
        assertTrue(texto.contains("Fecha:         12/11/2026 22:10\n"));
        assertTrue(texto.contains("Playera deportiva UADY (talla S)\n   1 x $220.00 = $220.00\n"));
        assertTrue(texto.contains("Llavero escudo\n   1 x $60.00 = $60.00\n"));
        assertFalse(texto.contains("Llavero escudo (talla"));
        assertTrue(texto.contains("TOTAL: $280.00 MXN\n"));
    }

    /**
     * Tipo de caso: NORMAL.
     * Requisito: RF-16.
     *
     * Verifica que el comprobante imprima la dirección, el enlace de Google Maps,
     * el horario y los pagos de la sucursal escogida.
     *
     * Resultado esperado: el texto contiene los datos de FMAT.
     */
    @Test
    void imprimeDireccionEnlaceYHorarioDeLaSucursalEscogida() {
        Pedido p = pedido(1, 1, "FMAT", 60.0, List.of(detalle("Llavero escudo", "", 1, 60.0)));
        p.setDatosSucursal(fmat());

        String texto = new ComprobanteService().generarTexto(p);

        assertTrue(texto.contains("Direccion:     Facultad de Matemáticas, Anillo Periférico Norte\n"));
        assertTrue(texto.contains("Ubicacion:     https://maps.app.goo.gl/tStfmBvd8eegBhac8\n"));
        assertTrue(texto.contains("Horario:       Lunes a viernes de 9:00 a 17:00 horas\n"));
        assertTrue(texto.contains("Pagos:         " + Sucursal.PAGOS_PREDETERMINADOS + "\n"));
    }

    /**
     * Tipo de caso: LÍMITE.
     * Requisito: RF-16.
     *
     * Verifica el comprobante sin renglones, con total 0.0 y sin datos de sucursal.
     *
     * Resultado esperado: muestra "TOTAL: $0.00 MXN" y no imprime la sección
     * de dirección.
     */
    @Test
    void generaTextoSinDetallesNiDatosDeSucursal() {
        Pedido p = pedido(1, 1, "Principal CDU", 0.0, List.of());

        String texto = new ComprobanteService().generarTexto(p);

        assertTrue(texto.contains("TOTAL: $0.00 MXN\n"));
        assertFalse(texto.contains("DONDE RECOGER Y PAGAR"));
        assertTrue(texto.contains("sucursal Principal CDU."));
    }

    /**
     * Tipo de caso: ERROR.
     * Requisito: RF-16.
     *
     * Verifica que no se genere comprobante de un pedido que no existe
     * o que no pertenece al usuario.
     *
     * Resultado esperado: devuelve null.
     */
    @Test
    void pedidoAjenoOInexistenteNoGeneraComprobante() throws Exception {
        PedidoDAO sinPedidos = new PedidoDAO() {
            @Override
            public Pedido buscarDeUsuario(int idPedido, int idUsuario) {
                return null;
            }
        };
        assertNull(new ComprobanteService(sinPedidos).generarDePedido(99, 1));
    }

    /**
     * Tipo de caso: LÍMITE.
     * Requisito: RF-16.
     *
     * Verifica que los montos siempre tengan dos decimales y punto decimal.
     *
     * Resultado esperado: 0 → "0.00", 1234.5 → "1234.50", 0.005 → "0.01".
     */
    @Test
    void formatearMontoUsaDosDecimalesYPunto() {
        assertEquals("0.00", ComprobanteService.formatearMonto(0));
        assertEquals("1234.50", ComprobanteService.formatearMonto(1234.5));
        assertEquals("0.01", ComprobanteService.formatearMonto(0.005));
    }
}
