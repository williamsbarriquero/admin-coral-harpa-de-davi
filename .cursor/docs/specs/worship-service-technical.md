# worship-service — Especificação técnica

> Feature spec: [worship-service.md](file:///Users/williams.barriquero/www/pessoal/coral-harpa-de-davi/admin/.cursor/docs/specs/worship-service.md)
> Plano: [crud_worship_service_d12067aa.plan.md](file:///Users/williams.barriquero/www/pessoal/coral-harpa-de-davi/admin/.cursor/plans/crud_worship_service_d12067aa.plan.md)

| Campo | Valor |
|-------|-------|
| **Feature spec** | `worship-service.md` |
| **Ticket** | FEATURE-worship-service |
| **Status** | aprovado |
| **Última atualização** | 2026-06-24 |

---

## 1. Decisões arquiteturais

| Decisão | Alternativas | Motivo |
|---------|--------------|--------|
| Template de entidade | `WorshipDepartment` | Mesma estrutura (`description` no lugar de `name`), sem FK |
| Template de listagem | `Member` | `SearchQuery` + `Pagination` + `SpecificationUtils.like` |
| Soft delete | `deactivate()` + `gateway.update()` no use case | Diferente do hard delete atual de WorshipDepartment; preserva auditoria |
| Gateway sem `deleteById` | Incluir `deleteById` no port | Delete é orquestrado pelo use case via `update`; evita duplicar lógica |
| Filtro `active` na listagem | Filtrar no use case | `Specification` `active = true` no gateway (único ponto de consulta) |
| GET inativo/excluído | Retornar 404 | `GetWorshipServiceByIdUseCase` filtra `isActive()` antes de mapear output |
| Validação `description` | Regras de `name` (3–50) | Consistência com `WorshipDepartmentValidator` |
| Pacote Java | `worshipservice` (sem hífen) | Convenção existente (`worshipdepartment`, `member`) |
| Migração Flyway | `V2`/`U2` | Próxima versão após `V1__Initial.sql` |

---

## 2. Contratos — interfaces e ports

### 2.1 Domain — `br.com.evoluwill.chd.admin.domain.worshipservice`

```java
// WorshipServiceGateway.java
public interface WorshipServiceGateway {
    WorshipService create(WorshipService worshipService);
    WorshipService update(WorshipService worshipService);
    Optional<WorshipService> findById(WorshipServiceID id);
    Pagination<WorshipService> findAll(SearchQuery query);
}

// WorshipService.java — métodos públicos relevantes
public class WorshipService extends AggregateRoot<WorshipServiceID> {
    public static WorshipService newWorshipService(String description, boolean isActive);
    public static WorshipService with(WorshipService source);
    public static WorshipService with(WorshipServiceID id, String description, boolean isActive,
            Instant createdAt, Instant updatedAt, Instant deletedAt);
    public WorshipService update(String description);
    public WorshipService activate();
    public WorshipService deactivate();
    public String getDescription();
    public boolean isActive();
    public Instant getCreatedAt();
    public Instant getUpdatedAt();
    public Instant getDeletedAt();
}

// WorshipServiceID.java — espelha WorshipDepartmentID
public class WorshipServiceID extends Identifier {
    public static WorshipServiceID unique();
    public static WorshipServiceID from(String id);
}
```

### 2.2 Application — use cases

```java
// Create
public record CreateWorshipServiceCommand(String description, boolean isActive) {
    public static CreateWorshipServiceCommand with(String description, boolean isActive);
}
public record CreateWorshipServiceOutput(String id) { ... }
public abstract class CreateWorshipServiceUseCase implements UseCase<CreateWorshipServiceCommand, CreateWorshipServiceOutput> {}

// Update
public record UpdateWorshipServiceCommand(String id, String description) { ... }
public record UpdateWorshipServiceOutput(String id) { ... }
public abstract class UpdateWorshipServiceUseCase implements UseCase<UpdateWorshipServiceCommand, UpdateWorshipServiceOutput> {}

// Delete
public abstract class DeleteWorshipServiceUseCase extends UnitUseCase<String> {}

// Get
public record WorshipServiceOutput(String id, String description, boolean active,
        Instant createdAt, Instant updatedAt, Instant deletedAt) {
    public static WorshipServiceOutput from(WorshipService ws);
}
public abstract class GetWorshipServiceByIdUseCase implements UseCase<String, WorshipServiceOutput> {}

// List
public record WorshipServiceListOutput(...) { public static WorshipServiceListOutput from(WorshipService ws); }
public abstract class ListWorshipServiceUseCase implements UseCase<SearchQuery, Pagination<WorshipServiceListOutput>> {}
```

### 2.3 Lógica dos use cases (Default*)

| Use case | Algoritmo |
|----------|-----------|
| `DefaultCreateWorshipServiceUseCase` | `Notification.validate(() -> WorshipService.newWorshipService(...))` → `gateway.create` → `CreateWorshipServiceOutput` |
| `DefaultGetWorshipServiceByIdUseCase` | `findById` → `.filter(WorshipService::isActive)` → `orElseThrow(NotFoundException)` → `WorshipServiceOutput.from` |
| `DefaultListWorshipServiceUseCase` | `gateway.findAll(query).map(WorshipServiceListOutput::from)` |
| `DefaultUpdateWorshipServiceUseCase` | `findById` + filter active → `orElseThrow` → `aggregate.update(description)` → `gateway.update` |
| `DefaultDeleteWorshipServiceUseCase` | `findById` → se presente e `isActive()` → `deactivate()` → `gateway.update`; caso contrário no-op |

### 2.4 Infrastructure — API

```java
@RequestMapping("worship-services")
@Tag(name = "WorshipService")
public interface WorshipServiceAPI {
    ResponseEntity<CreateWorshipServiceOutput> create(@RequestBody CreateWorshipServiceRequest input);
    Pagination<WorshipServiceListResponse> list(
        @RequestParam(defaultValue = "") String search,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int perPage,
        @RequestParam(defaultValue = "description") String sort,
        @RequestParam(defaultValue = "asc") String direction);
    WorshipServiceResponse getById(@PathVariable String id);
    ResponseEntity<UpdateWorshipServiceOutput> updateById(@PathVariable String id, @RequestBody UpdateWorshipServiceRequest input);
    void deleteById(@PathVariable String id); // 204
}
```

### 2.5 Gateway PostgreSQL — `findAll`

```java
// WorshipServicePostgreSQLGateway.findAll(SearchQuery query)
// 1. PageRequest com sort/direction
// 2. Specification base: active = true
// 3. Se search não blank: .and(SpecificationUtils.like("description", terms))
// 4. repository.findAll(spec, page) → Pagination<WorshipService>
```

---

## 3. DTOs e modelos

### 3.1 Domínio

| Classe | Campos | Validações (`WorshipServiceValidator`) |
|--------|--------|----------------------------------------|
| `WorshipService` | `description`, `active`, `createdAt`, `updatedAt`, `deletedAt` | `description`: not null, not blank, 3–50 chars |

Mensagens de erro (inglês):

- `'description' should not be null`
- `'description' should not be empty`
- `'description' must be between 3 and 50 characters`

### 3.2 Application outputs

| Record | Campos |
|--------|--------|
| `CreateWorshipServiceOutput` | `id` |
| `UpdateWorshipServiceOutput` | `id` |
| `WorshipServiceOutput` | `id`, `description`, `active`, `createdAt`, `updatedAt`, `deletedAt` |
| `WorshipServiceListOutput` | idem (listagem completa) |

### 3.3 API request/response

| Classe | JSON | Campos |
|--------|------|--------|
| `CreateWorshipServiceRequest` | `{ "description", "active"? }` | `isActive()` default `true` se `active` null |
| `UpdateWorshipServiceRequest` | `{ "description" }` | — |
| `WorshipServiceResponse` | snake_case | `id`, `description`, `active`, `created_at`, `updated_at`, `deleted_at` |
| `WorshipServiceListResponse` | snake_case | idem |
| `Pagination<WorshipServiceListResponse>` | snake_case | `current_page`, `per_page`, `total`, `items` |

### 3.4 JPA — `WorshipServiceJpaEntity`

| Campo Java | Coluna | Tipo |
|------------|--------|------|
| `id` | `id` | `String` PK CHAR(32) |
| `description` | `description` | `String` NOT NULL |
| `active` | `active` | `boolean` NOT NULL |
| `createdAt` | `created_at` | `Instant` TIMESTAMP(6) |
| `updatedAt` | `updated_at` | `Instant` TIMESTAMP(6) |
| `deletedAt` | `deleted_at` | `Instant` nullable |

`@Entity(name = "WorshipService")` / `@Table(name = "worship_services")`

---

## 4. APIs / persistência

| Operação | Entrada | Saída | HTTP |
|----------|---------|-------|------|
| Create | `CreateWorshipServiceRequest` | `CreateWorshipServiceOutput` | 201, 422 |
| List | `SearchQuery` via query params | `Pagination<WorshipServiceListResponse>` | 200, 422 |
| Get | `id` path | `WorshipServiceResponse` | 200, 404 |
| Update | `id` + `UpdateWorshipServiceRequest` | `UpdateWorshipServiceOutput` | 200, 404, 422 |
| Delete | `id` path | void | 204 |

### Schema Flyway

**V2__Create_worship_services.sql**

```sql
CREATE TABLE worship_services (
    id CHAR(32) NOT NULL PRIMARY KEY,
    description VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    deleted_at TIMESTAMP(6) NULL
);
```

**U2__Create_worship_services.sql**

```sql
DROP TABLE IF EXISTS worship_services;
```

---

## 5. Mapeamento para testes (TDD — ordem RED → GREEN)

### 5.1 Ordem de implementação

```text
1. Flyway V2/U2
2. Domain (aggregate, ID, validator, gateway interface) + WorshipServiceTest
3. Domain fixtures (WorshipServiceFixture, TestIdsFixture, TestMessagesFixture)
4. Application use cases + unit tests (5)
5. Application WorshipServiceCommandFixture
6. Infrastructure JPA + Repository + Gateway + GatewayTest
7. Infrastructure models + model tests (4)
8. Infrastructure presenter, API, controller, UseCasesConfig
9. Infrastructure APITest
10. Integration tests (5 ITs)
11. E2E WorshipServiceE2ETest + MockDsl helpers
12. DatabaseCleanUpExtension + ApiPathsFixture
```

### 5.2 Matriz de testes

| Contrato | Tipo | Prioridade | Arquivo previsto |
|----------|------|------------|------------------|
| `WorshipService` validação / activate / deactivate | unitário domain | P0 | `domain/.../WorshipServiceTest.java` |
| `CreateWorshipServiceUseCase` happy + invalid description | unitário application | P0 | `CreateWorshipServiceUseCaseTest.java` |
| `GetWorshipServiceByIdUseCase` found / not found / inactive | unitário application | P0 | `GetWorshipServiceByIdUseCaseTest.java` |
| `ListWorshipServiceUseCase` delega gateway | unitário application | P0 | `ListWorshipServiceUseCaseTest.java` |
| `UpdateWorshipServiceUseCase` happy / not found / invalid | unitário application | P0 | `UpdateWorshipServiceUseCaseTest.java` |
| `DeleteWorshipServiceUseCase` soft delete / idempotent | unitário application | P0 | `DeleteWorshipServiceUseCaseTest.java` |
| `WorshipServicePostgreSQLGateway` CRUD + search + active filter + pagination | integração gateway | P0 | `WorshipServicePostgreSQLGatewayTest.java` |
| `WorshipServiceRepository` constraints | integração JPA | P1 | `WorshipServiceRepositoryTest.java` |
| Request/Response JSON mapping | unitário infra | P1 | `models/*Test.java` (4) |
| `WorshipServiceAPI` slice (MockMvc) | integração API | P0 | `WorshipServiceAPITest.java` |
| Use cases com PostgreSQL | integração IT | P0 | `application/worshipservice/**/*IT.java` (5) |
| Fluxos BDD completos | E2E | P0 | `WorshipServiceE2ETest.java` |

### 5.3 Fixtures a criar/alterar

| Arquivo | Conteúdo |
|---------|----------|
| `WorshipServiceFixture.java` | `DESCRIPTION = "Culto Dominical"`, `ALT_DESCRIPTION`, `DEFAULT_IS_ACTIVE = true`, factory methods |
| `WorshipServiceCommandFixture.java` | Commands para use case tests |
| `WorshipServiceRequestFixture.java` | JSON bodies para API tests |
| `TestIdsFixture.java` | `WORSHIP_SERVICE_FIXED_ID` |
| `TestMessagesFixture.java` | `worshipServiceNotFoundMessage()` |
| `ApiPathsFixture.java` | `WORSHIP_SERVICES`, `WORSHIP_SERVICES_BY_ID`, `worshipServiceLocation(id)` |
| `MockDsl.java` | `givenAWorshipService`, `listWorshipServices`, `retrieveAWorshipService`, `deleteAWorshipService`, `updateAWorshipService` |

### 5.4 DisplayNames E2E (padrão existente)

- `As a catalog admin I should be able to create a new worship service with valid values`
- `As a catalog admin I should be able to list all worship services paginated`
- `As a catalog admin I should be able to search worship services by description`
- `As a catalog admin I should be able to get a worship service by its identifier`
- `As a catalog admin I should be able to see a treated error by getting a not found worship service`
- `As a catalog admin I should be able to update a worship service by its identifier`
- `As a catalog admin I should be able to delete a worship service by its identifier`
- `As a catalog admin I should not see deleted worship services in the list`

---

## 6. Edge cases técnicos

| Caso | Comportamento esperado |
|------|------------------------|
| `description` com espaços nas pontas | `trim()` na validação (como `name` em WorshipDepartment) |
| `active: false` no create | `deletedAt = now` na factory `newWorshipService` |
| `deactivate()` chamado duas vezes | `deletedAt` preserva timestamp da primeira desativação |
| `update` em culto inativo | 404 (não encontrado para API) |
| `delete` culto inexistente | 204, sem exceção |
| `delete` culto já inativo | 204, sem alteração em `deletedAt` |
| `search` vazio ou whitespace | Listagem sem filtro textual, apenas `active = true` |
| `sort` inválido | Spring/JPA `PropertyReferenceException` → 422 via handler existente |
| `dir` inválido | `IllegalArgumentException` em `Sort.Direction.fromString` → 500 ou 422 conforme handler |
| Paginação além do total | `items: []`, `total` inalterado |
| Culto inativo no GET | 404 (filtrado no use case, registro permanece no banco) |

---

## 7. Arquivos — checklist de implementação

### Domain (CRIAR)

- `domain/.../worshipservice/WorshipService.java`
- `domain/.../worshipservice/WorshipServiceID.java`
- `domain/.../worshipservice/WorshipServiceValidator.java`
- `domain/.../worshipservice/WorshipServiceGateway.java`
- `domain/.../worshipservice/WorshipServiceTest.java`
- `domain/testFixtures/.../WorshipServiceFixture.java`

### Domain (ALTERAR)

- `domain/testFixtures/.../TestIdsFixture.java`
- `domain/testFixtures/.../TestMessagesFixture.java`

### Application (CRIAR — 17 arquivos)

- `usecases/worshipservice/create/*` (4)
- `usecases/worshipservice/update/*` (4)
- `usecases/worshipservice/delete/*` (2)
- `usecases/worshipservice/retrieve/get/*` (3)
- `usecases/worshipservice/retrieve/list/*` (3)
- 5 `*UseCaseTest.java`
- `application/testFixtures/.../WorshipServiceCommandFixture.java`

### Infrastructure (CRIAR)

- `db/migration/V2__Create_worship_services.sql`
- `db/migration/U2__Create_worship_services.sql`
- `worshipservice/WorshipServicePostgreSQLGateway.java`
- `worshipservice/persistence/WorshipServiceJpaEntity.java`
- `worshipservice/persistence/WorshipServiceRepository.java`
- `worshipservice/models/*` (4)
- `worshipservice/presenters/WorshipServiceApiPresenter.java`
- `api/WorshipServiceAPI.java`
- `api/controllers/WorshipServiceController.java`
- `config/usecases/WorshipServiceUseCasesConfig.java`
- 12 arquivos de teste (5 IT + APITest + GatewayTest + 4 model + RepositoryTest + E2E)

### Infrastructure (ALTERAR)

- `DatabaseCleanUpExtension.java`
- `ApiPathsFixture.java`
- `MockDsl.java`

---

## 8. Aprovação

- [x] Revisado por produto / negócio
- [x] Revisado por engenharia
- [x] **Aprovado para implementação** (Fase 4b — TDD + código)

---

## Histórico

| Data | Autor | Alteração |
|------|-------|-----------|
| 2026-06-24 | RPE Architect | Fase 4 — spec técnica derivada de `worship-service.md` |
| 2026-06-24 | Produto + Engenharia | Revisão e aprovação para implementação |
