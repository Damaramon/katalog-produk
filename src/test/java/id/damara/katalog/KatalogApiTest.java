package id.damara.katalog;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:katalog;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class KatalogApiTest {
    private static final String PRODUCTS = "/api/products";
    private static final String KOPI = """
            {"name":" Kopi Susu ", "description":"250 ml", "price":17500.50}
            """;

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private MockHttpSession session = new MockHttpSession();

    private void daftar(String email) throws Exception {
        String body = json.createObjectNode().put("email", email).put("password", "test12345").toString();
        mvc.perform(post("/api/auth/register").with(csrf()).contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        session = new MockHttpSession();
        mvc.perform(post("/api/auth/login").session(session).with(csrf())
                        .param("email", email).param("password", "test12345"))
                .andExpect(status().isNoContent());
    }

    private JsonNode call(MockHttpServletRequestBuilder req, int code) throws Exception {
        var result = mvc.perform(req.session(session).with(csrf()).contentType(APPLICATION_JSON)).andReturn();
        if (result.getRequest().isAsyncStarted()) {
            result = mvc.perform(asyncDispatch(result)).andReturn();
        }
        var res = result.getResponse();
        String body = res.getContentAsString();
        assertEquals(code, res.getStatus(), body);
        return json.readTree(body);
    }

    @Test
    void faviconTanpaLogin() throws Exception {
        mvc.perform(get("/icon.svg"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("image/svg+xml"));
    }

    @Test
    void loginSessionDanLogout() throws Exception {
        mvc.perform(get(PRODUCTS)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/register").contentType(APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        daftar("Tes@example.com");
        mvc.perform(get("/api/auth/session").session(session))
                .andExpect(jsonPath("$.email").value("tes@example.com"))
                .andExpect(jsonPath("$.csrfToken").isNotEmpty())
                .andExpect(jsonPath("$.password").doesNotExist());
        mvc.perform(post("/api/auth/logout").with(csrf()).session(session))
                .andExpect(status().isNoContent());
        assertTrue(session.isInvalid());
    }

    @Test
    void cekEmailDuplikatDanPasswordSalah() throws Exception {
        daftar("duplikat@example.com");
        call(post("/api/auth/register")
                .content("{\"email\":\"DUPLIKAT@example.com\",\"password\":\"test12345\"}"), 409);
        mvc.perform(post("/api/auth/login").with(csrf())
                        .param("email", "duplikat@example.com").param("password", "salah"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validasiRegister() throws Exception {
        var res = call(post("/api/auth/register").content("{\"email\":\"x\",\"password\":\"123\"}"), 400);
        assertEquals("Format email salah.", res.at("/fields/email").asText());
        assertEquals("Password minimal 8 karakter dan maksimal 72 byte.", res.at("/fields/password").asText());
        var panjang = "é".repeat(40);
        call(post("/api/auth/register").content("{\"email\":\"a@example.com\",\"password\":\"" + panjang + "\"}"), 400);
    }

    @Test
    void tambahEditHapusDanCekCache() throws Exception {
        daftar("toko@example.com");
        assertEquals(0, call(get(PRODUCTS), 200).get("total").asInt());
        var item = call(post(PRODUCTS).content(KOPI), 201);
        var url = PRODUCTS + "/" + item.get("id").asInt();
        assertEquals("Kopi Susu", item.get("name").asText());
        assertTrue(item.hasNonNull("createdAt"));
        assertEquals(item, call(get(url), 200));
        assertEquals(1, call(get(PRODUCTS), 200).get("total").asInt());

        var baru = call(put(url).content("{\"name\":\"Kopi Hitam\",\"price\":12000}"), 200);
        assertEquals(item.get("createdAt"), baru.get("createdAt"));
        assertEquals(baru, call(get(url), 200));
        assertEquals(baru, call(get(PRODUCTS), 200).at("/items/0"));

        call(delete(url), 204);
        call(get(url), 404);
        call(delete(url), 404);
        assertEquals(0, call(get(PRODUCTS), 200).get("total").asInt());
    }

    @Test
    void produkAkunLainTidakBisaDiakses() throws Exception {
        daftar("satu@example.com");
        var item = call(post(PRODUCTS).content(KOPI), 201);
        var url = PRODUCTS + "/" + item.get("id").asInt();
        call(get(url), 200);
        call(get(PRODUCTS), 200);

        daftar("dua@example.com");
        assertEquals(0, call(get(PRODUCTS), 200).get("total").asInt());
        call(get(url), 404);
        call(put(url).content(KOPI), 404);
        call(delete(url), 404);
    }

    @Test
    void filterHargaInklusifDanNamaLiteral() throws Exception {
        daftar("cari@example.com");
        call(post(PRODUCTS).content(KOPI), 201);
        call(post(PRODUCTS).content("{\"name\":\"Kopi 100%_Arabika\",\"price\":9000}"), 201);
        call(post(PRODUCTS).content("{\"name\":\"Teh\",\"price\":9000}"), 201);
        var res = call(get(PRODUCTS).param("name", "kOPi").param("minPrice", "9000")
                .param("maxPrice", "17500.50"), 200);
        assertEquals(2, res.get("total").asInt());
        assertEquals(1, call(get(PRODUCTS).param("name", "%_"), 200).get("total").asInt());
        assertEquals(2, call(get(PRODUCTS).param("maxPrice", "9000"), 200).get("total").asInt());
        assertEquals(1, call(get(PRODUCTS).param("minPrice", "9001"), 200).get("total").asInt());
    }

    @Test
    void validasiInputProduk() throws Exception {
        daftar("input@example.com");
        var res = call(post(PRODUCTS).content("{\"name\":\" \",\"price\":-10}"), 400);
        assertEquals("Nama produk wajib diisi.", res.at("/fields/name").asText());
        assertEquals("Harga tidak boleh negatif.", res.at("/fields/price").asText());
        var harga = call(post(PRODUCTS).content("{\"name\":\"Teh\",\"price\":1.123}"), 400);
        assertEquals("Harga maksimal 12 digit sebelum koma dan 2 angka desimal.", harga.at("/fields/price").asText());
        call(post(PRODUCTS).content("{\"id\":5,\"name\":\"Teh\",\"price\":5}"), 400);
        call(get(PRODUCTS + "/abc"), 400);
        call(get(PRODUCTS).param("page", "0"), 400);
        call(get(PRODUCTS).param("minPrice", "5").param("maxPrice", "2"), 400);
    }

    @Test
    void formatFilterSalah() throws Exception {
        daftar("filter@example.com");
        var res = call(get(PRODUCTS).param("minPrice", "abc").param("maxPrice", "xyz").param("page", "1.5"), 400);
        assertEquals("Harga minimum harus berupa angka.", res.at("/fields/minPrice").asText());
        assertEquals("Harga maksimum harus berupa angka.", res.at("/fields/maxPrice").asText());
        assertEquals("Nomor halaman harus berupa bilangan bulat.", res.at("/fields/page").asText());
    }

    @Test
    void halamanKeduaUrutDariIdTerbaru() throws Exception {
        daftar("halaman@example.com");
        var pertama = call(post(PRODUCTS).content(KOPI), 201);
        for (int i = 0; i < 10; i++) {
            call(post(PRODUCTS).content(KOPI), 201);
        }
        var res = call(get(PRODUCTS).param("page", "2"), 200);
        assertEquals(11, res.get("total").asInt());
        assertEquals(1, res.get("items").size());
        assertEquals(pertama, res.at("/items/0"));
    }
}
