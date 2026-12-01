package br.edu.fatec.devstart.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.fatec.devstart.model.AuditoriaInscricao;
import br.edu.fatec.devstart.model.EdicaoCadastroForm;
import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.repository.AuditoriaInscricaoRepository;
import br.edu.fatec.devstart.repository.InscricaoRepository;

/**
 * Camada de regras de negócio para edição cadastral e geração de auditoria.
 */
@Service
public class EdicaoCadastroService {

	private static final int TAMANHO_MAXIMO_RESUMO = 500;
	private static final String NAO_INFORMADO = "Não informado";

	private final InscricaoRepository inscricaoRepository;
	private final AuditoriaInscricaoRepository auditoriaRepository;

	public EdicaoCadastroService(
			InscricaoRepository inscricaoRepository,
			AuditoriaInscricaoRepository auditoriaRepository) {
		this.inscricaoRepository = inscricaoRepository;
		this.auditoriaRepository = auditoriaRepository;
	}

	// Lista todas as inscrições em ordem crescente de ID para a tela inicial do módulo
	@Transactional(readOnly = true)
	public List<Inscricao> listarInscricoes() {
		return inscricaoRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
	}

	// Localiza o participante pelo ID
	@Transactional(readOnly = true)
	public Optional<Inscricao> buscarInscricaoPorId(Long id) {
		return inscricaoRepository.findById(id);
	}

	// Retorna todo o histórico de auditoria do participante
	@Transactional(readOnly = true)
	public List<AuditoriaInscricao> listarHistoricoAuditoria(Long inscricaoId) {
		return auditoriaRepository.findByInscricaoIdOrderByDataAlteracaoDescIdDesc(inscricaoId);
	}

	/**
	 * Compara os dados atuais com os enviados no formulário.
	 * Se houver mudança, atualiza a inscrição e grava o registro de auditoria na mesma transação.
	 */
	@Transactional
	public Optional<AuditoriaInscricao> atualizarCadastro(Inscricao inscricao, EdicaoCadastroForm form) {
		String nomeAnterior = inscricao.getNome();
		String emailAnterior = inscricao.getEmail();
		String telefoneAnterior = normalizarTelefone(inscricao.getTelefone());

		String nomeNovo = form.getNome();
		String emailNovo = form.getEmail();
		String telefoneNovo = normalizarTelefone(form.getTelefone());

		// Monta a lista apenas com os campos que realmente mudaram
		List<String> alteracoes = new ArrayList<>();
		if (!Objects.equals(nomeAnterior, nomeNovo)) {
			alteracoes.add(formatarAlteracao("Nome", nomeAnterior, nomeNovo));
		}
		if (!Objects.equals(emailAnterior, emailNovo)) {
			alteracoes.add(formatarAlteracao("E-mail", emailAnterior, emailNovo));
		}
		if (!Objects.equals(telefoneAnterior, telefoneNovo)) {
			alteracoes.add(formatarAlteracao("Telefone", telefoneAnterior, telefoneNovo));
		}

		// Se nenhum campo foi alterado, não grava uma auditoria desnecessária
		if (alteracoes.isEmpty()) {
			return Optional.empty();
		}

		// Atualiza somente os campos editáveis do participante
		inscricao.setNome(nomeNovo);
		inscricao.setEmail(emailNovo);
		inscricao.setTelefone(telefoneNovo);
		Inscricao inscricaoAtualizada = inscricaoRepository.save(inscricao);

		// Cria e salva o registro de auditoria com a versão anterior e o resumo
		AuditoriaInscricao auditoria = new AuditoriaInscricao();
		auditoria.setInscricao(inscricaoAtualizada);
		auditoria.setNomeAnterior(nomeAnterior);
		auditoria.setEmailAnterior(emailAnterior);
		auditoria.setTelefoneAnterior(telefoneAnterior);
		auditoria.setNomeNovo(nomeNovo);
		auditoria.setEmailNovo(emailNovo);
		auditoria.setTelefoneNovo(telefoneNovo);
		auditoria.setResumoAlteracao(truncarResumo(String.join(" | ", alteracoes)));
		auditoria.setDataAlteracao(LocalDateTime.now());

		return Optional.of(auditoriaRepository.save(auditoria));
	}

	// Trata telefone vazio/em branco como null para evitar diferenças falsas
	private String normalizarTelefone(String telefone) {
		if (telefone == null || telefone.isBlank()) {
			return null;
		}
		return telefone.trim();
	}

	// Formata cada mudança no padrão "Campo: 'valor antigo' -> 'valor novo'"
	private String formatarAlteracao(String campo, String valorAnterior, String valorNovo) {
		String de = valorAnterior == null ? NAO_INFORMADO : valorAnterior;
		String para = valorNovo == null ? NAO_INFORMADO : valorNovo;
		return campo + ": '" + de + "' -> '" + para + "'";
	}

	// Garante que o texto do resumo não ultrapasse o limite da coluna no banco
	private String truncarResumo(String resumo) {
		if (resumo.length() <= TAMANHO_MAXIMO_RESUMO) {
			return resumo;
		}
		return resumo.substring(0, TAMANHO_MAXIMO_RESUMO - 3) + "...";
	}
}
