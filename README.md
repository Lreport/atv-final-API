# Inscrições em oficinas

O projeto permite cadastrar participantes e oficinas e registrar uma inscrição depois de conferir os dois cadastros. O serviço de Participantes cadastra pessoas pelo nome e permite consultá-las pelo ID. No fluxo integrado, Inscrições consulta Participantes e Oficinas por HTTP com `RestClient` antes de gravar a inscrição.

## Executar Participantes

Use o JDK 21. O projeto usa Spring Boot 4.1.1 e o Maven Wrapper baixa o Maven 3.10.0 na primeira execução. A partir da raiz do repositório, execute os comandos abaixo para o seu sistema.

**Windows (PowerShell)**

```powershell
cd participantes
.\mvnw.cmd spring-boot:run
```

**Linux ou macOS**

```sh
cd participantes
./mvnw spring-boot:run
```

A API fica disponível em `http://localhost:8081`. Os cadastros persistem no banco H2 em arquivo, no caminho `./data/participantes` relativo à pasta do serviço.

## Testar Participantes no Postman

1. Envie `POST http://localhost:8081/participantes`. Em **Body → raw → JSON**, informe `{"nome":"Ana"}`. A resposta deve ser `201 Created`, com `id` numérico, `nome` e o cabeçalho `Location` apontando para o recurso criado.
2. Envie `GET http://localhost:8081/participantes/{id}`, substituindo `{id}` pelo valor retornado. Confira o `200 OK` e os mesmos campos `id` e `nome`.
3. Repita o `GET` com um ID que ainda não foi cadastrado. A resposta deve ser `404 Not Found`.
4. Envie o `POST` com `{}`, com `{"nome":"   "}` ou com um nome de mais de 255 caracteres. A resposta deve ser `400 Bad Request`.
5. Reinicie o serviço e repita a consulta do passo 2 para conferir a persistência do cadastro.

## Executar e testar a integração

Quando os outros serviços forem adicionados, inicie cada um em um terminal aberto na respectiva pasta. Use `./mvnw spring-boot:run` no Linux ou macOS e `.\mvnw.cmd spring-boot:run` no Windows, conforme o wrapper de cada serviço. Os nomes das pastas de Oficinas e Inscrições são os previstos para a integração.

| Serviço | Pasta | URL |
| --- | --- | --- |
| Participantes | `participantes` | `http://localhost:8081` |
| Oficinas | `oficinas` | `http://localhost:8082` |
| Inscrições | `inscricoes` | `http://localhost:8083` |

1. Cadastre Ana em `POST http://localhost:8081/participantes` com `{"nome":"Ana"}` e anote o ID retornado.
2. Cadastre a Oficina de Git em `POST http://localhost:8082/oficinas` com `{"titulo":"Oficina de Git"}` e anote o ID retornado.
3. Registre a inscrição em `POST http://localhost:8083/inscricoes` com `{"participanteId":1,"oficinaId":1}`, trocando os valores de exemplo pelos IDs obtidos. Confira o `201 Created` e consulte a inscrição em `GET http://localhost:8083/inscricoes/{id}` com o ID recebido.
4. Repita a inscrição com um ID de participante inexistente. Confira o `404 Not Found` e a mensagem de erro.
