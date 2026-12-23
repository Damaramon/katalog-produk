package id.damara.katalog.product;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

record ProductQuery(
        @Size(max = 120, message = "Nama produk maksimal 120 karakter.") String name,
        @PositiveOrZero(message = "Harga minimum tidak boleh negatif.")
        @Digits(integer = 12, fraction = 2, message = ProductForm.FORMAT_HARGA) BigDecimal minPrice,
        @PositiveOrZero(message = "Harga maksimum tidak boleh negatif.")
        @Digits(integer = 12, fraction = 2, message = ProductForm.FORMAT_HARGA) BigDecimal maxPrice,
        @Min(value = 1, message = "Halaman dimulai dari 1.")
        @Max(value = 1000000, message = "Nomor halaman terlalu besar.") Integer page
) {
    ProductQuery {
        name = name == null ? "" : name.strip();
        page = page == null ? 1 : page;
    }

    boolean firstPage() {
        return page == 1 && name.isEmpty() && minPrice == null && maxPrice == null;
    }
}
