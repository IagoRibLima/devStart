package br.edu.fatec.devstart.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "duvida")
public class Duvida {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "Informe a dúvida")
	@Size(max = 500, message = "O texto deve ter no máximo 500 caracteres")
	@Column(name = "texto", nullable = false, length = 500)
	private String texto;

	@Column(name = "respondida", nullable = false)
	private boolean respondida;

	@ManyToOne(optional = false)
	@JoinColumn(name = "inscricao_id", referencedColumnName = "id")
	private Inscricao participante;

	@Column(name = "data_hora_criacao", nullable = false)
	private LocalDateTime dataHoraCriacao;

	@PrePersist
	protected void definirDataHoraCriacao() {
		if (this.dataHoraCriacao == null) {
			this.dataHoraCriacao = LocalDateTime.now();
		}
	}

	public Duvida() {
	}

	public Duvida(String texto, Inscricao participante) {
		this.texto = texto;
		this.respondida = false;
		this.participante = participante;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTexto() {
		return texto;
	}

	public void setTexto(String texto) {
		this.texto = texto;
	}

	public boolean isRespondida() {
		return respondida;
	}

	public void setRespondida(boolean respondida) {
		this.respondida = respondida;
	}

	public Inscricao getParticipante() {
		return participante;
	}

	public void setParticipante(Inscricao participante) {
		this.participante = participante;
	}

	public LocalDateTime getDataHoraCriacao() {
		return dataHoraCriacao;
	}

	public void setDataHoraCriacao(LocalDateTime dataHoraCriacao) {
		this.dataHoraCriacao = dataHoraCriacao;
	}
}