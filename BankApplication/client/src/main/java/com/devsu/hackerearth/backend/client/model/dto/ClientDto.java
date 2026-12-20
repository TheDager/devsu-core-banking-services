package com.devsu.hackerearth.backend.client.model.dto;

import javax.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClientDto {

	private Long id;

	@NotBlank(message = "El dni es obligatorio")
	private String dni;

	@NotBlank(message = "El name es obligatorio")
	private String name;

	@NotBlank(message = "El password es obligatorio")
	private String password;
	private String gender;
	private int age;
	private String address;
	private String phone;

	@JsonProperty("isActive")
	private boolean isActive;
}
