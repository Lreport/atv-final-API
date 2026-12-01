package br.edu.ifms.inscricoes;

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
@RequestMapping("/inscricoes")
public class InscricaoController {

    private final InscricaoRepositorio repositorio;
    private final ClienteCadastros cadastros;

    public InscricaoController(InscricaoRepositorio repositorio, ClienteCadastros cadastros) {
        this.repositorio = repositorio;
        this.cadastros = cadastros;
    }

    @PostMapping
    public ResponseEntity<Inscricao> cadastrar(@RequestBody NovaInscricao cadastro) {
        Long participanteId = cadastro.participanteId();
        Long oficinaId = cadastro.oficinaId();
        if (participanteId == null || participanteId <= 0 || oficinaId == null || oficinaId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Informe participanteId e oficinaId como inteiros positivos.");
        }

        cadastros.verificarParticipante(participanteId);
        cadastros.verificarOficina(oficinaId);
        Inscricao salva = repositorio.save(new Inscricao(participanteId, oficinaId));

        URI localizacao = URI.create("/inscricoes/" + salva.getId());
        return ResponseEntity.created(localizacao).body(salva);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Inscricao> consultar(@PathVariable Long id) {
        return repositorio.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Inscrição com ID " + id + " não existe."));
    }

    record NovaInscricao(Long participanteId, Long oficinaId) {
    }
}
