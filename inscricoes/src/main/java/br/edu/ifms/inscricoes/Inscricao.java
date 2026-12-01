package br.edu.ifms.inscricoes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Inscricao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long participanteId;

    @Column(nullable = false)
    private Long oficinaId;

    protected Inscricao() {
    }

    public Inscricao(Long participanteId, Long oficinaId) {
        this.participanteId = participanteId;
        this.oficinaId = oficinaId;
    }

    public Long getId() {
        return id;
    }

    public Long getParticipanteId() {
        return participanteId;
    }

    public Long getOficinaId() {
        return oficinaId;
    }
}
