package br.edu.fatec.devstart.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Avaliação de satisfação de uma inscrição existente.
 * Cada inscrição pode enviar no máximo uma avaliação (regra garantida também
 * pelo UNIQUE da coluna inscricao_id na migração V8).
 */
@Entity
@Table(name = "avaliacao")
public class Avaliacao {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotNull
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "inscricao_id", nullable = false, unique = true)
	private Inscricao inscricao;

	@NotNull(message = "Informe uma nota de 1 a 5.")
	@Min(value = 1, message = "A nota deve estar entre 1 e 5.")
	@Max(value = 5, message = "A nota deve estar entre 1 e 5.")
	@Column(name = "nota", nullable = false)
	private Integer nota;

	@Size(max = 500, message = "O comentário deve ter no máximo 500 caracteres.")
	@Column(name = "comentario", length = 500)
	private String comentario;

	@Column(name = "data_criacao", nullable = false)
	private LocalDateTime dataCriacao;

	public Avaliacao() {
	}

	@PrePersist
	void preencherDataCriacao() {
		if (this.dataCriacao == null) {
			this.dataCriacao = LocalDateTime.now();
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

	public Integer getNota() {
		return nota;
	}

	public void setNota(Integer nota) {
		this.nota = nota;
	}

	public String getComentario() {
		return comentario;
	}

	public void setComentario(String comentario) {
		this.comentario = comentario;
	}

	public LocalDateTime getDataCriacao() {
		return dataCriacao;
	}

	public void setDataCriacao(LocalDateTime dataCriacao) {
		this.dataCriacao = dataCriacao;
	}
}
