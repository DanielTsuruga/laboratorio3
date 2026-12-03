package br.pucminas.matriculas.model;

import br.pucminas.matriculas.enums.Perfil;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "usuarios")
public abstract class Usuario {

    @Id
    private String id;

    @NotBlank
    private String nome;

    @NotBlank
    @Email
    @Indexed(unique = true)
    private String email;

    /** Hash BCrypt da senha; a senha em texto nunca é persistida. */
    @NotBlank
    private String senhaHash;

    private Perfil perfil;

    /** Valida a senha informada contra o hash armazenado. */
    public boolean autenticar(String senha) {
        throw new UnsupportedOperationException("TODO");
    }
}
