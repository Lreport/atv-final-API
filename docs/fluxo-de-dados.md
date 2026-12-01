# Fluxo de dados das inscrições

Participantes e Oficinas geram seus próprios IDs ao receber um cadastro. Inscrições recebe esses IDs e consulta os dois serviços por HTTP síncrono com `RestClient`. Cada serviço mantém um banco H2 em arquivo próprio.

1. O cliente envia `participanteId` e `oficinaId` para `POST /inscricoes`.
2. Inscrições verifica o participante em `GET http://localhost:8081/participantes/{id}` e a oficina em `GET http://localhost:8082/oficinas/{id}`.
3. Com as duas respostas `200 OK`, Inscrições grava os IDs no seu H2 e devolve `201 Created` com o ID da inscrição e os dois IDs recebidos.
4. Se o participante ou a oficina estiver ausente, o cadastro devolve `404 Not Found` com uma mensagem que identifica a referência ausente. A gravação só acontece depois que as duas consultas são bem-sucedidas.
5. Para consultar uma inscrição já gravada, `GET /inscricoes/{id}` lê o H2 de Inscrições e devolve `200 OK`. Um ID de inscrição inexistente recebe `404 Not Found`.

## Executar os serviços

Com o JDK 21 instalado, abra um terminal em cada pasta.

| Pasta | Endereço |
| --- | --- |
| `participantes` | `http://localhost:8081` |
| `oficinas` | `http://localhost:8082` |
| `inscricoes` | `http://localhost:8083` |

Em cada terminal, execute `.\mvnw.cmd spring-boot:run` no PowerShell ou `sh ./mvnw spring-boot:run` no Linux ou macOS. Aguarde os três serviços iniciarem.

Se Participantes ou Oficinas rodar em outro endereço, ajuste `integracao.participantes.url` ou `integracao.oficinas.url` no `application.properties` de Inscrições.

## Testar no Postman

Use **Body → raw → JSON** nos três pedidos `POST`.

| Pedido | Corpo de exemplo | Resultado esperado |
| --- | --- | --- |
| `POST http://localhost:8081/participantes` | `{"nome":"Ana"}` | `201 Created` com o ID do participante |
| `POST http://localhost:8082/oficinas` | `{"titulo":"Oficina de Git"}` | `201 Created` com o ID da oficina |
| `POST http://localhost:8083/inscricoes` | `{"participanteId":1,"oficinaId":1}` | `201 Created` com o ID da inscrição e os dois IDs informados |
| `GET http://localhost:8083/inscricoes/{id}` | | `200 OK` com os mesmos dados da inscrição |

No `POST /inscricoes`, substitua os valores de exemplo pelos IDs retornados pelos dois cadastros. No último `GET`, substitua `{id}` pelo ID da inscrição retornado.

Repita o cadastro de inscrição com um ID de participante inexistente e mantenha o ID válido da oficina. Depois repita com o ID válido do participante e um ID de oficina inexistente. Confirme `404 Not Found` e a mensagem de referência ausente em cada caso. As duas tentativas deixam o cadastro de inscrições sem novos registros.
