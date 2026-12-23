package id.damara.katalog.product;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

record ProductForm(
        @NotBlank @Size(max = 120) String name,
        @Size(max = 1000) String description,
        @NotNull @PositiveOrZero @Digits(integer = 12, fraction = 2) BigDecimal price
) {
    ProductForm {
        name = name == null ? null : name.strip();
        description = description == null ? "" : description.strip();
    }
}
