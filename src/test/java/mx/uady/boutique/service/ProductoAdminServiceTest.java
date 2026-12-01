package mx.uady.boutique.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import mx.uady.boutique.dao.InventarioAdminDAO;
import mx.uady.boutique.dao.ProductoAdminDAO;
import mx.uady.boutique.exception.ValidacionException;
import mx.uady.boutique.model.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias del servicio de productos del administrador de sucursal (módulo de administración).
 *
 * Usa DAO en memoria para comprobar que el alta solo crea inventario en la
 * sucursal del administrador y que no puede modificar productos de otra sucursal.
 */
class ProductoAdminServiceTest {

    private static final int MI_SUCURSAL = 1;
    private static final int OTRA_SUCURSAL = 2;

    /** Registra los productos creados y actualizados. */
    private static class ProductoAdminDAOEnMemoria extends ProductoAdminDAO {
        final List<Producto> creados = new ArrayList<>();
        final List<Producto> actualizados = new ArrayList<>();

        @Override
        public int crear(Producto producto) {
            creados.add(producto);
            return 100 + creados.size();
        }

        @Override
        public void actualizar(Producto producto) {
            actualizados.add(producto);
        }
    }

    /** Inventario como lista de "idProducto/idSucursal/talla=existencias". */
    private static class InventarioAdminDAOEnMemoria extends InventarioAdminDAO {
        final List<String> filas = new ArrayList<>();

        @Override
        public void guardarFila(int idProducto, int idSucursal, String talla, int existencias) {
            filas.add(idProducto + "/" + idSucursal + "/" + talla + "=" + existencias);
        }

        @Override
        public boolean productoEnSucursal(int idProducto, int idSucursal) {
            return filas.stream().anyMatch(f -> f.startsWith(idProducto + "/" + idSucursal + "/"));
        }
    }

    private ProductoAdminDAOEnMemoria productos;
    private InventarioAdminDAOEnMemoria inventario;
    private ProductoAdminService servicio;

    @BeforeEach
    void preparar() {
        productos = new ProductoAdminDAOEnMemoria();
        inventario = new InventarioAdminDAOEnMemoria();
        servicio = new ProductoAdminService(productos, inventario);
    }

    private static Producto producto(String nombre, double precio, int idCategoria) {
        Producto p = new Producto();
        p.setNombre(nombre);
        p.setPrecio(precio);
        p.setIdCategoria(idCategoria);
        return p;
    }

    /**
     * Tipo de caso: ERROR.
     * Requisito: productos de la sucursal (módulo de administración).
     *
     * Verifica que se rechacen nombre vacío, precio cero y categoría sin elegir.
     *
     * Resultado esperado: ValidacionException con MSG_DATOS_OBLIGATORIOS en los tres casos.
     */
    @Test
    void validarRechazaDatosObligatoriosFaltantes() {
        for (Producto p : List.of(producto("  ", 100, 1), producto("Gorra", 0, 1), producto("Gorra", 100, 0))) {
            ValidacionException e = assertThrows(ValidacionException.class, () -> ProductoAdminService.validar(p));
            assertEquals(ProductoAdminService.MSG_DATOS_OBLIGATORIOS, e.getMessage());
        }
    }

    /**
     * Tipo de caso: LÍMITE.
     * Requisito: productos de la sucursal (módulo de administración).
     *
     * Verifica que un precio mínimo positivo (0.01) sea aceptado.
     *
     * Resultado esperado: no se lanza excepción.
     */
    @Test
    void validarAceptaPrecioMinimoPositivo() throws Exception {
        ProductoAdminService.validar(producto("Llavero", 0.01, 4));
    }

    /**
     * Tipo de caso: NORMAL.
     * Requisito: productos de la sucursal (módulo de administración).
     *
     * Verifica que el alta de una prenda con tallas cree las 6 tallas
     * (XS a 2XL) solo en la sucursal del administrador, con sus existencias iniciales.
     *
     * Resultado esperado: 6 filas, todas de MI_SUCURSAL; la talla M con 4 piezas.
     */
    @Test
    void crearConTallasSoloCreaInventarioEnSuSucursal() throws Exception {
        int id = servicio.crear(producto("Polo", 250, 1), MI_SUCURSAL, true, Map.of("M", 4));

        assertEquals(1, productos.creados.size());
        assertEquals(6, inventario.filas.size());
        assertTrue(inventario.filas.stream().allMatch(f -> f.startsWith(id + "/" + MI_SUCURSAL + "/")));
        assertTrue(inventario.filas.contains(id + "/" + MI_SUCURSAL + "/M=4"));
        assertTrue(inventario.filas.contains(id + "/" + MI_SUCURSAL + "/XS=0"));
    }

    /**
     * Tipo de caso: ERROR.
     * Requisito: productos de la sucursal (módulo de administración).
     *
     * Verifica que un producto inválido no llegue a guardarse.
     *
     * Resultado esperado: ValidacionException y ninguna fila creada.
     */
    @Test
    void crearProductoInvalidoNoGuardaNada() {
        assertThrows(ValidacionException.class,
                () -> servicio.crear(producto("", 250, 1), MI_SUCURSAL, false, Map.of()));
        assertTrue(productos.creados.isEmpty());
        assertTrue(inventario.filas.isEmpty());
    }

    /**
     * Tipo de caso: ERROR.
     * Requisito: productos de la sucursal (módulo de administración).
     *
     * Verifica que el administrador no pueda modificar un producto
     * que solo existe en otra sucursal.
     *
     * Resultado esperado: editar devuelve false y no se actualiza nada.
     */
    @Test
    void noEditaProductoDeOtraSucursal() throws Exception {
        inventario.guardarFila(7, OTRA_SUCURSAL, "", 3);
        Producto p = producto("Taza", 120, 4);
        p.setId(7);

        assertFalse(servicio.editar(p, MI_SUCURSAL));
        assertTrue(productos.actualizados.isEmpty());
    }
}
