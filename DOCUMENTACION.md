# Documentación Técnica: Sistema de Venta de Entradas de Cine

Este documento detalla la arquitectura, diagramas de flujo, glosario técnico y manual de operación para el proyecto educativo del **Sistema de Venta de Entradas de Cine**.

---

## 1. Diagrama de la Arquitectura

El proyecto está diseñado bajo una arquitectura limpia en capas utilizando el patrón **Modelo-Vista-Controlador (MVC)**, además de los patrones de diseño **Service** (Capa de Negocio) y **Repository** (Capa de Persistencia).

```mermaid
graph TD
    subgraph pres ["Capa de Presentación (Frontend & Controller)"]
        UI["Vista: Thymeleaf HTML5 + CSS3"] <--> Controller["CineController (@Controller)"]
    end

    subgraph logic ["Capa de Lógica de Negocio"]
        Controller <--> Service["PeliculaService (@Service)"]
    end

    subgraph access ["Capa de Acceso a Datos (Persistencia)"]
        Service <--> Repo["PeliculaRepository (@Repository)"]
        Repo <--> JPA["Spring Data JPA / Hibernate"]
    end

    subgraph db ["Base de Datos"]
        JPA <--> H2[("Base de Datos H2 Local")]
    end

    style UI fill:#2a2f45,stroke:#6366f1,stroke-width:2px,color:#fff
    style Controller fill:#2a2f45,stroke:#a855f7,stroke-width:2px,color:#fff
    style Service fill:#222533,stroke:#10b981,stroke-width:2px,color:#fff
    style Repo fill:#222533,stroke:#f59e0b,stroke-width:2px,color:#fff
    style JPA fill:#1a1c24,stroke:#6b7280,stroke-width:1px,color:#fff
    style H2 fill:#0f172a,stroke:#3b82f6,stroke-width:2px,color:#fff
```

---

## 2. Diagramas de Procesos e Integración

### A. Diagrama de Secuencia: Proceso de Venta de Entradas

Este diagrama muestra el flujo de interacción desde que el usuario realiza la compra en el navegador hasta que la transacción se guarda en la base de datos y se actualiza la interfaz.

```mermaid
sequenceDiagram
    autonumber
    actor Usuario
    participant Vista as "Vista (index.html)"
    participant Controller as "CineController"
    participant Service as "PeliculaService"
    participant Repo as "PeliculaRepository"
    participant DB as "Base de Datos H2"

    Usuario->>Vista: Ingresa cantidad y presiona "Vender"
    Vista->>Controller: POST /pelicula/comprar (id, cantidad)
    Note over Controller: Inicia transacción
    Controller->>Service: venderEntrada(id, cantidad)
    Service->>Repo: findById(id)
    Repo->>DB: SELECT * FROM peliculas WHERE id = ?
    DB-->>Repo: Datos de Pelicula
    Repo-->>Service: Objeto Pelicula
    
    alt Asientos Disponibles >= Cantidad
        Note over Service: Incrementa entradasVendidas
        Service->>Repo: save(pelicula)
        Repo->>DB: UPDATE peliculas SET entradas_vendidas = ? WHERE id = ?
        DB-->>Repo: Confirmación de actualización
        Repo-->>Service: Pelicula guardada
        Service-->>Controller: true (Éxito)
        Controller->>Controller: Agrega mensaje flash de éxito
    else Asientos Insuficientes
        Service-->>Controller: false (Error)
        Controller->>Controller: Agrega mensaje flash de error
    end
    
    Controller-->>Vista: REDIRECT /
    Vista->>Controller: GET /
    Controller->>Service: listarTodas()
    Service->>Repo: findAll()
    Repo->>DB: SELECT * FROM peliculas
    DB-->>Repo: Lista de Peliculas
    Repo-->>Service: Lista de Objetos Pelicula
    Service-->>Controller: Lista de Peliculas
    Controller->>Vista: Renderiza plantilla index con datos actualizados
    Vista-->>Usuario: Muestra cartelera actualizada y mensaje flash
```

---

### B. Diagrama de Actividad: Registrar Nueva Película

Muestra la lógica detallada del alta de una nueva película, incluyendo la validación y el mapeo.

```mermaid
stateDiagram-v2
    [*] --> LlenarFormulario: Usuario llena campos en Vista
    LlenarFormulario --> PresionarGuardar: Clic en "Guardar Película"
    PresionarGuardar --> RecibirDatos: POST /pelicula en CineController
    RecibirDatos --> ValidarCampos: ¿Datos completos y válidos?
    
    state ValidarCampos {
        [*] --> VerificarTipos
        VerificarTipos --> CapacidadPositiva: Capacidad Sala >= 1
    }
    
    ValidarCampos --> GuardarBaseDatos: Sí
    ValidarCampos --> MostrarError: No (Ej. error de binding)
    
    GuardarBaseDatos --> InvocarService: service.guardar(nuevaPelicula)
    InvocarService --> InvocarRepository: repository.save(pelicula)
    InvocarRepository --> InsertarSQL: INSERT INTO peliculas
    InsertarSQL --> ConfirmarExito: Éxito en DB
    
    ConfirmarExito --> RedirigirHome: Redirección 302 a "/"
    MostrarError --> RedirigirHome
    
    RedirigirHome --> CargarModel: Obtener todas las películas del repositorio
    CargarModel --> RenderizarVista: Thymeleaf procesa HTML
    RenderizarVista --> [*]: Mostrar cartelera con la nueva película
```

