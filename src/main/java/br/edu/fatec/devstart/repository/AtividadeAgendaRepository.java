package br.edu.fatec.devstart.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import br.edu.fatec.devstart.model.AtividadeAgenda;

public interface AtividadeAgendaRepository
        extends JpaRepository<AtividadeAgenda, Long> {

    List<AtividadeAgenda> findAllByOrderByInicioAscIdAsc();

}