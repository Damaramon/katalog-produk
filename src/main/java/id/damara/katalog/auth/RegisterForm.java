package id.damara.katalog.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Locale;

record RegisterForm(
        @NotBlank(message = "Email wajib diisi.")
        @Email(message = "Format email salah.")
        @Size(max = 254, message = "Email maksimal 254 karakter.") String email,
        @NotBlank(message = "Password wajib diisi.")
        @Size(min = 8, max = 72, message = "Password minimal 8 karakter dan maksimal 72 byte.") String password
) {
    RegisterForm {
        if (email != null) {
            email = email.strip().toLowerCase(Locale.ROOT);
        }
    }
}
