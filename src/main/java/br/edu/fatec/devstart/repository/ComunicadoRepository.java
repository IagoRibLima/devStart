// dupla 7 - comunicados - Murilo e Sarah

package br.edu.fatec.devstart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.fatec.devstart.model.Comunicado;

// e por aqui que a gente salva e busca comunicado no banco
// estendendo o JpaRepository ja vem pronto save, findById, findAll, count, deleteAll...
// <Comunicado, Long> = a entidade e o tipo do id dela
public interface ComunicadoRepository
	extends JpaRepository<Comunicado, Long> {

	// o spring monta o SQL sozinho pelo nome do metodo:
	// findBy AtivoTrue - WHERE ativo = true
	// OrderBy DataCriacao Desc - mais novo primeiro
	// IdDesc - se a data empatar, desempata pelo id
	// usado na lista publica, por isso desativado nunca aparece la
	List<Comunicado> findByAtivoTrueOrderByDataCriacaoDescIdDesc();

	// mesma coisa mas sem filtrar o ativo, traz todos
	// usado na tela de gerenciar
	List<Comunicado> findAllByOrderByDataCriacaoDescIdDesc();
}