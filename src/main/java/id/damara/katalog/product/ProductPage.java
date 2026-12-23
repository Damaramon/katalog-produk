package id.damara.katalog.product;

import java.util.List;

record ProductPage(List<Product> items, int page, int size, int total) {}
