# Sistema de Votação em Assembleias (Cooperativismo)

## Visão Geral

Este projeto implementa uma API RESTful para gerenciamento de sessões de votação em assembleias cooperativistas, onde cada associado possui direito a um único voto por pauta, conforme especificado no desafio técnico proposto.

A solução foi desenvolvida com foco em:
- simplicidade de design;
- organização e manutenibilidade do código;
- comunicação eficiente com um aplicativo mobile;
- persistência dos dados referente as pautas;
- boas práticas de arquitetura, testes e documentação.

A aplicação cliente (mobile) não faz parte do escopo, porém a API retorna estruturas JSON já prontas para renderização de telas, conforme definido no Anexo 1 do enunciado.

## Como iniciar o projeto
### Pré-requisitos
- Docker e Docker Compose
- Java 21
- Gradle

### Subindo a infraestrutura
```bash
  docker-compose up -d
```
A infraestrutura inclui:

 - Apache Kafka
 - Zookeeper
 - Oracle XE

Após rodar o ````docker-compose up -d ```` aguarde alguns segundos antes de iniciar a aplicação.
ao iniciar a aplicação o flyway realizará as migrations e o banco ficará pronto para uso.

## Pensamento tecnico no desenvolvimento

### Regras de Negócio
- Uma pauta pode possuir apenas uma sessão de votação;
- Sessões aceitam votos apenas enquanto estiverem abertas;
- Cada associado pode votar apenas uma vez por pauta;
- Votos duplicados são rejeitados;
- Sessões encerradas não aceitam novos votos;
- Ao votar o usuario tem que fornecer o cpf.

### Estrutura de pastas
A estrutura foi pensada para manter simplicidade, evitando overengineering, mas ainda assim garantindo separação clara de responsabilidades.
Controllers não possuem regras de negócio, que ficam concentradas na camada de service.

### Comunicação com a interface

Seguindo o Anexo 1 do enunciado, a API disponibiliza endpoints que retornam estruturas JSON representando telas.
O aplicativo mobile apenas interpreta essas estruturas para renderização, sem necessidade de lógica adicional no cliente.

Tipos de telas suportadas:
- FORMULARIO
- SELECAO

O fluxo pensado por mim foi o seguinte (primeiro acesso, banco sem dados):

v1/view/pautas -> v1/view/pautas/nova -> v1/view/pautas -> /v1/view/pautas/resultado (pautaId no body) -> /v1/pautas/{pautaId}/sessions ->  /v1/view/pautas/resultado (pautaId no body) -> /v1/view/pautas/votar -> (permanece fazendo quantos votos quiser, com CPFs diferentes) (caso volte) -> /v1/view/pautas/resultado (pautaId no body).

as repostas das requests foram feitas respeitando o status code corretos porém fizando a navegação continua na aplicaçã mobile.

### Testes Automatizados

O projeto utiliza testes unitários com JUnit 5 e Mockito, com foco principal na camada de service.
Os testes cobrem cenários de sucesso e erro, garantindo o correto funcionamento das regras de negócio.

A estratégia adotada foi TDD para as principais regras de negócio.

### Kafka
Optei por utilizar Kafka para o processamento dos votos e apuração dos resultados, pois este é o ponto de maior volume de requisições em um cenário real.
Essa abordagem permite desacoplar o registro do voto da contagem, facilitando escalabilidade e resiliência do sistema.

### Exceptions
 Busquei centralizar os errors possiveis e retornalos com uma estrutura padrão:

```JSON
{
  "errorCode": "ERROR_CODE",
  "message": "MESSAGE OF ERROR",
  "timestamp": "2026-02-06T14:53:35.029Z"
}
```

### Versionamento de API
Tomei um caminho simples para o versionamento de api, criei as rotas com ````api/v1/...```` assim caso precise ser feito alguma alteração mais pesada em alguma rota podemos cria algo como ````api/v2/...```` não desativando de imadiato a versão antiga.

## Possiveis melhorias em projeto real
- WebSocket para resultados em tempo real;
- Integração completa de validação externa de CPF
- Observabilidade (logs estruturados, métricas);


