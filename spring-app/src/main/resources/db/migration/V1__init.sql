create table accounts (
    id bigint primary key,
    balance numeric(19, 2) not null,
    version bigint not null default 0
);

create table idempotency_keys (
    "key" varchar(128) primary key,
    created_at timestamp not null
);

insert into accounts (id, balance, version) values
    (1, 1000.00, 0),
    (2, 1000.00, 0),
    (3, 1000.00, 0),
    (4, 1000.00, 0),
    (5, 1000.00, 0),
    (6, 1000.00, 0),
    (7, 1000.00, 0),
    (8, 1000.00, 0),
    (9, 1000.00, 0),
    (10, 1000.00, 0);
