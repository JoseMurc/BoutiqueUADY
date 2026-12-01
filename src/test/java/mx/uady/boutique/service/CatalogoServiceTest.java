package mx.uady.boutique.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import mx.uady.boutique.dao.InventarioDAO;
import mx.uady.boutique.dao.ProductoDAO;
import mx.uady.boutique.model.Disponibilidad;
import mx.uady.boutique.model.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias del servicio de catálogo.
 *
 * Verifica el filtrado por sucursal y talla (RF-06, RF-07)
 * y la consulta de detalle (RF-09).
 *
 * Usa DAO en memoria (inyectados por el constructor de CatalogoService),
 * así que no necesita MySQL y el resultado no depende de los datos de la base.
 * Datos de prueba:
 *   Playera (id 1): FMAT talla M = 5, FMAT talla L = 0, Sociales talla M = 2
 *   Gorra   (id 2): FMAT sin talla = 0 (agotada)
 */
class CatalogoServiceTest {

    private static final int FMAT = 1;
    private static final int SOCIALES = 3;

    /** DAO de productos en memoria. */
    private static class ProductoDAOEnMemoria extends ProductoDAO {
        final List<Producto> productos = new ArrayList<>();

        @Override
        public List<Producto> listarActivos() {
            return productos;
        }

        @Override
        public Producto buscarPorId(int id) {
            return productos.stream().filter(p -> p.getId() == id).findFirst().orElse(null);
        }
    }

    /** DAO de inventario en memoria. */
    private static class InventarioDAOEnMemoria extends InventarioDAO {
        final List<Disponibilidad> filas = new ArrayList<>();

        @Override
        public List<Disponibilidad> listarTodas() {
            return filas;
        }

        @Override
        public List<Disponibilidad> listarPorProducto(int idProducto) {
            List<Disponibilidad> r = new ArrayList<>();
            for (Disponibilidad d : filas) {
                if (d.getIdProducto() == idProducto) {
                    r.add(d);
                }
            }
            return r;
        }
    }

    private CatalogoService servicio;

    /** Crea DAO y servicio nuevos antes de cada prueba para que sean independientes. */
    @BeforeEach
    void preparar() {
        ProductoDAOEnMemoria productos = new ProductoDAOEnMemoria();
        productos.productos.add(producto(1, "Playera"));
        productos.productos.add(producto(2, "Gorra"));
        InventarioDAOEnMemoria inventario = new InventarioDAOEnMemoria();
        inventario.filas.add(new Disponibilidad(1, FMAT, "FMAT", "M", 5));
        inventario.filas.add(new Disponibilidad(1, FMAT, "FMAT", "L", 0));
        inventario.filas.add(new Disponibilidad(1, SOCIALES, "Sociales", "M", 2));
        inventario.filas.add(new Disponibilidad(2, FMAT, "FMAT", "", 0));
        servicio = new CatalogoService(productos, inventario);
    }

    private static Producto producto(int id, String nombre) {
        Producto p = new Producto();
        p.setId(id);
        p.setNombre(nombre);
        return p;
    }

    /**
     * Tipo de caso: LÍMITE.
     * Requisitos: RF-06 y RF-07.
     *
     * Verifica que sin filtros se muestren todos los productos con toda su
     * disponibilidad, incluso la agotada (para saber en qué sucursal existe).
     *
     * Resultado esperado: 2 productos; la playera con sus 3 filas y la gorra con 1.
     */
    @Test
    void sinFiltrosDevuelveTodoInclusoAgotado() throws Exception {
        List<Producto> r = servicio.filtrar("", "");

        assertEquals(2, r.size());
        assertEquals(3, r.get(0).getDisponibilidad().size());
        assertEquals(1, r.get(1).getDisponibilidad().size());
    }

    /**
     * Tipo de caso: NORMAL.
     * Requisito: RF-06.
     *
     * Verifica que al filtrar por sucursal solo queden las filas de esa
     * sucursal con existencias mayores a cero.
     *
     * Resultado esperado: solo la playera, con su talla M de FMAT
     * (la talla L agotada y la gorra agotada no aparecen).
     */
    @Test
    void filtroPorSucursalSoloMuestraExistenciasDeEsaSucursal() throws Exception {
        List<Producto> r = servicio.filtrar(String.valueOf(FMAT), null);

        assertEquals(1, r.size());
        assertEquals("Playera", r.get(0).getNombre());
        assertEquals(1, r.get(0).getDisponibilidad().size());
        assertEquals("M", r.get(0).getDisponibilidad().get(0).getTalla());
        assertEquals(FMAT, r.get(0).getDisponibilidad().get(0).getIdSucursal());
    }

    /**
     * Tipo de caso: NORMAL.
     * Requisito: RF-07.
     *
     * Verifica que al filtrar solo por talla aparezcan las sucursales
     * que tienen existencias de esa talla.
     *
     * Resultado esperado: la playera con 2 filas de talla M (FMAT y Sociales).
     */
    @Test
    void filtroPorTallaIncluyeTodasLasSucursalesConExistencias() throws Exception {
        List<Producto> r = servicio.filtrar(null, "M");

        assertEquals(1, r.size());
        assertEquals(2, r.get(0).getDisponibilidad().size());
        assertTrue(r.get(0).getDisponibilidad().stream().allMatch(d -> "M".equals(d.getTalla())));
    }

    /**
     * Tipo de caso: LÍMITE Y ERROR.
     * Requisitos: RF-06 y RF-07.
     *
     * Verifica que una talla agotada en la sucursal pedida no muestre productos.
     *
     * Resultado esperado: lista vacía (FMAT talla L tiene 0 existencias).
     */
    @Test
    void tallaAgotadaEnLaSucursalNoDevuelveProductos() throws Exception {
        assertTrue(servicio.filtrar(String.valueOf(FMAT), "L").isEmpty());
    }

    /**
     * Tipo de caso: NORMAL.
     * Requisito: RF-09.
     *
     * Verifica que el detalle de un producto existente traiga toda su
     * disponibilidad (también la agotada).
     *
     * Resultado esperado: la playera con sus 3 filas de inventario.
     */
    @Test
    void detalleDeProductoExistenteIncluyeSuDisponibilidad() throws Exception {
        Producto p = servicio.detalle(1);

        assertNotNull(p);
        assertEquals("Playera", p.getNombre());
        assertEquals(3, p.getDisponibilidad().size());
    }

    /**
     * Tipo de caso: ERROR.
     * Requisito: RF-09.
     *
     * Verifica que detalle devuelva null cuando el identificador
     * del producto no existe.
     *
     * Resultado esperado: devuelve null.
     */
    @Test
    void detalleDeProductoInexistenteDevuelveNull() throws Exception {
        assertNull(servicio.detalle(999999));
    }
}
