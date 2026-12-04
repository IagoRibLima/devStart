package br.edu.fatec.devstart.controller;

import java.nio.charset.StandardCharsets;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import br.edu.fatec.devstart.service.RelatorioInscricaoService;

@Controller
@RequestMapping("/modulos/relatorios")
public class RelatorioInscricaoController {

	private static final MediaType CSV_UTF8 = new MediaType("text", "csv", StandardCharsets.UTF_8);

	private final RelatorioInscricaoService service;

	public RelatorioInscricaoController(RelatorioInscricaoService service) {
		this.service = service;
	}

	@GetMapping({"", "/"})
	public String exibir(
			@RequestParam(name = "nivel", defaultValue = "") String nivel,
			@RequestParam(name = "certificado", defaultValue = "") String certificado,
			Model model) {
		model.addAttribute("nivel", nivel);
		model.addAttribute("certificado", certificado);
		model.addAttribute("inscricoes", service.filtrar(nivel, certificado));
		model.addAttribute("historico", service.ultimasExportacoes());
		return "modulos/relatorios/index";
	}

	@GetMapping("/csv")
	public ResponseEntity<byte[]> exportarCsv(
			@RequestParam(name = "nivel", defaultValue = "") String nivel,
			@RequestParam(name = "certificado", defaultValue = "") String certificado) {
		byte[] arquivo = service.exportar(nivel, certificado);

		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION,
						ContentDisposition.attachment().filename("inscricoes.csv").build().toString())
				.contentType(CSV_UTF8)
				.body(arquivo);
	}
}