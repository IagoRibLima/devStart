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

@Entity
@Table(name = "auditoria_inscricao")
public class AuditoriaInscricao {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "inscricao_id", nullable = false)
	private Inscricao inscricao;

	@Column(name = "nome_anterior", nullable = false, length = 150)
	private String nomeAnterior;

	@Column(name = "email_anterior", nullable = false, length = 255)
	private String emailAnterior;

	@Column(name = "telefone_anterior", length = 20)
	private String telefoneAnterior;

	@Column(name = "nome_novo", nullable = false, length = 150)
	private String nomeNovo;

	@Column(name = "email_novo", nullable = false, length = 255)
	private String emailNovo;

	@Column(name = "telefone_novo", length = 20)
	private String telefoneNovo;

	@Column(name = "resumo_alteracao", nullable = false, length = 500)
	private String resumoAlteracao;

	@Column(name = "data_alteracao", nullable = false)
	private LocalDateTime dataAlteracao;

	public AuditoriaInscricao() {
	}

	@PrePersist
	void preencherDataAlteracao() {
		if (this.dataAlteracao == null) {
			this.dataAlteracao = LocalDateTime.now();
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

	public String getNomeAnterior() {
		return nomeAnterior;
	}

	public void setNomeAnterior(String nomeAnterior) {
		this.nomeAnterior = nomeAnterior;
	}

	public String getEmailAnterior() {
		return emailAnterior;
	}

	public void setEmailAnterior(String emailAnterior) {
		this.emailAnterior = emailAnterior;
	}

	public String getTelefoneAnterior() {
		return telefoneAnterior;
	}

	public void setTelefoneAnterior(String telefoneAnterior) {
		this.telefoneAnterior = telefoneAnterior;
	}

	public String getNomeNovo() {
		return nomeNovo;
	}

	public void setNomeNovo(String nomeNovo) {
		this.nomeNovo = nomeNovo;
	}

	public String getEmailNovo() {
		return emailNovo;
	}

	public void setEmailNovo(String emailNovo) {
		this.emailNovo = emailNovo;
	}

	public String getTelefoneNovo() {
		return telefoneNovo;
	}

	public void setTelefoneNovo(String telefoneNovo) {
		this.telefoneNovo = telefoneNovo;
	}

	public String getResumoAlteracao() {
		return resumoAlteracao;
	}

	public void setResumoAlteracao(String resumoAlteracao) {
		this.resumoAlteracao = resumoAlteracao;
	}

	public LocalDateTime getDataAlteracao() {
		return dataAlteracao;
	}

	public void setDataAlteracao(LocalDateTime dataAlteracao) {
		this.dataAlteracao = dataAlteracao;
	}
}
