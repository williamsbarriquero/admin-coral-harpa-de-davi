# Operational Policies for Coding Agents

Baseline universal do **RPE Harness**, compatível com múltiplos agentes de IA (Cursor, Claude Code, GitHub Copilot, Cline, Aider). Copiado pelo `install.sh` para projetos alvo — personalize **Stack do Projeto**, **Arquitetura** e **Restrições** após a instalação (ver [confluence-how-to-guide.md](docs/confluence-how-to-guide.md) §1.4).

| Documento | Conteúdo |
|-----------|----------|
| [harness-guide.md](docs/harness-guide.md) | SSOT operacional — agentes, commands, hooks, MCP |
| [content-centralization.md](docs/content-centralization.md) | Modelo rules → skills → knowledge |
| `.cursor/knowledge/stacks/` | SSOT técnico por linguagem (java, go, node) |

---

## Stack do Projeto

| Item | Valor |
|------|-------|
| **Stack principal** | Java 25 + Spring Boot 4.0.6 (Gradle multi-módulo) |
| **Runtime / build** | Gradle 9.5.1 (wrapper), Java Toolchain 25, Jetty, PostgreSQL 16, RabbitMQ |
| **Test runner** | JUnit 5 (JUnit Platform) com tags `unitTest`, `integrationTest`, `e2eTest` |
| **Knowledge SSOT** | `.cursor/knowledge/stacks/java.md` |
| **Skill sob demanda** | `@java-mastery` |

Módulos Gradle: `domain`, `application`, `infrastructure` (ver [settings.gradle.kts](settings.gradle.kts)). Stack registrada em `.cursor/harness-stacks.json` (`"stacks": ["java"]`).

---

## Arquitetura

**Clean Architecture** — monólito modular com **regra de dependência** (camadas externas dependem das internas; o domínio não conhece frameworks):

```
infrastructure → application → domain
```

| Camada (módulo) | Responsabilidade | Pacote base |
|-----------------|------------------|-------------|
| **Entities** (`domain`) | Entidades, agregados (`AggregateRoot`), value objects, validadores, exceções de domínio, interfaces `*Gateway`, eventos de domínio | `br.com.evoluwill.chd.admin.domain` |
| **Use Cases** (`application`) | Casos de uso (`UseCase<I,O>`), commands/outputs; orquestra o domínio e depende **somente** de `domain` | `br.com.evoluwill.chd.admin.application` |
| **Frameworks & Drivers** (`infrastructure`) | Detalhes de implementação: REST (`/api`), controllers, presenters, JPA, Flyway, RabbitMQ, wiring de use cases (`*UseCasesConfig`) | `br.com.evoluwill.chd.admin.infrastructure` |

**Padrões a respeitar:**

- **Regra de dependência**: interfaces `*Gateway` definidas no `domain`; implementações concretas (`*PostgreSQLGateway`) apenas no `infrastructure`.
- **Validação em camadas**: `ValidationHandler` / `Notification` no domínio; Bean Validation nos DTOs de API.
- **Apresentação**: controllers delegam a use cases; mapeamento request/response via presenters — sem lógica de negócio na camada web.
- **Persistência**: Spring Data JPA + Flyway (`db/migration/`); `open-in-view: false`.
- **Eventos**: `DomainEvent` + `DomainEventPublisher`; filas AMQP configuradas em `application.yml`.
- **Testes por tag**: `unitTest` (domain/application), `integrationTest` (gateways, controllers), `e2eTest` (excluídos de `./gradlew test` — task dedicada `e2eTests`).
- **Fixtures compartilhadas**: `testFixtures` em `domain`, `application` e `infrastructure`.

**Artefatos do harness (não duplicar aqui o conteúdo técnico de stack):**

- Regras globais: `.cursor/rules/rpe-identity.mdc`, `stack-baseline.mdc`, `intent-routing.mdc`, `safety-guardrails.mdc`
- Regras contextuais (por glob): `java-standards.mdc`, `tdd-workflow.mdc`
- Agentes: `.cursor/agents/rpe-*.md` — invocar com `@` conforme a fase (design, TDD, implementação, revisão)

---

## Restrições

Limites de negócio, segurança e escopo que agentes não devem violar.

