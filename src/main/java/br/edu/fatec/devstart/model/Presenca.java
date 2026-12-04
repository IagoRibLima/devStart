package br.edu.fatec.devstart.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/**
 * Entidade que registra a presença de um inscrito na masterclass.
 * Quem não possui registro nesta tabela é considerado ausente.
 */
@Entity
@Table(name = "presenca")
public class Presenca {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// Relacionamento 1:1 — uma inscrição tem no máximo uma presença registrada
	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "inscricao_id", nullable = false, unique = true)
	private Inscricao inscricao;

	// Data e hora em que a presença foi confirmada
	@Column(name = "data_presenca", nullable = false)
	private LocalDateTime dataPresenca;

	public Presenca() {
	}

	// Preenche a data/hora automaticamente antes de salvar no banco
	@PrePersist
	void preencherDataPresenca() {
		if (this.dataPresenca == null) {
			this.dataPresenca = LocalDateTime.now();
		}
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Inscricao getInscricao() {
		return inscricao;
	}

	public void setInscricao(Inscricao inscricao) {
		this.inscricao = inscricao;
	}

	public LocalDateTime getDataPresenca() {
		return dataPresenca;
	}

	public void setDataPresenca(LocalDateTime dataPresenca) {
		this.dataPresenca = dataPresenca;
	}
}
