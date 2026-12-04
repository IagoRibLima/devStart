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
@Table(name = "solicitacao_suporte")
public class SolicitacaoSuporte {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "Informe o assunto da solicitação")
	@Size(max = 100, message = "O assunto deve ter no máximo 100 caracteres")
	@Column(name = "assunto", nullable = false, length = 100)
	private String assunto;

	@NotBlank(message = "Informe a descrição da solicitação")
	@Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres")
	@Column(name = "descricao", nullable = false, length = 1000)
	private String descricao;

	@Column(name = "resolvida", nullable = false)
	private boolean resolvida;

	@ManyToOne(optional = false)
	@JoinColumn(name = "inscricao_id", referencedColumnName = "id")
	private Inscricao participante;

	@Column(name = "data_abertura", nullable = false)
	private LocalDateTime dataAbertura;

	@Column(name = "data_resolucao")
	private LocalDateTime dataResolucao;

	@PrePersist
	protected void definirDataAbertura() {
		if (this.dataAbertura == null) {
			this.dataAbertura = LocalDateTime.now();
		}
	}

	public SolicitacaoSuporte() {
	}

	public SolicitacaoSuporte(String assunto, String descricao, Inscricao participante) {
		this.assunto = assunto;
		this.descricao = descricao;
		this.participante = participante;
		this.resolvida = false;
	}

	public void resolver() {
		this.resolvida = true;
		this.dataResolucao = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getAssunto() {
		return assunto;
	}

	public void setAssunto(String assunto) {
		this.assunto = assunto;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public boolean isResolvida() {
		return resolvida;
	}

	public void setResolvida(boolean resolvida) {
		this.resolvida = resolvida;
	}

	public Inscricao getParticipante() {
		return participante;
	}

	public void setParticipante(Inscricao participante) {
		this.participante = participante;
	}

	public LocalDateTime getDataAbertura() {
		return dataAbertura;
	}

	public void setDataAbertura(LocalDateTime dataAbertura) {
		this.dataAbertura = dataAbertura;
	}

	public LocalDateTime getDataResolucao() {
		return dataResolucao;
	}

	public void setDataResolucao(LocalDateTime dataResolucao) {
		this.dataResolucao = dataResolucao;
	}
}
