# API

Contratos y peticiones de la API de Ergonautia.

| Archivo | Qué es |
|---|---|
| [`openapi.yaml`](openapi.yaml) | Especificación OpenAPI, generada por springdoc desde el código |
| [`ergonautia.postman_collection.json`](ergonautia.postman_collection.json) | Colección de Postman con las peticiones y tests básicos |

## Usar

1. Levanta la API, con Docker abierto: `cd backend && ./mvnw spring-boot:run`.
2. En Postman: **Import** y elige `ergonautia.postman_collection.json`. La variable `baseUrl` apunta a `http://127.0.0.1:8080`.

Con la API arriba también puedes ver la documentación en vivo en [Swagger UI](http://127.0.0.1:8080/swagger-ui.html).

## Actualizar

Cuando cambie la API, con la API arriba:

```bash
curl http://127.0.0.1:8080/v3/api-docs.yaml -o api/openapi.yaml
```

Y agrega a la colección de Postman las peticiones nuevas.
