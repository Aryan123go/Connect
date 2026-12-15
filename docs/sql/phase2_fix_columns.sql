-- Run ONCE in pgAdmin / psql against database devconnectb, BEFORE starting the app for Phase 2.
-- Phase 1 created developers.bio as varchar(255); the DTO allows 2000 characters.
-- (Hibernate's ddl-auto=update never widens an existing column.)
ALTER TABLE developers ALTER COLUMN bio TYPE varchar(2000);

-- Optional: wipe test data to start a clean Postman run (keeps skills).
-- TRUNCATE project_members, projects, developer_skills, developers RESTART IDENTITY CASCADE;
