package id.damara.katalog.product;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

@Repository
class ProductRepository {
    private static final int SIZE = 10;
    private static final String COLUMNS = "id, name, description, price, created_at";
    private static final RowMapper<Product> mapper = (rs, i) -> new Product(
            rs.getInt("id"), rs.getString("name"), rs.getString("description"),
            rs.getBigDecimal("price"), new Date(rs.getTimestamp("created_at").getTime()));

    private final JdbcClient db;

    ProductRepository(JdbcClient db) {
        this.db = db;
    }

    @Transactional(readOnly = true)
    ProductPage list(String owner, ProductQuery q) {
        var params = new HashMap<String, Object>();
        params.put("owner", owner);
        String where = " from products where owner_email = :owner";
        if (!q.name().isBlank()) {
            String nama = q.name().replace("!", "!!").replace("%", "!%").replace("_", "!_");
            where += " and lower(name) like lower(:nama) escape '!'";
            params.put("nama", "%" + nama + "%");
        }
        if (q.minPrice() != null) {
            where += " and price >= :min";
            params.put("min", q.minPrice());
        }
        if (q.maxPrice() != null) {
            where += " and price <= :max";
            params.put("max", q.maxPrice());
        }

        int total = db.sql("select count(*)" + where).params(params).query(Integer.class).single();
        int skip = (q.page() - 1) * SIZE;
        var hasil = db.sql("select " + COLUMNS + where + " order by id desc limit :size offset :skip")
                .params(params).param("size", SIZE).param("skip", skip)
                .query(mapper).list();
        return new ProductPage(List.copyOf(hasil), q.page(), SIZE, total);
    }

    Optional<Product> find(String owner, int id) {
        return db.sql("select " + COLUMNS + " from products where owner_email = ? and id = ?")
                .params(owner, id).query(mapper).optional();
    }

    @Transactional
    Product insert(String owner, ProductForm req) {
        var key = new GeneratedKeyHolder();
        db.sql("insert into products (owner_email, name, description, price) values (?, ?, ?, ?)")
                .params(owner, req.name(), req.description(), req.price())
                .update(key, "id");
        return find(owner, key.getKey().intValue()).orElseThrow();
    }

    @Transactional
    Optional<Product> update(String owner, int id, ProductForm req) {
        int n = db.sql("update products set name = ?, description = ?, price = ? where owner_email = ? and id = ?")
                .params(req.name(), req.description(), req.price(), owner, id).update();
        return n == 0 ? Optional.empty() : find(owner, id);
    }

    boolean delete(String owner, int id) {
        return db.sql("delete from products where owner_email = ? and id = ?")
                .params(owner, id).update() == 1;
    }
}
