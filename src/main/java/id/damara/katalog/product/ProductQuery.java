package id.damara.katalog.product;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

record ProductQuery(
        @Size(max = 120) String name,
        @PositiveOrZero @Digits(integer = 12, fraction = 2) BigDecimal minPrice,
        @PositiveOrZero @Digits(integer = 12, fraction = 2) BigDecimal maxPrice,
        @Min(1) @Max(1000000) Integer page
) {
    ProductQuery {
        name = name == null ? "" : name.strip();
        page = page == null ? 1 : page;
    }

    boolean firstPage() {
        return page == 1 && name.isEmpty() && minPrice == null && maxPrice == null;
    }
}
