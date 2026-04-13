package com.segurohogar.frontend.controller;

import com.segurohogar.frontend.client.BackendApiException;
import com.segurohogar.frontend.client.SegurohogarBackendClient;
import com.segurohogar.frontend.client.dto.EstadisticasPartesDto;
import com.segurohogar.frontend.client.dto.ParteResumenDto;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Controller
public class DashboardController {

	private final SegurohogarBackendClient backendClient;

	public DashboardController(SegurohogarBackendClient backendClient) {
		this.backendClient = backendClient;
	}

	@GetMapping("/dashboard")
	public String mostrarDashboard(Model model) {
		try {
			List<ParteResumenDto> partes = backendClient.listarPartes();
			EstadisticasPartesDto estadisticas = backendClient.obtenerEstadisticasPartes();
			model.addAttribute("stats", estadisticas);
			model.addAttribute("claims", partes);
			model.addAttribute("hasClaims", !partes.isEmpty());
			return "dashboard";
		} catch (BackendApiException ex) {
			throw new ResponseStatusException(HttpStatus.valueOf(ex.getStatusCode().value()), ex.getMessage(), ex);
		}
	}
}
