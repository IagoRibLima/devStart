package br.edu.fatec.devstart.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

// retrato dos números na hora do clique; também serve pra mostrar na tela
@Entity
@Table(name = "indicador_salvo")
public class IndicadorSalvo {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "data_salvamento", nullable = false)
	private LocalDateTime dataSalvamento;

	@Column(name = "total_inscricoes", nullable = false)
	private Long totalInscricoes;

	@Column(name = "total_iniciante", nullable = false)
	private Long totalIniciante;

	@Column(name = "total_basico", nullable = false)
	private Long totalBasico;

	@Column(name = "total_intermediario", nullable = false)
	private Long totalIntermediario;

	@Column(name = "total_aceita_certificado", nullable = false)
	private Long totalAceitaCertificado;

	@Column(name = "percentual_certificado", nullable = false)
	private Integer percentualCertificado;

	public IndicadorSalvo() {
	}

	// se ninguém marcou a hora, marca agora
	@PrePersist
	void preencherDataSalvamento() {
		if (this.dataSalvamento == null) {
			this.dataSalvamento = LocalDateTime.now();
		}
	}

	public LocalDateTime getDataSalvamento() {
		return dataSalvamento;
	}

	public void setDataSalvamento(LocalDateTime dataSalvamento) {
		this.dataSalvamento = dataSalvamento;
	}

	public Long getTotalInscricoes() {
		return totalInscricoes;
	}

	public void setTotalInscricoes(Long totalInscricoes) {
		this.totalInscricoes = totalInscricoes;
	}

	public Long getTotalIniciante() {
		return totalIniciante;
	}

	public void setTotalIniciante(Long totalIniciante) {
		this.totalIniciante = totalIniciante;
	}

	public Long getTotalBasico() {
		return totalBasico;
	}

	public void setTotalBasico(Long totalBasico) {
		this.totalBasico = totalBasico;
	}

	public Long getTotalIntermediario() {
		return totalIntermediario;
	}

	public void setTotalIntermediario(Long totalIntermediario) {
		this.totalIntermediario = totalIntermediario;
	}

	public Long getTotalAceitaCertificado() {
		return totalAceitaCertificado;
	}

	public void setTotalAceitaCertificado(Long totalAceitaCertificado) {
		this.totalAceitaCertificado = totalAceitaCertificado;
	}

	public Integer getPercentualCertificado() {
		return percentualCertificado;
	}

	public void setPercentualCertificado(Integer percentualCertificado) {
		this.percentualCertificado = percentualCertificado;
	}
}
