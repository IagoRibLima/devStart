package br.edu.fatec.devstart;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import br.edu.fatec.devstart.repository.AtividadeAgendaRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:agenda_test;DB_CLOSE_DELAY=-1")
class AgendaControllerTests {

    @Autowired
    private WebApplicationContext contexto;

    @Autowired
    private AtividadeAgendaRepository repository;

    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).build();
        repository.deleteAll();
    }

    @Test
    void deveCadastrarAtividade() throws Exception {

        mvc.perform(post("/modulos/agenda")
                .param("titulo", "Abertura")
                .param("inicio", "2026-12-10T19:00")
                .param("duracaoMinutos", "30")
                .param("responsavel", "Equipe A"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/modulos/agenda"));

        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    void deveRejeitarDuracaoZero() throws Exception {

        mvc.perform(post("/modulos/agenda")
                .param("titulo", "Abertura")
                .param("inicio", "2026-12-10T19:00")
                .param("duracaoMinutos", "0")
                .param("responsavel", "Equipe A"))
                .andExpect(status().isOk())
                .andExpect(view().name("modulos/agenda/agenda"))
                .andExpect(model().attributeHasFieldErrors(
                        "atividade", "duracaoMinutos"));

        assertThat(repository.count()).isZero();
    }

    @Test
    void deveRejeitarTituloVazio() throws Exception {

        mvc.perform(post("/modulos/agenda")
                .param("titulo", "")
                .param("inicio", "2026-12-10T19:00")
                .param("duracaoMinutos", "30")
                .param("responsavel", "Equipe A"))
                .andExpect(status().isOk())
                .andExpect(view().name("modulos/agenda/agenda"))
                .andExpect(model().attributeHasFieldErrors(
                        "atividade", "titulo"));

        assertThat(repository.count()).isZero();
    }

    @Test
    void deveListarAtividades() throws Exception {

        mvc.perform(get("/modulos/agenda"))
                .andExpect(status().isOk())
                .andExpect(view().name("modulos/agenda/agenda"))
                .andExpect(model().attributeExists("atividades"))
                .andExpect(model().attribute(
                        "mostrarFormulario", false));
    }

    @Test
    void deveAbrirFormulario() throws Exception {

        mvc.perform(get("/modulos/agenda/novo"))
                .andExpect(status().isOk())
                .andExpect(view().name("modulos/agenda/agenda"))
                .andExpect(model().attributeExists("atividade"))
                .andExpect(model().attribute(
                        "mostrarFormulario", true));
    }

    @Test
    void deveRejeitarDuracaoNegativa() throws Exception {

        mvc.perform(post("/modulos/agenda")
                .param("titulo", "Abertura")
                .param("inicio", "2026-12-10T19:00")
                .param("duracaoMinutos", "-10")
                .param("responsavel", "Equipe A"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors(
                        "atividade", "duracaoMinutos"));

        assertThat(repository.count()).isZero();
    }
}