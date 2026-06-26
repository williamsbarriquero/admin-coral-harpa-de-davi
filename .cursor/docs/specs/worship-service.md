# worship-service — Especificação de feature

> Template: `.cursor/templates/feature-spec.md`
> Plano: `.cursor/plans/crud_worship_service_d12067aa.plan.md`
> Spec técnica (Fase 4): [worship-service-technical.md](file:///Users/williams.barriquero/www/pessoal/coral-harpa-de-davi/admin/.cursor/docs/specs/worship-service-technical.md)

| Campo | Valor |
|-------|-------|
| **Ticket** | FEATURE-worship-service |
| **Status** | aprovado |
| **Autor** | RPE Architect |
| **Última atualização** | 2026-06-24 |

---

## 1. Contexto

- **Problema de negócio:** o CHD precisa cadastrar e manter tipos de culto (ex.: "Culto Dominical", "Culto de Jovens") de forma independente de membros e departamentos.
- **Objetivo:** expor CRUD completo de `WorshipService` via API REST administrativa, com listagem paginada, busca por descrição e soft delete.
- **Fora de escopo:** relacionamentos com outras entidades, importação/exportação em lote, histórico de versões, i18n.

---

## 2. Capacidades (nível 1)

Resumo das 6 capacidades aprovadas na Fase 1 — ver plano para detalhes.

1. Criar culto (`description`, opcionalmente `active`)
2. Consultar culto por `id`
3. Listar todos os cultos ativos (`findAll` paginado)
4. Buscar cultos por descrição (`search`, LIKE case-insensitive)
5. Atualizar `description`
6. Excluir culto (soft delete: `active = false`, `deleted_at` preenchido)

**Modelo de dados**

| Campo domínio | Coluna SQL | JSON API | Observação |
|---------------|------------|----------|------------|
| `id` | `id` | `id` | UUID 32 chars, gerado pelo sistema |
| `description` | `description` | `description` | 3–50 caracteres, obrigatório |
| `active` | `active` | `active` | Padrão `true` no create |
| `createdAt` | `created_at` | `created_at` | Somente leitura na API |
| `updatedAt` | `updated_at` | `updated_at` | Somente leitura na API |
| `deletedAt` | `deleted_at` | `deleted_at` | `null` enquanto ativo |

---

## 3. Componentes (nível 2)

Ver Fase 2 do [plano](file:///Users/williams.barriquero/www/pessoal/coral-harpa-de-davi/admin/.cursor/plans/crud_worship_service_d12067aa.plan.md) — ~48 arquivos novos em `domain`, `application`, `infrastructure` + migração Flyway `V2`/`U2`.

---

## 4. Interações (nível 3)

### 4.1 Fluxos principais

```text
[Criar]
Admin → POST /worship-services {description, active?}
      → CreateWorshipServiceUseCase → WorshipServiceGateway.create
      → 201 {id} + Header Location: /worship-services/{id}

[Consultar por ID]
Admin → GET /worship-services/{id}
      → GetWorshipServiceByIdUseCase → gateway.findById
      → 200 WorshipServiceResponse | 404 se inexistente ou inativo

[Listar / Buscar]
Admin → GET /worship-services?search=&page=&perPage=&sort=&dir=
      → ListWorshipServiceUseCase → gateway.findAll(SearchQuery)
      → 200 Pagination<WorshipServiceListResponse> (somente active=true)

[Atualizar]
Admin → PUT /worship-services/{id} {description}
      → UpdateWorshipServiceUseCase → gateway.update
      → 200 UpdateWorshipServiceOutput | 404 | 422

[Excluir]
Admin → DELETE /worship-services/{id}
      → DeleteWorshipServiceUseCase → deactivate() + gateway.update
      → 204 (idempotente)
```

### 4.2 Contrato REST

Base path: `/worship-services` (prefixo `/api` conforme configuração global da aplicação).

#### POST `/worship-services` — Criar

| Item | Valor |
|------|-------|
| Request `Content-Type` | `application/json` |
| Body | `{ "description": string, "active"?: boolean }` |
| `active` omitido | default `true` |
| `active: false` | culto criado inativo; `deleted_at` preenchido na criação |
| Response `201` | `{ "id": string }` |
| Header | `Location: /worship-services/{id}` |
| Erros | `422` validação de domínio/Bean Validation |

**Exemplo request**

```json
{
  "description": "Culto Dominical",
  "active": true
}
```

**Exemplo response 201**

```json
{
  "id": "a1b2c3d4e5f6478990abcdef12345678"
}
```

#### GET `/worship-services` — Listar / Buscar

| Query param | Default | Descrição |
|-------------|---------|-----------|
| `search` | `""` | Filtro LIKE em `description` (case-insensitive); vazio = sem filtro textual |
| `page` | `0` | Página (0-based) |
| `perPage` | `10` | Itens por página |
| `sort` | `description` | Propriedade JPA: `description`, `createdAt`, `updatedAt` |
| `dir` | `asc` | `asc` ou `desc` |

| Item | Valor |
|------|-------|
| Response `200` | Objeto paginado (somente cultos com `active = true`) |
| Erros | `422` parâmetros inválidos (`dir`, `sort`, etc.) |

**Exemplo response 200**

```json
{
  "current_page": 0,
  "per_page": 10,
  "total": 2,
  "items": [
    {
      "id": "a1b2c3d4e5f6478990abcdef12345678",
      "description": "Culto Dominical",
      "active": true,
      "created_at": "2026-06-24T10:00:00.000Z",
      "updated_at": "2026-06-24T10:00:00.000Z",
      "deleted_at": null
    }
  ]
}
```

#### GET `/worship-services/{id}` — Consultar por ID

| Item | Valor |
|------|-------|
| Response `200` | `WorshipServiceResponse` (todos os campos) |
| Erros | `404` — `WorshipService with ID {id} was not found` (inexistente **ou** inativo) |

**Exemplo response 200**

```json
{
  "id": "a1b2c3d4e5f6478990abcdef12345678",
  "description": "Culto Dominical",
  "active": true,
  "created_at": "2026-06-24T10:00:00.000Z",
  "updated_at": "2026-06-24T10:00:00.000Z",
  "deleted_at": null
}
```

#### PUT `/worship-services/{id}` — Atualizar descrição

| Item | Valor |
|------|-------|
| Body | `{ "description": string }` |
| Response `200` | `{ "id": string }` |
| Erros | `404` not found; `422` validação |

**Exemplo request**

```json
{
  "description": "Culto Dominical Vespertino"
}
```

#### DELETE `/worship-services/{id}` — Soft delete

| Item | Valor |
|------|-------|
| Response `204` | Sem body |
| Comportamento | `active = false`, `deleted_at = now()`; idempotente (sem erro se já excluído ou inexistente) |

### 4.3 Formato de erros

Padrão `ApiError` existente:

```json
{
  "message": "WorshipService with ID abc was not found",
  "errors": []
}
```

Validação (422):

```json
{
  "message": "Error",
  "errors": [
    { "message": "'description' should not be null" }
  ]
}
```

### 4.4 Eventos e exceções relevantes

| Situação | HTTP | Mensagem / comportamento |
|----------|------|--------------------------|
| ID inexistente (get/update) | 404 | `WorshipService with ID {id} was not found` |
| ID de culto inativo (get) | 404 | Mesma mensagem (tratado como not found) |
| `description` nula/vazia/curta/longa | 422 | Erros de validação de domínio |
| Delete id inexistente | 204 | Sem erro (idempotente) |
| Delete culto já inativo | 204 | Sem alteração adicional |
| Listagem sem registros | 200 | `items: []`, `total: 0` |
| Busca sem correspondência | 200 | `items: []`, `total: 0` |

### 4.5 Diagrama de sequência — soft delete

```mermaid
sequenceDiagram
  participant Admin
  participant Controller
  participant DeleteUC as DeleteWorshipServiceUseCase
  participant Gateway
  participant DB

  Admin->>Controller: DELETE /worship-services/{id}
  Controller->>DeleteUC: execute(id)
  DeleteUC->>Gateway: findById(id)
  alt nao encontrado
    Gateway-->>DeleteUC: empty
    DeleteUC-->>Controller: void
  else encontrado e ativo
    Gateway-->>DeleteUC: WorshipService
    DeleteUC->>DeleteUC: deactivate()
    DeleteUC->>Gateway: update(aggregate)
    Gateway->>DB: UPDATE active=false, deleted_at
  else ja inativo
    DeleteUC-->>Controller: void
  end
  Controller-->>Admin: 204 No Content
```

---

## 5. Critérios de aceite (BDD)

Persona padrão dos E2E existentes: **catalog admin**.

### Criar

```gherkin
Cenário: Criar culto com descrição válida
  Dado que não existem cultos cadastrados
  Quando envio POST /worship-services com description "Culto Dominical"
  Então recebo status 201
  E o corpo contém um id gerado
  E o header Location aponta para /worship-services/{id}
  E o culto persistido tem active true, created_at e updated_at preenchidos
  E deleted_at é null

Cenário: Criar culto já inativo
  Dado que não existem cultos cadastrados
  Quando envio POST /worship-services com description "Culto Antigo" e active false
  Então recebo status 201
  E o culto persistido tem active false e deleted_at preenchido

Cenário: Rejeitar criação com descrição inválida
  Dado que não existem cultos cadastrados
  Quando envio POST /worship-services com description ""
  Então recebo status 422
  E a mensagem de erro indica problema em 'description'

Cenário: Rejeitar descrição menor que 3 caracteres
  Quando envio POST /worship-services com description "AB"
  Então recebo status 422
  E a mensagem contém "must be between 3 and 50 characters"

Cenário: Rejeitar descrição maior que 50 caracteres
  Quando envio POST /worship-services com description com 51 caracteres
  Então recebo status 422
```

### Consultar por ID

```gherkin
Cenário: Consultar culto existente por id
  Dado que existe um culto "Culto Dominical" com id conhecido
  Quando envio GET /worship-services/{id}
  Então recebo status 200
  E o corpo contém id, description, active, created_at, updated_at, deleted_at

Cenário: Culto não encontrado
  Dado que não existe culto com o id informado
  Quando envio GET /worship-services/{id}
  Então recebo status 404
  E message é "WorshipService with ID {id} was not found"

Cenário: Culto excluído não é retornado na consulta
  Dado que existe um culto ativo com id conhecido
  E o culto foi excluído via DELETE
  Quando envio GET /worship-services/{id}
  Então recebo status 404
```

### Listar todos (findAll)

```gherkin
Cenário: Listar cultos ativos paginados
  Dado que existem 3 cultos ativos cadastrados
  Quando envio GET /worship-services?page=0&perPage=1&sort=description&dir=asc
  Então recebo status 200
  E current_page é 0, per_page é 1, total é 3
  E items contém 1 culto

Cenário: Listagem vazia
  Dado que não existem cultos cadastrados
  Quando envio GET /worship-services
  Então recebo status 200
  E items é uma lista vazia
  E total é 0

Cenário: Cultos inativos não aparecem na listagem
  Dado que existe um culto ativo e um culto excluído
  Quando envio GET /worship-services
  Então recebo status 200
  E items contém apenas o culto ativo
  E total é 1

Cenário: Navegar entre páginas
  Dado que existem 3 cultos ativos
  Quando envio GET /worship-services?page=3&perPage=1
  Então recebo status 200
  E items é uma lista vazia
  E total permanece 3

Cenário: Ordenar por description desc
  Dado que existem cultos "Alpha", "Beta", "Gamma"
  Quando envio GET /worship-services?perPage=3&sort=description&dir=desc
  Então items[0].description é "Gamma"
  E items[2].description é "Alpha"
```

### Buscar por descrição

```gherkin
Cenário: Buscar cultos por trecho da descrição
  Dado que existem cultos "Culto Dominical" e "Culto de Jovens"
  Quando envio GET /worship-services?search=dominical
  Então recebo status 200
  E items contém apenas cultos cuja description contém "dominical" (case-insensitive)
  E total reflete apenas os correspondentes

Cenário: Busca sem correspondência
  Dado que existem cultos cadastrados
  Quando envio GET /worship-services?search=xyzinexistente
  Então recebo status 200
  E items é uma lista vazia
  E total é 0

Cenário: Busca não retorna cultos inativos
  Dado que existe culto "Culto Dominical" excluído
  Quando envio GET /worship-services?search=dominical
  Então recebo status 200
  E items é uma lista vazia
```

### Atualizar

```gherkin
Cenário: Atualizar descrição de culto existente
  Dado que existe um culto com description "Culto Dominical"
  Quando envio PUT /worship-services/{id} com description "Culto Vespertino"
  Então recebo status 200
  E o corpo contém o mesmo id
  E a description persistida é "Culto Vespertino"
  E updated_at foi atualizado

Cenário: Atualizar culto inexistente
  Quando envio PUT /worship-services/{id_inexistente} com description válida
  Então recebo status 404

Cenário: Rejeitar atualização com descrição inválida
  Dado que existe um culto ativo
  Quando envio PUT /worship-services/{id} com description ""
  Então recebo status 422
  E a description original permanece inalterada
```

### Excluir (soft delete)

```gherkin
Cenário: Excluir culto ativo
  Dado que existe um culto ativo com id conhecido
  Quando envio DELETE /worship-services/{id}
  Então recebo status 204
  E o culto persistido tem active false
  E deleted_at está preenchido

Cenário: Excluir culto inexistente é idempotente
  Quando envio DELETE /worship-services/{id_inexistente}
  Então recebo status 204

Cenário: Excluir culto já excluído é idempotente
  Dado que um culto já foi excluído
  Quando envio DELETE /worship-services/{id} novamente
  Então recebo status 204

Cenário: Culto excluído não aparece na listagem
  Dado que um culto foi excluído
  Quando envio GET /worship-services
  Então o culto excluído não está em items
```

---

## 6. Aprovação

- [x] Revisado por produto / negócio
- [x] Revisado por engenharia
- [x] **Aprovado para fase técnica** (gerar `worship-service-technical.md` e testes)
- [x] **Aprovado para implementação** (TDD + código — Fase 4b)

---

## Histórico

| Data | Autor | Alteração |
|------|-------|-----------|
| 2026-06-24 | RPE Architect | Fase 4 — aprovação para implementação TDD |
| 2026-06-24 | Produto + Engenharia | Revisão e aprovação das specs `worship-service.md` e `worship-service-technical.md` |
