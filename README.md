# Restaurante web: menu de platos

Aplicacion web en Java 17 para registrar, actualizar y retirar platos.

## Ejecutar con Maven

```
mvn clean verify
java -jar target/restaurante-web.jar
```

Abrir http://localhost:8080

## Ejecutar con Docker

```
docker build -t restaurante-web .
docker run -p 8080:8080 -v menu:/app/data restaurante-web
```

## Ramas

- main: version estable
- develop: trabajo en curso

## Pruebas

`mvn test` ejecuta las pruebas. `mvn verify` genera la cobertura en
`target/site/jacoco/index.html`. `mvn pmd:pmd` hace el analisis estatico.
