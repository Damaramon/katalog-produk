package id.damara.katalog.product;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.security.Principal;
import java.util.concurrent.Callable;

@RestController
@RequestMapping("/api/products")
class ProductController {
    private final ProductService service;

    ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping
    Callable<ProductPage> list(Principal user, @Valid @ModelAttribute ProductQuery q) {
        return () -> service.list(user.getName(), q);
    }

    @GetMapping("/{id}")
    Callable<Product> detail(Principal user, @PathVariable int id) {
        return () -> service.find(user.getName(), id);
    }

    @PostMapping
    Callable<ResponseEntity<Product>> create(Principal user, @Valid @RequestBody ProductForm req) {
        return () -> {
            Product item = service.create(user.getName(), req);
            return ResponseEntity.created(URI.create("/api/products/" + item.id())).body(item);
        };
    }

    @PutMapping("/{id}")
    Callable<Product> update(Principal user, @PathVariable int id, @Valid @RequestBody ProductForm req) {
        return () -> service.update(user.getName(), id, req);
    }

    @DeleteMapping("/{id}")
    Callable<ResponseEntity<Void>> delete(Principal user, @PathVariable int id) {
        return () -> {
            service.delete(user.getName(), id);
            return ResponseEntity.noContent().build();
        };
    }
}
