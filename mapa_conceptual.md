# Síntesis: Mapa Conceptual y Reflexión

## Mapa Conceptual

```mermaid
mindmap
  root((Paradigma de Desarrollo))
    Programación Funcional
      Declarativo "Qué hacer, no cómo"
      Lambdas "Funciones como parámetros"
      Streams API "Pipelines de datos"
      Inmutabilidad "Sin efectos secundarios"
    Programación Reactiva
      Asíncrono No Bloqueante "Event Loop"
      Reactive Streams "Estandarización"
        Publisher "Emite datos"
        Subscriber "Consume datos"
        Contrapresión "Control de flujo"
    Tecnologías Asociadas
      Spring WebFlux "Framework Web Reactivo"
      Project Reactor "Librería core reactiva"
        Mono "0 a 1 elemento"
        Flux "0 a N elementos"
      R2DBC "Persistencia Asíncrona Relacional"
      WebClient "Cliente HTTP Reactivo"
```

## Reflexión: ¿Cuándo conviene usar el modelo reactivo y cuándo no?

**Cuándo SÍ usar el modelo reactivo (WebFlux):**
1.  **Alta Concurrencia y Carga de I/O**: Aplicaciones que deben soportar miles de conexiones concurrentes donde los hilos pasan la mayor parte del tiempo esperando respuestas externas (llamadas a otras APIs de microservicios, bases de datos o sistemas de colas).
2.  **Streaming de Datos**: Cuando la aplicación necesita enviar flujos constantes de datos al cliente en tiempo real (ej. websockets, Server-Sent Events, dashboards en vivo, streaming de video/audio).
3.  **Microservicios y Pasarelas (API Gateways)**: Como mediadores o enrutadores de peticiones que orquestan decenas de llamadas de red. Optimizar el uso de hilos de red se vuelve crítico.

**Cuándo NO usar el modelo reactivo (MVC Tradicional):**
1.  **Operaciones intensivas de CPU**: El modelo reactivo tiene un número de hilos limitado. Si un hilo se pone a hacer cálculos matemáticos pesados, criptografía o procesamiento de imágenes (operaciones que bloquean por cómputo, no por I/O), estancará el Event Loop y la aplicación entera colapsará en rendimiento. En este caso, el modelo bloqueante clásico es mejor porque delega en un hilo de un pool masivo.
2.  **Aplicaciones CRUD Sencillas o Internas**: Si el volumen de tráfico es bajo a moderado (cientos de usuarios concurrentes) y las reglas de negocio son estáticas, la complejidad añadida de WebFlux, R2DBC y depurar streams asíncronos simplemente no compensa el tiempo de desarrollo.
3.  **Dependencia de librerías bloqueantes**: Si parte de la lógica de negocio depende inexorablemente de librerías obsoletas o de drivers de bases de datos que solo son sincrónicos (como el JDBC clásico) y no existen alternativas R2DBC maduras. En un sistema reactivo, si un solo componente bloquea el hilo, se rompe toda la ventaja arquitectónica.
