# Refactorización – Boutique UADY en línea

Proyecto NetBeans: esta carpeta raíz (`pom.xml`, `src/`). Abrir en http://localhost:8080/BoutiqueUady/

Antes de empezar: importar `DataBase/boutique_uady.sql` en phpMyAdmin (es seguro repetirlo, no borra datos;
la última versión agrega la dirección/horario de las sucursales, la sucursal Sociales y el número de
pedido personal de cada cliente).

Los siguientes puntos son los *code smells* identificados. **Todos ya están aplicados** sin cambiar el
comportamiento visible (JSON, existencias descontadas todo-o-nada); la tabla de abajo indica qué se hizo.

| # | Archivo / método | Smell | Técnica |
|---|------------------|-------|---------|
| 1 | `service/PedidoService.confirmarPedido` | **Long Method** (~110 líneas, 5 pasos mezclados) | Extract Method (`validarSucursal`, `leerCarrito`, `descontarExistencias`, `insertarPedido`, `vaciarCarrito`) |
| 2 | `service/PedidoService` (todo el archivo) | **Capa mezclada**: JDBC (`Connection`, SQL) dentro del servicio | Move Method / Extract Class hacia `PedidoDAO` y `InventarioDAO` |
| 3 | `service/PedidoService` | **Números/cadenas mágicas** (`"pendiente"`, tablas, SQL repetido) | Replace Magic Literal with Constant / enum `EstadoPedido` |
| 4 | `service/CatalogoService.filtrar` | **Condicionales anidados** (hasta 6 niveles) y condición `existencias > 0` repetida 3 veces | Decompose Conditional, Replace Nested Conditional with Guard Clauses, Extract Method `coincide(d, sucursal, talla)` |
| 5 | `service/ComprobanteService.generarTexto` | **Long Parameter List** (7 parámetros) y **código duplicado** (`t = t + ...`, `String.format("%.2f")` x4) | Introduce Parameter Object (usar `Pedido`), StringBuilder, Extract Method `formatearMonto` |
| 6 | `dao/ProductoDAO.listarActivos` y `buscarPorId` | **Código duplicado** (mapeo de ResultSet a `Producto` copiado) | Extract Method `mapear(ResultSet)` |
| 7 | `dao/ProductoDAO.contar` | **Código muerto** (nadie lo llama) y variable `x` / `r` / `p` con **nombres poco claros** | Remove Dead Code, Rename Variable |
| 8 | `controller/CarritoServlet.service` | **Verificación duplicada**: ya la hace `filter/AutenticacionFilter` | Remove Duplicate Code (conservar solo el filtro) |
| 9 | `controller/PedidoServlet`, `ComprobanteServlet`, `CarritoServlet` | **Duplicación**: `((Number) session.getAttribute(USUARIO_ID)).intValue()` | Extract Method en `SesionUtil.idUsuario(request)` |
| 10 | `controller/ProductoServlet.doGet` | Método largo con parseo + respuesta mezclados, códigos HTTP como números (`400`, `404`) | Extract Method, Replace Magic Number with `HttpServletResponse.SC_*` |
| 11 | `dao/AdminDAO` (módulo de administración) | **Large Class**: reportes, inventario, productos y pedidos en una sola clase; devuelve `Map<String,Object>` en vez de modelos (**Primitive Obsession**) | Extract Class (`ReporteDAO`, `InventarioAdminDAO`, `PedidoAdminDAO`), Replace Map with Object |
| 12 | `controller/AdminProductoServlet.doPost` | **Long Method** con parseo de multipart, validación y persistencia mezclados | Extract Method, mover reglas a un `ProductoAdminService` |
| 13 | `dao/AdminDAO.cambiarEstado` | Devuelve `String` de error o `null` como resultado (**Error Code en lugar de excepción**) | Replace Error Code with Exception |

## Cómo quedó cada refactorización

