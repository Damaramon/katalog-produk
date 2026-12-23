package id.damara.katalog.product;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;

class ProductServiceTest {
    @Test
    void cachePerUserDanDibersihkanSetelahEdit() {
        var repo = mock(ProductRepository.class);
        var service = new ProductService(repo);
        var q = new ProductQuery(null, null, null, null);
        var item = new Product(1, "Buku", "", BigDecimal.TEN, new Date());
        var page = new ProductPage(List.of(item), 1, 10, 1);
        var req = new ProductForm("Buku", "", BigDecimal.ONE);

        when(repo.list("ani", q)).thenReturn(page);
        when(repo.list("adi", q)).thenReturn(new ProductPage(List.of(), 1, 10, 0));
        when(repo.find("ani", 1)).thenReturn(Optional.of(item));
        when(repo.update("ani", 1, req)).thenReturn(Optional.of(item));

        for (int i = 0; i < 2; i++) {
            service.list("ani", q);
            service.list("adi", q);
            service.find("ani", 1);
        }
        verify(repo).find("ani", 1);
        verify(repo).list("ani", q);

        service.update("ani", 1, req);
        service.list("ani", q);
        service.list("adi", q);
        service.find("ani", 1);
        verify(repo, times(2)).find("ani", 1);
        verify(repo, times(2)).list("ani", q);
        verify(repo).list("adi", q);
    }
}
