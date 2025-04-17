package com.libera.app.service.requests.comment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CommentRequest {
    @NotNull(message = "É necessário informar alguma nota")
    @NotEmpty(message = "É necessário informar alguma nota")
    @NotBlank(message = "É necessário informar alguma nota")
    private String comment;
    @NotNull(message = "Emissor não informado")
    private CommentSender sender;
}
