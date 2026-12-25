drop database IF EXISTS koda_desk;
create database koda_desk;

select * from categories;
select * from support_team_members;
select * from support_teams;
select * from ticket_attachments;
select * from tickets;
select * from ticket_histories;
select * from ticket_comments;
select * from roles;
select * from user_roles;
select * from users;

UPDATE user_roles 
SET role_id = 4
where user_id = 9;


delete from tickets where id = 3;