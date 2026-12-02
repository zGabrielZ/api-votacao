create table TB_ROLE (
    ID bigserial primary key,
    ID_EXTERNAL_UUID uuid not null default gen_random_uuid(),
    DESCRIPTION varchar(100) not null,
    AUTHORITY varchar(50) not null,
    constraint tb_role_external_uuid_unique unique (ID_EXTERNAL_UUID),
    constraint tb_role_authority_unique unique (AUTHORITY),
    constraint ck_tb_role_authority check (AUTHORITY in ('ROLE_ADMIN', 'ROLE_ASSOCIATE', 'ROLE_MODERATOR'))
);

create table TB_ASSOCIATE_ROLE (
    ASSOCIATE_ID bigint not null,
    ROLE_ID bigint not null,
    constraint pk_tb_associate_role primary key (ASSOCIATE_ID, ROLE_ID),
    constraint fk_tb_associate_role_associate foreign key (ASSOCIATE_ID)
        references TB_ASSOCIATE (ID) on delete cascade,
    constraint fk_tb_associate_role_role foreign key (ROLE_ID)
        references TB_ROLE (ID)
);
