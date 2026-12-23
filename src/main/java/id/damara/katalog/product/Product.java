package id.damara.katalog.product;

import java.math.BigDecimal;
import java.util.Date;

public record Product(int id, String name, String description, BigDecimal price, Date createdAt) {}
