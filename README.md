# Boutique UADY en línea

Sistema web para la venta de productos institucionales de las boutiques de la UADY.
El cliente consulta el catálogo, revisa existencias por sucursal y talla, arma su carrito y
aparta su pedido para recogerlo y pagarlo en la sucursal que elija. Cada sucursal administra
sus productos, inventario y pedidos, y un administrador principal supervisa todas las sucursales.

Proyecto final de **Construcción de Software** · Facultad de Matemáticas, UADY.

## Estructura

```
BoutiqueUADY/
├── DataBase/              Script de la base de datos (boutique_uady.sql)
├── Docs/                  Documentación
│   ├── javadoc/           Documentación del código en HTML (abrir index.html)
│   ├── Diagramas/         Diagrama de clases
│   └── REFACTORIZACION.md Code smells y refactorizaciones aplicadas
├── src/
│   ├── main/java/mx/uady/boutique/
│   │   ├── controller/    Servlets: reciben las peticiones /api/* y /api/admin/* y responden JSON
│   │   ├── filter/        Filtros que exigen sesión de cliente o de administrador
│   │   ├── service/       Reglas de negocio (registro, carrito, catálogo, pedidos, comprobante)
│   │   ├── dao/           Acceso a MySQL con PreparedStatement
│   │   ├── model/         Clases de datos (producto, pedido, sucursal...)
│   │   ├── exception/     Excepciones de negocio con mensajes para el usuario
│   │   └── util/          JSON, cifrado de contraseñas y validaciones
│   ├── main/webapp/       Frontend: páginas HTML, admin/, assets/ (CSS y JS) e imágenes
│   └── test/java/         Pruebas unitarias (JUnit 5), mismo paquete que la clase que prueban
└── pom.xml                Configuración de Maven (dependencias y empaquetado WAR)
```

## Sucursales

