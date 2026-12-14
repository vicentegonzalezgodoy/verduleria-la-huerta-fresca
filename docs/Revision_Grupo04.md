# La Huerta Fresca · Revisión del grupo 04

Revisión del 14 de diciembre de 2026 sobre la versión 0ba8a87. Las referencias permiten localizar cada indicador. La calificación individual depende de la defensa y del trabajo acreditado por cada integrante.

## Pruebas y alcance

Se compiló con JDK 21, JavaFX 21.0.6 y Connector/J 8.4.0. PruebaModelo completó 23 comprobaciones. Una prueba temporal sin pantalla cargó las dos vistas FXML y revisó el simulador y el cambio de selección. Las pruebas con MySQL se documentan con las capturas de los equipos. Queda repetir la instalación desde el ZIP final en una base de práctica limpia.

- **Negocio.** Solo un lote apto en exhibición genera etiqueta. Al confirmar el retiro total pasa a AGOTADO y conserva el peso inicial. VENCIDO es una condición de calidad que puede aparecer en exhibición y da valor cero. El total suma los valores visibles, incluso los de lotes agotados. No representa el saldo disponible para vender.
- **Interfaz.** La búsqueda se combina con tipo y estado. Los indicadores resumen la vista filtrada. En el anexo, FRUTA y RECIBIDO dejan tres lotes por $11.450.
- **Simulador.** El 10 % de $2.000 deja $1.800 sin cambiar el lote. La [captura de la corrección](avance-grupo04/E65_Descuento_101.webp) muestra que al ingresar 101 se informa el rango y se vuelve a mostrar la base de $2.000. Reemplaza como referencia visual del error a la toma 06 del anexo.
- **Dos sesiones.** El cambio de precio conserva el retiro realizado por otra sesión. Ambas instancias usaron una base compartida en el mismo equipo. Esto cubre ese conflicto concreto.

## Indicadores grupales

| IE | Dónde comprobarlo | Evidencia o comprobación |
|---|---|---|
| 1.1.1 | modelo | LoteProducto concentra los datos comunes de un lote. Fruta y Hortaliza representan sus especializaciones. |
| 1.2.1 | LoteProducto | La sobrecarga de calcularValorLote permite calcular con o sin porcentaje. Se controla el rango antes de aplicar la rebaja. |
| 1.3.1 | Proveedor y LoteProducto | El constructor del record valida RUT, teléfono, nombre y origen. Un lote referencia a su proveedor. |
| 1.5.1 | Fruta y Hortaliza | Cada clase implementa valorAntesDeRedondear. ValidacionNegocioException comunica infracciones de las reglas. |
| 1.6.1 | LotesRepository | Las listas observables separan lotes y proveedores con tipos definidos. |
| 2.1.1 | pom.xml | Maven declara JavaFX y las dependencias. Comprobar la importación limpia al extraer el ZIP. |
| 2.2.1 | resources/cl/duoc/huerta | vista_principal.fxml y formulario_lote.fxml definen los controles. estilos.css concentra la presentación. |
| 2.3.1 | MainController y FormularioLoteController | Los eventos conectan búsqueda, edición, validación y guardado. Probar un código repetido. |
| 2.5.1 | MainController | TableView utiliza FilteredList y SortedList. Ordenar por tipo y comprobar los totales al filtrar. |
| 2.6.1 | Formulario de lote | La ventana modal sirve para alta y edición. Comprobar que cancelar deja el registro intacto. |
| 2.7.1 | dao y repository | LotesRepository coordina los DAO. Las sentencias SQL quedan en las implementaciones JDBC. |
| 2.8.1 | Launcher y HuertaApp | Iniciar, guardar, recargar y verificar el lote. Equipos_Grupo04.zip documenta el ciclo de LOT-010. |
| 3.1.1 | pom.xml | Connector/J proporciona el controlador JDBC para MySQL. |
| 3.2.1 | scripts/verduleria.sql y MER | proveedor y lote_producto tienen claves primarias. proveedor_id permite asociar varios lotes a un proveedor. |
| 3.2.2 | ConexionBD | conectar y cerrar centralizan la conexión. Revisar también el cierre automático de recursos en los DAO. |
| 3.3.1 | LoteJdbcDAO | Localizar consulta, inserción, actualización y borrado. Comprobar los parámetros de las sentencias preparadas. |
| 3.4.1 | LoteJdbcDAO y ProveedorJdbcDAO | Las implementaciones de las interfaces DAO convierten filas en objetos y persisten los cambios. |
| 3.6.1 | Historial y PR 1 | Hay diez commits en main antes del cierre y aportes de ambas cuentas. Revisar mensajes, fusión visible y acceso público. La visibilidad pública desde el inicio no queda acreditada. |

