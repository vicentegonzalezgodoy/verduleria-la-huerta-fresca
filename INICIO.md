# Abrir y probar en IntelliJ

1. Abra la carpeta que contiene `pom.xml` como proyecto Maven, elija JDK 21 y recargue las dependencias.
2. Para comprobar las reglas sin conectar la base, ejecute el método `main` de `PruebaModelo` (carpeta `src/test/java`). Los casos usan fechas fijas. Una comprobación fallida detiene la ejecución.
3. Inicie MySQL en XAMPP. Para usar phpMyAdmin, inicie también Apache. En phpMyAdmin importe `scripts/verduleria.sql` para crear la base y las tablas. En una base nueva de práctica importe una sola vez `scripts/datos_demo.sql` para cargar tres lotes ficticios.
4. Ejecute `ConexionBD.main` desde IntelliJ. Comprueba que se pueda consultar el esquema. Por defecto usa localhost, puerto 3306, usuario root y contraseña vacía. Si su equipo difiere, configure HUERTA_DB_URL, HUERTA_DB_USER y HUERTA_DB_PASSWORD en la configuración de ejecución.
5. En el panel Maven ejecute el objetivo `javafx:run`. También puede usar `mvn javafx:run` desde una terminal con Maven. Pulse **Actualizar** para releer la base.

## Recorrido de prueba en la ventana

- Seleccione LOT-001 (pera). Se registra como RECIBIDO y vale $9.775. Pulse **Pasar a exhibición** y luego **Ver etiqueta**.
- Seleccione LOT-002 (acelga). En la fecha de carga tiene tres días restantes y vale $11.000. Seleccione LOT-003: aparece EN_EXHIBICION y VENCIDO, con valor $0 y la etiqueta bloqueada.
- En un lote en exhibición pulse **Marcar agotado**. Cancele una vez y compruebe que sigue en exhibición. Repita y confirme solo si terminó la venta o el retiro físico completo. Al reabrir la aplicación deberá conservarse AGOTADO y el peso inicial seguirá visible.

## Qué contiene este primer avance

El modelo concentra las reglas de aptitud, valoración, RUT y fechas. La ventana consulta el repositorio y este delega el acceso JDBC en el DAO. La actualización de estado verifica el estado anterior en la misma sentencia SQL para detectar cambios concurrentes. La aplicación conserva el peso de recepción y utiliza confirmación manual del retiro total.

## Siguiente etapa

Formulario para alta de proveedor y lote, edición y eliminación general con confirmación, búsqueda en tiempo real y estilos compartidos. Completar la variante de negocio y la de interfaz cuando las asigne el docente. R1 requerirá proteger la edición y eliminación de lotes agotados también en el repositorio. Probar el conjunto en el entorno de entrega y registrar los aportes reales de cada integrante.
