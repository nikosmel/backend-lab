-- Sequence used by Hibernate/Panache to generate task IDs.
-- INCREMENT BY 50 matches Hibernate's default allocationSize (it pre-allocates 50 IDs per DB round-trip for performance).
CREATE SEQUENCE task_SEQ START WITH 1 INCREMENT BY 50;

CREATE TABLE task (
    id          NUMBER         DEFAULT task_SEQ.NEXTVAL PRIMARY KEY,
    title       VARCHAR2(255)  NOT NULL,
    description VARCHAR2(1000),
    status      VARCHAR2(20)   NOT NULL,
    created_at  TIMESTAMP      NOT NULL
);