---

### C. Diagrama de Estado: Capacidad de una Sala de Cine

El ciclo de vida del estado de una película en cartelera basado en la relación entre sus entradas vendidas y su capacidad total.

```mermaid
stateDiagram-v2
    [*] --> Creada : Nueva Película en Cartelera (Entradas Vendidas = 0)
    Creada --> ConAsientosDisponibles : Capacidad > Entradas Vendidas
    
    state ConAsientosDisponibles {
        [*] --> AsientosLibres
        AsientosLibres --> VentaParcial : Venta exitosa de N entradas
        VentaParcial --> AsientosLibres : Asientos Disponibles > 0
    }
    
    ConAsientosDisponibles --> SalaLlena : Entradas Vendidas == Capacidad
    SalaLlena --> Retirada : Click en "Retirar" (Eliminar película)
    ConAsientosDisponibles --> Retirada : Click en "Retirar"
    
    state SalaLlena {
        Note: El botón "Vender" se deshabilita automáticamente (th:disabled)
    }

    Retirada --> [*] : Eliminada físicamente de H2
```

---

## 3. Glosario de Términos (Fines Educativos)

*   **MVC (Modelo-Vista-Controlador)**: Patrón de arquitectura de software que separa la aplicación en tres componentes principales: el **Modelo** (datos y reglas de negocio), la **Vista** (representación visual de la información, en este caso Thymeleaf) y el **Controlador** (gestiona las peticiones del usuario, manipula el modelo y actualiza la vista).
*   **JPA (Java Persistence API)**: Especificación estándar de Java para la persistencia de datos orientada a objetos (ORM). Facilita el mapeo de tablas relacionales a clases y objetos Java de manera declarativa.
*   **Hibernate**: Proveedor y motor ORM más popular en Java. Es la implementación de referencia que Spring Data JPA utiliza por debajo para traducir el mapeo de objetos a sentencias SQL correspondientes de la base de datos (H2 en este caso).
*   **Patrón Repositorio (Repository Pattern)**: Abstracción que simula una colección de objetos de negocio en memoria, aislando la lógica de acceso a datos de la capa superior. Spring Data JPA implementa este patrón a través de la interfaz `CrudRepository`, generando automáticamente las sentencias SQL para operaciones de guardado, lectura, actualización y borrado.
*   **Patrón Servicio (Service Pattern)**: Capa intermedia que encapsula la lógica de negocio y las transacciones de la aplicación. Los servicios consumen repositorios y orquestan operaciones complejas, asegurando que las reglas de negocio estén separadas del controlador web.
*   **Inyección de Dependencias (Dependency Injection - DI)**: Patrón de diseño donde el framework (Spring Core Container) se encarga de crear, administrar e inyectar las dependencias o beans necesarios en una clase. En este proyecto se utiliza la **Inyección por Constructor**, la cual es el estándar moderno recomendado porque facilita las pruebas unitarias y garantiza la inmutabilidad de los servicios.
*   **Persistir**: Acción de guardar permanentemente el estado de un objeto en un medio físico no volátil (como un archivo o una base de datos relacional), de modo que persista más allá del tiempo de ejecución del proceso.
*   **CRUD (Create, Read, Update, Delete)**: Acrónimo que describe las cuatro funciones básicas de la persistencia de datos (Crear, Leer, Actualizar y Eliminar).
*   **@Transactional**: Anotación de Spring Framework utilizada para definir el alcance transaccional de un método o clase. Asegura que todas las operaciones de base de datos dentro de su ejecución se comporten como una única unidad atómica (todo se guarda con éxito o nada se guarda). Si durante el proceso ocurre un fallo, error o excepción, el framework aplica automáticamente un *Rollback* (reversión de cambios), garantizando la consistencia y la integridad de los datos en la base de datos local.
*   **H2 Database**: Motor de bases de datos relacionales escrito en Java. Es liviano, extremadamente rápido y se puede ejecutar de forma embebida o como archivo local, lo que la hace idónea para entornos educativos y de desarrollo rápido.
*   **Beans (Componentes en Spring)**: Objetos que forman la columna vertebral de la aplicación y que son gestionados por el contenedor de inversión de control (IoC) de Spring.
*   **Anotaciones Clave de Spring**:
    *   `@Component`: Anotación genérica que indica que una clase es un componente autogestionado por Spring (un Bean).
    *   `@Controller`: Especialización de `@Component` utilizada para marcar controladores web MVC que devuelven plantillas y recursos visuales (como archivos HTML Thymeleaf).
    *   `@Service`: Especialización de `@Component` que identifica a una clase que contiene lógica de negocio o servicios transaccionales.
    *   `@Repository`: Especialización de `@Component` encargada del acceso a datos. Captura excepciones de persistencia relacional y las traduce a la jerarquía de excepciones de Spring.
    *   `@Entity`: Anotación de JPA que especifica que una clase de Java corresponde a una tabla de la base de datos relacional.
    *   `@Id` y `@GeneratedValue`: Definen que un atributo es la llave primaria de la entidad y especifica su estrategia de autoincremento (en este caso, `GenerationType.IDENTITY`).

