package br.edu.ifms.participantes;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/participantes")
public class ParticipanteController {

    private final ParticipanteRepositorio repositorio;

    public ParticipanteController(ParticipanteRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @PostMapping
    public ResponseEntity<Participante> cadastrar(@RequestBody NovoParticipante cadastro) {
        String nome = cadastro.nome() instanceof String texto ? texto.strip() : "";
        if (nome.isEmpty() || nome.length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe um nome de até 255 caracteres.");
        }

        Participante salvo = repositorio.save(new Participante(nome));
        URI localizacao = URI.create("/participantes/" + salvo.getId());
        return ResponseEntity.created(localizacao).body(salvo);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Participante> consultar(@PathVariable Long id) {
        return ResponseEntity.of(repositorio.findById(id));
    }

    record NovoParticipante(Object nome) {
    }
}
