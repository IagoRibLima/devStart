package br.edu.fatec.devstart.model;

import java.util.Optional;

public enum TrilhaInteresse {

	FRONTEND("Frontend"),
	BACKEND("Backend"),
	DADOS("Dados"),
	OUTRAS("Outras");

	private final String descricao;

	TrilhaInteresse(String descricao) {
		this.descricao = descricao;
	}

	public String getDescricao() {
		return descricao;
	}

	public static Optional<TrilhaInteresse> deTexto(String texto) {
		if (texto == null || texto.isBlank()) {
			return Optional.empty();
		}
		String valor = texto.trim();
		for (TrilhaInteresse trilha : values()) {
			if (trilha.name().equalsIgnoreCase(valor)) {
				return Optional.of(trilha);
			}
		}
		return Optional.empty();
	}
}
