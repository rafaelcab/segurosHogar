package com.segurohogar.frontend.client.dto;

import java.util.List;

public record EstadisticasPartesDto(
	long total,
	long activos,
	long resueltos,
	long enEspera,
	List<ConteoEstadoResolucionDto> resolutionCounts
) {
}
