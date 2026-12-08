# Sistema de gestión veterinaria Mister Can

Aplicación de escritorio en Java para registrar clientes, mascotas, veterinarios, consultas y tratamientos, y consultar el historial médico y un reporte de atenciones.

Proyecto final de Programación Orientada a Objetos. Universidad César Vallejo, Chiclayo, Ingeniería de Sistemas, IV ciclo, 2026-II. Docente: Ing. José Dennis Estela Zumaeta.

> Todos los datos incluidos son ficticios.

![Pantalla de inicio](evidencias/capturas/01_inicio.png)

## Requisitos

- JDK 17 o superior
- Apache NetBeans con Maven (u otro entorno compatible)
- Conexión a internet en la primera compilación, para descargar FlatLaf 3.8

## Ejecutar en NetBeans

1. **File > Open Project** y seleccionar la carpeta `Veterinaria`.
2. Clic derecho sobre el proyecto y **Clean and Build**.
3. **Run Project** (F6).

Clase principal: `com.mycompany.veterinaria.VentanaPrincipal`.

Desde la terminal:

```sh
mvn clean package
java -jar target/Veterinaria.jar
```

El JAR ejecutado así usa la apariencia estándar de Swing; desde NetBeans se usa FlatLaf.

## Aplicación de la POO

| Concepto | Dónde |
| --- | --- |
| Herencia de dos niveles | `Persona` ← `Empleado` ← `Veterinario` |
| Abstracción | `Persona`, `Empleado`, `ArchivoTexto`, `PanelBase` |
| Interfaz | `Registrable`, en las cinco entidades |
| Polimorfismo | `aLineaArchivo()`, `obtenerRol()`, `guardar()` sobrecargado |
| Encapsulamiento | Atributos privados y setters con validación |
| Colecciones | Cinco `ArrayList` en `GestionVeterinaria` |
| Excepciones propias | `VeterinariaException` y cuatro subclases |
| MVC | Paneles, `ControladorVeterinaria`, `GestionVeterinaria` |

## Estructura

| Carpeta | Contenido |
| --- | --- |
| `src/main/java` | Código fuente |
| `src/main/resources` | Logotipo |
| `datos` | Cinco archivos TXT con datos ficticios |
| `docs` | JavaDoc (abrir `docs/index.html`) |
| `uml` | Diagramas en PNG y fuentes PlantUML |
| `pruebas` | Pruebas automáticas |
| `evidencias` | Resultados de las pruebas y capturas |

## Pruebas

Las pruebas trabajan en una carpeta temporal y no modifican `datos`. En Windows, desde PowerShell y la carpeta del proyecto:

```powershell
javac --release 17 -encoding UTF-8 -d target/pruebas (Get-ChildItem src/main/java -Recurse -Filter *.java).FullName pruebas/PersistenciaPrueba.java pruebas/GuiPrueba.java
java -cp target/pruebas PersistenciaPrueba
java -cp target/pruebas GuiPrueba
java -cp target/pruebas GuiPrueba resolucion
```

En Linux o macOS:

```sh
javac --release 17 -encoding UTF-8 -d target/pruebas $(find src/main/java -name '*.java') pruebas/*.java
java -cp target/pruebas PersistenciaPrueba
```

Resultado registrado: 90 comprobaciones correctas en Linux con JDK 21 (43 de persistencia, 26 de interfaz y 7 en cada una de tres resoluciones).

## Limitaciones

- No permite editar ni eliminar registros.
- No tiene inicio de sesión.
- Admite una sola ventana abierta a la vez.

## Integrantes

- Chavesta Rodriguez, Jheferson Alejandro
- Guevara Guzmán, Nilson Augusto
- Infantes Abanto, Julio Anthony
- Julca Ayay, Abigay
- Olivera Ipanague, Piero Stefano
- Rimarachin Sanchez, Maria del Carmen Isolina
