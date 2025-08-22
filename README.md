# Item Details API

API RESTful desenvolvida em Spring Boot para gerenciamento de produtos e avaliações, utilizando repositório baseado em arquivo JSON.

## Índice
- [Visão Geral](#visão-geral)
- [Tecnologias](#tecnologias)
- [Pré-requisitos](#pré-requisitos)
- [Configuração](#configuração)
- [Como Executar](#como-executar)
- [Endpoints](#endpoints)
  - [GET /api/items/{sku}](#get-apiitemssku)
  - [GET /api/items](#get-apiitems)
  - [GET /api/items/{sku}/reviews](#get-apiitemsskureviews)
  - [POST /api/items](#post-apiitems)
  - [PUT /api/items/{sku}](#put-apiitemssku)
  - [DELETE /api/items/{sku}](#delete-apiitemssku)
  - [POST /api/items/{sku}/reviews](#post-apiitemsskureviews)
- [Documentação Swagger / OpenAPI](#documentação-swagger--openapi)
- [Testes](#testes)
- [Estrutura do Projeto](#estrutura-do-projeto)

## Visão Geral
Este projeto oferece:
- CRUD de produtos (SKU, título, descrição, preço, categoria, etc.).
- Recursos de cache via ETag e controle de cache HTTP.
- Paginação em listagens e buscas.
- Gestão de avaliações (reviews) de produtos.
- Persistência via arquivo JSON.

## Tecnologias
- Java 21
- Spring Boot 3
- Spring Web
- Spring Validation
- Jackson (JSON)
- JUnit 5 + Mockito
- Swagger / OpenAPI 3

## Pré-requisitos
- JDK 21 ou superior
- Maven 3.6+

## Configuração
1. Clone o repositório:
   ```bash
   git clone <endereço-do-repositório>
   cd item-details
   ```
2. Ajuste o caminho do arquivo de produtos em `src/main/resources/application.yml` (propriedade `app.storage.products-json`).

## Como Executar
```bash
./mvnw clean install
./mvnw spring-boot:run
```
A aplicação ficará disponível em `http://localhost:8080`.

## Endpoints

### GET /api/items/{sku}
Recupera detalhes de um produto por SKU.
- **Parâmetros:**
  - `embed` (opcional): lista de relacionamentos a incluir (`pictures`, `attributes`, `shippingOptions`).
  - Header `If-None-Match` (opcional): ETag para requisição condicional.
- **Respostas:**
  - `200 OK` com JSON `ProductDetailDTO` mais headers `ETag` e `Cache-Control`.
  - `304 Not Modified` se ETag bater.
  - `400 Bad Request` para SKU em branco.

### GET /api/items
Busca produtos por título paginados.
- **Query:**
  - `q` (string): termo de busca.
  - `page` (int, default 0)
  - `size` (int, default 10)
- **Respostas:**
  - `302 Found` com `Page<ProductSummaryDTO>`.
  - `400 Bad Request` em parâmetros inválidos.

### GET /api/items/{sku}/reviews
Lista avaliações de um produto.
- **Parâmetros:**
  - `page`, `size` (paginação).
- **Respostas:**
  - `302 Found` com `Page<ReviewDTO>`.
  - `400 Bad Request` em parâmetros inválidos.

### POST /api/items
Cria novo produto.
- **Body:** `UpsertProductRequest` (JSON válido).
- **Resposta:** `201 Created` com `ProductDetailDTO`.

### PUT /api/items/{sku}
Atualiza produto existente.
- **Body:** `UpsertProductRequest`.
- **Resposta:** `202 Accepted` com `ProductDetailDTO`.

### DELETE /api/items/{sku}
Remove produto por SKU.
- **Resposta:** `204 No Content`.

### POST /api/items/{sku}/reviews
Adiciona avaliação a um produto.
- **Body:** `CreateReviewRequest`.
- **Resposta:** `201 Created` com `ReviewDTO`.

## Documentação Swagger / OpenAPI
A documentação interativa está disponível em:
```
http://localhost:8080/swagger-ui.html
``` 
ou
```
http://localhost:8080/v3/api-docs
```

## Testes
Todos os componentes possuem cobertura de testes unitários com JUnit 5 e Mockito.
Para executar:
```bash
./mvnw test
```

## Estrutura do Projeto
```
src/main/java/com/meli/item_details
├── api
│   ├── controller
│   └── dto
├── config
├── mapper
├── model
├── repository
├── service
└── utils
```

---
**Autor:** Thiago Santos

