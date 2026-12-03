package br.edu.fatec.devstart.model;

import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "atividade_agenda")
public class AtividadeAgenda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe o título da atividade.")
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String titulo;

    @NotNull(message = "Informe a data e o horário.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @Column(nullable = false)
    private LocalDateTime inicio;

    @NotNull(message = "Informe a duração.")
    @Positive(message = "A duração deve ser maior que zero.")
    @Column(name = "duracao_minutos", nullable = false)
    private Integer duracaoMinutos;

    @NotBlank(message = "Informe o responsável.")
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String responsavel;

    public AtividadeAgenda() {
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public void setInicio(LocalDateTime inicio) {
        this.inicio = inicio;
    }

    public Integer getDuracaoMinutos() {
        return duracaoMinutos;
    }

    public void setDuracaoMinutos(Integer duracaoMinutos) {
        this.duracaoMinutos = duracaoMinutos;
    }

    public String getResponsavel() {
        return responsavel;
    }

    public void setResponsavel(String responsavel) {
        this.responsavel = responsavel;
    }
}
