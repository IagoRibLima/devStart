package br.edu.fatec.devstart.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Dados digitados no formulário de avaliação. É um objeto separado da entidade
 * para que o vínculo com a inscrição seja validado (e não apenas "colado").
 */
public class AvaliacaoForm {

	@NotNull(message = "Selecione uma inscrição.")
	private Long inscricaoId;

	@NotNull(message = "Informe uma nota de 1 a 5.")
	@Min(value = 1, message = "A nota deve estar entre 1 e 5.")
	@Max(value = 5, message = "A nota deve estar entre 1 e 5.")
	private Integer nota;

	@Size(max = 500, message = "O comentário deve ter no máximo 500 caracteres.")
	private String comentario;

	public Long getInscricaoId() {
		return inscricaoId;
	}

	public void setInscricaoId(Long inscricaoId) {
		this.inscricaoId = inscricaoId;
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
}
