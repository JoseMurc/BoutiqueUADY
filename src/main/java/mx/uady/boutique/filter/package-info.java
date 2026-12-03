/**
 * Filtros que protegen las rutas privadas antes de que lleguen a los servlets: las del cliente
 * requieren sesión de cliente y las del panel, sesión de administrador (401 si no la hay).
 */
package mx.uady.boutique.filter;
