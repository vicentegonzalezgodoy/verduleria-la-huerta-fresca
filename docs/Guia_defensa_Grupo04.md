# La Huerta Fresca · Guía de defensa del grupo 04

**Vicente González Godoy y Alexis Rodriguez · DSY1102 · 018V**

## Cómo explicar el proyecto en 30 segundos

La verdulería necesita saber qué recibió, de qué proveedor viene cada lote y qué productos siguen aptos para la venta. Registramos frutas y hortalizas con un código único, calculamos su valor según el tipo y controlamos el paso a exhibición y el retiro completo. La fecha de vencimiento de las hortalizas permite bloquear su etiqueta incluso si todavía figuran en exhibición.

## Preguntas que conviene practicar

**¿Qué significa administrar el inventario en este caso?**  
El peso es el registrado en la recepción. El encargado avanza de RECIBIDO a EN_EXHIBICION y confirma el retiro total para pasar a AGOTADO. La aplicación trabaja por lote completo. No calcula el saldo de ventas parciales. El peso inicial queda como antecedente histórico.

**¿Por qué la lechuga puede estar en exhibición y vencida a la vez?**  
El estado indica dónde está el lote en el proceso. La condición de venta depende también de la calidad. Una hortaliza recibida el 8 de diciembre con tres días de vida útil vence el 11. El 10 le queda un día y el 11 vale $0 y se bloquea la etiqueta. El encargado registra el retiro físico por separado.

**¿Cómo se aplican la herencia, el polimorfismo y la interfaz?**  
La clase abstracta `LoteProducto` reúne código, producto, peso, precio, proveedor y estado. `Fruta` y `Hortaliza` implementan `valorAntesDeRedondear()`. La tabla llama al mismo método `calcularValorLote()` y cada objeto aplica la fórmula que le corresponde. `VerificableCalidad` exige evaluar la aptitud y generar la etiqueta. El modelo impide generar una etiqueta para un lote no apto.

**¿Cómo se calcula el precio?**  
El kiwi refrigerado de 3 kg a $1.000 por kilo suma $150 por kilo y vale $3.450. Una pera madura refrigerada de 10 kg a $1.000 vale $11.500 antes de aplicar la rebaja del 15 % y $9.775 después. Una acelga orgánica de 10 kg a $1.000 con un día restante suma el 20 % y luego descuenta $100 por kilo, con un resultado de $11.000.

**¿Qué diferencia hay entre sobrecarga y sobrescritura?**  
La sobrecarga ofrece `calcularValorLote()` y `calcularValorLote(double)` con parámetros distintos. El segundo permite simular una rebaja. La sobrescritura aparece cuando cada subtipo redefine `valorAntesDeRedondear()`.

**¿Cómo se evita duplicar proveedores?**  
El RUT se normaliza y se verifica por módulo 11. Se multiplican los dígitos del cuerpo de derecha a izquierda por los factores del 2 al 7, reiniciando la serie. Al restar de 11 el resto de la suma dividida por 11, el resultado 11 corresponde a 0 y el 10 a K. La restricción de unicidad evita dos registros con el mismo RUT. Kiwi y limón comparten un proveedor mediante la clave foránea `proveedor_id`.

**¿Qué sucede al guardar?**  
El controlador lee el formulario y construye el objeto. El modelo valida sus datos. El repositorio coordina los DAO, que ejecutan SQL parametrizado mediante JDBC. El alta del proveedor y la escritura del lote comparten conexión y transacción. Si falla la segunda escritura, el rollback revierte la primera. La vista vuelve a consultar la base después de guardar.

**¿Cómo se protege un lote agotado durante una edición simultánea?**  
La edición de datos omite la columna de estado. El avance comprueba el estado anterior en la condición del UPDATE. Esto evita reabrir un lote al guardar una edición antigua. Dos modificaciones del mismo precio todavía podrían sobrescribirse.

## Demostración individual con los datos de prueba

1. Con el buscador vacío, seleccionar FRUTA y RECIBIDO. Con los seis registros de la última prueba deben quedar manzana, kiwi y limón, por $11.450 en total.
2. Buscar Huerto de Prueba. Deberían quedar el kiwi y el limón, por $5.450. Elegir el limón y simular 10 %. El resultado esperado es $1.800 y la tabla debe conservar $2.000.
3. Quitar la búsqueda y elegir HORTALIZA y EN_EXHIBICION. Revisar las condiciones de la acelga y la lechuga. Intentar generar una etiqueta de un lote vencido para demostrar el bloqueo.
4. En Nuevo lote, elegir Hortaliza, completar datos válidos y escribir una fecha posterior a hoy en formato DD/MM/AAAA. Comprobar el rechazo. Repetir con 31/02/2026 y comprobar el error de fecha.
5. En IntelliJ ejecutar `PruebaModelo.main()`. La versión de cierre incluye 23 comprobaciones. El informe anterior conserva la captura histórica de las primeras 15.

## Prueba de dos sesiones en un solo equipo

Usar un lote ficticio reservado para la prueba. Abrir dos instancias de Launcher conectadas a la misma base. Si IntelliJ propone detener la primera, habilitar la ejecución de varias instancias en la configuración de Launcher antes de continuar.

1. En la primera ventana abrir Editar sobre el lote en exhibición. Dejar el formulario abierto.
2. En la segunda ventana recargar, seleccionar el mismo lote y confirmar el retiro total. Esta acción lo deja agotado.
3. En la primera ventana ajustar el precio del lote de prueba y guardar. Recargar ambas ventanas y verificar que el estado siga AGOTADO.
4. Registrar el resultado. Dos equipos con bases locales independientes no comparten los cambios.

[Informe con 28 capturas](avance-grupo04/Informe_Grupo04.pdf) · [Capturas originales y recortes](avance-grupo04/Capturas_Grupo04.zip)
