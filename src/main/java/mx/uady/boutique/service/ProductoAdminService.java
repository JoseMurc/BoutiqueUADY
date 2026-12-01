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

    public static final String MSG_DATOS_OBLIGATORIOS = "Nombre, precio mayor a cero y categoría son obligatorios.";

    private final ProductoAdminDAO productoDAO;
    private final InventarioAdminDAO inventarioDAO;

    public ProductoAdminService() {
        this(new ProductoAdminDAO(), new InventarioAdminDAO());
    }

    public ProductoAdminService(ProductoAdminDAO productoDAO, InventarioAdminDAO inventarioDAO) {
        this.productoDAO = productoDAO;
        this.inventarioDAO = inventarioDAO;
    }

    /** Nombre no vacío, precio mayor a cero y categoría elegida. */
    public static void validar(Producto producto) throws ValidacionException {
        if (producto.getNombre() == null || producto.getNombre().trim().isEmpty()
                || producto.getPrecio() <= 0 || producto.getIdCategoria() <= 0) {
            throw new ValidacionException(MSG_DATOS_OBLIGATORIOS);
        }
    }

    /**
     * Da de alta el producto con inventario SOLO en la sucursal del administrador.
     *
     * @param existenciasIniciales talla → existencias; con tallas usa XS a 2XL, sin tallas la clave ""
     * @return id del producto creado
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

    /** Modifica el producto si la sucursal lo ofrece; false si no está en la sucursal. */
    public boolean editar(Producto producto, int idSucursal) throws ValidacionException, SQLException {
        validar(producto);
        if (!inventarioDAO.productoEnSucursal(producto.getId(), idSucursal)) {
            return false;
        }
        productoDAO.actualizar(producto);
        return true;
    }

    /** Deja de ofrecer el producto en la sucursal; false si no estaba en ella. */
    public boolean darDeBaja(int idProducto, int idSucursal) throws SQLException {
        if (!inventarioDAO.productoEnSucursal(idProducto, idSucursal)) {
            return false;
        }
        inventarioDAO.quitarProductoDeSucursal(idProducto, idSucursal);
        return true;
    }

    /** Agrega a la sucursal un producto existente del catálogo con existencias en cero. */
    public void agregarExistente(int idProducto, int idSucursal, boolean conTallas) throws SQLException {
        inventarioDAO.crearFilasEnCero(idProducto, idSucursal, conTallas);
    }
}
