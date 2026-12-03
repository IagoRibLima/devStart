package br.edu.fatec.devstart.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import br.edu.fatec.devstart.model.Duvida;


public interface DuvidaRepository 
    extends JpaRepository<Duvida, Long> {
}