| Sucursal | Campus | Dirección | Horario |
|---|---|---|---|
| FMAT | Campus de Ciencias Exactas e Ingenierías | [Facultad de Matemáticas, Anillo Periférico Norte](https://maps.app.goo.gl/tStfmBvd8eegBhac8) | Lunes a viernes de 9:00 a 17:00 horas |
| Principal CDU | Centro Deportivo Universitario | [Calle 41 S/N x 28 y 30 Colonia Industrial](https://maps.app.goo.gl/tTtfFjug1r1a45LU6) | Lunes a viernes de 8:00 a 15:00 horas |
| Sociales | Campus de Ciencias Sociales, Económico - Administrativas y Humanidades | [Gran San Pedro Cholul, en el Auditorio Dr. Eduardo Urzaiz R.](https://maps.app.goo.gl/DZWwtMDXnoPDcEnu7) | Lunes a viernes de 9:00 a 17:00 horas |

En todas: pagos en efectivo y tarjetas de débito o crédito. Al elegir la sucursal en el carrito
se muestran su dirección (enlace a Google Maps), horario y pagos, y el comprobante .txt los imprime.

## Pedidos: ID y número de pedido

- **ID**: identificador global del pedido (`pedidos.id_pedido`), único en toda la tienda.
- **No. de pedido**: número personal de cada cliente (`pedidos.numero_usuario`): el primer pedido
  de cada cliente es el 1, aunque su ID sea otro.

## Tecnologías

Java 17 · Jakarta Servlet 6 · Apache Tomcat 10.1 · MySQL/MariaDB (XAMPP) · Maven · JUnit 5 · NetBeans

Dependencias (las descarga Maven): `jakarta.servlet-api` 6.0.0, `mysql-connector-j` 8.3.0,
`jbcrypt` 0.4, `gson` 2.10.1 y `junit-jupiter` 5.10.2.

## Instalación

Requisitos: JDK 17 o superior, Apache NetBeans con Maven, Apache Tomcat 10.1 y XAMPP.

1. Clona el repositorio: `git clone https://github.com/JoseMurc/BoutiqueUADY.git`
2. En XAMPP enciende **MySQL** y en phpMyAdmin importa `DataBase/boutique_uady.sql`.
   Crea la base `boutique_uady` con datos de ejemplo. Se puede volver a importar sobre una base
   existente: agrega lo nuevo sin borrar datos.
3. La conexión usa el usuario `root` sin contraseña en `localhost:3306`, como viene XAMPP.
   Si tu MySQL es distinto, cambia los datos en `src/main/java/mx/uady/boutique/dao/ConexionBD.java`.
4. En NetBeans registra Tomcat 10.1 (**Tools → Servers → Add Server**) si aún no lo tienes.

## Compilar

- NetBeans: abre la carpeta del proyecto (**File → Open Project**) y usa **Clean and Build**.
- Terminal: `mvn clean package`

Cualquiera de los dos genera `target/BoutiqueUADY.war`.

## Ejecutar

1. Con MySQL encendido, en NetBeans ve a **Properties → Run** y elige **Apache Tomcat 10.1**.
2. Pulsa **Run**.
3. Abre `http://localhost:8080/BoutiqueUady/`

Sin NetBeans, copia `target/BoutiqueUADY.war` a la carpeta `webapps/` de Tomcat 10.1
y abre la misma dirección.

## Pruebas

- NetBeans: **Test** (Alt+F6). Terminal: `mvn test`.
- No necesitan MySQL: los servicios reciben sus DAO por constructor y las pruebas usan DAO en memoria.
- Cada clase de prueba está en el mismo paquete que la clase que prueba:

| Clase de prueba | Clase probada |
|---|---|
| `service/AutenticacionServiceTest` | `AutenticacionService` (registro e inicio de sesión) |
| `service/CarritoServiceTest` | `CarritoService` (validación del carrito) |
| `service/CatalogoServiceTest` | `CatalogoService` (filtros por sucursal y talla) |
| `service/ComprobanteServiceTest` | `ComprobanteService` (texto del comprobante) |
| `service/PedidoServiceTest` | `PedidoService` (total y mensajes de existencias) |
| `service/ProductoAdminServiceTest` | `ProductoAdminService` (productos del panel) |
| `util/PasswordUtilTest` | `PasswordUtil` (BCrypt) |
| `util/ValidadorTest` | `Validador` (reglas de los formularios) |

Cada prueba indica en su Javadoc el tipo de caso (normal, límite o error), el requisito y el resultado esperado.

## Cuentas de prueba

| Para qué | Correo | Contraseña |
|---|---|---|
| Paso 1: acceso al panel (en el login de la tienda) | `admin@uady.com` | `12345678` |
| Paso 2: administrador principal | `A24216404@alumnos.uady.mx` | `3431halo` |
| Administrador de sucursal | la que cree el principal | |
| Cliente | regístrate desde la tienda | |

## Decisiones técnicas

- **Arquitectura por capas** (controller → service → dao → model): los servlets solo traducen
  HTTP, las reglas viven en los servicios y el SQL en los DAO.
- **Frontend en HTML, CSS y JavaScript sin frameworks**, que se comunica con el backend por
  `fetch` y JSON (Gson). Así las páginas son las mismas que en la versión PHP.
- **Seguridad:** consultas preparadas contra inyección SQL; contraseñas con BCrypt; sesión del
  servidor con identificador nuevo al iniciar sesión; el usuario sale de la sesión y el precio de
  la base, nunca del navegador; filtros que exigen sesión en las rutas privadas.
- **Transacciones** al confirmar un pedido y al cambiar su estado: el inventario se descuenta todo
  o nada, y `SELECT ... FOR UPDATE` evita vender dos veces la misma pieza.
- **Baja lógica** de sucursales y cuentas de administrador (`activa`/`activo`), para no perder
  pedidos anteriores.
- **Acceso al panel en dos pasos** (cuenta llave y luego cuenta propia) con roles principal y de
  sucursal; cada administrador de sucursal solo ve y modifica su sucursal.
- **ID y número de pedido**: `id_pedido` global y `numero_usuario` personal por cliente.
- **Inyección de dependencias por constructor** en los servicios, para probarlos sin base de datos.

## Documentación

- `Docs/javadoc/index.html`: documentación del código generada con Javadoc (clases, métodos
  públicos y paquetes).
- `Docs/REFACTORIZACION.md`: code smells identificados y la refactorización aplicada a cada uno.
- `Docs/Diagramas/`: diagrama de clases.

Para volver a generar el Javadoc después de cambiar el código, ejecuta `mvn javadoc:javadoc`
(en NetBeans: clic derecho en el proyecto → **Generate Javadoc**) y copia el contenido de la carpeta
`apidocs` que se crea dentro de `target/` a `Docs/javadoc/`.
