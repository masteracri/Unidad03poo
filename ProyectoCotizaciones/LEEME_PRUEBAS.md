# ProyectoCotizaciones — masteracri / Unidad03poo

Actualización de los puntos 28, 29 y 33. Se conserva el paquete
`com.mycompany.proyectodb`, la clase `jdlCotizacion`, el diseño original,
Java 11, el nombre de base de datos `sistemas` y la configuración original de
conexión. No contiene contraseñas reales ni binarios compilados.

## Instalación

1. Descomprime el ZIP en una carpeta nueva. Abre `ProyectoCotizaciones` en
   NetBeans con File > Open Project. También puedes copiar los dos archivos
   Java modificados y los archivos de pruebas/UML al proyecto existente.
2. Mantén MySQL iniciado y utiliza tu base de datos existente. Si aún no
   existe, ejecuta `Cotizacion.sql` (no elimina tablas ni registros).
3. Conserva tus variables de entorno `COT_DB_URL`, `COT_DB_USER` y
   `COT_DB_PASSWORD`. Los valores predeterminados de URL y usuario son
   `jdbc:mysql://127.0.0.1:3306/sistemas` y `cotizaciones`; la contraseña se
   obtiene del entorno. No guardes contraseñas en GitHub.
4. En NetBeans, Clean and Build y después Run Project.

## Puntos 28 y 29

`CotizacionDb.mostrarTabla(int status)` consulta mediante JDBC con
`PreparedStatement` y devuelve un `CachedRowSet` desconectado. `0` significa
activo y `1`, inactivo. Los métodos `buscarActivos` y `buscarNoActivos` delegan
al nuevo método. `jdlCotizacion.llenarTabla()` reemplaza `cargarTabla()` y
refresca las cinco columnas originales según el filtro, al iniciar y después
de guardar, cambiar estado o cambiar filtro. Se actualizó el UML.

## Punto 33: ejecutar las pruebas

Preferiblemente usar una base de pruebas, con el esquema de `Cotizacion.sql`
y un usuario con SELECT, INSERT, UPDATE y DELETE. La prueba crea y elimina
un registro con identificador aleatorio; no modifica otros registros. Si se
interrumpe la ejecución, puede quedar un registro con prefijo `PRUEBA-`.

Desde la carpeta ProyectoCotizaciones, con Maven, JDK 11 o superior, un
entorno gráfico y MySQL configurado:

```
mvn test-compile exec:java -Dexec.classpathScope=test -Dexec.mainClass=com.mycompany.proyectodb.PruebaBotones
```

También puede ejecutarse `PruebaBotones.java` desde Test Packages en NetBeans
con Run File, si la configuración de ejecución incluye el classpath de pruebas.
La ventana aparecerá y los botones se accionarán automáticamente. No interactúes
con la ventana mientras corre la prueba. Los diálogos esperados se responden
automáticamente. Se imprime `OK` por comprobación o una excepción si falla.

## Revisión manual ante el profesor

Usa un número de cotización único (por ejemplo, REV-033 si no existe),
precio 12000, porcentaje 20 y plazo 12 meses.

| Caso | Resultado esperado | Resultado real |
|---|---|---|
| Nuevo | Habilita los campos de captura | Pendiente |
| Limpiar | Vacía número, descripción y precio | Pendiente |
| Cancelar | Bloquea la captura y vuelve al inicio | Pendiente |
| Guardar con campos vacíos | Muestra mensaje de validación | Pendiente |
| Guardar alta | Aparece la cotización activa; pago inicial 2400, financiamiento 9600, mensual 800 | Pendiente |
| Buscar | Recupera los datos por número | Pendiente |
| Modificar y Guardar | Cambia descripción o precio sin duplicar el ID | Pendiente |
| Deshabilitar | Desaparece de Activas y aparece en Inactivas | Pendiente |
| Habilitar | Vuelve a Activas y desaparece de Inactivas | Pendiente |
| ComboBox | Muestra únicamente registros del estado elegido | Pendiente |
| Cerrar / No | La ventana permanece abierta | Pendiente |
| Cerrar / Sí | La ventana se cierra | Pendiente |

## Alcance de la verificación

La sintaxis de los archivos Java se verificó con `javac --release 11` y una
clase temporal que sustituye las llamadas de JDateChooser. Esa clase temporal
no forma parte del proyecto entregado. La compilación con las dependencias
reales de Maven y la prueba de integración con tu MySQL aún requieren ejecutarse
localmente. No se modificó ningún repositorio de GitHub en esta preparación.
