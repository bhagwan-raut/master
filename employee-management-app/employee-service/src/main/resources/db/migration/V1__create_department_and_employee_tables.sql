-- V1: initial schema for employee-service (employee_db).
-- Never edit a migration that has already run; add a new V2, V3, ... file instead.

CREATE TABLE department (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    name             VARCHAR(100) NOT NULL,
    description      VARCHAR(500),
    location         VARCHAR(100),
    -- Head of department. Plain id (no FK) to avoid a circular FK with employee.
    head_employee_id BIGINT,
    created_at       DATETIME(6)  NOT NULL,
    updated_at       DATETIME(6)  NOT NULL,
    CONSTRAINT pk_department PRIMARY KEY (id),
    CONSTRAINT uk_department_name UNIQUE (name)
);

CREATE TABLE employee (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    employee_code   VARCHAR(20),
    first_name      VARCHAR(50)   NOT NULL,
    last_name       VARCHAR(50)   NOT NULL,
    email           VARCHAR(100)  NOT NULL,
    phone           VARCHAR(20),
    date_of_birth   DATE,
    gender          VARCHAR(10)   NOT NULL,
    date_of_joining DATE          NOT NULL,
    salary          DECIMAL(12,2) NOT NULL,
    designation     VARCHAR(100)  NOT NULL,
    status          VARCHAR(20)   NOT NULL,
    address         VARCHAR(255),
    department_id   BIGINT        NOT NULL,
    manager_id      BIGINT,
    -- Soft delete: rows are never removed, only flagged.
    deleted         BOOLEAN       NOT NULL DEFAULT FALSE,
    created_at      DATETIME(6)   NOT NULL,
    updated_at      DATETIME(6)   NOT NULL,
    CONSTRAINT pk_employee PRIMARY KEY (id),
    CONSTRAINT uk_employee_code UNIQUE (employee_code),
    CONSTRAINT uk_employee_email UNIQUE (email),
    -- Foreign keys are fine INSIDE one service's database.
    -- Across services we only store ids (e.g. leave_db stores employee_id, no FK).
    CONSTRAINT fk_employee_department FOREIGN KEY (department_id) REFERENCES department (id),
    CONSTRAINT fk_employee_manager FOREIGN KEY (manager_id) REFERENCES employee (id)
);

-- Indexes for the most common filters.
CREATE INDEX idx_employee_status ON employee (status);
CREATE INDEX idx_employee_deleted ON employee (deleted);
CREATE INDEX idx_employee_date_of_joining ON employee (date_of_joining);
