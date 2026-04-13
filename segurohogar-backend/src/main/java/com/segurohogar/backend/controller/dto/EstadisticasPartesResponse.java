package com.segurohogar.backend.controller.dto;

import java.util.List;

public record EstadisticasPartesResponse(
	long total,
	long activos,
	long resueltos,
	long enEspera,
	List<ConteoEstadoResolucionResponse> resolutionCounts
) {
}
