# DecisionFlow

O DecisionFlow é uma API REST para simular a análise de solicitações de crédito. Ela recebe a renda mensal, o valor solicitado e o prazo de pagamento, aplica regras de decisão e retorna um dos status: `APROVADA`, `REPROVADA` ou `ANALISE_MANUAL`.

A aplicação permite criar, consultar, atualizar e excluir solicitações, armazenando os dados e o resultado da análise no PostgreSQL. Ao atualizar uma solicitação, o motor executa novamente as regras e atualiza o resultado existente.

Este projeto tem finalidade de estudo. Os critérios de crédito são fictícios e não representam políticas reais de concessão de crédito. O status `ANALISE_MANUAL` apenas classifica o pedido; não há um fluxo implementado para um analista aprovar ou reprovar manualmente.

## Documentação da API

A documentação interativa é gerada pelo springdoc-openapi a partir do código e exibida no Swagger UI. Ela mostra:

- os endpoints, com os parâmetros e filtros aceitos;
- os status de resposta de cada operação, com o modelo de sucesso e o de erro (`ErroResponseDTO`);
- os modelos de dados, com exemplos que já preenchem o corpo das requisições.

![Swagger UI da DecisionFlow API, com os endpoints de solicitações e os modelos de dados](docs/img/swagger.png)

