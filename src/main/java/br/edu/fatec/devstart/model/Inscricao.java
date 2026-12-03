package br.edu.fatec.devstart.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name="inscricao")
public class Inscricao {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	
	@NotBlank(message="Informe o nome completo")
	@Size(min=2, max=150)
	@Column(name="nome", nullable=false, length=150)
	private String nome;
	
	@NotBlank(message="Informe o e-mail")
	@Email(message="Informe um e-mail válido")
	@Size(max=255)
	@Column(name="email", nullable=false, length=255)
	private String email;
	
	@NotBlank(message="Selecione seu nível")
	@Column(name="nivel", nullable=false, length=30)
	private String nivel;
	
	@Column(name="aceita_certificado", nullable=false)
	private boolean aceitaCertificado;

	@Column(name = "telefone", length = 20)
	private String telefone;

	public Inscricao() {
	}
	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getNivel() {
		return nivel;
	}

	public void setNivel(String nivel) {
		this.nivel = nivel;
	}
	
	public boolean isAceitaCertificado() {
		return aceitaCertificado;
	}
	
	public void setAceitaCertificado(boolean aceitaCertificado) {
		this.aceitaCertificado = aceitaCertificado;
	}
	
	public String getTelefone() {
    	return telefone;
	}

	public void setTelefone(String telefone) {
    	this.telefone = telefone;
	}
}
