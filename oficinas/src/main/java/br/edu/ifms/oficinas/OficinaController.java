package br.edu.ifms.oficinas;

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
@RequestMapping("/oficinas")
public class OficinaController {

    private final OficinaRepositorio repositorio;

    public OficinaController(OficinaRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @PostMapping
    public ResponseEntity<Oficina> cadastrar(@RequestBody NovaOficina cadastro) {
        String titulo = cadastro.titulo() instanceof String texto ? texto.strip() : "";
        if (titulo.isEmpty() || titulo.length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe um título de até 255 caracteres.");
        }

        Oficina salva = repositorio.save(new Oficina(titulo));
        URI localizacao = URI.create("/oficinas/" + salva.getId());
        return ResponseEntity.created(localizacao).body(salva);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Oficina> consultar(@PathVariable Long id) {
        return ResponseEntity.of(repositorio.findById(id));
    }

    record NovaOficina(Object titulo) {
    }
}
