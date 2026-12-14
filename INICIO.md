# Ejecutar La Huerta Fresca

## Preparar el equipo

1. Usa JDK 21 y abre en IntelliJ la carpeta que contiene `pom.xml`. Recarga Maven para descargar JavaFX 21.0.6 y MySQL Connector/J 8.4.0.
2. Inicia MySQL en XAMPP. Si vas a usar phpMyAdmin, inicia también Apache.
3. Para una instalación nueva, importa [verduleria.sql](scripts/verduleria.sql) y luego, si quieres tres lotes de ejemplo, [datos_demo.sql](scripts/datos_demo.sql) una sola vez. Si ya tienes datos de práctica, consérvalos.
4. Ejecuta `ConexionBD.main()` para comprobar el acceso. La conexión local predeterminada usa `localhost:3306/verduleria_eft`, usuario `root` y clave vacía. Si tu instalación es diferente, configura `HUERTA_DB_URL` (URL JDBC completa), `HUERTA_DB_USER` y `HUERTA_DB_PASSWORD` tanto en ConexionBD como en Launcher. Mantén las credenciales fuera del repositorio.
5. Ejecuta `Launcher.main()` desde IntelliJ. Si tienes Maven instalado, también puedes usar `mvn javafx:run` en la raíz. Pulsa **Recargar BD** para consultar los cambios de otras sesiones.

## Comprobar el funcionamiento

- Ejecuta `PruebaModelo.main()` desde `src/test/java/cl/duoc/huerta`. Las 23 comprobaciones usan datos de prueba y funcionan sin MySQL. El programa se detiene si alguna falla.
- En la base recién cargada, selecciona LOT-001 y pulsa **Avanzar Estado** una vez. Vuelve a seleccionarlo y pulsa **Generar Etiqueta**. La pera refrigerada y madura vale $9.775.
- Selecciona LOT-003 e intenta generar una etiqueta. La lechuga vencida vale $0 y la aplicación bloquea la emisión. Las fechas de los ejemplos dependen del día de importación.
- Simula un descuento del 10 %. Al escribir otro porcentaje se vuelve a mostrar el valor base. Con 101 o -10, **Calcular** muestra una advertencia. La simulación conserva el precio registrado.
- En un lote de prueba en exhibición, pulsa **Avanzar Estado** y cancela el retiro. Debe seguir en exhibición. Confirma el retiro solo si deseas dejarlo agotado. Tras volver a abrir la aplicación, comprueba el estado y el peso inicial.

Para preparar una demostración, utiliza una base de práctica. Dos equipos con MySQL local tienen datos independientes. Para reproducir la [prueba de concurrencia](docs/Guia_defensa_Grupo04.md), abre dos instancias de Launcher sobre la misma base.
