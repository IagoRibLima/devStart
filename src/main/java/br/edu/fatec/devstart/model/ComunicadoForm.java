// dupla 7 - comunicados - Murilo e Sarah

package br.edu.fatec.devstart.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// classe so pro formulario de novo comunicado (DTO)
// o form preenche essa classe e nao a entidade direto,
// assim ninguem consegue mandar um id ou uma data pelo formulario
// as regras de validacao ficam aqui
public class ComunicadoForm {

	// @NotBlank nao deixa salvar titulo vazio nem so com espaco
	// a message e o texto que aparece em vermelho no formulario
	@NotBlank(message = "Informe o título do comunicado")
	@Size(max = 150, message = "O título deve ter no máximo 150 caracteres")
	private String titulo;

	@NotBlank(message = "Escreva a mensagem do comunicado")
	@Size(max = 2000, message = "A mensagem deve ter no máximo 2000 caracteres")
	private String mensagem;

	// checkbox "publicar agora", ja vem marcado
	private boolean ativo = true;

	public boolean isAtivo() {
		return ativo;
	}

	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
	}

	public String getMensagem() {
		return mensagem;
	}

	public void setMensagem(String mensagem) {
		this.mensagem = mensagem;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}
}