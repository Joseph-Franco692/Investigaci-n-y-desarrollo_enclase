# Informe Técnico: Paradigmas Reactivos, Funcionales y Síncronos

## 1. Paradigmas: Modelo Bloqueante vs Modelo Reactivo No Bloqueante

### Modelo Bloqueante (Síncrono / Thread-per-request)
El modelo bloqueante tradicional, predominante en aplicaciones clásicas como las basadas en Servlets y Tomcat, asigna un hilo de ejecución completo por cada solicitud entrante.
*   **Funcionamiento**: Cuando una petición necesita acceder a un recurso lento (como una base de datos o API externa), el hilo se bloquea y permanece inactivo en espera (espera síncrona) hasta que se completa la operación de I/O.
*   **Ventajas**: Es fácil de entender, debugear (stack traces secuenciales claros) y programar.
*   **Limitaciones**: Poca escalabilidad concurrente. Si hay muchas peticiones simultáneas, el servidor puede agotar su "Thread Pool" (reserva de hilos). Mantener hilos bloqueados consume memoria (context switching y stack de hilo).

### Modelo Reactivo No Bloqueante (Asíncrono / Event-loop)
El modelo reactivo (usado por WebFlux y Netty) se basa en un paradigma asíncrono impulsado por eventos con un número muy reducido de hilos (generalmente equivalente al número de núcleos del procesador).
*   **Funcionamiento**: Cuando se necesita una operación de I/O, el hilo delega la tarea y queda libre inmediatamente para atender otras peticiones. Una vez que la operación de I/O finaliza, se dispara un evento o callback y un hilo disponible retoma el procesamiento de la respuesta.
*   **Ventajas**: Altísima escalabilidad y eficiencia de recursos. Puede manejar miles de conexiones concurrentes con un mínimo consumo de memoria y CPU.
*   **Limitaciones**: Curva de aprendizaje empinada, mayor complejidad para rastrear errores (stack traces fragmentados) y todo el ecosistema (incluyendo base de datos y clientes HTTP) debe ser asíncrono para no romper la cadena no bloqueante.

**Diagrama Elaboración Propia:**
```mermaid
graph TD
    subgraph "Modelo Bloqueante (Tomcat / Servlet)"
    A[Cliente] -->|Petición 1| B(Hilo 1: Asignado)
    A -->|Petición 2| C(Hilo 2: Asignado)
    B -->|Bloqueado esperando BD| D[(Base de Datos)]
    C -->|Bloqueado esperando BD| D
    D -.->|Respuesta| B
    D -.->|Respuesta| C
    B -.->|Response| A
    C -.->|Response| A
    end

    subgraph "Modelo Reactivo No Bloqueante (Netty / WebFlux)"
    E[Cliente] -->|Peticiones concurrentes| F((Event Loop / Thread Pool Pequeño))
    F -->|Inicia Consulta BD y se libera| G[(Base de Datos Asíncrona R2DBC)]
    G -.->|Evento de completado (Callback)| F
    F -.->|Response (onNext/onComplete)| E
    end
```

## 2. Caso Real de Adopción de Programación Reactiva
**Caso de Estudio: Netflix (API Gateway)**

Netflix es uno de los pioneros y principales promotores de la arquitectura reactiva en el backend, siendo los creadores originales de RxJava. Netflix migró su capa de API (Edge API) de un modelo basado en bloqueos (Tomcat) a un modelo reactivo no bloqueante (basado en RxJava y posteriormente WebFlux/Project Reactor).

**Motivación**:
Netflix recibe millones de solicitudes de dispositivos de streaming simultáneamente. Cada petición para obtener el perfil de un usuario, sugerencias o el catálogo requiere múltiples llamadas internas a microservicios. En el modelo síncrono, si un microservicio interno se demoraba, el hilo del API Gateway se bloqueaba, saturando los recursos de la capa de borde.

**Solución Reactiva**:
Al adoptar programación reactiva, el API Gateway puede componer asíncronamente múltiples respuestas de distintos microservicios utilizando un modelo no bloqueante y contrapresión. Esto redujo drásticamente el consumo de memoria y aumentó la resiliencia y el throughput del sistema.

