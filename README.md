# Golden Raspberry Awards API

API RESTful para consulta de indicados e vencedores da categoria **Pior Filme** do Golden Raspberry Awards.

---

## Requisitos

| Ferramenta | Versão mínima |
|------------|---------------|
| Java       | 21            |
| Maven      | 3.9+          |

> Nenhuma instalação de banco de dados externa é necessária — a aplicação utiliza H2 em memória.

---

## Como rodar o projeto

```bash
# Clonar o repositório
git clone <url-do-repositorio>
cd golden-raspberry-awards

# Compilar e iniciar
mvn clean install spring-boot:run
```

A aplicação estará disponível em: `http://localhost:8080`

---

## Endpoints

### GET `/api/v1/movies/producers/award-intervals`

Retorna o produtor com **maior intervalo** entre dois prêmios consecutivos e o que obteve dois prêmios **mais rápido**.

**Exemplo de resposta:**

```json
{
  "min": [
    {
      "producer": "Joel Silver",
      "interval": 1,
      "previousWin": 1990,
      "followingWin": 1991
    }
  ],
  "max": [
    {
      "producer": "Matthew Vaughn",
      "interval": 13,
      "previousWin": 2002,
      "followingWin": 2015
    }
  ]
}
```

### Console H2 (ambiente local)

Acesse `http://localhost:8080/h2-console` com as credenciais:

- **JDBC URL:** `jdbc:h2:mem:goldendb`
- **User:** `sa`
- **Password:** *(em branco)*

---

## Como rodar os testes de integração

```bash
mvn clean test
```

Os testes de integração sobem um servidor embarcado com porta aleatória, populam o banco H2 a partir do CSV real (
`movielist.csv`) e validam os dados retornados pela API.

### Testes implementados

| Teste                                             | Descrição                                                   |
|---------------------------------------------------|-------------------------------------------------------------|
| `shouldReturnHttpOk`                              | Verifica que o endpoint retorna HTTP 200                    |
| `shouldReturnNonEmptyMinAndMax`                   | Verifica que min e max possuem pelo menos um resultado      |
| `shouldReturnCorrectMinInterval`                  | Valida o menor intervalo esperado com base no CSV fornecido |
| `shouldReturnCorrectMaxInterval`                  | Valida o maior intervalo esperado com base no CSV fornecido |
| `shouldHaveValidProducerNamesInAllEntries`        | Garante integridade dos campos em todos os resultados       |
| `minIntervalShouldBeLessThanOrEqualToMaxInterval` | Consistência entre min e max                                |

---

## Arquitetura

O projeto segue **Clean Architecture**, com separação em camadas:

```
src/main/java/com/outsera/goldenraspberry/
│
├── domain/                         # Regras de negócio puras (sem frameworks)
│   ├── entity/                     # Entidades de domínio
│   ├── repository/                 # Interfaces (ports) de repositório
│   └── usecase/                    # Interfaces (ports) de casos de uso
│
├── application/                    # Casos de uso implementados
│   ├── dto/                        # Objetos de transferência de dados
│   └── usecase/                    # Implementações dos use cases
│
├── infrastructure/                 # Detalhes técnicos (adapters)
│   ├── csv/                        # Leitura e importação do CSV
│   └── persistence/                # JPA entities, repositórios, mappers
│
└── presentation/                   # Camada HTTP
    ├── controller/                 # REST Controllers
    └── advice/                     # Tratamento global de exceções
```

---

## Estrutura do CSV

O arquivo `movielist.csv` deve estar em `src/main/resources/` com o seguinte formato:

```
year;title;studios;producers;winner
1980;Can't Stop the Music;Associated Film Distribution;Allan Carr;yes
```

O campo `producers` pode conter múltiplos produtores separados por `,` e/ou `and`.

---

## Melhorias e Otimizações

### Otimização de Performance
- **Redução de Loops:** O sistema foi otimizado para utilizar streams do Java, reduzindo o número de loops explícitos de 4 para 1, melhorando a eficiência e legibilidade do código.

### Testes de Integração Robustos
- Os testes de integração agora garantem que os dados retornados pela API estão de acordo com o conteúdo do arquivo padrão (`movielist.csv`). Se o arquivo for modificado de forma que qualquer aspecto do resultado mude, os testes falharão, assegurando a integridade dos dados.

### Clean Code
- A classe `GetProducerAwardIntervalsUseCaseImpl` foi refatorada seguindo os princípios de Clean Code, quebrando o método principal em métodos menores e focados, cada um com uma responsabilidade única:
  - `fetchWinners()`: Busca os filmes vencedores.
  - `groupWinsByProducer()`: Agrupa vitórias por produtor.
  - `calculateAllIntervals()`: Calcula todos os intervalos.
  - `calculateIntervalsForProducer()`: Calcula intervalos para um produtor específico.
  - `buildResult()`: Constrói o resultado final.
  - Métodos auxiliares para encontrar min/max e filtrar intervalos.

Essa abordagem melhora a testabilidade, manutenção e legibilidade do código.
