create table if not exists accounts (
    email varchar(254) primary key,
    password_hash varchar(100) not null
);
