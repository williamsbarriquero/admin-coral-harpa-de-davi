# SonarCloud

A análise roda no **GitHub Actions** após push ou PR. O SonarCloud vincula o repositório via app GitHub; não é necessário executar análise local.

Dashboard: https://sonarcloud.io/project/overview?id=williamsbarriquero_admin-coral-harpa-de-davi

## Configuração inicial (uma vez)

1. [sonarcloud.io](https://sonarcloud.io) → entrar com GitHub → organization `williamsbarriquero`
2. **Analyze new project** → importar `admin-coral-harpa-de-davi`
3. Confirmar `projectKey` = `williamsbarriquero_admin-coral-harpa-de-davi` (ajustar `sonar-project.properties` e `build.gradle.kts` se o SonarCloud gerar outro)
4. Instalar o app **SonarCloud** no repositório (durante a importação)
5. **Settings → Secrets → Actions** → secret `SONAR_TOKEN` (token em [Account → Security](https://sonarcloud.io/account/security))

## CI

Workflow [`.github/workflows/sonarcloud.yml`](../.github/workflows/sonarcloud.yml):

- Dispara em `push` para `main` e em `pull_request`
- Executa: `./gradlew test :infrastructure:testCodeCoverageReport sonar`

## Quality Gate e merge

1. **SonarCloud:** Project → **Quality Gate** (padrão “Sonar way” ou customizado)
2. **GitHub:** **Settings → Branches** → proteção em `main` → exigir status check **SonarCloud Code Analysis**

PRs com gate reprovado não devem ser mergeados.

## Convenção de testes (Sonar S3578)

| Onde | Padrão |
|------|--------|
| Nome do método | `test` + camelCase, **sem** `_` (ex.: `testGivenAValidCommandWhenCallsCreateMemberShouldReturnMemberId`) |
| Descrição legível | `@DisplayName` com Given/When/Should ou narrativa E2E |

Exemplo:

```java
@Test
@DisplayName("Given a valid command, when calls create member, should return member id")
void testGivenAValidCommandWhenCallsCreateMemberShouldReturnMemberId() {
```

`@DisplayName` fica na linha imediatamente acima do método; `@Test` (ou `@ParameterizedTest` + `@CsvSource`) vem antes.

Métodos que já seguem `test*` (ex.: `testMarshall`) mantêm o nome e ganham `@DisplayName` descritivo.

## Quality Gate no CI

O build falha se o gate reprovar (`sonar.qualitygate.wait=true` em [`build.gradle.kts`](../build.gradle.kts)).

Checklist de issues corrigidas e hotspots pendentes: [`docs/SONAR_TRIAGE.md`](SONAR_TRIAGE.md).

### Security Hotspots (manual)

No dashboard: **Security Hotspots** → revisar senhas em YAML de dev/test → marcar **Safe** com justificativa.

## Após a primeira análise

- Revisar duplicações em migrations Flyway (`sonar.cpd.exclusions` já ignora `**/db/migration/**`)
- Ajustar definição de **New Code** em Project Settings (referência `main`)
