-- Datos ficticios opcionales. Ejecutar una vez en una base de práctica.
USE verduleria_eft;
START TRANSACTION;
INSERT INTO proveedor (rut,nombre,telefono,zona_origen)
VALUES ('12345678-5','Proveedor de práctica','912345678','Quillota');
SET @proveedor_demo = LAST_INSERT_ID();
INSERT INTO lote_producto
(codigo_lote,proveedor_id,tipo,producto,peso_inicial_kg,precio_kg,madurez,refrigerada)
VALUES ('LOT-001',@proveedor_demo,'FRUTA','Pera',10,1000,'MADURA',1);
INSERT INTO lote_producto
(codigo_lote,proveedor_id,tipo,producto,peso_inicial_kg,precio_kg,estado,cultivo,fecha_recepcion,dias_vida_util)
VALUES ('LOT-002',@proveedor_demo,'HORTALIZA','Acelga',10,1000,'EN_EXHIBICION','ORGANICO',CURRENT_DATE,3),
       ('LOT-003',@proveedor_demo,'HORTALIZA','Lechuga',10,1000,'EN_EXHIBICION','TRADICIONAL',CURRENT_DATE - INTERVAL 3 DAY,3);
COMMIT;
