package br.edu.fatec.devstart.model;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Dados do formulário da agenda (DTO).
 * Só tem os campos que o usuário pode preencher; o id nunca vem do formulário.
 */
public class AtividadeAgendaForm {

    @NotBlank(message = "Informe o título da atividade.")
    @Size(max = 150)
    private String titulo;

    @NotNull(message = "Informe a data e o horário.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime inicio;

    @NotNull(message = "Informe a duração.")
    @Positive(message = "A duração deve ser maior que zero.")
    private Integer duracaoMinutos;

    @NotBlank(message = "Informe o responsável.")
    @Size(max = 150)
    private String responsavel;

    // Converte o formulário em entidade para salvar no banco
    public AtividadeAgenda paraEntidade() {
        AtividadeAgenda atividade = new AtividadeAgenda();
        atividade.setTitulo(titulo);
        atividade.setInicio(inicio);
        atividade.setDuracaoMinutos(duracaoMinutos);
        atividade.setResponsavel(responsavel);
        return atividade;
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
