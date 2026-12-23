package id.damara.katalog.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Locale;

record RegisterForm(
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 8, max = 72) String password
) {
    RegisterForm {
        if (email != null) {
            email = email.strip().toLowerCase(Locale.ROOT);
        }
    }
}
