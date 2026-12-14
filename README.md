# Verdulería La Huerta Fresca

Propuesta para la EFT de Desarrollo Orientado a Objetos (DSY1102), sección 018V de Duoc UC.

**Equipo:** Vicente González Godoy y Alexis Rodriguez.

La aplicación permite identificar cada lote de fruta u hortaliza, consultar su proveedor y calcular su valor comercial. En las hortalizas, los días de vida útil restantes permitirán determinar su aptitud para la venta.

[Ficha de propuesta del caso de negocio](docs/Ficha_Propuesta_EFT_Verduleria_La_Huerta_Fresca.docx)

La propuesta del grupo 04 fue aprobada con ajustes. La regla de negocio y el requisito de interfaz sorteados están pendientes de confirmación.

## Avance del grupo 04 · 13 de diciembre de 2026

[Informe de pruebas](docs/avance-grupo04/Informe_Grupo04.pdf) · [28 capturas numeradas](docs/avance-grupo04/Capturas_Grupo04.zip)

Se probó el registro de frutas y hortalizas, la edición, la búsqueda por código y proveedor, la cancelación y confirmación de eliminación y la persistencia al reiniciar. Las capturas E14 a E28 documentan los campos por tipo, el alta del proveedor, la relación con dos lotes y los avisos de validación.

Para revisar el avance, selecciona la rama `cierre-grupo04-inventario`, inicia MySQL en XAMPP y ejecuta `Launcher` en IntelliJ. Para una instalación nueva importa primero [el esquema](scripts/verduleria.sql) y después [los datos de práctica](scripts/datos_demo.sql) una sola vez.

### Pruebas pendientes

- Escribir manualmente una fecha futura en formato DD/MM/AAAA y verificar el aviso. Probar también una fecha válida y una inexistente.
- Combinar filtros de tipo y estado. Probar un descuento de 10 % sobre $2.000 y comprobar que el simulador muestre $1.800.
- En dos sesiones sobre la misma base de práctica, editar un lote en exhibición, agotarlo desde la segunda sesión y guardar la edición inicial. Verificar que siga agotado.

[Revisar los cambios de la rama antes de integrarlos](https://github.com/vicentegonzalezgodoy/verduleria-la-huerta-fresca/pull/1)
