create sequence users_seq as int start with 1 increment by 1;

create table users (
    id int primary key default nextval('users_seq'),
    username varchar(255) unique not null,
    password varchar(255) not null,
    balance bigint not null default 0,
    blocked bool not null default false,
    created_at timestamp not null default now()
);