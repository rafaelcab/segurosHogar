# seguroHogar-App

Proyecto Gradle multimodulo con dos aplicaciones Spring Boot:

- `segurohogar-backend`: backend con Spring Web y Spring Data JPA.
- `segurohogar-frontend`: frontend MVC con Thymeleaf y Spring Web MVC.

La raiz del repositorio actua como proyecto padre y orquesta la construccion, las pruebas y la ejecucion de ambos modulos.

## Requisitos

- `Git`
- `Java 21`
- `PowerShell`

No hace falta instalar Gradle manualmente porque el proyecto incluye el wrapper `gradlew` y `gradlew.bat` en la raiz.

## Clonar el proyecto

Abre PowerShell y ejecuta:

```powershell
git clone https://github.com/rafaelcab/segurosHogar.git
Set-Location .\seguroHogar-App
```

Si ya tienes el repositorio en local, entra directamente en la carpeta raiz del proyecto:

```powershell
Set-Location C:\ruta\hasta\seguroHogar-App
```

## Comprobar Java

Antes de construir el proyecto, conviene verificar que Java 21 esta disponible:

```powershell
java -version
```

## Construccion del proyecto con Gradle

Todos los comandos deben ejecutarse desde la raiz del repositorio, donde estan `settings.gradle`, `build.gradle` y `gradlew.bat`.

### Limpiar y compilar todo el proyecto

```powershell
.\gradlew.bat clean build
```

Este comando:

- limpia artefactos anteriores
- compila los dos modulos
- ejecuta los tests
- genera los jars en cada subproyecto

### Ver la estructura de modulos reconocida por Gradle

```powershell
.\gradlew.bat projects
```

### Construir solo un modulo

Backend:

```powershell
.\gradlew.bat :segurohogar-backend:build
```

Frontend:

```powershell
.\gradlew.bat :segurohogar-frontend:build
```

## Puesta en marcha desde terminal

Cada modulo es una aplicacion Spring Boot independiente y puede arrancarse con `bootRun`.

### Arrancar solo el backend

```powershell
.\gradlew.bat :segurohogar-backend:bootRun
```

### Arrancar solo el frontend

Abre una nueva terminal y ejecuta el siguiente comando:

```powershell
.\gradlew.bat :segurohogar-frontend:bootRun
```

### Arrancar backend y frontend a la vez

Los puertos ya estan definidos en la configuracion de cada modulo:

- backend en `8080`
- frontend en `8081`

Eso permite ejecutar ambos modulos simultaneamente sin pasar argumentos extra. Abre dos terminales PowerShell en la raiz del proyecto y ejecuta:

Terminal 1, backend en `http://localhost:8080`:

```powershell
.\gradlew.bat :segurohogar-backend:bootRun
```

Terminal 2, frontend en `http://localhost:8081`:

```powershell
.\gradlew.bat :segurohogar-frontend:bootRun
```

## Ejecutar los jars generados

Despues del build, los artefactos quedan en la carpeta `build/libs` de cada modulo.

Backend:

```powershell
java -jar .\segurohogar-backend\build\libs\segurohogar-backend-0.0.1-SNAPSHOT.jar
```

Frontend:

```powershell
java -jar .\segurohogar-frontend\build\libs\segurohogar-frontend-0.0.1-SNAPSHOT.jar
```

Como los puertos ya estan fijados en los `application.properties`, ambos jars tambien pueden ejecutarse a la vez sin parametros adicionales:

```powershell
java -jar .\segurohogar-frontend\build\libs\segurohogar-frontend-0.0.1-SNAPSHOT.jar
```

## Como esta organizado el proyecto multimodulo

La estructura principal es esta:

```text
seguroHogar-App/
|- build.gradle
|- settings.gradle
|- gradlew
|- gradlew.bat
|- gradle/
|- segurohogar-backend/
|  |- build.gradle
|  |- src/
|- segurohogar-frontend/
|  |- build.gradle
|  |- src/
```

## Papel de la raiz del proyecto

La raiz contiene la configuracion comun del build:

