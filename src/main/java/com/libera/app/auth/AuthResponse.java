package com.libera.app.auth;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(content = Include.NON_NULL, value = Include.NON_NULL)
public class AuthResponse {
	private String id;
	private String fullname;
	private String phone;
	private String email;
	private String accessToken;
	private String role;
	private String companyId;
	// private EmpresaResponse empresa;
}
