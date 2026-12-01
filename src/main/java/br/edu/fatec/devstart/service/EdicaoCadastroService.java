package br.edu.fatec.devstart.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.fatec.devstart.model.AuditoriaInscricao;
import br.edu.fatec.devstart.model.EdicaoCadastroForm;
import br.edu.fatec.devstart.model.Inscricao;
import br.edu.fatec.devstart.repository.AuditoriaInscricaoRepository;
import br.edu.fatec.devstart.repository.InscricaoRepository;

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

	@Transactional(readOnly = true)
	public Optional<Inscricao> buscarInscricaoPorId(Long id) {
		return inscricaoRepository.findById(id);
	}

	@Transactional(readOnly = true)
	public List<AuditoriaInscricao> listarHistoricoAuditoria(Long inscricaoId) {
		return auditoriaRepository.findByInscricaoIdOrderByDataAlteracaoDescIdDesc(inscricaoId);
	}

	@Transactional
	public Optional<AuditoriaInscricao> atualizarCadastro(Inscricao inscricao, EdicaoCadastroForm form) {
		String nomeAnterior = inscricao.getNome();
		String emailAnterior = inscricao.getEmail();
		String telefoneAnterior = normalizarTelefone(inscricao.getTelefone());

		String nomeNovo = form.getNome();
		String emailNovo = form.getEmail();
		String telefoneNovo = normalizarTelefone(form.getTelefone());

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

		if (alteracoes.isEmpty()) {
			return Optional.empty();
		}

		inscricao.setNome(nomeNovo);
		inscricao.setEmail(emailNovo);
		inscricao.setTelefone(telefoneNovo);
		Inscricao inscricaoAtualizada = inscricaoRepository.save(inscricao);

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

	private String normalizarTelefone(String telefone) {
		if (telefone == null || telefone.isBlank()) {
			return null;
		}
		return telefone.trim();
	}

	private String formatarAlteracao(String campo, String valorAnterior, String valorNovo) {
		String de = valorAnterior == null ? NAO_INFORMADO : valorAnterior;
		String para = valorNovo == null ? NAO_INFORMADO : valorNovo;
		return campo + ": '" + de + "' -> '" + para + "'";
	}

	private String truncarResumo(String resumo) {
		if (resumo.length() <= TAMANHO_MAXIMO_RESUMO) {
			return resumo;
		}
		return resumo.substring(0, TAMANHO_MAXIMO_RESUMO - 3) + "...";
	}
}
