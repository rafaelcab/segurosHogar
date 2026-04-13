package com.segurohogar.backend.service.strategy;

import com.segurohogar.backend.models.FormFieldDefinition;
import com.segurohogar.backend.models.GravedadIncidente;
import com.segurohogar.backend.models.NivelUrgenciaIncidente;
import com.segurohogar.backend.models.PhotoRequirement;
import com.segurohogar.backend.models.TipoIncidente;

import java.util.List;
import java.util.Map;

public interface TipoIncidenteStrategy {

	TipoIncidente getTipo();

	List<FormFieldDefinition> getSpecificFields();

	List<PhotoRequirement> getPhotoRequirements();

	void validateSpecificAnswers(Map<String, String> answers, Map<String, String> errors);

	String resolveUbicacionEnPropiedad(Map<String, String> answers, String elementoDanado);

	GravedadIncidente resolveGravedadEstimada(Map<String, String> answers);

	NivelUrgenciaIncidente resolveNivelUrgencia(Map<String, String> answers);
}
