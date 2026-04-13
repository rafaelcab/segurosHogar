package com.segurohogar.backend.controller;

import com.segurohogar.backend.controller.dto.FormularioDefinicionResponse;
import com.segurohogar.backend.controller.dto.FormularioTipoResponse;
import com.segurohogar.backend.facade.FormularioFacade;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/formularios")
public class FormularioController {

	private final FormularioFacade formularioFacade;

	public FormularioController(FormularioFacade formularioFacade) {
		this.formularioFacade = formularioFacade;
	}

	@GetMapping("/tipos")
	public List<FormularioTipoResponse> listarTipos() {
		return formularioFacade.listarTipos();
	}

	@GetMapping("/tipos/{tipo}/definicion")
	public FormularioDefinicionResponse obtenerDefinicion(@PathVariable String tipo) {
		return formularioFacade.obtenerDefinicion(tipo);
	}
}