## Defensa individual

El grupo dispone de hasta 15 minutos. Ambos deben preparar las tres áreas y exponer sin leer. El anuncio sobre la variante del negocio no aclara un cambio en la asignación de temas de defensa.

| IE | Preparación de cada integrante |
|---|---|
| 0.1.1 | Explicar el aspecto asignado mediante una operación concreta y su resultado. |
| 1.4.1 | Seguir el cálculo de una fruta refrigerada y contrastarlo con una hortaliza vencida. Distinguir sobrecarga y sobrescritura. |
| 2.4.1 | Seguir el clic desde el FXML al controlador y explicar cómo cambia la tabla. |
| 3.5.1 | Seguir el guardado desde el formulario al repositorio, el DAO y MySQL. Recuperar el registro tras reiniciar. |
| 3.6.2 | Cada integrante debe identificar sus propios cambios en al menos dos momentos, explicar la rama y mostrar la fusión. El historial muestra actividad de ambas cuentas en varias fechas. |

## Cierre y entrega en Windows

1. Revisar juntos el PR 1. Tras acordarlo, usar la opción de crear un commit de fusión en main para conservar los commits y la rama en el gráfico. Verificar el historial antes de empaquetar.
2. Revisar RUT, teléfonos, rutas, correos de autor, capturas, documentos y versiones anteriores antes de publicar. La conexión local usa root con clave vacía por defecto y admite variables de entorno. No incluir credenciales reales. La revisión del árbol actual no descarta datos sensibles en versiones anteriores. Aclarar con el docente la visibilidad inicial y comprobar la URL en una ventana privada cuando se autorice publicar.
3. Ejecutar en PowerShell con Git y tar disponibles, desde una carpeta vacía. Detenerse ante cualquier error. Confirmar la fusión en el gráfico y comprobar que status no liste cambios. Revisar que no haya carpetas target, out, .idea o dependencias descargadas. El clon completo incluye .git.

~~~powershell
git clone --branch main https://github.com/vicentegonzalezgodoy/verduleria-la-huerta-fresca.git HuertaGrupo04
git -C HuertaGrupo04 log --graph --oneline --all -25
git -C HuertaGrupo04 status --short
git -C HuertaGrupo04 fsck --full
tar.exe -a -cf Grupo04.zip HuertaGrupo04
mkdir Verificacion
tar.exe -xf Grupo04.zip -C Verificacion
git -C Verificacion/HuertaGrupo04 fsck --full
git -C Verificacion/HuertaGrupo04 status --short
git -C Verificacion/HuertaGrupo04 rev-parse HEAD
git -C HuertaGrupo04 rev-parse HEAD
~~~

4. Comparar los dos identificadores finales. Revisar pom.xml, src, scripts/verduleria.sql, scripts/datos_demo.sql y docs/MER_La_Huerta_Fresca_Grupo04.pdf. En la copia extraída seguir [INICIO.md](../INICIO.md) en un entorno de prueba separado. Ejecutar PruebaModelo y Launcher. Guardar, cerrar y volver a consultar un lote.
5. Entregar en AVA el ZIP verificado con el historial y la URL pública. La descarga automática de código de GitHub omite .git. Conservar el comprobante.
