# Katalog produk

## Setup lokal

JDK 17, Maven 3.9, Node.js 22 dan npm.

```sh
npm ci
npm run build
mvn spring-boot:run
```

App jalan di [localhost:8090](http://localhost:8090). Database H2 ada di folder `data/`.
Default `PORT=8090` dan `COOKIE_SECURE=false`. Untuk HTTPS, set `COOKIE_SECURE=true`.
Password minimal 8 karakter dan maksimal 72 byte (UTF-8).

## Test

```sh
mvn clean verify
```

Minimum line coverage 60%. Report JaCoCo ada di `target/site/jacoco/index.html`.

## Endpoint

Session pakai cookie `JSESSIONID`. POST, PUT dan DELETE perlu header `X-CSRF-TOKEN` dari `GET /api/auth/session`. Token berubah setelah login dan logout.

| Method | Path | Detail |
| --- | --- | --- |
| GET | `/api/auth/session` | Email dan `csrfToken` |
| POST | `/api/auth/register` | JSON `email` dan `password` |
| POST | `/api/auth/login` | `email` dan `password` via `application/x-www-form-urlencoded` |
| POST | `/api/auth/logout` | Logout |
| GET | `/api/products` | Filter `name`, `minPrice`, `maxPrice` dan pagination `page` |
| GET | `/api/products/{id}` | Detail produk |
| POST | `/api/products` | Tambah produk |
| PUT | `/api/products/{id}` | Edit produk |
| DELETE | `/api/products/{id}` | Hapus produk |

## Asumsi

- Tiap user punya katalog sendiri. Akses ke produk user lain dapat `404`.
- Harga dalam rupiah, boleh 0 dan maksimal 2 angka desimal. Deskripsi opsional.
- List produk diurutkan dari ID terbaru, 10 produk per halaman.
