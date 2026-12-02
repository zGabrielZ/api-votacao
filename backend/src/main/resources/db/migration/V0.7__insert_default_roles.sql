insert into TB_ROLE (DESCRIPTION, AUTHORITY)
values
    ('Administrator', 'ROLE_ADMIN'),
    ('Associate', 'ROLE_ASSOCIATE'),
    ('Moderator', 'ROLE_MODERATOR');

insert into TB_ASSOCIATE_ROLE (ASSOCIATE_ID, ROLE_ID)
select a.ID, r.ID
from TB_ASSOCIATE a
cross join TB_ROLE r
where r.AUTHORITY = 'ROLE_ASSOCIATE';
