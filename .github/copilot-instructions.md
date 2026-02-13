# Copilot Instructions — Banking01 (Java 8 + Maven)

## Objetivo
Ajudar a escrever e refinar testes unitários (JUnit 5) para as classes do projeto **banking01**, com foco em qualidade verificável por **PIT Mutation Testing**.

## Estrutura do projeto
- Código-fonte: `src/main/java/com/bank/`
  - `Account.java` — depósito/saque/saldo usando `BigDecimal`
  - `TransferService.java` — transferências e validações
- Testes: `src/test/java/com/bank/`
  - `AccountTest.java`
  - `TransferServiceTest.java`

## Regras importantes (para testes)
- Dinheiro deve usar `BigDecimal` criado a partir de **String** (ex.: `new BigDecimal("100.00")`) para evitar problemas de precisão.
- Validar entradas inválidas e regras de negócio:
  - valores `null`, `0`, negativos
  - saldo insuficiente
  - (em transferências) mesma conta / conta nula, conforme implementação
- Ao testar exceções:
  - priorize validar **o tipo** da exceção (`assertThrows`)
  - valide mensagem apenas se a mensagem for estável e fizer parte do requisito

## Como executar (comandos reais do projeto)
1) Rodar testes:
   - `mvn test`
2) Rodar mutation testing (PIT):
   - `mvn pitest:mutationCoverage`
3) (Opcional) gerar relatório JaCoCo:
   - `mvn verify`

## Padrão para escrever testes (JUnit 5)
- Use Arrange–Act–Assert.
- Nomeie testes de forma descritiva (ex.: `testWithdrawInsufficientBalanceThrowsException`).
- Sempre valide:
  - exceções esperadas (tipo e, quando aplicável, invariantes)
  - estado final (saldo correto; sem alteração quando a operação falha)
- Cubra bordas:
  - `null`, `BigDecimal.ZERO`, negativos
  - cenários de borda do domínio (saldo insuficiente, transferência inválida)

## Refinamento guiado por PIT (Mutation Testing)
- Após rodar `mvn pitest:mutationCoverage`, verifique:
  - **mutation score** (mutantes mortos / gerados)
  - mutantes sobreviventes (SURVIVED) e em qual método/linha ocorreram
- Para cada mutante sobrevivente:
  - crie um teste específico que falhe quando o comportamento mutado ocorrer
  - reexecute `mvn pitest:mutationCoverage`
- Objetivo: aumentar o mutation score sem “overfitting” (testes que só checam implementação, e não comportamento).

## Evidências esperadas para o relatório (o que registrar)
- Saída do `mvn test`:
  - total de testes e status (ex.: `Tests run: X, Failures: 0, Errors: 0`)
- Saída do PIT:
  - `Generated N mutations Killed N (…%)`
  - `Line Coverage (for mutated classes only): A/B (…%)`
  - `Mutations with no coverage`