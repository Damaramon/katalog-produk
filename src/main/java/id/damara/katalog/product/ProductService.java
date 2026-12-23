package id.damara.katalog.product;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;

@Service
class ProductService {
    private static final Logger log = LogManager.getLogger(ProductService.class);
    private final ProductRepository repo;
    private final Cache<String, ProductPage> pages = Caffeine.newBuilder()
            .maximumSize(500).expireAfterWrite(Duration.ofMinutes(1)).build();
    private final Cache<Key, Product> details = Caffeine.newBuilder()
            .maximumSize(2000).expireAfterWrite(Duration.ofMinutes(1)).build();

    private record Key(String owner, int id) {}

    ProductService(ProductRepository repo) {
        this.repo = repo;
    }

    ProductPage list(String owner, ProductQuery q) {
        if (q.minPrice() != null && q.maxPrice() != null && q.minPrice().compareTo(q.maxPrice()) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Harga minimum melebihi maksimum");
        }
        if (q.firstPage()) {
            return pages.get(owner, email -> repo.list(email, q));
        }
        return repo.list(owner, q);
    }

    Product find(String owner, int id) {
        return details.get(new Key(owner, id), k -> repo.find(owner, id).orElseThrow(this::notFound));
    }

    Product create(String owner, ProductForm req) {
        Product produk = repo.insert(owner, req);
        pages.invalidate(owner);
        log.info("Tambah produk id={}", produk.id());
        return produk;
    }

    Product update(String owner, int id, ProductForm req) {
        Product produk = repo.update(owner, id, req).orElseThrow(this::notFound);
        hapusCache(owner, id);
        log.info("Update produk id={}", id);
        return produk;
    }

    void delete(String owner, int id) {
        if (!repo.delete(owner, id)) {
            throw notFound();
        }
        hapusCache(owner, id);
        log.info("Hapus produk id={}", id);
    }

    private void hapusCache(String owner, int id) {
        pages.invalidate(owner);
        details.invalidate(new Key(owner, id));
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Produk tidak ditemukan");
    }
}
