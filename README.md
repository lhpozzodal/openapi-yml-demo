# openapi-yml-demo

Exemplo **contract-first** com Spring Boot 3.5, Java 21 e arquitetura hexagonal: o contrato da API vive em `src/main/resources/openapi/openapi.yml`. O Swagger UI carrega esse YAML. O código Java **não** usa anotações OpenAPI (`@Operation`, `@Schema`, `@Tag`, `@ApiResponse`).

## Por que YAML em vez de anotações?

| Abordagem | Onde está o contrato | Quando usar |
|-----------|----------------------|-------------|
| Anotações (`springdoc` no controller) | Espalhado no Java | Prototipagem rápida |
| **Contract-first (este repo)** | `openapi.yml` | Times que versionam a API, geram clientes, revisam o contrato no PR |

O YAML é a fonte da verdade. Controllers só implementam HTTP (Spring MVC). Documentação, exemplos e códigos de erro ficam no arquivo.

## Arquitetura hexagonal

```
adapter/in/web     → REST (sem anotações Swagger)
application        → casos de uso
domain             → regras e portas
adapter/out        → JPA/H2
```

O domínio não conhece OpenAPI nem JPA.

## Como rodar

Requisito: JDK 21.

```bash
./mvnw spring-boot:run
```

No Windows:

```bat
mvnw.cmd spring-boot:run
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- Contrato: http://localhost:8080/openapi.yml
- Health: http://localhost:8080/actuator/health

## Como o Swagger UI usa o YAML

Em `application.yml` o Swagger UI aponta para o YAML (`springdoc.swagger-ui.url: /openapi.yml`). O bean `OpenAPI` em `OpenApiYamlConfig` lê o mesmo arquivo, então `/v3/api-docs` também reflete o contrato — sem anotações nos controllers. O arquivo continua publicado em `/openapi.yml`.

## API de exemplo

CRUD de produtos:

- `GET /api/v1/produtos`
- `POST /api/v1/produtos`
- `GET /api/v1/produtos/{id}`
- `PUT /api/v1/produtos/{id}`
- `DELETE /api/v1/produtos/{id}`

Erros no formato RFC 7807 (`application/problem+json`).

## Build, testes e cobertura

```bash
./mvnw clean verify
```

JaCoCo exige pelo menos 90% de linhas e classes cobertas.

## Publicar no GitHub

```bash
cd C:\CursoCursor\openapi-yml-demo
git add .
git commit -m "feat: API contract-first com openapi.yml e Spring Boot 3.5"
gh repo create openapi-yml-demo --public --source=. --remote=origin --push
```

## Stack

- Java 21
- Spring Boot 3.5.16
- springdoc-openapi 2.8.8 (apenas UI; contrato = YAML)
- H2 em memória
- JUnit 5, MockMvc, JaCoCo
