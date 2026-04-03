create table users_roles (
    user_id int,
    role varchar(31),
    primary key (user_id, role),
    constraint fk_users_roles_users
    foreign key (user_id) references users(id)
);