Com a [aplicação em execução](#como-executar), acesse:

- **Swagger UI:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **Especificação OpenAPI em JSON:** [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

No Swagger UI, o botão **Try it out** envia requisições reais à aplicação: criar, atualizar ou excluir por ali altera os dados do banco configurado.

As regras de cada operação, com exemplos de requisição e resposta, estão em [Endpoints da API](#endpoints-da-api).

## Tecnologias e recursos utilizados

O projeto usa **Java 21**, **Spring Boot 4.2.0**, conforme declarado no `pom.xml`, e **Maven** para gerenciar dependências e executar a aplicação.

| Recurso | Como é usado no projeto |
| --- | --- |
| Spring Boot | `@SpringBootApplication` define a classe de inicialização e habilita a configuração automática e a descoberta dos componentes. |
| Spring Web MVC | `@RestController` expõe a API. `@RequestMapping` define a rota base e as anotações `@PostMapping`, `@GetMapping`, `@PutMapping`, `@PatchMapping` e `@DeleteMapping` associam os métodos às operações HTTP. Na criação, `ResponseEntity.created` define o status `201` e o cabeçalho `Location`, com a URL montada por `UriComponentsBuilder`. |
| Recebimento de dados | `@RequestBody` recebe o JSON como um DTO e `@PathVariable` recebe o ID informado na URL. |
| Injeção de dependências | O Spring fornece os serviços e repositórios pelos construtores. `@Service` identifica as classes de serviço gerenciadas pelo framework. |
| Spring Data JPA | Os repositórios estendem `JpaRepository`, que fornece operações como `save`, `findById`, `findAll` e `delete`. Consultas com `@Query` e `@Param` buscam o resultado pelo ID da solicitação e combinam filtros opcionais de status e renda mínima com paginação. |
| JPA e Hibernate | `@Entity`, `@Table`, `@Id` e `@GeneratedValue` mapeiam as entidades para o banco. `@OneToOne` representa a relação entre solicitação e resultado. |
| Transações | `@Transactional`, do Spring (`org.springframework.transaction.annotation`), delimita as operações do serviço. Criação, atualização e exclusão usam transações de escrita; a listagem e a consulta por ID usam `@Transactional(readOnly = true)`. |
| Spring Boot Validation | `@Valid` aciona a validação dos DTOs recebidos. `@NotNull` exige os campos obrigatórios e `@Positive` exige valores maiores que zero. No parâmetro `rendaMinima`, `@PositiveOrZero` aceita zero e valores positivos. |
| Exceções globais | `@RestControllerAdvice` e `@ExceptionHandler` centralizam as respostas para solicitações não encontradas, erros de validação, corpo inválido, argumentos inválidos e erros inesperados. `ResponseEntity` define o status HTTP e o corpo da resposta. |
| springdoc-openapi | Gera a especificação OpenAPI e o Swagger UI. `@Tag`, `@Operation` e `@ApiResponses` descrevem os endpoints, `@Parameter` e `@ParameterObject` descrevem os parâmetros, e `@Schema` define a descrição e os exemplos dos campos. Em `@ApiResponse`, `@Content` indica o `ErroResponseDTO` como modelo das respostas de erro. Essas anotações só documentam: não alteram o comportamento da API. |
| PostgreSQL | Armazena solicitações e resultados por meio do driver JDBC declarado no projeto. |
| Flyway | Cria e versiona as tabelas do banco com as migrations SQL de `src/main/resources/db/migration`. |
| H2 | Banco em memória, com escopo `test`, usado no teste de contexto no lugar do PostgreSQL. |
| Spring Boot DevTools | Dependência de apoio ao desenvolvimento, com recursos como reinicialização da aplicação durante alterações. |
| Testes | JUnit executa os testes unitários e parametrizados, e Mockito simula as dependências do serviço e do controller. `@WebMvcTest` e `MockMvc` testam a camada web, e `@SpringBootTest` verifica o carregamento do contexto da aplicação. |

Os DTOs são `records` Java e definem os dados de entrada e saída da API. Os cálculos monetários usam `BigDecimal`, e `StatusDecisao` é um `enum` com os três resultados possíveis.

## Organização do código

A aplicação Spring Boot fica em `src/main/java/br/com/decisionflow`.

| Pacote ou classe | Responsabilidade |
| --- | --- |
| `DecisionflowApplication` | Iniciar a aplicação Spring Boot. |
| `config/OpenApiConfig` | Definir o título, a versão e a descrição exibidos no Swagger. |
| `controller/SolicitacaoController` | Receber requisições HTTP, validar a entrada, encaminhar as operações ao serviço e descrever os endpoints para o Swagger. |
| `service/SolicitacaoService` | Coordenar persistência, análise, reanálise e conversão dos dados em DTOs. |
| `service/MotorDeDecisao` | Calcular a parcela e aplicar as regras de crédito. |
| `dominio` | Representar a solicitação, o resultado da análise e os status possíveis. |
| `dto` | Definir os contratos de criação, atualização parcial e resposta. |
| `repository` | Consultar e persistir as entidades com Spring Data JPA. |
| `exception` | Definir a exceção de solicitação não encontrada, o formato de erro e os tratamentos globais. |

As configurações da aplicação ficam em `src/main/resources/application.properties`. Os testes ficam em `src/test/java`, com configuração própria em `src/test/resources/application.properties`.

A versão anterior de console, com exemplos em `Main`, foi preservada na tag [`v0-console`](https://github.com/duarte44/Decision-Flow/tree/v0-console), que aponta para o commit `22ca4d6` (`motor de decisao finalizado`). A antiga pasta `src/br/com/decisionflow`, que ficava fora da estrutura padrão de fontes do Maven, foi removida da versão atual. No IntelliJ, importe o projeto pelo `pom.xml` e use `DecisionflowApplication` para executar a API.

## Fluxo de uma solicitação

1. O controller recebe o JSON e valida os campos do DTO.
2. O serviço converte os dados em uma `SolicitacaoCredito` e salva a solicitação.
3. O motor calcula a parcela e determina o status e a justificativa.
4. O serviço salva o `ResultadoAnalise` e o vincula à solicitação.
5. A API responde com `201 Created`, o endereço da solicitação no cabeçalho `Location` e um `ResultadoResponseDTO` com os IDs, o status e a justificativa.

Na atualização, o serviço busca a solicitação, altera seus dados e chama novamente o motor. Em seguida, atualiza o status e a justificativa do resultado já armazenado. **A reanálise não cria um histórico de resultados:** mantém o registro existente.

As entidades carregadas durante a transação são gerenciadas pelo JPA. Por isso, as alterações feitas nelas são persistidas ao concluir a transação, sem uma nova chamada explícita a `save` nos métodos de atualização.

Nas consultas, `readOnly = true` indica que a transação serve apenas para leitura. Com isso, o Hibernate dispensa a verificação de alterações nas entidades carregadas e não as grava automaticamente ao concluir a transação.

### Persistência e relacionamento

- `SolicitacaoCredito` é armazenada na tabela `solicitacoes_credito`.
- `ResultadoAnalise` é armazenado na tabela `resultado_analise`.
- A coluna `solicitacao_id` associa um resultado a uma solicitação e possui restrição de unicidade.
- Os IDs são gerados pelo banco, e o status é armazenado como texto com `@Enumerated(EnumType.STRING)`.
- Ao excluir uma solicitação, `CascadeType.REMOVE` também exclui o resultado associado.

## Regras do motor de decisão

O motor usa três dados: `rendaMensal`, `valorSolicitado` e `prazoMeses`.

Primeiro, calcula a parcela mensal **sem juros**:

```text
parcela mensal = valor solicitado / prazo em meses
```

A divisão usa duas casas decimais e `RoundingMode.HALF_UP`: arredonda para o centavo mais próximo e, em caso de empate, para cima. As comparações usam essa parcela já arredondada.

As decisões são avaliadas nesta ordem, e a primeira encontrada encerra a análise:

| Decisão | Condição |
| --- | --- |
| `REPROVADA` | Valor solicitado **maior que 6 vezes a renda** OU parcela **maior que 50% da renda**. |
| `ANALISE_MANUAL` | Se não houve reprovação, valor solicitado **maior que 4 vezes a renda** OU parcela **maior que 30% da renda**. |
| `APROVADA` | Valor solicitado **menor ou igual a 4 vezes a renda** E parcela **menor ou igual a 30% da renda**. |

Na reprovação e na análise manual, o crédito e a parcela são verificados separadamente, nessa ordem. Isso resulta em cinco regras, cada uma com uma justificativa fixa, devolvida no campo `justificativa` da resposta. Estes são os únicos valores que o motor gera, com a grafia exata:

| Ordem | Regra | Status | Justificativa |
| --- | --- | --- | --- |
| 1 | Valor solicitado maior que 6 vezes a renda | `REPROVADA` | `Valor solicitado acima de 6 vezes a renda` |
| 2 | Parcela maior que 50% da renda | `REPROVADA` | `Parcela acima de 50% da renda` |
| 3 | Valor solicitado maior que 4 vezes a renda | `ANALISE_MANUAL` | `Valor solicitado acima de 4 vezes a renda` |
| 4 | Parcela maior que 30% da renda | `ANALISE_MANUAL` | `Parcela acima de 30% da renda` |
| 5 | Crédito e parcela dentro dos limites de aprovação | `APROVADA` | `Solicitação aprovada` |

A justificativa informa apenas a **primeira** regra atendida. Se o crédito e a parcela ultrapassarem limites da mesma decisão, o texto cita somente o crédito.

Resultados gravados por versões anteriores mantêm o texto antigo até a solicitação ser reanalisada por `PUT` ou `PATCH`. Por isso, as consultas ainda podem devolver `Solicitação Negada` (`REPROVADA`) e `Analise Manual` (`ANALISE_MANUAL`).

Basta ultrapassar **um** dos limites de reprovação para reprovar. Para aprovação automática, os **dois** limites de aprovação devem ser atendidos. Um valor exatamente igual ao limite não o ultrapassa.

### Exemplos

Para uma renda mensal de **R$ 3.000,00**, o limite de aprovação do crédito é **R$ 12.000,00** e o da parcela é **R$ 900,00**. A reprovação ocorre acima de **R$ 18.000,00** de crédito ou de **R$ 1.500,00** de parcela.

| Valor solicitado | Prazo | Parcela | Resultado | Motivo |
| --- | --- | --- | --- | --- |
| R$ 6.000,00 | 12 meses | R$ 500,00 | `APROVADA` | Crédito e parcela dentro dos limites de aprovação. |
| R$ 12.000,00 | 20 meses | R$ 600,00 | `APROVADA` | Crédito exatamente no limite de 4 vezes a renda e parcela abaixo de 30%. |
| R$ 9.000,00 | 10 meses | R$ 900,00 | `APROVADA` | Parcela exatamente no limite de 30% e crédito abaixo de 4 vezes a renda. |
| R$ 15.000,00 | 24 meses | R$ 625,00 | `ANALISE_MANUAL` | Crédito acima de 4 vezes a renda, sem ultrapassar os limites de reprovação. |
| R$ 18.000,00 | 12 meses | R$ 1.500,00 | `ANALISE_MANUAL` | Crédito e parcela iguais aos limites de reprovação, mas acima dos de aprovação. |
| R$ 21.000,00 | 24 meses | R$ 875,00 | `REPROVADA` | Crédito acima de 6 vezes a renda, mesmo com parcela baixa. |
| R$ 6.000,00 | 3 meses | R$ 2.000,00 | `REPROVADA` | Parcela acima de 50% da renda, mesmo com crédito baixo. |

## Endpoints da API

Endereço local padrão: `http://localhost:8080`.

O `{id}` das rotas é sempre o **ID da solicitação**. Na resposta, `id` é o ID do resultado e `idSolicitacao` é o ID da solicitação; eles não precisam ser iguais.

| Método | Rota | Operação | Resposta de sucesso |
| --- | --- | --- | --- |
| `POST` | `/solicitacoes` | Criar e analisar uma solicitação. | `201 Created` com o resultado e o cabeçalho `Location`. |
| `GET` | `/solicitacoes` | Listar os resultados com paginação e filtros opcionais de status e renda mínima. | `200 OK` com os resultados e os dados de paginação. |
| `GET` | `/solicitacoes/{id}` | Consultar o resultado de uma solicitação. | `200 OK` com o resultado. |
| `PUT` | `/solicitacoes/{id}` | Substituir todos os dados de entrada e reanalisar. | `200 OK` com o resultado atualizado. |
| `PATCH` | `/solicitacoes/{id}` | Atualizar apenas os campos informados e reanalisar. | `200 OK` com o resultado atualizado. |
| `DELETE` | `/solicitacoes/{id}` | Excluir a solicitação e o resultado associado. | `204 No Content`, sem corpo. |

### Listar com paginação e filtros

A listagem recebe os parâmetros `page`, `size` e `sort` para definir a página, a quantidade de registros e a ordenação:

```http
GET /solicitacoes?page=0&size=10&sort=id,asc
```

O exemplo consulta a primeira página, com até 10 resultados ordenados pelo ID do resultado em ordem crescente. A numeração das páginas começa em zero.

Sem parâmetros, `GET /solicitacoes` usa os valores definidos por `@PageableDefault`: `page=0`, `size=5` e `sort=id,asc`. O Spring recebe esses parâmetros em um `Pageable`, e o serviço consulta o repositório e converte os resultados para DTOs preservando os metadados da página.

Os filtros são opcionais e podem ser usados separadamente ou em conjunto:

| Parâmetro | Comportamento |
| --- | --- |
| `status` | Seleciona resultados com `APROVADA`, `REPROVADA` ou `ANALISE_MANUAL`. Use o nome exatamente como apresentado. |
| `rendaMinima` | Seleciona solicitações com `rendaMensal` **maior ou igual** ao valor informado. Aceita zero e valores positivos; use ponto como separador decimal. |

```http
GET /solicitacoes?status=APROVADA
GET /solicitacoes?rendaMinima=3000.00
GET /solicitacoes?status=APROVADA&rendaMinima=3000.00&page=0&size=10&sort=id,asc
```

No último exemplo, os resultados devem atender aos dois filtros: aprovação e renda mensal de pelo menos R$ 3.000,00. O repositório combina as condições com `AND` e ignora os filtros ausentes. Sem filtros, a consulta lista todos os resultados. A renda usada no filtro pertence à solicitação associada ao resultado.

`rendaMinima` negativa retorna `400 Bad Request` com os detalhes da validação. Um valor não numérico para a renda ou um status desconhecido também retorna `400 Bad Request`, pelo tratamento de conversão de tipos.

O limite configurado em `application.properties` é de **100 registros por página**:

```properties
# Limitar a quantidade de registros retornados por página a 100
spring.data.web.pageable.max-page-size=100
```

Esse limite define o tamanho máximo de cada página, não o total de registros cadastrados.

A resposta usa o contrato `PaginacaoResponseDTO<ResultadoResponseDTO>`. Exemplo para `GET /solicitacoes` quando existe apenas um resultado cadastrado, com IDs ilustrativos:

```json
{
  "content": [
    {
      "id": 1,
      "idSolicitacao": 1,
      "status": "APROVADA",
      "justificativa": "Solicitação aprovada"
    }
  ],
  "pagina": 0,
  "tamanho": 5,
  "totalElementos": 1,
  "totalPaginas": 1,
  "primeira": true,
  "ultima": true
}
```

| Campo | Significado |
| --- | --- |
| `content` | Resultados da página consultada. |
| `pagina` | Número da página, começando em zero. |
| `tamanho` | Capacidade da página; pode ser maior que a quantidade de itens em `content`. |
| `totalElementos` | Total de resultados que atendem aos filtros em todas as páginas; sem filtros, total de resultados cadastrados. |
| `totalPaginas` | Quantidade total de páginas da consulta. |
| `primeira` | Indica se a página consultada é a primeira. |
| `ultima` | Indica se não há uma próxima página. |

Quando não há resultados na página consultada, `content` é uma lista vazia. A listagem retorna esse objeto de paginação, em vez de uma lista JSON diretamente.

### Criar ou atualizar todos os dados

Envie o corpo abaixo no `POST /solicitacoes` ou no `PUT /solicitacoes/{id}`, com `Content-Type: application/json`:

```json
{
  "rendaMensal": 3000.00,
  "valorSolicitado": 6000.00,
  "prazoMeses": 12
}
```

Os três campos são obrigatórios e devem ser maiores que zero. `prazoMeses` representa um número inteiro de meses.

Exemplo de resposta, com IDs ilustrativos:

```json
{
  "id": 1,
  "idSolicitacao": 1,
  "status": "APROVADA",
  "justificativa": "Solicitação aprovada"
}
```

O corpo da resposta tem o mesmo formato nas duas operações, mas o status é diferente: o `PUT` retorna `200 OK`, e o `POST` retorna `201 Created` com o endereço da solicitação criada no cabeçalho `Location`:

```http
HTTP/1.1 201 Created
Location: http://localhost:8080/solicitacoes/1
Content-Type: application/json
```

O endereço usa o ID da solicitação (`idSolicitacao`), não o ID do resultado, e pode ser usado diretamente em `GET /solicitacoes/{id}`.

### Atualizar parcialmente

Em `PATCH /solicitacoes/{id}`, envie apenas os campos que deseja alterar:

```json
{
  "valorSolicitado": 15000.00
}
```

Os campos omitidos ou enviados como `null` mantêm seus valores atuais. Os valores informados devem ser positivos. Um corpo `{}` também é aceito e executa a reanálise sem alterar os dados.

## Validação e tratamento global de exceções

O `GlobalExceptionHandler` centraliza sete tratamentos, evitando repetir a montagem de respostas de erro em cada método do controller:

| Exceção | Quando acontece | Resposta |
| --- | --- | --- |
| `SolicitacaoNaoEncontradaException` | O serviço não encontra a solicitação ou o resultado necessário para a operação. | `404 Not Found`, com a mensagem da exceção. |
| `MethodArgumentNotValidException` | O corpo recebido falha nas validações acionadas por `@Valid`, como renda negativa ou campo obrigatório ausente. | `400 Bad Request`, com as mensagens agrupadas por campo. |
| `MethodArgumentTypeMismatchException` | Um parâmetro não pode ser convertido para o tipo esperado, como `abc` no lugar de um ID do tipo `Long`. | `400 Bad Request`, com o nome e o valor do parâmetro inválido. |
| `HandlerMethodValidationException` | Um parâmetro do controller viola uma restrição, como `rendaMinima=-1`. | Para parâmetros de entrada inválidos, `400 Bad Request`, com as mensagens agrupadas por parâmetro. |
| `IllegalArgumentException` | Um argumento é rejeitado durante a operação, como nas validações internas de `SolicitacaoCredito` e `ResultadoAnalise`. | `400 Bad Request`, com a mensagem da exceção. |
| `HttpMessageNotReadableException` | O corpo não pode ser lido: está ausente, tem JSON malformado ou traz um valor incompatível com o tipo do campo, como `"abc"` em `rendaMensal`. | `400 Bad Request`, com a mensagem `Corpo da requisição inválido ou mal formatado.` |
| `Exception` | Ocorre qualquer exceção sem tratamento específico, como uma falha no banco ou um erro do próprio Spring. | Para erros do Spring que implementam `ErrorResponse`, o status da exceção, como `404` (rota inexistente), `405` (método não permitido) ou `415` (`Content-Type` não suportado). Para os demais, `500 Internal Server Error`, com a mensagem genérica `Erro interno no servidor.` |

`@RestControllerAdvice` torna o tratamento compartilhado pelos controllers. Cada `@ExceptionHandler` seleciona o tipo de exceção que trata, e o `ResponseEntity` define o status HTTP e o `ErroResponseDTO` devolvido em JSON.

Exemplo de resposta para `rendaMensal` igual a zero:

```json
{
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Erro de validação",
  "timestamp": "2026-12-10T10:00:00",
  "erros": {
    "rendaMensal": "A renda mensal deve ser maior que zero"
  }
}
```

O `timestamp` é preenchido no momento do erro. Quando há mais de uma mensagem para o mesmo campo, elas são unidas por `; `. Apenas as respostas de validação (`MethodArgumentNotValidException` e `HandlerMethodValidationException`) preenchem `erros`; nas demais, ele é um objeto vazio (`{}`).

Exemplo de resposta para `GET /solicitacoes/abc`:

```json
{
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Valor inválido para o parâmetro 'id': abc",
  "timestamp": "2026-12-11T10:00:00",
  "erros": {}
}
```

Nesse caso, o Spring não consegue converter `abc` para `Long`, e a requisição é rejeitada antes de executar o método do controller. Um ID numérico válido cuja solicitação não existe segue o tratamento de `404 Not Found`.

Exemplo de resposta para `GET /solicitacoes?rendaMinima=-1`:

```json
{
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Erro na validação dos parâmetros",
  "timestamp": "2026-12-15T10:00:00",
  "erros": {
    "rendaMinima": "A renda mínima não pode ser negativa"
  }
}
```

O tratamento de validação dos parâmetros preserva o status HTTP fornecido pela exceção e une múltiplas mensagens do mesmo parâmetro por `; `.

Exemplo de resposta para um erro inesperado:

```json
{
  "status": 500,
  "erro": "Internal Server Error",
  "mensagem": "Erro interno no servidor.",
  "timestamp": "2026-12-24T10:00:00",
  "erros": {}
}
```

Nesse caso, os detalhes da exceção são registrados apenas no log da aplicação, sem aparecer na resposta. Nos erros do próprio Spring, `mensagem` repete a descrição do status, como `Method Not Allowed`, e nada é registrado por esse handler. O Spring escolhe o tratamento mais específico para a exceção lançada; o de `Exception` só é usado quando nenhum outro se aplica.

As entidades também validam seus dados: `SolicitacaoCredito` exige renda, valor e prazo maiores que zero, e `ResultadoAnalise` exige status e justificativa preenchida. Nas requisições da API, a validação dos DTOs acontece primeiro; a do domínio protege as entidades mesmo quando são criadas ou alteradas fora do controller.

## Como executar

### Pré-requisitos

- JDK 21 configurado no `JAVA_HOME`.
- PostgreSQL em execução, com um banco vazio (sem tabelas) chamado `decisionFlow` e um usuário com permissão para criar tabelas nele.
- Acesso às dependências Maven na primeira execução. O repositório inclui o Maven Wrapper (`mvnw` e `mvnw.cmd`).

A conexão definida em `application.properties` usa:

```properties
spring.datasource.url=jdbc:postgresql://${DB_HOST}/decisionFlow
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}
```

No PowerShell, configure as variáveis no mesmo terminal em que vai iniciar a aplicação, substituindo os valores de exemplo:

```powershell
$env:DB_HOST = "localhost:5432"
$env:DB_USER = "seu_usuario"
$env:DB_PASSWORD = "sua_senha"
.\mvnw.cmd spring-boot:run
```

No Linux ou macOS:

```bash
export DB_HOST='localhost:5432'
export DB_USER='seu_usuario'
export DB_PASSWORD='sua_senha'
./mvnw spring-boot:run
```

No IntelliJ IDEA, importe o `pom.xml`, selecione o JDK 21 e configure essas mesmas variáveis na configuração de execução de `DecisionflowApplication`.

O banco `decisionFlow` precisa existir e estar vazio antes da primeira execução: a aplicação não cria o banco, apenas as tabelas. Ao iniciar, o Flyway executa as migrations de `src/main/resources/db/migration`, começando por `V1__cria_tabelas.sql`, e registra as versões aplicadas na tabela `flyway_schema_history`. Nas execuções seguintes, aplica somente as migrations novas.

Depois das migrations, `spring.jpa.hibernate.ddl-auto=validate` faz o Hibernate conferir se as tabelas correspondem às entidades, sem alterá-las. Se houver divergência, a aplicação não inicia.

`spring.jpa.show-sql=true`, com `hibernate.format_sql=true`, exibe o SQL formatado. `server.error.include-stacktrace=never` evita expor o stack trace nas respostas de erro. `springdoc.swagger-ui.operations-sorter=method` agrupa os endpoints por método HTTP no Swagger UI.

### Testar uma requisição no PowerShell

Com a aplicação em execução:

```powershell
$corpo = @{
    rendaMensal = 3000
    valorSolicitado = 6000
    prazoMeses = 12
} | ConvertTo-Json

Invoke-RestMethod -Method Post `
    -Uri "http://localhost:8080/solicitacoes" `
    -ContentType "application/json" `
    -Body $corpo
```

## Testes existentes

Os testes ficam em `src/test/java/br/com/decisionflow`:

| Classe | Tipo | O que verifica |
| --- | --- | --- |
| `dominio/SolicitacaoCreditoTest` | Unitário | Criação, atualização completa e atualização parcial da solicitação, com dados válidos e inválidos. |
| `dominio/ResultadoAnaliseTest` | Unitário | Criação e atualização do resultado, rejeitando status nulo e justificativa nula ou em branco. |
| `service/MotorDeDecisaoTest` | Unitário, parametrizado | Status e justificativa de cada regra do motor, incluindo valores nos limites, logo acima deles e a prioridade do crédito quando a parcela também ultrapassa o limite. |
| `service/SolicitacaoServiceTest` | Unitário, com Mockito | Criação, consulta, listagem com filtros e paginação, atualização completa e parcial, exclusão e cenários de erro do serviço. |
| `controller/SolicitacaoControllerTest` | Camada web, com `@WebMvcTest` | Criação válida (`201`) com o cabeçalho `Location`, renda zero, ID inválido, renda mínima negativa e corpo inválido (`400`), solicitação e rota inexistentes (`404`), erro inesperado (`500`) e exclusão (`204`). |
| `DecisionflowApplicationTests` | Integração | Carregamento do contexto da aplicação com `@SpringBootTest` e banco H2 em memória. |

Os testes unitários não precisam do Spring nem do banco de dados. Em `SolicitacaoServiceTest`, os repositórios e o motor são mocks.

`SolicitacaoControllerTest` carrega apenas a camada web do Spring, com o serviço substituído por um mock (`@MockitoBean`). As requisições são simuladas com `MockMvc`, sem iniciar um servidor nem acessar o banco, e passam pela validação e pelo `GlobalExceptionHandler`.

Os testes unitários e da camada web seguem o padrão AAA (*Arrange, Act, Assert*): preparar o cenário, executar a ação e verificar o resultado. Nos testes de exceção, a execução e a verificação ficam juntas no `assertThrows`.

`DecisionflowApplicationTests` carrega o contexto completo com um banco H2 em memória. Durante os testes, `src/test/resources/application.properties` substitui o arquivo de mesmo nome da aplicação: a conexão usa o H2 em modo de compatibilidade com PostgreSQL (`MODE=PostgreSQL`). O Flyway cria as tabelas com as mesmas migrations da aplicação, e `ddl-auto=validate` confere se elas correspondem às entidades. Se houver divergência, o teste falha.

Por isso, **nenhum teste precisa do PostgreSQL nem das variáveis `DB_HOST`, `DB_USER` e `DB_PASSWORD`**. Elas são necessárias apenas para executar a aplicação. O modo de compatibilidade não reproduz todos os comportamentos do PostgreSQL, portanto esses testes não validam a integração com o banco real.

Para executar todos os testes no Windows:

```powershell
.\mvnw.cmd test
```

Para executar apenas uma classe de teste:

```powershell
.\mvnw.cmd test "-Dtest=MotorDeDecisaoTest"
```

No Linux ou macOS, use `./mvnw test` e `./mvnw test -Dtest=MotorDeDecisaoTest`.

Ainda não há testes automatizados para a documentação do Swagger, os erros `405` e `415`, `PUT`, `PATCH`, listagem e consulta com sucesso na camada web, o tratamento de `IllegalArgumentException` no handler, as consultas dos repositórios e a exclusão em cascata no banco.
