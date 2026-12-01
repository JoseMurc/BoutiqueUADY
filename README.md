# Boutique UADY en línea

Sistema web para la venta de productos institucionales de las boutiques de la UADY.
El cliente consulta el catálogo, revisa existencias por sucursal y talla, arma su carrito y
aparta su pedido para recogerlo y pagarlo en la sucursal que elija. Cada sucursal administra
sus productos, inventario y pedidos, y un administrador principal supervisa todas las sucursales.

Proyecto final de **Construcción de Software** · Facultad de Matemáticas, UADY.

## Estructura

```
BoutiqueUADY/
├── DataBase/          Script de la base de datos (boutique_uady.sql)
├── Docs/              Documentación: diagramas y guía de refactorización
├── src/
│   ├── main/java/     Backend en Java (servlets, servicios, DAO, modelos)
│   ├── main/webapp/   Frontend (HTML, CSS, JavaScript e imágenes)
│   └── test/java/     Pruebas unitarias (JUnit 5)
└── pom.xml            Configuración de Maven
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

Java 17 · Jakarta Servlet 6 · Apache Tomcat 10.1 · MySQL (XAMPP) · Maven · JUnit 5 · NetBeans

## Cómo ejecutarlo

1. En XAMPP enciende **MySQL** e importa `DataBase/boutique_uady.sql` en phpMyAdmin
   (se puede volver a importar sobre una base existente: agrega las columnas nuevas sin borrar datos).
2. Abre la carpeta del proyecto en NetBeans (**File → Open Project**).
3. En **Properties → Run** elige **Apache Tomcat 10.1**.
4. **Clean and Build** y luego **Run**.
5. Abre `http://localhost:8080/BoutiqueUady/`

Las pruebas se ejecutan con **Test** (Alt+F6) en NetBeans o con `mvn test`.

## Cuentas de prueba

| Para qué | Correo | Contraseña |
|---|---|---|
| Paso 1: acceso al panel (en el login de la tienda) | `admin@uady.com` | `12345678` |
| Paso 2: administrador principal | `A24216404@alumnos.uady.mx` | `3431halo` |
| Administrador de sucursal | la que cree el principal | |
| Cliente | regístrate desde la tienda | |

## Documentación

- `Docs/REFACTORIZACION.md`: code smells identificados y la refactorización aplicada a cada uno.
- `Docs/Diagramas/`: diagramas del sistema.
