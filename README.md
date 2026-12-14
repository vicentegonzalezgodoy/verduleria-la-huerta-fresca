# Verdulería La Huerta Fresca

Propuesta para la EFT de Desarrollo Orientado a Objetos (DSY1102), sección 018V de Duoc UC.

**Equipo:** Vicente González Godoy y Alexis Rodriguez.

La aplicación permite identificar cada lote de fruta u hortaliza, consultar su proveedor y calcular su valor comercial. En las hortalizas, los días de vida útil restantes permiten determinar su aptitud para la venta.

[Ficha de propuesta del caso de negocio](docs/Ficha_Propuesta_EFT_Verduleria_La_Huerta_Fresca.docx)

La propuesta del grupo 04 fue aprobada con ajustes. La regla de negocio y el requisito de interfaz sorteados están pendientes de confirmación.

## Avance del grupo 04 · 14 de diciembre de 2026

[Informe de pruebas](docs/avance-grupo04/Informe_Grupo04.pdf) · [28 capturas numeradas](docs/avance-grupo04/Capturas_Grupo04.zip)

Se probó el registro de frutas y hortalizas, la edición, la búsqueda por código y proveedor, la cancelación y confirmación de eliminación y la persistencia al reiniciar. Las capturas E14 a E28 documentan los campos por tipo, el alta del proveedor, la relación con dos lotes y los avisos de validación.

Para revisar el avance, selecciona la rama `cierre-grupo04-inventario`, inicia MySQL en XAMPP y ejecuta `Launcher` en IntelliJ. Para una instalación nueva importa primero [el esquema](scripts/verduleria.sql) y después [los datos de práctica](scripts/datos_demo.sql) una sola vez.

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

[Revisar los cambios de la rama antes de integrarlos](https://github.com/vicentegonzalezgodoy/verduleria-la-huerta-fresca/pull/1)
