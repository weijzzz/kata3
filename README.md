# Kata 3 - Cliente HTTP y JSON

## Objetivo
Consultar una lista de tareas en un servicio web con `HttpClient`, convertirla en
objetos Java con Gson y guardar en un fichero JSON las tareas pendientes, con su identificador.

## Requisitos
- JDK 25 o superior.
- Gson 2.14.0 para el JSON y JUnit 6.1.3 para las pruebas (los descarga Maven).
- Conexión a Internet para ejecutar `Main`.

## Ejecución
Abrir el proyecto en IntelliJ y ejecutar `Main`, o con Maven:

```
mvn compile exec:java
```

Salida:

```
GET https://jsonplaceholder.typicode.com/todos?userId=1
Guardadas 9 tareas en resultado.json
GET https://jsonplaceholder.typicode.com/no_existe
Error: el servicio ha respondido con el estado 404
GET https://jsonplaceholder.typicode.com/
Error de formato: la respuesta no es el JSON esperado
GET http://localhost:1/todos
Error de conexión: no se puede acceder al servicio
```

La primera consulta es la correcta: `resultado.json` contiene 9 tareas y la primera tiene
el `id` 1 y el título `delectus aut autem`. Las otras tres consultas fallan a propósito.


## Servicio
`GET https://jsonplaceholder.typicode.com/todos?userId=1`

Es una API pública de prueba y no necesita clave. Responde con estado 200 y una lista
de tareas. De cada una se usan `id`, `title` y `completed`.

Ejemplo de respuesta:

```json
[
  {"userId": 1, "id": 1, "title": "Comprar café", "completed": false},
  {"userId": 1, "id": 2, "title": "Estudiar IS2", "completed": true},
  {"userId": 1, "id": 3, "title": "Llamar al médico", "completed": false}
]
```

Fichero generado:

```json
{
  "tasks": [
    {
      "id": 1,
      "title": "Comprar café"
    },
    {
      "id": 3,
      "title": "Llamar al médico"
    }
  ],
  "total": 2
}
```

## Estructura
- `application/domain`: `Todo`, una tarea del servicio, y `Report`, el contenido del fichero.
- `application/ports`: las interfaces `TodoLoader` y `ReportWriter`.
- `application/usecases`: `ReportBuilder` selecciona las tareas pendientes.
- `infrastructure/adapters`: `HttpTodoLoader` consulta el servicio y `JsonReportWriter`
  escribe el fichero.
- `Main`: indica la URL y el fichero, une las piezas y muestra los errores.

## Pruebas
`MainTest` levanta un servidor local con respuestas fijas, así que no necesita Internet.
Se ejecuta desde IntelliJ o con `mvn test`.

Comprueba: la respuesta del ejemplo anterior, lista vacía, error HTTP 500, respuesta que
no es JSON, respuesta vacía, servicio sin conexión y tiempo de espera agotado.
Las 7 pruebas pasan.

## Repeticiones
El código de cada una está en las etiquetas `rep1`, `rep2` y `rep3`.
- Rep 1: títulos de las tareas pendientes.
- Rep 2: títulos de las tareas completadas.
- Rep 3: identificador y título de las tareas pendientes.

## Vídeo
Pendiente.