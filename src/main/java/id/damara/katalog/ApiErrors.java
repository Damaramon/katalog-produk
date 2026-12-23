package id.damara.katalog;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
class ApiErrors {
    private static final Logger log = LogManager.getLogger(ApiErrors.class);

    @ExceptionHandler(BindException.class)
    ResponseEntity<?> invalid(BindException ex) {
        var fields = new LinkedHashMap<String, String>();
        for (var err : ex.getFieldErrors()) {
            var msg = err.getDefaultMessage();
            if (err.isBindingFailure()) {
                msg = switch (err.getField()) {
                    case "minPrice" -> "Harga minimum harus berupa angka.";
                    case "maxPrice" -> "Harga maksimum harus berupa angka.";
                    case "page" -> "Nomor halaman harus berupa bilangan bulat.";
                    default -> "Format input salah.";
                };
            }
            fields.putIfAbsent(err.getField(), msg);
        }
        return ResponseEntity.badRequest().body(Map.of("message", "Cek kembali inputnya", "fields", fields));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<?> badRequest() {
        return ResponseEntity.badRequest().body(Map.of("message", "Format request salah"));
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<?> expected(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode()).body(Map.of("message", ex.getReason()));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<?> unexpected(Exception ex) {
        if (ex instanceof ErrorResponse err) {
            return ResponseEntity.status(err.getStatusCode()).headers(err.getHeaders())
                    .body(Map.of("message", "Request tidak bisa diproses"));
        }
        log.error("Gagal memproses request", ex);
        return ResponseEntity.internalServerError().body(Map.of("message", "Terjadi kesalahan di server"));
    }
}
