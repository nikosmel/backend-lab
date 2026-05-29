INSERT INTO task (title, description, status, created_at) VALUES ('Setup Quarkus project',  'Bootstrap the project with REST and OpenAPI',   'DONE',        SYSTIMESTAMP);
INSERT INTO task (title, description, status, created_at) VALUES ('Connect Oracle DB',      'Configure datasource and Flyway migrations',    'IN_PROGRESS', SYSTIMESTAMP);
INSERT INTO task (title, description, status, created_at) VALUES ('Add Keycloak security',  'Protect endpoints with OIDC and JWT',           'TODO',        SYSTIMESTAMP);
INSERT INTO task (title, description, status, created_at) VALUES ('Write tests',            'Unit and integration tests with QuarkusTest',   'TODO',        SYSTIMESTAMP);
INSERT INTO task (title, description, status, created_at) VALUES ('Build native image',     'Compile to native binary with GraalVM',         'TODO',        SYSTIMESTAMP);
