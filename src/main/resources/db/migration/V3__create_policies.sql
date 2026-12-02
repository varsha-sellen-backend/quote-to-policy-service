create sequence policy_number_seq start with 1 increment by 1;

create table policies (
    policy_number  varchar(20)    primary key,
    quote_id       uuid           not null unique references quotes (id),
    premium        numeric(12, 2) not null,
    currency       varchar(3)     not null,
    start_date     date           not null,
    end_date       date           not null,
    issued_at      timestamptz    not null
);