---

## 4. Tecnologías Utilizadas

*   **Java 21/25**: Lenguaje de programación base, aprovechando características modernas.
*   **Spring Boot 3.2.5**: Framework de desarrollo rápido que autoconfigura dependencias y levanta un servidor de pruebas de manera compacta.
*   **Thymeleaf 3.x**: Motor de plantillas XML/XHTML/HTML5 que procesa dinámicamente el HTML en el lado del servidor antes de enviarlo al cliente.
*   **Spring Data JPA / Hibernate 6.x**: Capa de persistencia relacional y mapeo de base de datos.
*   **H2 Database (v2.2.224)**: Base de datos SQL local embebida y persistida en archivo.
*   **Apache Maven 3.9.6**: Herramienta de automatización de compilación y gestión de dependencias.
*   **Vanilla CSS3 (Flexbox & CSS Grid)**: Diseño de la interfaz web adaptativo (responsivo) con efectos visuales premium (glassmorphism) y animaciones fluidas sin depender de frameworks externos.

---

## 5. Manual de Operación y Pruebas Locales

### A. Estructura de Directorios Clave

*   `c:\Users\Romina\vibe\proyectoCine\src\main\java\com\cine\`: Código fuente Java.
*   `c:\Users\Romina\vibe\proyectoCine\src\main\resources\templates\index.html`: Plantilla Thymeleaf.
*   `c:\Users\Romina\vibe\proyectoCine\src\main\resources\static\css\styles.css`: Estilos visuales.
*   `c:\Users\Romina\vibe\proyectoCine\data\`: Contiene los archivos físicos de la base de datos H2 (`cinedb.mv.db`).

### B. Cómo Iniciar el Proyecto

1.  Asegúrate de estar en el directorio raíz del proyecto (`c:\Users\Romina\vibe\proyectoCine\`).
2.  Ejecuta el script de inicio rápido haciendo doble clic en el archivo [run.bat](file:///c:/Users/Romina/vibe/proyectoCine/run.bat) en tu explorador de archivos, o ejecuta lo siguiente en tu consola (PowerShell o CMD):
    ```bash
    .\run.bat
    ```
3.  El script configurará automáticamente las rutas de Java compilado y Maven embebido, compilará y ejecutará el servidor Tomcat en el puerto **8080**.
4.  Una vez que visualices en consola `Started CineApplication in X.XXX seconds`, abre tu navegador preferido y dirígete a:
    **`http://localhost:8080`**

### C. Cómo Realizar Pruebas Locales

1.  **Dar de Alta Película**:
    *   En el formulario de la izquierda ("Agregar Película"), escribe un título, género y una capacidad (ej. *Capacidad: 10*).
    *   Haz clic en "Guardar Película". La página se recargará y la verás en la cartelera derecha con una barra de capacidad vacía (0/10) y el mensaje de confirmación de color verde.
2.  **Vender Entradas (Venta Exitosa)**:
    *   En la fila de la película agregada, ingresa el número `4` en el formulario rápido de venta y haz clic en "Vender".
    *   Comprueba que los asientos se actualizan a `6/10` y la barra de progreso se llena en un 40%.
3.  **Límite de Sala (Validación)**:
    *   En la misma película, intenta ingresar la cantidad `8` en el campo y haz clic en "Vender".
    *   Dado que solo quedan 6 asientos disponibles, la validación del formulario HTML5 de tipo `max="6"` (generado dinámicamente con Thymeleaf) evitará que se envíe el formulario, mostrando una burbuja nativa del navegador advirtiendo que el valor máximo es 6.
4.  **Consola H2 (Acceso de Administración)**:
    *   Mientras el servidor esté corriendo, puedes ingresar a: `http://localhost:8080/h2-console`.
    *   Ingresa el JDBC URL como `jdbc:h2:file:./data/cinedb`, mantén el usuario `sa` y la contraseña en blanco.
    *   Haz clic en "Connect". Podrás examinar la estructura relacional de la tabla `PELICULAS` generada por Hibernate y hacer consultas SQL.
5.  **Retirar Película de Cartelera**:
    *   Haz clic en el botón rojo "Retirar" en la tabla.
    *   Aparecerá una confirmación nativa de JavaScript en el navegador. Haz clic en "Aceptar".
    *   La película se eliminará físicamente de la base de datos H2 y la tabla de cartelera volverá a estar limpia.