- **Domínio**: API administrativa do Coral Harpa de Davi (CHD) — entidades atuais: `Member`, `WorshipDepartment`. Não expandir escopo sem alinhamento explícito.
- **Segurança**: Spring Security **ainda não ativo** (dependências comentadas em [infrastructure/build.gradle.kts](infrastructure/build.gradle.kts)); Keycloak previsto via `.env` — não expor endpoints sensíveis sem autenticação quando Security for habilitado.
- **Input externo**: validar/sanitizar toda entrada (domínio + API); nunca confiar em dados de request sem validação.
- **Segredos**: nunca hardcodar credenciais; usar variáveis de ambiente (ver [.env.example](.env.example)); hooks `secret-scanner.sh` e `write-file-guard.sh`.
- **Logs**: sem PII ou dados sensíveis em logs; níveis configurados por profile (`application-*.yml`).
- **Banco**: PostgreSQL é o SSOT de persistência; migrações Flyway versionadas — não alterar schema manualmente fora de `db/migration/`.
- **Testes E2E**: exigem Docker Desktop ou PostgreSQL do `compose.yaml`; não misturar com `./gradlew test` padrão.
- **Qualidade**: SonarCloud com quality gate (`sonar.qualitygate.wait=true`); cobertura via JaCoCo agregado no módulo `infrastructure`.
- **Shell/MCP**: guards em `.cursor/hooks/guards/` bloqueiam comandos destrutivos.
- **Conteúdo de stack**: editar **somente** `.cursor/knowledge/stacks/java.md` — não duplicar em rules/skills.

---

## Verificação por Stack

Stack principal: **Java**. Execute os comandos abaixo antes de considerar a tarefa concluída.

**Comando consolidado no Cursor:** `@validate-stack.md` (orquestra os checks conforme `stack-baseline.mdc`).

### Java (stack ativa)

| Check | Comando |
|-------|---------|
| Compilação | `./gradlew compileJava` |
| Testes (unit + integration, sem E2E) | `./gradlew test` |
| Testes unitários isolados | `./gradlew unitTests` |
| Testes de integração | `./gradlew :infrastructure:integrationTests` |
| Testes E2E | `./gradlew e2eTests` (requer Docker ou `docker compose up -d` + `E2E_POSTGRES_PORT`) |
| Cobertura (JaCoCo) | `./gradlew :infrastructure:testCodeCoverageReport` |
| Formatação/lint | _pendente — Spotless não configurado no build; ver input humano abaixo_ |

> E2E: ver [HELP.md](HELP.md) § Testes E2E para pré-requisitos e credenciais de teste.

### Outras stacks (referência — não aplicável a este repositório)

<details>
<summary>Node.js / TypeScript, Go, RPE Harness / Shell</summary>

**Node.js / TypeScript**

* Linter: `npx eslint . --fix`
* Format: `npx prettier --write .`
* Type-check: `npx tsc --noEmit`
* Testes: `npm test`

**Go**

* Linter: `golangci-lint run --fix`
* Format: `gofmt -w .`
* Testes: `go test ./...`

**RPE Harness / Shell**

* Harness: `./scripts/validate.sh`
* Shell lint: `shellcheck scripts/*.sh`

</details>

---

## Definition of Done (DoD)

Uma tarefa é considerada fisicamente concluída se e somente se todos os checkpoints de verificação aplicáveis à stack do projeto retornarem com código de status zero (0):

1. O código compila sem erros de tipagem/compilação (`./gradlew compileJava`).
2. A suíte de testes do projeto executa com zero falhas (`./gradlew test`).
3. Linter e formatadores rodam com sucesso e não há violações (quando configurados).
4. O estado do Git é validado (se inicializado), e as modificações estão prontas para commit com mensagens convencionais (Conventional Commits) quando o usuário solicitar.

---

## Communication and Response Policy

Para garantir clareza, rastreabilidade e evitar poluição visual, todo agente deve responder ao usuário seguindo estritamente as diretrizes abaixo:

1. **Tom de Voz**: Profissional, técnico, direto e em Português (BR). Evite introduções e conclusões prolixas ou clichês (ex: *"Certamente, posso ajudar..."* ou *"Espero ter ajudado!"*).
2. **Links de Arquivos**: Sempre utilize links markdown absolutos ou relativos com o esquema `file:///` para apontar para arquivos e trechos de código (ex: `[agents.md](file:///caminho/para/agents.md)`). Não envolva o texto do link com crase.
3. **Template de Saída (Output Structure)**: Para tarefas complexas, divida sua resposta usando cabeçalhos de nível 2 na seguinte ordem:
   * `## 🔍 Análise`: Diagnóstico do problema e constraints identificados.
   * `## 🛠️ Proposta`: Arquivos que serão lidos, modificados, criados ou deletados.
   * `## 💻 Execução`: Implementação real do código ou saída de comandos.
   * `## ✅ Verificação`: Como a alteração foi validada localmente (testes, linters, etc.).
   * `## 📌 Status e Próximos Passos`: O estado final e ações requeridas do usuário.
