/**
 * Capa de presentación: servlets que reciben las peticiones HTTP del navegador y responden JSON.
 * <p>
 * Las rutas de la tienda están en {@code /api/*} (catálogo, sucursales, sesión, carrito, pedidos y
 * comprobante) y las del panel de administración en {@code /api/admin/*}. Los servlets solo leen
 * la petición, llaman a la capa {@code service} o {@code dao} y traducen el resultado a un código
 * HTTP: 400 datos inválidos, 401 sin sesión, 403 sin permiso, 404 no existe, 409 sin existencias
 * y 500 error de base de datos.
 */
package mx.uady.boutique.controller;
