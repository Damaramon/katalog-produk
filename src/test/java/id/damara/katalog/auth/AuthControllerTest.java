package id.damara.katalog.auth;

import org.junit.jupiter.api.Test;
import org.springframework.security.web.csrf.DefaultCsrfToken;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthControllerTest {
    private final AccountService service = mock(AccountService.class);
    private final AuthController controller = new AuthController(service);

    @Test
    void registerPakaiEmailLowercase() {
        var req = new RegisterForm(" Budi@Example.com ", "test12345");
        controller.register(req);

        verify(service).register(req);
        assertEquals("budi@example.com", req.email());
    }

    @Test
    void sessionBisaDiambilSebelumLogin() {
        var token = new DefaultCsrfToken("X-CSRF-TOKEN", "_csrf", "token");
        assertNull(controller.session(null, token).email());
        var info = controller.session(() -> "budi@example.com", token);
        assertEquals("budi@example.com", info.email());
        assertEquals("token", info.csrfToken());
    }
}
