
BEGIN;

CREATE TABLE laboratory (
    lab_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    room_number VARCHAR(30) NOT NULL
);

CREATE TABLE lab_table (
    table_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    table_number VARCHAR(30) NOT NULL,
    lab_id INTEGER NOT NULL,
    CONSTRAINT fk_table_laboratory
        FOREIGN KEY (lab_id) REFERENCES laboratory(lab_id)
        ON DELETE RESTRICT,
    CONSTRAINT uq_table_number_per_lab
        UNIQUE (lab_id, table_number)
);

CREATE TABLE item (
    item_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    unit VARCHAR(30) NOT NULL
);

CREATE TABLE table_requirement (
    requirement_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    lab_id INTEGER NOT NULL,
    item_id INTEGER NOT NULL,
    required_quantity INTEGER NOT NULL,
    CONSTRAINT fk_requirement_laboratory
        FOREIGN KEY (lab_id) REFERENCES laboratory(lab_id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_requirement_item
        FOREIGN KEY (item_id) REFERENCES item(item_id)
        ON DELETE RESTRICT,
    CONSTRAINT uq_requirement_lab_item
        UNIQUE (lab_id, item_id),
    CONSTRAINT chk_required_quantity
        CHECK (required_quantity > 0)
);

CREATE TABLE instructor (
    instructor_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE lab_session (
    session_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    lab_id INTEGER NOT NULL,
    instructor_id INTEGER NOT NULL,
    session_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    CONSTRAINT fk_session_laboratory
        FOREIGN KEY (lab_id) REFERENCES laboratory(lab_id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_session_instructor
        FOREIGN KEY (instructor_id) REFERENCES instructor(instructor_id)
        ON DELETE RESTRICT,
    CONSTRAINT chk_session_time
        CHECK (end_time > start_time)
);

CREATE TABLE app_user (
    user_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(10) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_user_role
        CHECK (role IN ('ADMIN', 'STAFF'))
);

CREATE UNIQUE INDEX uq_single_admin
ON app_user (role)
WHERE role = 'ADMIN';

CREATE TABLE maintenance_issue (
    issue_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    table_id INTEGER NOT NULL,
    item_id INTEGER,
    description TEXT NOT NULL,
    reported_date DATE NOT NULL DEFAULT CURRENT_DATE,
    is_resolved BOOLEAN NOT NULL DEFAULT FALSE,
    reported_by_user_id INTEGER NOT NULL,
    CONSTRAINT fk_issue_table
        FOREIGN KEY (table_id) REFERENCES lab_table(table_id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_issue_item
        FOREIGN KEY (item_id) REFERENCES item(item_id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_issue_reporter
        FOREIGN KEY (reported_by_user_id) REFERENCES app_user(user_id)
        ON DELETE RESTRICT
);

CREATE TABLE lab_staff_assignment (
    assignment_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id INTEGER NOT NULL,
    lab_id INTEGER NOT NULL,
    CONSTRAINT fk_lab_staff_assignment_user
        FOREIGN KEY (user_id) REFERENCES app_user(user_id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_lab_staff_assignment_lab
        FOREIGN KEY (lab_id) REFERENCES laboratory(lab_id)
        ON DELETE RESTRICT,
    CONSTRAINT uq_lab_staff_assignment
        UNIQUE (user_id, lab_id)
);

COMMIT;
