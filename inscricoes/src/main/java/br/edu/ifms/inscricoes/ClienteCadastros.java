package br.edu.ifms.inscricoes;

import java.net.http.HttpClient;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Component
class ClienteCadastros {

    private final RestClient participantes;
    private final RestClient oficinas;

    ClienteCadastros(
            @Value("${integracao.participantes.url}") String urlParticipantes,
            @Value("${integracao.oficinas.url}") String urlOficinas) {
        Duration tempoLimite = Duration.ofSeconds(2);
        HttpClient http = HttpClient.newBuilder().connectTimeout(tempoLimite).build();
        JdkClientHttpRequestFactory requisicoes = new JdkClientHttpRequestFactory(http);
        requisicoes.setReadTimeout(tempoLimite);

        participantes = RestClient.builder().requestFactory(requisicoes).baseUrl(urlParticipantes).build();
        oficinas = RestClient.builder().requestFactory(requisicoes).baseUrl(urlOficinas).build();
    }

    void verificarParticipante(Long id) {
        verificar(participantes, "/participantes/{id}", id, "Participante");
    }

    void verificarOficina(Long id) {
        verificar(oficinas, "/oficinas/{id}", id, "Oficina");
    }

    private void verificar(RestClient cliente, String rota, Long id, String recurso) {
        HttpStatusCode status;
        try {
            status = cliente.get().uri(rota, id)
                    .exchange((requisicao, resposta) -> resposta.getStatusCode());
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    recurso + ": serviço de cadastro indisponível.");
        }

        if (status.isSameCodeAs(HttpStatus.NOT_FOUND)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, recurso + " com ID " + id + " não existe.");
        }
        if (!status.isSameCodeAs(HttpStatus.OK)) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    recurso + ": resposta inesperada do serviço de cadastro.");
        }
    }
}
