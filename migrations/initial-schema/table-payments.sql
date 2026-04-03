create sequence payments_seq as bigint start with 1 increment by 1;

create table payments (
    id bigint primary key default nextval('payments_seq'),
    amount bigint not null,
    executor_id int not null,
    consumer_id int not null,
    task_id bigint not null,
    created_at timestamp not null default now(),
    constraint fk_payments_users_executor
    foreign key (executor_id) references users(id),
    constraint fk_payments_users_consumer
    foreign key (consumer_id) references users(id),
    constraint fk_payments_tasks
    foreign key (task_id) references tasks(id)
);