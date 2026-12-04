package br.edu.fatec.devstart.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "interesse")
public class Interesse {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "inscricao_id", nullable = false, unique = true)
	private Inscricao inscricao;

	@Enumerated(EnumType.STRING)
	@Column(name = "trilha", nullable = false, length = 20)
	private TrilhaInteresse trilha;

	@Column(name = "data_registro", nullable = false)
	private LocalDateTime dataRegistro;

	public Interesse() {
	}

	public Interesse(Inscricao inscricao, TrilhaInteresse trilha) {
		this.inscricao = inscricao;
		this.trilha = trilha;
	}

	@PrePersist
	void preencherDataRegistro() {
		if (this.dataRegistro == null) {
			this.dataRegistro = LocalDateTime.now();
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

	public TrilhaInteresse getTrilha() {
		return trilha;
	}

	public void setTrilha(TrilhaInteresse trilha) {
		this.trilha = trilha;
	}

	public LocalDateTime getDataRegistro() {
		return dataRegistro;
	}

	public void setDataRegistro(LocalDateTime dataRegistro) {
		this.dataRegistro = dataRegistro;
	}
}
