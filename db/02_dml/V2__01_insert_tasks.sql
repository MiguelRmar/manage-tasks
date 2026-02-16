-- Insert initial data into TASKS
ALTER SESSION SET CONTAINER = FREEPDB1;
ALTER SESSION SET CURRENT_SCHEMA = SYSMAN;

INSERT INTO TASKS (TITLE, DESCRIPTION, COMPLETED) VALUES ('Setup Backend Project', 'Initialize Spring Boot project with Jersey and JDBC', 1);
INSERT INTO TASKS (TITLE, DESCRIPTION, COMPLETED) VALUES ('Configure Database', 'Create DDL scripts and sequences for Oracle', 1);
INSERT INTO TASKS (TITLE, DESCRIPTION, COMPLETED) VALUES ('Implement Task API', 'Create REST endpoints for managing tasks', 0);
INSERT INTO TASKS (TITLE, DESCRIPTION, COMPLETED) VALUES ('Add Unit Tests', 'Write tests for services and controllers', 0);
INSERT INTO TASKS (TITLE, DESCRIPTION, COMPLETED) VALUES ('Setup Frontend', 'Initialize Angular project for the task manager', 0);

COMMIT;
