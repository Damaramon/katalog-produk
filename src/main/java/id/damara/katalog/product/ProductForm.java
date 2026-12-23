package id.damara.katalog.product;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

record ProductForm(
        @NotBlank(message = "Nama produk wajib diisi.")
        @Size(max = 120, message = "Nama produk maksimal 120 karakter.") String name,
        @Size(max = 1000, message = "Deskripsi maksimal 1000 karakter.") String description,
        @NotNull(message = "Harga wajib diisi.")
        @PositiveOrZero(message = "Harga tidak boleh negatif.")
        @Digits(integer = 12, fraction = 2, message = FORMAT_HARGA) BigDecimal price
) {
    static final String FORMAT_HARGA = "Harga maksimal {integer} digit sebelum koma dan {fraction} angka desimal.";

    ProductForm {
        name = name == null ? null : name.strip();
        description = description == null ? "" : description.strip();
    }
}
