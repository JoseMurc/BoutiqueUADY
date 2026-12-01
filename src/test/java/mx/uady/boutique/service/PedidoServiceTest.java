package mx.uady.boutique.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import mx.uady.boutique.model.DetallePedido;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias del servicio de pedidos (confirmación de pedido).
 *
 * La confirmación completa necesita la transacción de MySQL; aquí se prueban
 * las reglas que se extrajeron de confirmarPedido al refactorizarlo:
 * el cálculo del total y el mensaje cuando no alcanzan las existencias.
 */
class PedidoServiceTest {

    private static DetallePedido detalle(String nombre, String talla, int cantidad, double precio) {
        DetallePedido d = new DetallePedido();
        d.setNombre(nombre);
        d.setTalla(talla);
        d.setCantidad(cantidad);
        d.setPrecioUnitario(precio);
        return d;
    }

    /**
     * Tipo de caso: NORMAL.
     * Requisito: confirmación de pedido.
     *
     * Verifica que el total sea la suma de cantidad × precio de cada renglón.
     *
     * Resultado esperado: 2 × 180 + 1 × 60 = 420.
     */
    @Test
    void calculaTotalSumandoCantidadPorPrecio() {
        double total = PedidoService.calcularTotal(List.of(
                detalle("Playera UADY clásica", "M", 2, 180.0),
                detalle("Llavero escudo", "", 1, 60.0)));
        assertEquals(420.0, total, 0.001);
    }

    /**
     * Tipo de caso: LÍMITE.
     * Requisito: confirmación de pedido.
     *
     * Verifica el total de una lista sin renglones.
     *
     * Resultado esperado: 0.
     */
    @Test
    void totalDeListaVaciaEsCero() {
        assertEquals(0.0, PedidoService.calcularTotal(List.of()), 0.001);
    }

    /**
     * Tipo de caso: ERROR.
     * Requisito: confirmación de pedido.
     *
     * Verifica el mensaje cuando no alcanzan las existencias de una prenda con talla.
     *
     * Resultado esperado: el mensaje nombra producto, talla, sucursal y disponibles.
     */
    @Test
    void mensajeSinExistenciasIncluyeTallaYSucursal() {
        String mensaje = PedidoService.mensajeSinExistencias(
                detalle("Playera UADY clásica", "M", 3, 180.0), "Principal CDU", 1);
        assertEquals("No hay existencias suficientes de Playera UADY clásica talla M "
                + "en la sucursal Principal CDU (disponibles: 1).", mensaje);
    }

    /**
     * Tipo de caso: LÍMITE Y ERROR.
     * Requisito: confirmación de pedido.
     *
     * Verifica el mensaje para un accesorio sin talla y con cero disponibles.
     *
     * Resultado esperado: el mensaje no menciona talla.
     */
    @Test
    void mensajeSinExistenciasDeAccesorioNoMencionaTalla() {
        String mensaje = PedidoService.mensajeSinExistencias(
                detalle("Termo institucional", "", 1, 260.0), "Sociales", 0);
        assertEquals("No hay existencias suficientes de Termo institucional "
                + "en la sucursal Sociales (disponibles: 0).", mensaje);
    }
}
