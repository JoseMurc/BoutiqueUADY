/**
 * Capa de acceso a datos: una clase por grupo de tablas de la base {@code boutique_uady} (MySQL/MariaDB).
 * <p>
 * Todas las consultas usan {@link java.sql.PreparedStatement} para evitar la inyección SQL. Los
 * métodos que reciben una {@link java.sql.Connection} participan en la transacción que abre quien
 * los llama (por ejemplo, la confirmación de un pedido); los demás abren y cierran su propia conexión
 * con {@link mx.uady.boutique.dao.ConexionBD}.
 */
package mx.uady.boutique.dao;
