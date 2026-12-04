package br.edu.fatec.devstart.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

/**
 * Testes de unidade da entidade HistoricoPesquisa (Dupla 01 - Localizador de inscrições).
 */
class HistoricoPesquisaTest {

	@Test
	void construtorPreencheOsCampos() {
		LocalDateTime agora = LocalDateTime.of(2026, 11, 30, 10, 15);
		HistoricoPesquisa historico = new HistoricoPesquisa("maria", 3, agora);

		assertNull(historico.getId());
		assertEquals("maria", historico.getTermoBusca());
		assertEquals(3, historico.getQuantidadeResultados());
		assertEquals(agora, historico.getDataHora());
	}

	@Test
	void construtorPadraoCriaHistoricoVazio() {
		HistoricoPesquisa historico = new HistoricoPesquisa();

		assertNull(historico.getId());
		assertNull(historico.getTermoBusca());
		assertEquals(0, historico.getQuantidadeResultados());
		assertNull(historico.getDataHora());
	}
}
