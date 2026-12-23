package id.damara.katalog.auth;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/auth")
class AuthController {
    private final AccountService accounts;

    AuthController(AccountService accounts) {
        this.accounts = accounts;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    void register(@Valid @RequestBody RegisterForm req) {
        accounts.register(req);
    }

    @GetMapping("/session")
    SessionInfo session(Principal user, CsrfToken csrf) {
        return new SessionInfo(user == null ? null : user.getName(), csrf.getToken());
    }

    record SessionInfo(String email, String csrfToken) {}
}
