package br.edu.fatec.devstart.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "historico_pesquisa")
public class HistoricoPesquisa {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "termo_busca", nullable = false, length = 150)
	private String termoBusca;

	@Column(name = "quantidade_resultados", nullable = false)
	private int quantidadeResultados;

	@Column(name = "data_hora", nullable = false)
	private LocalDateTime dataHora;

	public HistoricoPesquisa() {
	}

	public HistoricoPesquisa(String termoBusca, int quantidadeResultados, LocalDateTime dataHora) {
		this.termoBusca = termoBusca;
		this.quantidadeResultados = quantidadeResultados;
		this.dataHora = dataHora;
	}

	public Long getId() {
		return id;
	}

	public String getTermoBusca() {
		return termoBusca;
	}

	public int getQuantidadeResultados() {
		return quantidadeResultados;
	}

	public LocalDateTime getDataHora() {
		return dataHora;
	}
}
