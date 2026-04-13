package com.segurohogar.backend.controller.dto;

public record PhotoRequirementResponse(
	String code,
	String title,
	String subtitle,
	String description,
	String icon
) {
}
