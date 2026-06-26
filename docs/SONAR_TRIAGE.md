# Triagem SonarCloud — Quality Gate

Dashboard: https://sonarcloud.io/project/overview?id=williamsbarriquero_admin-coral-harpa-de-davi

## Condições Sonar way (New Code)

| Condição | Status esperado após correções |
|----------|--------------------------------|
| Reliability rating A (0 bugs novos) | Corrigido: tipos genéricos, `catch Throwable` |
| Security rating A | Sem vulnerabilities conhecidas no código |
| Maintainability rating A | Smells: `print()` em testes removido |
| Security Hotspots 100% | Revisar manualmente no dashboard (senhas em YAML dev/test) |
| Coverage >= 80% | JaCoCo agregado configurado; ~89% linhas global |
| Duplicação <= 3% | Migrations excluídas (`sonar.cpd.exclusions`) |

## Issues tratadas neste repositório

| Regra | Arquivo(s) | Ação |
|-------|------------|------|
| java:S1452 | APIs, controllers, `GlobalExceptionHandler` | `ResponseEntity<Output>` / `ResponseEntity<ApiError>` |
| java:S1181 | `Notification.java` | `catch (RuntimeException)` em vez de `Throwable` |
| Test smell | `MemberAPITest`, `WorshipDepartmentAPITest` | Removido `.andDo(print())` |
| — | `build.gradle.kts` | `sonar.qualitygate.wait=true` |

## Security Hotspots (ação manual no SonarCloud)

1. Abrir **Security Hotspots** no projeto.
2. Revisar entradas em `application-development.yml`, `application-test-*.yml` (senhas de dev/test).
3. Marcar como **Safe** com comentário: credenciais locais/dev, não produção.

## Validação

```bash
./gradlew test :infrastructure:testCodeCoverageReport --no-daemon
export SONAR_TOKEN=<token>
./gradlew sonar --no-daemon
```

Verificar **Quality Gate: Passed** no dashboard após o push.
