package mx.uady.boutique.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import mx.uady.boutique.dao.CategoriaDAO;
import mx.uady.boutique.dao.InventarioAdminDAO;
import mx.uady.boutique.dao.ProductoAdminDAO;
import mx.uady.boutique.exception.ValidacionException;
import mx.uady.boutique.model.Producto;
import mx.uady.boutique.service.ProductoAdminService;
import mx.uady.boutique.util.JsonUtil;

/**
 * Solo administrador de sucursal (RF-09): productos DE SU SUCURSAL.
 * GET  : {sucursal, categorias, productos (con existencias aquí), otros (del catálogo, no en la sucursal)}
 * POST : formulario multipart con accion = crear | editar | baja | alta_existente
 *        (crear/editar aceptan el archivo "archivo" para la imagen)
 */
@WebServlet("/api/admin/productos")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024)
public class AdminProductoServlet extends AdminServletBase {

    private static final long serialVersionUID = 1L;
    private static final String MSG_OTRA_SUCURSAL = "Ese producto no está en tu sucursal.";
    private static final String MSG_IMAGEN_GRANDE = "La imagen no debe pesar más de 5 MB.";
    private final ProductoAdminDAO dao = new ProductoAdminDAO();
    private final ProductoAdminService servicio = new ProductoAdminService();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    /**
     * Devuelve las categorías, los productos de la sucursal con sus existencias y los productos
     * del catálogo que la sucursal todavía no ofrece.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!exigirSucursal(request, response)) {
            return;
        }
        int idSuc = AdminSesion.sucursal(request);
        try {
            Map<String, Object> m = mapa();
            m.put("sucursal", AdminSesion.sucursalNombre(request));
            m.put("categorias", categoriaDAO.listar());
            m.put("productos", dao.productosDeSucursal(idSuc));
            m.put("otros", dao.productosFueraDeSucursal(idSuc));
            JsonUtil.enviar(response, HttpServletResponse.SC_OK, m);
        } catch (SQLException e) {
            log("Error al leer productos de la sucursal", e);
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "No se pudieron cargar los productos.");
        }
    }

    /**
     * Atiende el formulario de productos según {@code accion}: {@code crear}, {@code editar},
     * {@code baja} o {@code alta_existente}. Responde 400 si faltan datos, la imagen no es
     * JPG, PNG o WEBP o pesa más de 5 MB, y 403 si el producto no está en la sucursal del administrador.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!exigirSucursal(request, response)) {
            return;
        }
        request.setCharacterEncoding("UTF-8");
        // Si la imagen rebasa el límite de @MultipartConfig, Tomcat descarta todo el formulario
        // y getParts() lanza IllegalStateException: se avisa el motivo real en lugar de "Acción no válida."
        try {
            request.getParts();
        } catch (IllegalStateException e) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, MSG_IMAGEN_GRANDE);
            return;
        }
        String accion = param(request, "accion");
        try {
            if ("crear".equals(accion) || "editar".equals(accion)) {
                guardar(request, response, "crear".equals(accion));
            } else if ("baja".equals(accion)) {
                darDeBaja(request, response);
            } else if ("alta_existente".equals(accion)) {
                servicio.agregarExistente((int) numero(param(request, "id")), AdminSesion.sucursal(request),
                        "1".equals(param(request, "conTallas")));
                ok(response, "Producto agregado a tu sucursal. Captura sus existencias en Inventario.");
            } else {
                error(response, HttpServletResponse.SC_BAD_REQUEST, "Acción no válida.");
            }
        } catch (ValidacionException e) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (SQLException e) {
            log("Error al guardar producto", e);
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "No se pudo guardar el producto.");
        }
    }

    /** Alta o edición: valida, guarda la imagen subida (si hay) y delega al servicio. */
    private void guardar(HttpServletRequest request, HttpServletResponse response, boolean esNuevo)
            throws IOException, ServletException, ValidacionException, SQLException {
        int idSuc = AdminSesion.sucursal(request);
        Producto producto = leerProducto(request);
        ProductoAdminService.validar(producto);
        String subida = guardarImagen(request);
        if (subida == null) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, "La imagen debe ser JPG, PNG o WEBP.");
            return;
        }
        if (!subida.isEmpty()) {
            producto.setImagen(subida);
        }
        if (esNuevo) {
            boolean conTallas = "1".equals(param(request, "conTallas"));
            servicio.crear(producto, idSuc, conTallas, existenciasIniciales(request, conTallas));
            ok(response, "Producto \"" + producto.getNombre() + "\" dado de alta en " + AdminSesion.sucursalNombre(request) + ".");
        } else if (servicio.editar(producto, idSuc)) {
            ok(response, "Producto modificado.");
        } else {
            error(response, HttpServletResponse.SC_FORBIDDEN, MSG_OTRA_SUCURSAL);
        }
    }

    private void darDeBaja(HttpServletRequest request, HttpServletResponse response) throws IOException, SQLException {
        if (servicio.darDeBaja((int) numero(param(request, "id")), AdminSesion.sucursal(request))) {
            ok(response, "Producto dado de baja en " + AdminSesion.sucursalNombre(request)
                    + ". Ya no se ofrece en esta sucursal.");
        } else {
            error(response, HttpServletResponse.SC_FORBIDDEN, MSG_OTRA_SUCURSAL);
        }
    }

    /** Campos del formulario de producto. */
    private static Producto leerProducto(HttpServletRequest request) {
        Producto producto = new Producto();
        producto.setId((int) numero(param(request, "id")));
        producto.setNombre(param(request, "nombre"));
        producto.setDescripcion(param(request, "descripcion"));
        producto.setPrecio(numero(param(request, "precio")));
        producto.setIdCategoria((int) numero(param(request, "idCategoria")));
        producto.setImagen(param(request, "imagen"));
        return producto;
    }

    /** Existencias iniciales capturadas en el alta: inicial_XS ... inicial_2XL, o inicialUnica. */
    private static Map<String, Integer> existenciasIniciales(HttpServletRequest request, boolean conTallas) {
        Map<String, Integer> iniciales = new HashMap<>();
        if (conTallas) {
            for (String talla : InventarioAdminDAO.TALLAS) {
                iniciales.put(talla, (int) numero(param(request, "inicial_" + talla)));
            }
        } else {
            iniciales.put("", (int) numero(param(request, "inicialUnica")));
        }
        return iniciales;
    }

    private static String param(HttpServletRequest request, String nombre) {
        String v = request.getParameter(nombre);
        return v == null ? "" : v.trim();
    }

    private static double numero(String v) {
        try {
            return v.isEmpty() ? 0 : Double.parseDouble(v);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Guarda la imagen subida en "fotos boutique/" de la aplicación desplegada, con un nombre
     * nuevo (fecha y número aleatorio) para no reemplazar otra imagen.
     *
     * @return ruta relativa de la imagen, "" si no se subió nada, null si el tipo no es válido
     */
    private String guardarImagen(HttpServletRequest request) throws IOException, ServletException {
        Part parte = request.getPart("archivo");
        if (parte == null || parte.getSize() == 0) {
            return "";
        }
        String tipo = parte.getContentType();
        String ext = "image/jpeg".equals(tipo) ? "jpg" : "image/png".equals(tipo) ? "png"
                : "image/webp".equals(tipo) ? "webp" : null;
        if (ext == null) {
            return null;
        }
        String nombre = "producto-" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date())
                + "-" + Integer.toHexString(new SecureRandom().nextInt(0xFFFFFF)) + "." + ext;
        File carpeta = new File(getServletContext().getRealPath("/fotos boutique"));
        carpeta.mkdirs();
        try (InputStream in = parte.getInputStream()) {
            Files.copy(in, new File(carpeta, nombre).toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        return "fotos boutique/" + nombre;
    }
}
