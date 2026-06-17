implementar un proyecto monolítico compacto utilizando JAVA con Spring Boot 3.x, Java 21 (o superior) y el motor de plantillas Thymeleaf para el frontend integrado en el mismo artefacto, utilizando H2 como base de datos local y liviana. El proyecto debe modelar un "Sistema de Venta de Entradas de Cine" con fines educativos.

Aplica estrictamente una arquitectura en capas basada en el patrón Modelo-Vista-Controlador (MVC), integrando además los patrones Service y Repository mediante Spring Data JPA.

Sigue las especificaciones detalladas a continuación para cada capa:

1. CONFIGURACIÓN GENERAL Y PERSISTENCIA:
- Archivo 'application.properties' configurado para mapear una base de datos H2 local .
- Estrategia de inicialización de Hibernate: 'update' para autogenerar las tablas.
- Incluir las dependencias necesarias en el pom.xml: spring-boot-starter-web, spring-boot-starter-thymeleaf, spring-boot-starter-data-jpa, el driver para H2 y el dialecto comunitario de Hibernate para H2.

2. CAPA MODELO (Entidades):
Crea la entidad 'Pelicula' con los siguientes atributos:
- id (Long, Llave primaria, autoincremental).
- titulo (String).
- genero (String).
- capacidadSala (int).
- entradasVendidas (int).
- Incluir un método calculado 'getAsientosDisponibles()' que retorne (capacidadSala - entradasVendidas).

3. CAPA REPOSITORY (Acceso a Datos):
Crea la interfaz 'PeliculaRepository' que herede de 'CrudRepository<Pelicula, Long>'. Debe permanecer limpia para demostrar el funcionamiento de los métodos CRUD automáticos de Spring Data JPA.

4. CAPA SERVICE (Lógica de Negocio):
Crea la clase 'PeliculaService' anotada con @Service que inyecte el repositorio por constructor. Debe incluir métodos para:
- Listar todas las películas.
- Guardar o actualizar una película.
- Buscar película por ID.
- Eliminar película por ID.
- Método de negocio 'venderEntrada(Long id, int cantidad)': Debe buscar la película, validar si la cantidad solicitada no supera los asientos disponibles, incrementar 'entradasVendidas' y persistir el cambio. Retornar un booleano que indique si la operación fue exitosa.

5. CAPA CONTROLLER (Control de Flujo Web):
Crea la clase 'CineController' anotada con @Controller ( RestController) para interactuar con Thymeleaf. Debe manejar las siguientes rutas:
- GET "/" : Envía al modelo la lista de películas, un objeto vacío 'nuevaPelicula' para el formulario, y renderiza la vista "index".
- POST "/pelicula" : Recibe el objeto película desde el formulario y lo procesa mediante el servicio.
- delete "/pelicula/{id}" : Elimina la película por ID usando el servicio.
- POST "/pelicula/comprar" : Recibe el ID de la película y la cantidad de entradas a comprar como parámetros de formulario. Llama al método del servicio.

6. CAPA VISTA (Frontend Integrado):
Genera   archivos HTML5 en 'src/main/resources/templates/' compatible con Thymeleaf.
- Debe incluir estilos CSS no embebidos (limpios y modernos, usando flexbox o CSS grid) distribuidos en dos columnas: la izquierda para el formulario de alta de película (CRUD), y la derecha para la tabla de cartelera.
- La tabla debe listar las películas mostrando sus datos, los asientos disponibles en formato "disponibles/capacidad", un microformulario inline para ingresar la cantidad y el botón "Vender" (el cual debe deshabilitarse mediante 'th:disabled' si no hay asientos).
- Incluir un botón o enlace estético para eliminar películas con una confirmación nativa en JavaScript.

Genera el código limpio, aplicando inyección por constructor y nombres de paquetes estándar de la industria (model, repository, service, controller).
al finalizar crea la documentacion del backend y frontend,incluye digramadas de secuencia, actividad y estado, para describir los procesos de la integracion entre el backend y frontend. tambien incluye un diagrama de la arquitectura.
prepara un glosario de terminos con sus defiginiciones, por ejemplo: MVC, JPA, patron repositorio, patron servicio, inyeccion de dependencia, @service ,crud ,jpa, controller, 
model,entity, @component, @controller, @repository, @service, persistir, etc.
incluye un apartado de las tecnologias utilizadas.
incluye manuales de como inciar y probar el proyecto localmente con scripts de inicio
elabora un plan de implementacion.