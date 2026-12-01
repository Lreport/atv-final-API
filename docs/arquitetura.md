# Arquitetura do sistema de inscrições em oficinas

O sistema organiza inscrições em oficinas. Ele mantém os cadastros de participantes e oficinas e verifica se os dois registros existem antes de aceitar uma inscrição.

Cada microsserviço roda em um processo Spring Boot independente e mantém seu próprio banco H2 em arquivo. As chamadas entre serviços são consultas HTTP síncronas feitas pelo serviço de Inscrições com `RestClient`.

```mermaid
flowchart LR
    cliente["Cliente HTTP / Postman"]
    participantes["Participantes · 8081"]
    oficinas["Oficinas · 8082"]
    inscricoes["Inscrições · 8083"]
    dadosParticipantes[("H2 Participantes")]
    dadosOficinas[("H2 Oficinas")]
    dadosInscricoes[("H2 Inscrições")]

    cliente --> participantes
    cliente --> oficinas
    cliente --> inscricoes
    inscricoes -->|"HTTP síncrono · RestClient"| participantes
    inscricoes -->|"HTTP síncrono · RestClient"| oficinas
    participantes --> dadosParticipantes
    oficinas --> dadosOficinas
    inscricoes --> dadosInscricoes
```

| Serviço | Porta | Responsabilidade |
| --- | --- | --- |
| Participantes | `8081` | Cadastra participantes pelo nome e permite consulta por ID. |
| Oficinas | `8082` | Cadastra oficinas pelo título e permite consulta por ID. |
| Inscrições | `8083` | Confere os IDs do participante e da oficina, registra a inscrição e permite consulta por ID. |

## Executar e apresentar Oficinas

Com o JDK 21 instalado, abra um terminal na pasta `oficinas`. Execute `.\mvnw.cmd spring-boot:run` no PowerShell ou `sh ./mvnw spring-boot:run` no Linux ou macOS.

No Postman, envie `POST http://localhost:8082/oficinas` com o JSON `{"titulo":"Oficina de Git"}`. A resposta `201 Created` inclui o ID numérico da oficina. Use esse ID em `GET http://localhost:8082/oficinas/{id}` para conferir o cadastro e depois no campo `oficinaId` ao criar uma inscrição.
