# Pago de nóminas: procesos e hilos

Aplicación de consola escrita en Java que simula la generación y el procesamiento de un lote de transferencias para el pago de nóminas. La generación y el procesamiento se ejecutan en procesos separados; el procesamiento distribuye las transferencias entre varios hilos.

## Requisitos

- JDK 24.
- Apache Maven.

## Compilar

Desde la raíz del proyecto, ejecuta:

```powershell
mvn clean package
```

## Ejecutar

Desde la raíz del proyecto, inicia la aplicación con:

```powershell
java -cp target/classes PagoNominas.Principal
```

La aplicación solicita los siguientes datos:

1. Nombre del fichero de transferencias (por defecto, `transfer_data`).
2. Ruta del directorio de trabajo (por defecto, `./`).
3. Número de transferencias que se generarán.
4. Número de hilos trabajadores.

Los dos últimos valores deben ser enteros mayores que cero. Por ejemplo, se puede indicar `transfer_data`, `./datos/`, `10` y `4`. El directorio indicado se crea si todavía no existe.

La clase de entrada coordina dos procesos secundarios:

- `Sub_AppGeneracionFT` genera el lote ficticio y crea un fichero de bloqueo mientras escribe.
- `SubApProcFT` espera a que el lote esté disponible y lo procesa con el número de trabajadores indicado.

El generador simula una espera de uno a cinco segundos y tiene una probabilidad del 30 % de fallar intencionadamente. Si genera el lote, cada línea contiene una cuenta y un importe separados por punto y coma, por ejemplo `1626990151;2033.18`. Las cuentas que empiezan por `1` se clasifican como internas y las que empiezan por `2`, como externas. El saldo disponible se genera aleatoriamente; las transferencias que no se pueden pagar se clasifican como «sin saldo».

## Archivos de salida

En el directorio de trabajo indicado se crean o actualizan:

- `internas.txt`: transferencias a cuentas internas.
- `externas.txt`: transferencias a cuentas externas.
- `sinSaldo.txt`: transferencias que no se pudieron pagar.
- `transferencias.lock`: fichero temporal que señala que el generador está escribiendo; se elimina al terminar la generación.

Los tres ficheros de clasificación se amplían al final en cada ejecución. El lote de entrada se mueve, una vez procesado, a `transferenciasProcesadas` en el directorio padre de la ruta de trabajo, con un prefijo de fecha y hora en milisegundos. La aplicación también muestra por consola estadísticas por trabajador y un total del lote.

Para mantener separados los resultados de distintas ejecuciones, utiliza un directorio de trabajo nuevo o vacíalo antes de volver a ejecutar. Por ejemplo, `./datos/` evita modificar los ficheros de ejemplo que ya están en `src/main/java/ficheros/`.

## Estructura del proyecto

```text
src/main/java/
├── PagoNominas/
│   ├── Principal.java                 # Entrada y coordinación de procesos
│   ├── Sub_AppGeneracionFT.java        # Proceso generador de transferencias
│   ├── SubApProcFT.java                # Proceso procesador del lote
│   ├── DirectorDeProcesamiento.java    # Coordinación segura entre trabajadores
│   ├── Trabajador.java                 # Procesamiento concurrente de transferencias
│   └── Utilidades_App.java              # Generación de ficheros e informes
├── ficheros/                           # Ficheros de ejemplo
└── transferenciasProcesadas/           # Ejemplo de lote archivado
```