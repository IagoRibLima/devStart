// dupla 7 - comunicados - Murilo e Sarah

package br.edu.fatec.devstart.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// essa classe representa a tabela comunicado que a gente criou na V9
// cada objeto Comunicado e uma linha da tabela
@Entity
@Table(name = "comunicado")
public class Comunicado {

	// o id e gerado pelo proprio banco (1, 2, 3...)
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// @NotBlank nao deixa salvar titulo vazio nem so com espaco
	// a message e o texto que aparece em vermelho no formulario
	@NotBlank(message = "Informe o título do comunicado")
	@Size(max = 150, message = "O título deve ter no máximo 150 caracteres")
	@Column(name = "titulo", nullable = false, length = 150)
	private String titulo;

	@NotBlank(message = "Escreva a mensagem do comunicado")
	@Size(max = 2000, message = "A mensagem deve ter no máximo 2000 caracteres")
	@Column(name = "mensagem", nullable = false, length = 2000)
	private String mensagem;

	// true = aparece na lista publica, false = desativado
	// comeca true pro checkbox "publicar agora" ja vir marcado
	@Column(name = "ativo", nullable = false)
	private boolean ativo = true;

	// no java fica dataCriacao, no banco a coluna e data_criacao
	@Column(name = "data_criacao", nullable = false)
	private LocalDateTime dataCriacao;

	// construtor vazio, o JPA precisa dele pra montar o objeto
	public Comunicado() {
	}

	// o @PrePersist roda sozinho antes de salvar pela primeira vez
	// ai a data e preenchida com a hora atual
	// o if e pra nao sobrescrever se a data ja vier preenchida (usamos isso nos testes)
	@PrePersist
	void preencherDataCriacao() {
		if (this.dataCriacao == null) {
			this.dataCriacao = LocalDateTime.now();
		}
	}

	// getters e setters
	// o spring usa os set pra preencher com o que veio do formulario
	// e o thymeleaf usa os get pra mostrar na tela

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getMensagem() {
		return mensagem;
	}

	public void setMensagem(String mensagem) {
		this.mensagem = mensagem;
	}

	// boolean usa "is" no lugar de "get"
	public boolean isAtivo() {
		return ativo;
	}

	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
	}

	public LocalDateTime getDataCriacao() {
		return dataCriacao;
	}

	public void setDataCriacao(LocalDateTime dataCriacao) {
		this.dataCriacao = dataCriacao;
	}
}