# Prototipo Encargado - Kiosco San Antonio

Prototipo navegable realizado en **Java Swing estándar** para demo académica del rol **Encargado**.

## Importante
Este proyecto es **no funcional** a nivel de negocio real:
- No usa base de datos.
- No tiene persistencia.
- No implementa login.
- No usa frameworks externos.
- Solo simula pantallas, navegación y acciones con datos mock.

## Pantallas incluidas
1. Menú principal del Encargado (con campanita de notificaciones).
2. Aprobación/Rechazo de apertura de cuenta corriente.
3. Registro de consumo personal.
4. Informe de cierre de caja (Tarea 2), con opción de imprimir o descargar en PDF.
5. Consulta de productos consumidos y vencidos por período.

## Cierre de caja (Tarea 2)
- Al iniciar, la campanita avisa el último cierre de caja: el de hoy si ya son las 23:00 hs o más, si no el de ayer. Así el aviso llega aunque a las 23:00 hs el sistema estuviera cerrado.
- Con el sistema abierto, un `javax.swing.Timer` revisa cada 30 segundos y avisa el cierre del día al llegar las 23:00 hs.
- Al elegir la notificación se abre el informe de esa jornada: subtotales de ingresos y de egresos por medio de pago (incluso los de $ 0), total de ingresos, total de egresos y total neto.
- "Imprimir" abre el diálogo de impresión. "Descargar PDF" usa la impresora virtual "Microsoft Print to PDF" de Windows 10.
- Los importes son simulados (cambian según la fecha).

## Estructura
- `src/main/java/prototipo/kiosco/VentanaPrincipalEncargado.java`: clase principal ejecutable.
- `src/main/java/prototipo/kiosco/Panel*.java`: pantallas Swing.
- `src/main/java/prototipo/kiosco/EstilosUI.java`: estilos visuales simples compartidos.
- `src/main/java/prototipo/kiosco/NavegadorPantallas.java`: interfaz de navegación.
- `pom.xml`: configuración del proyecto Maven.

## Cómo ejecutar con Maven
```bash
mvn clean compile
mvn exec:java
```

## Abrir en NetBeans (Maven)
1. Abrir NetBeans.
2. Elegir **File > Open Project**.
3. Seleccionar la carpeta raíz de este repositorio.
4. Ejecutar el proyecto como aplicación Maven.
