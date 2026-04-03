create sequence tasks_seq as bigint start with 1 increment by 1;

create table tasks (
    id bigint primary key default nextval('tasks_seq'),
    title varchar(255) not null,
    description text not null default '',
    pay bigint not null,
    status varchar(31) not null,
    consumer_id int not null,
    created_at timestamp not null default now(),
    constraint fk_tasks_users
    foreign key (consumer_id) references users(id)
);