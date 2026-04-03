create sequence bid_seq as bigint start with 1 increment by 1;

create table bid (
    id bigint primary key default nextval('bid_seq'),
    status varchar(31) not null,
    user_id int not null,
    task_id bigint not null,
    created_at timestamp not null default now(),
    constraint fk_bid_users
    foreign key (user_id) references users(id),
    constraint fk_bid_tasks
    foreign key (task_id) references tasks(id)
);