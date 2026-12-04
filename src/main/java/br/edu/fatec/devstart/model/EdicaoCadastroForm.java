package br.edu.fatec.devstart.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Objeto de dados (DTO) usado no formulário de edição cadastral.
 * Expõe apenas os campos editáveis (nome, e-mail e telefone) com suas regras de validação.
 */
public class EdicaoCadastroForm {

	@NotBlank(message = "Informe o nome completo")
	@Size(min = 2, max = 150, message = "O nome deve ter entre 2 e 150 caracteres")
	private String nome;

	@NotBlank(message = "Informe o e-mail")
	@Email(
			regexp = "^$|^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
			message = "Informe um e-mail válido")
	@Size(max = 255, message = "O e-mail deve ter no máximo 255 caracteres")
	private String email;

	// Telefone é opcional; quando informado, aceita de 8 a 20 caracteres válidos
	@Size(max = 20, message = "O telefone deve ter no máximo 20 caracteres")
	@Pattern(
			regexp = "^$|^[0-9()\\s+-]{8,20}$",
			message = "Informe um telefone válido (8 a 20 caracteres: números, espaços, parênteses, + ou -)")
	private String telefone;

	public EdicaoCadastroForm() {
	}

	// Preenche o formulário a partir dos dados atuais da inscrição no banco
	public static EdicaoCadastroForm fromInscricao(Inscricao inscricao) {
		EdicaoCadastroForm form = new EdicaoCadastroForm();
		form.setNome(inscricao.getNome());
		form.setEmail(inscricao.getEmail());
		form.setTelefone(inscricao.getTelefone());
		return form;
	}

	public String getNome() {
		return nome;
	}

	// Remove espaços extras nas pontas ao receber o valor do formulário
	public void setNome(String nome) {
		this.nome = nome == null ? null : nome.trim();
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email == null ? null : email.trim();
	}

	public String getTelefone() {
		return telefone;
	}

	public void setTelefone(String telefone) {
		this.telefone = telefone == null ? null : telefone.trim();
	}
}