*Fuentes Confidenciales:*
1.  Netflix Technology Blog. (2013). *Functional Reactive in the Netflix API with RxJava*. https://netflixtechblog.com/functional-reactive-in-the-netflix-api-with-rxjava-78ce2578ab15
2.  Spring Framework Documentation. (n.d.). *Web on Reactive Stack*. Spring.io. https://docs.spring.io/spring-framework/reference/web/webflux.html

## 3. Modelo Publicador-Suscriptor (Publisher-Subscriber)
La programación reactiva se basa en la especificación *Reactive Streams*, que define el intercambio asíncrono de flujo de datos entre un componente que emite (Publisher) y uno que recibe (Subscriber).

### Flujo de Datos y Callbacks:
1.  **`onSubscribe(Subscription s)`**: Ocurre en el momento en el que el Suscriptor se suscribe al Publicador. Aquí el suscriptor recibe un objeto `Subscription` que usará para solicitar datos.
2.  **`onNext(T item)`**: Se ejecuta cada vez que el Publicador emite un nuevo elemento del flujo.
3.  **`onError(Throwable t)`**: Se invoca si ocurre un error terminal durante el procesamiento. El flujo se detiene inmediatamente.
4.  **`onComplete()`**: Se dispara cuando el Publicador ha terminado de emitir todos los elementos exitosamente (flujo finalizado).

### El Concepto de Contrapresión (Backpressure)
La contrapresión es un mecanismo de retroalimentación donde el **Suscriptor** le indica al **Publicador** cuántos elementos es capaz de procesar en un momento dado, evitando ser desbordado (Out of Memory) si el publicador emite datos más rápido de lo que el suscriptor puede consumir.

**Ejemplo Analógico:**
Imagina una fábrica de botellas (Publisher) y un trabajador que las empaca (Subscriber). Si la fábrica envía botellas más rápido de lo que el trabajador puede empacar, se caen al piso (Out of Memory). Con *contrapresión*, el trabajador le dice a la fábrica: *"Envíame solo 5 botellas"*. Al terminar de empacar esas 5, le dice: *"Estoy listo para otras 5"*.

```mermaid
sequenceDiagram
    participant P as Publisher (Fuente de Datos)
    participant S as Subscriber (Consumidor)
    S->>P: subscribe()
    P-->>S: onSubscribe(Subscription)
    Note over S, P: Inicio de la contrapresión
    S->>P: Subscription.request(2) [Pide 2 elementos]
    P-->>S: onNext(Dato 1)
    P-->>S: onNext(Dato 2)
    S->>P: Subscription.request(1) [Pide 1 elemento más]
    P-->>S: onNext(Dato 3)
    P-->>S: onComplete() [Fin del flujo]
```

## 4. Programación Funcional: Lambdas y Streams API
La programación funcional introducida en Java 8 permite un estilo declarativo para procesar colecciones, expresando *qué* queremos hacer, y no el *cómo* detallado de un bucle `for`.

*   **Lambdas**: Son funciones anónimas que permiten enviar comportamientos como parámetros (ej. `x -> x > 10`).
*   **Streams API**: Flujos inmutables y perezosos de datos (Intermediate operations y Terminal operations).

**Ejemplo Explicativo de Código:**
```java
List<Double> precios = Arrays.asList(15.5, 45.0, 120.0, 85.0);

// Estilo Declarativo Funcional
List<String> etiquetas = precios.stream()
    .filter(precio -> precio > 50.0) // Lambda para FILTRAR elementos que no cumplan la condición. Operación Intermedia.
    .map(precio -> "USD " + precio)  // Lambda para TRANSFORMAR el dato de Double a String. Operación Intermedia.
    .collect(Collectors.toList());   // Operación TERMINAL: junta los resultados procesados en una nueva lista.

// Resultado: ["USD 120.0", "USD 85.0"]
```
En el desarrollo provisto (`ProductoService`), este enfoque reduce el código repetitivo, mejora la legibilidad y es el cimiento mental necesario para comprender los operadores funcionales de Project Reactor (`.filter()`, `.map()`, `.flatMap()`) usados en WebFlux.
