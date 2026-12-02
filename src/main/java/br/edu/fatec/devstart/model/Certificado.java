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

/**
 * Certificado emitido para uma inscrição.
 * Cada inscrição só pode ter um certificado (garantido também pelo banco, na V7).
 */
@Entity
@Table(name = "certificado")
public class Certificado {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// Relacionamento N:1 — cada certificado pertence a uma inscrição
	@ManyToOne(optional = false)
	@JoinColumn(name = "inscricao_id", nullable = false)
	private Inscricao inscricao;

	// Código único impresso no certificado
	@Column(name = "codigo", nullable = false, length = 36)
	private String codigo;

	@Column(name = "data_emissao", nullable = false)
	private LocalDateTime dataEmissao;

	public Certificado() {
	}

	// Preenche a data/hora automaticamente antes de salvar
	@PrePersist
	void preencherDataEmissao() {
		if (this.dataEmissao == null) {
			this.dataEmissao = LocalDateTime.now();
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

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public LocalDateTime getDataEmissao() {
		return dataEmissao;
	}

	public void setDataEmissao(LocalDateTime dataEmissao) {
		this.dataEmissao = dataEmissao;
	}
}
