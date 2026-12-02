create table quotes (
    id                    uuid           primary key,
    status                varchar(20)    not null,
    driver_first_name     varchar(100)   not null,
    driver_last_name      varchar(100)   not null,
    driver_email          varchar(254)   not null,
    driver_birth_date     date           not null,
    vehicle_registration  varchar(10)    not null,
    vehicle_value         numeric(12, 2) not null,
    claims_last_5_years   integer        not null,
    premium               numeric(12, 2) not null,
    currency              varchar(3)     not null,
    created_at            timestamptz    not null,
    expires_at            timestamptz    not null
);
