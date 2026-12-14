# Verdulería La Huerta Fresca

Proyecto para la EFT de Programación Orientada a Objetos (DSY1102), sección 018V de Duoc UC.

**Equipo:** Vicente González Godoy y Alexis Rodríguez.

La aplicación permite identificar cada lote de fruta u hortaliza, consultar su proveedor y calcular su valor comercial. En las hortalizas, los días de vida útil restantes permiten determinar su aptitud para la venta.

[Ficha de propuesta del caso de negocio](docs/Ficha_Propuesta_EFT_Verduleria_La_Huerta_Fresca.docx)

[Instalación y ejecución](INICIO.md) · [Modelo entidad-relación normalizado](docs/MER_La_Huerta_Fresca_Grupo04.pdf) · [Esquema MySQL](scripts/verduleria.sql)

## Decisiones del grupo 04

**Regla de negocio.** Solo un lote en exhibición y apto para la venta puede emitir una etiqueta. Cuando una hortaliza alcanza su fecha de vencimiento, su valor pasa a $0 y se bloquea la etiqueta aunque siga en exhibición. El retiro físico completo requiere confirmación y deja el lote en AGOTADO. Se conserva el peso inicial.

**Requisito de interfaz.** El buscador por código, producto o proveedor se combina con los filtros de tipo y estado. La tabla actualiza al instante el número de lotes visibles, cuántos son aptos y el valor de todos los lotes visibles. Este último indicador incluye el valor de los lotes agotados. El simulador de descuentos conserva los precios guardados.

Cada lote está asociado a un proveedor mediante `lote_producto.proveedor_id`. Las dos vistas FXML delegan los eventos en sus controladores. Estos usan `LotesRepository`, que coordina los DAO y la transacción para guardar proveedor y lote. El modelo calcula el valor y la aptitud de venta.

## Evidencias de prueba

[Informe de pruebas](docs/avance-grupo04/Informe_Grupo04.pdf) · [28 capturas numeradas](docs/avance-grupo04/Capturas_Grupo04.zip)

Se probó el registro de frutas y hortalizas, la edición, la búsqueda por código y proveedor, la cancelación y confirmación de eliminación y la persistencia al reiniciar. Las capturas E14 a E28 documentan los campos por tipo, el alta del proveedor, la relación con dos lotes y los avisos de validación.

Para ejecutar el proyecto, inicia MySQL en XAMPP y ejecuta `Launcher` en IntelliJ. Para una instalación nueva importa primero [el esquema](scripts/verduleria.sql) y después [los datos de práctica](scripts/datos_demo.sql) una sola vez.

### Pruebas de la rama de cierre

- [Filtros, descuentos y etiquetas · 11 capturas](docs/avance-grupo04/Anexo_pruebas_Grupo04.zip). FRUTA y RECIBIDO muestran tres lotes por $11.450. La simulación del 10 % sobre $2.000 muestra $1.800 y conserva el valor original en la tabla.
- [Pruebas en ambos equipos · 17 capturas](docs/avance-grupo04/Equipos_Grupo04.zip). El índice identifica cada caso. La captura E13 muestra las 23 comprobaciones de `PruebaModelo` en el equipo de Alexis. E14 a E17 muestran la cancelación y la confirmación del retiro de LOT-010.
- [Guía de defensa y reproducción de las pruebas](docs/Guia_defensa_Grupo04.md).

Cada equipo trabajó con su propia base local. Para la [prueba de concurrencia · 5 capturas](docs/avance-grupo04/Sesiones_Grupo04.zip), Vicente abrió dos instancias de `Launcher` sobre una misma base (E18 a E22). Una sesión retiró LOT-006 mientras otra tenía abierta la edición. Tras guardar el precio de $1.200/kg y recargar, ambas mostraron AGOTADO y FUERA DE VENTA. El valor del kiwi refrigerado fue 3 × ($1.200 + $150) = $4.050.

### Fechas escritas a mano en JavaFX

[Descargar las tres capturas de LOT-008](docs/avance-grupo04/Fechas_Grupo04.zip) · Prueba realizada el 14/12/2026.

| Fecha de recepción | Resultado observado |
|---|---|
| 20/12/2026 | La aplicación rechazó la fecha por ser futura. |
| 31/02/2026 | La aplicación rechazó la fecha inexistente y solicitó una fecha válida en formato DD/MM/AAAA. |
| 14/12/2026 | Al abrir Editar, la espinaca conservó la fecha y los siete días de vida útil. La tabla mostró 5 kg a $1.000/kg y un valor de $5.000. |

[Historial de revisión de la rama de cierre](https://github.com/vicentegonzalezgodoy/verduleria-la-huerta-fresca/pull/1)

[Revisión por indicador y preparación del ZIP](docs/Revision_Grupo04.md) · [Simulador corregido al ingresar 101 %](docs/avance-grupo04/E65_Descuento_101.webp)
