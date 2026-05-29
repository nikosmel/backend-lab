Guide the user through creating and running a new Flyway migration for the backend-lab project.

Steps to follow:
1. Check what the latest migration version is by looking at files in quarkus-lab/src/main/resources/db/migration/
2. Tell the user the next version number to use (e.g. if V2 exists, next is V3)
3. Ask what the migration should do if not specified in the argument
4. Create the new SQL migration file with the correct name format: V{N}__{description}.sql
5. Remind the user to run it manually in DBeaver (Flyway auto-run is disabled)
6. Remind the user that if Hibernate validation is set, the schema must match the entities after the migration runs

Always use Oracle-compatible SQL syntax (VARCHAR2, NUMBER, TIMESTAMP, SEQUENCE, etc).
