package br.edu.fatec.devstart.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class InteresseForm {

	@NotBlank(message = "Selecione a inscrição")
	@Pattern(regexp = "^$|^\\d{1,18}$", message = "Inscrição inválida")
	private String inscricaoId;

	@NotBlank(message = "Selecione uma trilha de interesse")
	@Size(max = 20, message = "Trilha desconhecida")
	private String trilha;

	public String getInscricaoId() {
		return inscricaoId;
	}

	public void setInscricaoId(String inscricaoId) {
		this.inscricaoId = inscricaoId == null ? null : inscricaoId.trim();
	}

	public String getTrilha() {
		return trilha;
	}

	public void setTrilha(String trilha) {
		this.trilha = trilha == null ? null : trilha.trim();
	}
}
