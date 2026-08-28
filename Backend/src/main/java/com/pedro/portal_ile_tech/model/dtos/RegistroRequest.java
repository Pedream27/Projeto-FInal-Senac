package com.pedro.portal_ile_tech.model.dtos;

 
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
 
public record RegistroRequest(
        @NotBlank String nome,
        @NotBlank String nomeSocial,
        @NotBlank @Email String email,
        String numero,
        @NotBlank @Size(min = 8, message = "A senha deve ter ao menos 8 caracteres") String senha
) {
}
