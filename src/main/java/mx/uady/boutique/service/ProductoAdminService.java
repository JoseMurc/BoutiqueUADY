package mx.uady.boutique.service;

import java.sql.SQLException;
import java.util.Map;
import mx.uady.boutique.dao.InventarioAdminDAO;
import mx.uady.boutique.dao.ProductoAdminDAO;
import mx.uady.boutique.exception.ValidacionException;
import mx.uady.boutique.model.Producto;

/**
 * Reglas del alta, edición y baja de productos del administrador de sucursal
 * (antes estaban mezcladas en AdminProductoServlet.doPost, refactorización 12).
 */
public class ProductoAdminService {

    /** Mensaje cuando falta el nombre, el precio no es positivo o no se eligió categoría. */
    public static final String MSG_DATOS_OBLIGATORIOS = "Nombre, precio mayor a cero y categoría son obligatorios.";

    private final ProductoAdminDAO productoDAO;
    private final InventarioAdminDAO inventarioDAO;

    /** Crea el servicio con los DAO reales, conectados a MySQL. */
    public ProductoAdminService() {
        this(new ProductoAdminDAO(), new InventarioAdminDAO());
    }

    /**
     * Crea el servicio con los DAO indicados (las pruebas usan unos en memoria).
     *
     * @param productoDAO   alta y edición de productos
     * @param inventarioDAO filas de inventario de la sucursal
     */
    public ProductoAdminService(ProductoAdminDAO productoDAO, InventarioAdminDAO inventarioDAO) {
        this.productoDAO = productoDAO;
        this.inventarioDAO = inventarioDAO;
    }

    /**
     * Revisa los datos obligatorios de un producto: nombre no vacío, precio mayor a cero
     * y categoría elegida.
     *
     * @param producto datos capturados en el formulario
     * @throws ValidacionException con {@link #MSG_DATOS_OBLIGATORIOS} si falta alguno
     */
    public static void validar(Producto producto) throws ValidacionException {
        if (producto.getNombre() == null || producto.getNombre().trim().isEmpty()
                || producto.getPrecio() <= 0 || producto.getIdCategoria() <= 0) {
            throw new ValidacionException(MSG_DATOS_OBLIGATORIOS);
        }
    }

    /**
     * Da de alta el producto con inventario SOLO en la sucursal del administrador.
     *
     * @param producto             datos del producto
     * @param idSucursal           sucursal del administrador
     * @param conTallas            {@code true} si es ropa con tallas XS a 2XL
     * @param existenciasIniciales talla → existencias; con tallas usa XS a 2XL, sin tallas la clave ""
     * @return id del producto creado
     * @throws ValidacionException si faltan datos obligatorios
     * @throws SQLException        si falla la base de datos
     */
    public int crear(Producto producto, int idSucursal, boolean conTallas, Map<String, Integer> existenciasIniciales)
            throws ValidacionException, SQLException {
        validar(producto);
        int id = productoDAO.crear(producto);
        for (String talla : conTallas ? InventarioAdminDAO.TALLAS : new String[]{""}) {
            inventarioDAO.guardarFila(id, idSucursal, talla, existenciasIniciales.getOrDefault(talla, 0));
        }
        return id;
    }

    /**
     * Modifica el producto solo si la sucursal del administrador lo ofrece.
     *
     * @param producto   producto con su id y los datos nuevos
     * @param idSucursal sucursal del administrador
     * @return {@code false} si el producto no está en esa sucursal (no se modifica)
     * @throws ValidacionException si faltan datos obligatorios
     * @throws SQLException        si falla la base de datos
     */
    public boolean editar(Producto producto, int idSucursal) throws ValidacionException, SQLException {
        validar(producto);
        if (!inventarioDAO.productoEnSucursal(producto.getId(), idSucursal)) {
            return false;
        }
        productoDAO.actualizar(producto);
        return true;
    }

    /**
     * Deja de ofrecer el producto en la sucursal; las demás sucursales lo conservan.
     *
     * @param idProducto producto a quitar
     * @param idSucursal sucursal del administrador
     * @return {@code false} si el producto no estaba en esa sucursal
     * @throws SQLException si falla la base de datos
     */
    public boolean darDeBaja(int idProducto, int idSucursal) throws SQLException {
        if (!inventarioDAO.productoEnSucursal(idProducto, idSucursal)) {
            return false;
        }
        inventarioDAO.quitarProductoDeSucursal(idProducto, idSucursal);
        return true;
    }

    /**
     * Agrega a la sucursal un producto existente del catálogo con existencias en cero.
     *
     * @param idProducto producto del catálogo
     * @param idSucursal sucursal del administrador
     * @param conTallas  {@code true} crea las tallas XS a 2XL; {@code false}, una sola fila sin talla
     * @throws SQLException si falla la base de datos
     */
    public void agregarExistente(int idProducto, int idSucursal, boolean conTallas) throws SQLException {
        inventarioDAO.crearFilasEnCero(idProducto, idSucursal, conTallas);
    }
}
