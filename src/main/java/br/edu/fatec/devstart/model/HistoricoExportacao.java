package br.edu.fatec.devstart.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "historico_exportacao")
public class HistoricoExportacao {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "filtro_nivel", length = 30)
	private String filtroNivel;

	@Column(name = "filtro_certificado", length = 10)
	private String filtroCertificado;

	@Column(name = "total_registros", nullable = false)
	private int totalRegistros;

	@Column(name = "data_exportacao", nullable = false)
	private LocalDateTime dataExportacao;

	public HistoricoExportacao() {
	}

	public HistoricoExportacao(String filtroNivel, String filtroCertificado, int totalRegistros) {
		this.filtroNivel = filtroNivel;
		this.filtroCertificado = filtroCertificado;
		this.totalRegistros = totalRegistros;
	}

	// Preenche a data/hora automaticamente antes de salvar
	@PrePersist
	void preencherDataExportacao() {
		if (this.dataExportacao == null) {
			this.dataExportacao = LocalDateTime.now();
		}
	}

	public Long getId() {
		return id;
	}

	public String getFiltroNivel() {
		return filtroNivel;
	}

	public String getFiltroCertificado() {
		return filtroCertificado;
	}

	public int getTotalRegistros() {
		return totalRegistros;
	}

	public LocalDateTime getDataExportacao() {
		return dataExportacao;
	}
}