create table if not exists accounts (
    email varchar(254) primary key,
    password_hash varchar(100) not null
);

create table if not exists products (
    id integer generated always as identity primary key,
    owner_email varchar(254) not null references accounts(email),
    name varchar(120) not null,
    description varchar(1000) not null default '',
    price decimal(14, 2) not null check (price >= 0),
    created_at timestamp with time zone default current_timestamp not null
);

create index if not exists idx_products_owner_id on products (owner_email, id);
create index if not exists idx_products_owner_price on products (owner_email, price);
