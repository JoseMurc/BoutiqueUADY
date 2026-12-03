/**
 * Capa de negocio: validaciones y reglas de la tienda (registro e inicio de sesión, carrito,
 * catálogo, confirmación de pedidos, comprobante y productos del panel).
 * <p>
 * Cada servicio recibe sus DAO por constructor, así las pruebas unitarias pueden usar DAO en memoria
 * sin MySQL; el constructor sin parámetros usa los DAO reales.
 */
package mx.uady.boutique.service;
