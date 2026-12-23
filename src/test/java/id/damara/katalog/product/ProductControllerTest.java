package id.damara.katalog.product;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductControllerTest {
    private final ProductService service = mock(ProductService.class);
    private final ProductController controller = new ProductController(service);
    private final Principal user = () -> "ari@example.com";
    private final ProductForm req = new ProductForm("Teh", "Melati", new BigDecimal("8500"));
    private final Product item = new Product(7, req.name(), req.description(), req.price(), new Date());

    @Test
    void listPakaiFilterDariRequest() throws Exception {
        var q = new ProductQuery("teh", null, req.price(), 1);
        var page = new ProductPage(List.of(item), 1, 10, 1);
        when(service.list(user.getName(), q)).thenReturn(page);
        assertEquals(page, controller.list(user, q).call());
    }

    @Test
    void createKasihLinkDetail() throws Exception {
        when(service.create(user.getName(), req)).thenReturn(item);
        var res = controller.create(user, req).call();
        assertEquals(201, res.getStatusCode().value());
        assertEquals("/api/products/7", res.getHeaders().getLocation().toString());
        assertEquals(item, res.getBody());
    }

    @Test
    void detailDanEditPakaiAkunLogin() throws Exception {
        when(service.find(user.getName(), 7)).thenReturn(item);
        when(service.update(user.getName(), 7, req)).thenReturn(item);
        assertEquals(item, controller.detail(user, 7).call());
        assertEquals(item, controller.update(user, 7, req).call());
    }

    @Test
    void hapusTanpaResponseBody() throws Exception {
        var res = controller.delete(user, 7).call();
        verify(service).delete(user.getName(), 7);
        assertEquals(204, res.getStatusCode().value());
        assertNull(res.getBody());
    }
}