- `settings.gradle` declara el nombre del proyecto raiz y registra los modulos `segurohogar-backend` y `segurohogar-frontend`
- `build.gradle` define configuracion compartida para todos los proyectos
- `gradlew` y `gradlew.bat` permiten ejecutar Gradle de forma consistente sin instalarlo globalmente

En un proyecto multimodulo, la raiz es el punto de entrada recomendado para:

- compilar todo
- ejecutar tests
- lanzar tareas por modulo
- mantener una sola estructura de build

## Papel de cada submodulo

### `segurohogar-backend`

Este modulo contiene la aplicacion backend. Actualmente incluye:

- Spring Boot
- Spring Web
- Spring Data JPA
- H2 en runtime

Su clase principal es:

- `com.segurohogar.backend.SegurohogarBackendApplication`

### `segurohogar-frontend`

Este modulo contiene la aplicacion frontend server-side. Actualmente incluye:

- Spring Boot
- Spring Web MVC
- Thymeleaf

Su clase principal es:

- `com.segurohogar.frontend.SegurohogarFrontendApplication`

## Flujo de trabajo recomendado

Para trabajar con el proyecto desde PowerShell:

1. Entrar en la raiz del repositorio.
2. Ejecutar `.\gradlew.bat clean build`.
3. Arrancar el modulo que necesites con `bootRun`.
4. Si levantas los dos modulos a la vez, backend quedara en `8080` y frontend en `8081`.

## Alcance del proyecto

Cuenta con una serie de requisitos que se deben de cumplir:
1. Creacion de un nuevo parte.
2. Formulario para introduccir todo los datos, las preguntas deben de cambiar segun el tipo de indicente.
3. Poder adjuntar fotos de las evidencias y se debera guiar al usuario sobre que fotos/evindencias  deben de aportar (requisitos de las fotos cambian)
4. Podra consultar el estado de la solicitud
### Diferentes tipos de problemas:
1. Rotura de cristal o ventana
2. Avería en el baño
3. Rotura de mampara
4. Rotura de vitrocerámica
5. Daños por inundación / fuga de agua
6. Incendio / daños por humo o fuego

#### Formulario campos comunes:
    Campos comunes del formulario
    Tipo de incidente
    Fecha y hora
    Dirección
    Descripción
    Elemento dañado
    Fotografías
    Datos de contacto
    Observaciones
#### Campos especificos por tipo:
1. Rotura de cristal o ventana
    Tipo de cristal
    Ubicación (ventana, puerta, balcón, etc.)
    Tamaño aproximado
    ¿Está totalmente roto o agrietado?
    ¿Hay riesgo de caída o cortes?
2. Avería en el baño
    Tipo de sanitario (WC, lavabo, ducha, bañera)
    Tipo de problema:
        Fuga de agua
        Atasco
        Rotura
        Mal funcionamiento
    ¿El agua sigue corriendo? (Sí/No)
    ¿Se puede usar el sanitario? (Sí/No)
    Nivel de urgencia (bajo / medio / alto)
    Zona afectada (baño principal, secundario…)
3. Rotura de mampara
    Tipo de mampara (corredera, abatible, fija)
    Material
    ¿La puerta sigue funcionando?
    ¿Cristal templado fragmentado?
    ¿Impide usar ducha o baño?
4. Rotura de vitrocerámica
    Marca/modelo
    Número de fuegos afectados
    Tipo de daño (grieta, rotura, no funciona)
    ¿Funciona parcialmente?
    ¿Se produjo por golpe o por uso?
5. Daños por inundación / fuga de agua
    Origen del agua
    Zona afectada
    Tiempo estimado con fuga
    Elementos dañados
    ¿Sigue saliendo agua?
    ¿Se ha cortado el suministro?
6. Incendio / daños por humo o fuego
    Zona donde se originó
    Elemento que provocó el incidente
    Daños visibles
    ¿Hay mobiliario/electrodomésticos afectados?
    ¿Solo humo o también fuego?
    ¿Han intervenido bomberos?