| # | Resultado |
|---|-----------|
| 1 | `confirmarPedido` solo coordina: `validarSucursal` → `leerCarrito` → `descontarExistencias` → `insertarPedido` → `vaciarCarrito`, dentro de una transacción. Se extrajeron además `calcularTotal` y `mensajeSinExistencias` (probados en `PedidoServiceTest`). |
| 2 | El SQL salió del servicio: `SucursalDAO.buscarActiva`, `CarritoDAO.leerParaPedido`/`vaciar`, `InventarioDAO.existenciasBloqueadas`/`descontar`, `PedidoDAO.siguienteNumeroDeUsuario`/`insertar` (reciben la `Connection` de la transacción). `PedidoService` recibe los DAO por constructor. |
| 3 | Enum `model/EstadoPedido` (`PENDIENTE`, `LISTO_PARA_RECOGER`, `ENTREGADO`, `CANCELADO`); `ResumenVentas.ESTADOS` se genera a partir de él. |
| 4 | `CatalogoService.filtrar` usa `coincide(d, sucursal, talla)` con cláusulas de guarda; `existencias > 0` aparece una sola vez. Los DAO se inyectan por constructor, así `CatalogoServiceTest` ya no necesita MySQL. |
| 5 | `generarTexto(Pedido)` (Parameter Object), `StringBuilder`, `formatearMonto`, `linea`/`lineaOpcional`. `PedidoDAO` se inyecta por constructor. |
| 6 | `ProductoDAO.mapear(ResultSet)` usado por `listarActivos` y `buscarPorId`. |
| 7 | Se eliminó `ProductoDAO.contar` (código muerto) y las variables `x`, `r`, `p` se renombraron. También se eliminó la clase vacía `com.mycompany.boutiqueuady.BoutiqueUady`. |
| 8 | `CarritoServlet` ya no sobreescribe `service` ni revisa la sesión: usa `doGet`/`doPost` y la protección queda solo en `AutenticacionFilter`. |
| 9 | `SesionUtil.idUsuario(request)` en `CarritoServlet`, `PedidoServlet` y `ComprobanteServlet`. |
| 10 | `ProductoServlet.doGet` delega en `enviarLista`/`enviarDetalle`/`aEntero`; códigos `HttpServletResponse.SC_*` en todos los servlets. |
| 11 | `AdminDAO` se dividió en `ReporteDAO`, `InventarioAdminDAO`, `PedidoAdminDAO` y `ProductoAdminDAO`. Los `Map<String,Object>` se reemplazaron por modelos: `InventarioProducto` (con `valor()`), `ProductoVendido`, `ProductoSucursal`, `PedidoSucursal`; `guardarExistencias` recibe `List<Disponibilidad>` en vez de `int[]` + lista de tallas. |
| 12 | Reglas de productos en `service/ProductoAdminService` (`validar`, `crear`, `editar`, `darDeBaja`, `agregarExistente`); el servlet solo lee el formulario (`leerProducto`, `existenciasIniciales`, `guardarImagen`) y responde. Probado en `ProductoAdminServiceTest`. |
| 13 | `PedidoAdminDAO.cambiarEstado` lanza `exception/CambioEstadoException` (no existe / otra sucursal / ya entregado). |

## Pruebas unitarias
- Cada clase de prueba corresponde a su clase y paquete: `service/AutenticacionServiceTest`, `CarritoServiceTest`,
  `CatalogoServiceTest`, `ComprobanteServiceTest`, `PedidoServiceTest`, `ProductoAdminServiceTest`;
  `util/PasswordUtilTest`, `ValidadorTest`. Ninguna necesita MySQL (usan DAO en memoria).
- La contraseña mínima de 8 caracteres ahora también se valida en el servidor (`Validador.PASSWORD_MINIMA`),
  no solo en `validacion.js`: si se cambia la contraseña de prueba a 7 caracteres, las pruebas fallan.
  Las cuentas de administrador de sucursal usan la misma regla.
- Las pruebas comprueban valores exactos (mensajes, números de pedido, renglones) en lugar de solo `contains("3")`
  o `assertNotNull`, para que fallen cuando el comportamiento cambia.

## Módulo de administración
- Acceso en dos pasos: en el login de la tienda la cuenta llave `admin@uady.com / 12345678` abre `admin/login.html`;
  ahí entran el principal (`A24216404@alumnos.uady.mx / 3431halo`) o los administradores de sucursal.
- `filter/AdminFilter` protege `/api/admin/*` (401 sin sesión de administrador); cada servlet exige su rol (403).
- Principal: `/api/admin/resumen`, `/api/admin/sucursales` (lista, `?id=` detalle, crear/activar), `/api/admin/administradores`.
- Sucursal: `/api/admin/productos` (multipart: crear/editar/baja/alta_existente), `/api/admin/inventario`, `/api/admin/pedidos`.
- Frontend en `admin/*.html` + `assets/js/admin.js` (sesión, menú por rol, alert/confirm) + `assets/js/admin_*.js`.
- Cliente: `mis_pedidos.html` (historial con `GET /api/pedidos`).

## Mapa rápido
- `controller/`: servlets (`/api/login`, `/api/registro`, `/api/sesion`, `/api/productos`, `/api/sucursales`,
  `/api/carrito`, `/api/pedidos`, `/api/comprobante`).
- `filter/AutenticacionFilter`: protege `/api/carrito`, `/api/pedidos`, `/api/comprobante` (401 sin sesión).
- `service/`: reglas de negocio. `dao/`: acceso a MySQL. `model/`: entidades. `exception/`: excepciones propias.
- Administración: `ReporteDAO`, `InventarioAdminDAO`, `PedidoAdminDAO`, `ProductoAdminDAO`, `ProductoAdminService`.
- Datos de ejemplo: 14 productos, sucursales FMAT, Principal CDU y Sociales (con dirección, enlace de
  Google Maps, horario y pagos); los productos "fmat" existen solo en FMAT. Las existencias iniciales
  (10 FMAT / 6 Principal CDU / 6 Sociales en ropa, 20 / 12 / 12 en accesorios) son valores de ejemplo.
- Pedidos: `id_pedido` es el **ID** global; `numero_usuario` es el **No. de pedido** personal de cada cliente.
