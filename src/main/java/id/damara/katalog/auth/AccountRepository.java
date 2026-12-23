package id.damara.katalog.auth;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
class AccountRepository {
    private final JdbcClient db;

    AccountRepository(JdbcClient db) {
        this.db = db;
    }

    void insert(String email, String hash) {
        db.sql("insert into accounts (email, password_hash) values (?, ?)")
                .params(email, hash).update();
    }

    Optional<String> passwordOf(String email) {
        return db.sql("select password_hash from accounts where email = ?")
                .param(email).query(String.class).optional();
    }
}
