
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
BEGIN;
CREATE EXTENSION IF NOT EXISTS pgcrypto;
-- Laboratories
INSERT INTO laboratory (name, room_number)
SELECT v.name, v.room_number
FROM (VALUES
    ('Digital Systems Lab', '11B1100'),
    ('Microprocessors Lab', '11B1110'),
    ('Electronics Lab', '11B1120'),
    ('Circuits Lab', '11B1200'),
    ('Networking Lab', '11B1210'),
    ('Architecture Lab', '11B1220')
) AS v(name, room_number)
WHERE NOT EXISTS (
    SELECT 1
    FROM laboratory l
    WHERE l.name = v.name
      AND l.room_number = v.room_number
);

-- Laboratory tables
INSERT INTO lab_table (table_number, lab_id)
SELECT v.table_number, l.lab_id
FROM (VALUES
    ('DS-01', 'Digital Systems Lab', '11B1100'),
    ('DS-02', 'Digital Systems Lab', '11B1100'),
    ('DS-03', 'Digital Systems Lab', '11B1100'),

    ('MP-01', 'Microprocessors Lab', '11B1110'),
    ('MP-02', 'Microprocessors Lab', '11B1110'),
    ('MP-03', 'Microprocessors Lab', '11B1110'),

    ('EL-01', 'Electronics Lab', '11B1120'),
    ('EL-02', 'Electronics Lab', '11B1120'),
    ('EL-03', 'Electronics Lab', '11B1120'),

    ('CR-01', 'Circuits Lab', '11B1200'),
    ('CR-02', 'Circuits Lab', '11B1200'),
    ('CR-03', 'Circuits Lab', '11B1200'),

    ('NW-01', 'Networking Lab', '11B1210'),
    ('NW-02', 'Networking Lab', '11B1210'),
    ('NW-03', 'Networking Lab', '11B1210'),

    ('AR-01', 'Architecture Lab', '11B1220'),
    ('AR-02', 'Architecture Lab', '11B1220'),
    ('AR-03', 'Architecture Lab', '11B1220')
) AS v(table_number, lab_name, room_number)
JOIN laboratory l
    ON l.name = v.lab_name
   AND l.room_number = v.room_number
ON CONFLICT (lab_id, table_number) DO NOTHING;

-- Items
INSERT INTO item (name, description, unit)
SELECT v.name, v.description, v.unit
FROM (VALUES
    ('Logic Gates IC', 'Integrated circuits containing basic digital logic gates such as AND, OR, and NOT.', 'Piece'),
    ('FPGA Development Board', 'Programmable logic development board used for digital system design.', 'Unit'),
    ('Digital Logic Trainer', 'Training board used to implement and test digital logic circuits.', 'Unit'),
    ('Seven Segment Display', 'Display component used to represent numeric values in digital circuits.', 'Piece'),
    ('Logic Analyzer', 'Electronic instrument used to capture and analyze digital signals.', 'Unit'),

    ('Microprocessor Trainer Kit', 'Educational kit used to study microprocessor architecture and programming.', 'Unit'),
    ('Microcontroller Development Board', 'Development board used for embedded systems programming.', 'Unit'),
    ('Programmer and Debugger', 'Device used to program and debug microcontrollers.', 'Unit'),
    ('Temperature Sensor', 'Electronic sensor used to measure temperature in embedded applications.', 'Piece'),
    ('LCD Module', 'Liquid crystal display module used in microprocessor experiments.', 'Piece'),

    ('Digital Oscilloscope', 'Electronic instrument used to visualize and analyze electrical waveforms.', 'Unit'),
    ('Digital Multimeter', 'Instrument used to measure voltage, current, and resistance.', 'Unit'),
    ('Function Generator', 'Instrument used to generate electrical signals with different waveforms.', 'Unit'),
    ('Soldering Station', 'Temperature-controlled station used for soldering electronic components.', 'Unit'),
    ('DC Power Supply', 'Adjustable power supply used for electronic experiments.', 'Unit'),

    ('Resistor', 'Passive electronic component used to limit or control electric current.', 'Piece'),
    ('Capacitor', 'Passive electronic component used to store electrical energy.', 'Piece'),
    ('Inductor', 'Passive electronic component used to store energy in a magnetic field.', 'Piece'),
    ('Breadboard', 'Solderless board used for prototyping electrical circuits.', 'Piece'),
    ('Connecting Wires', 'Wires used to establish electrical connections between circuit components.', 'Set'),

    ('Network Router', 'Networking device used to forward data between different networks.', 'Unit'),
    ('Network Switch', 'Device used to connect multiple devices within a local area network.', 'Unit'),
    ('Ethernet Cable', 'Network cable used for wired Ethernet connections.', 'Piece'),
    ('RJ45 Connector', 'Connector used to terminate Ethernet network cables.', 'Piece'),
    ('Cable Crimping Tool', 'Tool used to attach connectors to network cables.', 'Unit'),
    ('Network Tester', 'Device used to test Ethernet cable connectivity and wiring.', 'Unit'),

    ('Drawing Board', 'Work surface used for technical and architectural drawing.', 'Unit'),
    ('Drafting Set', 'Collection of technical drawing tools used for architectural plans.', 'Set'),
    ('Scale Ruler', 'Measuring tool used to create scaled architectural drawings.', 'Piece'),
    ('Architectural Model Kit', 'Materials used to construct physical architectural models.', 'Set'),
    ('Cutting Mat', 'Protective surface used during architectural model preparation.', 'Unit')
) AS v(name, description, unit)
WHERE NOT EXISTS (
    SELECT 1
    FROM item i
    WHERE i.name = v.name
      AND i.unit = v.unit
);

-- Instructors
INSERT INTO instructor (name)
SELECT v.name
FROM (VALUES
    ('Dr. Ahmad Saleh'),
    ('Dr. Lina Khalil'),
    ('Dr. Samer Nassar'),
    ('Dr. Rania Odeh'),
    ('Dr. Yazan Hamdan'),
    ('Dr. Omar Nasser')
) AS v(name)
WHERE NOT EXISTS (
    SELECT 1
    FROM instructor i
    WHERE i.name = v.name
);

-- Table requirements
INSERT INTO table_requirement (lab_id, item_id, required_quantity)
SELECT l.lab_id, i.item_id, v.required_quantity
FROM (VALUES
    ('Digital Systems Lab', '11B1100', 'Logic Gates IC', 'Piece', 30),
    ('Digital Systems Lab', '11B1100', 'FPGA Development Board', 'Unit', 10),
    ('Digital Systems Lab', '11B1100', 'Digital Logic Trainer', 'Unit', 10),
    ('Digital Systems Lab', '11B1100', 'Seven Segment Display', 'Piece', 20),
    ('Digital Systems Lab', '11B1100', 'Logic Analyzer', 'Unit', 5),

    ('Microprocessors Lab', '11B1110', 'Microprocessor Trainer Kit', 'Unit', 12),
    ('Microprocessors Lab', '11B1110', 'Microcontroller Development Board', 'Unit', 15),
    ('Microprocessors Lab', '11B1110', 'Programmer and Debugger', 'Unit', 10),
    ('Microprocessors Lab', '11B1110', 'Temperature Sensor', 'Piece', 20),
    ('Microprocessors Lab', '11B1110', 'LCD Module', 'Piece', 15),

    ('Electronics Lab', '11B1120', 'Digital Oscilloscope', 'Unit', 8),
    ('Electronics Lab', '11B1120', 'Digital Multimeter', 'Unit', 15),
    ('Electronics Lab', '11B1120', 'Function Generator', 'Unit', 8),
    ('Electronics Lab', '11B1120', 'Soldering Station', 'Unit', 10),
    ('Electronics Lab', '11B1120', 'DC Power Supply', 'Unit', 10),

    ('Circuits Lab', '11B1200', 'Resistor', 'Piece', 100),
    ('Circuits Lab', '11B1200', 'Capacitor', 'Piece', 100),
    ('Circuits Lab', '11B1200', 'Inductor', 'Piece', 30),
    ('Circuits Lab', '11B1200', 'Breadboard', 'Piece', 20),
    ('Circuits Lab', '11B1200', 'Connecting Wires', 'Set', 20),

    ('Networking Lab', '11B1210', 'Network Router', 'Unit', 8),
    ('Networking Lab', '11B1210', 'Network Switch', 'Unit', 10),
    ('Networking Lab', '11B1210', 'Ethernet Cable', 'Piece', 30),
    ('Networking Lab', '11B1210', 'RJ45 Connector', 'Piece', 100),
    ('Networking Lab', '11B1210', 'Cable Crimping Tool', 'Unit', 10),
    ('Networking Lab', '11B1210', 'Network Tester', 'Unit', 5),

    ('Architecture Lab', '11B1220', 'Drawing Board', 'Unit', 15),
    ('Architecture Lab', '11B1220', 'Drafting Set', 'Set', 15),
    ('Architecture Lab', '11B1220', 'Scale Ruler', 'Piece', 20),
    ('Architecture Lab', '11B1220', 'Architectural Model Kit', 'Set', 10),
    ('Architecture Lab', '11B1220', 'Cutting Mat', 'Unit', 15)
) AS v(lab_name, room_number, item_name, item_unit, required_quantity)
JOIN laboratory l
    ON l.name = v.lab_name
   AND l.room_number = v.room_number
JOIN item i
    ON i.name = v.item_name
   AND i.unit = v.item_unit
ON CONFLICT (lab_id, item_id) DO NOTHING;

-- Laboratory sessions
INSERT INTO lab_session (
    lab_id,
    instructor_id,
    session_date,
    start_time,
    end_time
)
SELECT
    l.lab_id,
    i.instructor_id,
    v.session_date,
    v.start_time,
    v.end_time
FROM (VALUES
    ('Digital Systems Lab', '11B1100', 'Dr. Ahmad Saleh', DATE '2027-01-10', TIME '09:00', TIME '11:00'),
    ('Microprocessors Lab', '11B1110', 'Dr. Lina Khalil', DATE '2027-01-11', TIME '10:00', TIME '12:00'),
    ('Electronics Lab', '11B1120', 'Dr. Samer Nassar', DATE '2027-01-12', TIME '09:00', TIME '11:00'),
    ('Circuits Lab', '11B1200', 'Dr. Rania Odeh', DATE '2027-01-13', TIME '12:00', TIME '14:00'),
    ('Networking Lab', '11B1210', 'Dr. Yazan Hamdan', DATE '2027-01-14', TIME '10:00', TIME '12:00'),
    ('Architecture Lab', '11B1220', 'Dr. Omar Nasser', DATE '2027-01-15', TIME '09:00', TIME '11:00')
) AS v(lab_name, room_number, instructor_name, session_date, start_time, end_time)
JOIN laboratory l
    ON l.name = v.lab_name
   AND l.room_number = v.room_number
JOIN instructor i
    ON i.name = v.instructor_name
WHERE NOT EXISTS (
    SELECT 1
    FROM lab_session s
    WHERE s.lab_id = l.lab_id
      AND s.instructor_id = i.instructor_id
      AND s.session_date = v.session_date
      AND s.start_time = v.start_time
      AND s.end_time = v.end_time
);


-- Demo STAFF accounts
INSERT INTO app_user (username, password_hash, role)
VALUES
    ('demo_staff_ahmad', crypt('Staff123!', gen_salt('bf', 12)), 'STAFF'),
    ('demo_staff_lina',  crypt('Staff123!', gen_salt('bf', 12)), 'STAFF'),
    ('demo_staff_samer', crypt('Staff123!', gen_salt('bf', 12)), 'STAFF')
ON CONFLICT (username) DO NOTHING;


-- Assign STAFF users to laboratories
INSERT INTO lab_staff_assignment (user_id, lab_id)
SELECT u.user_id, l.lab_id
FROM (VALUES
    ('demo_staff_ahmad', 'Digital Systems Lab'),
    ('demo_staff_ahmad', 'Microprocessors Lab'),
    ('demo_staff_lina', 'Electronics Lab'),
    ('demo_staff_lina', 'Circuits Lab'),
    ('demo_staff_lina', 'Digital Systems Lab'),
    ('demo_staff_samer', 'Networking Lab'),
    ('demo_staff_samer', 'Architecture Lab')
) AS v(username, lab_name)
JOIN app_user u
    ON u.username = v.username
   AND u.role = 'STAFF'
JOIN laboratory l
    ON l.name = v.lab_name
ON CONFLICT (user_id, lab_id) DO NOTHING;


-- Demo maintenance issues
WITH sample_issues (
    lab_name,
    table_number,
    item_name,
    description,
    days_ago,
    is_resolved,
    reporter_username
) AS (
    VALUES
    ('Digital Systems Lab', 'DS-01', 'Logic Gates IC',
     'Some logic gate ICs produce incorrect output.', 20, FALSE, 'demo_staff_ahmad'),
    ('Digital Systems Lab', 'DS-02', 'FPGA Development Board',
     'FPGA board USB connection is damaged.', 15, TRUE, 'demo_staff_ahmad'),
    ('Digital Systems Lab', 'DS-03', NULL,
     'Power connection on the laboratory table is unstable.', 3, FALSE, 'demo_staff_ahmad'),

    ('Microprocessors Lab', 'MP-01', 'Microprocessor Trainer Kit',
     'Trainer kit does not execute uploaded programs.', 18, FALSE, 'demo_staff_ahmad'),
    ('Microprocessors Lab', 'MP-02', 'LCD Module',
     'LCD displays incomplete characters.', 10, TRUE, 'demo_staff_ahmad'),
    ('Microprocessors Lab', 'MP-03', NULL,
     'One of the table power outlets is not working.', 2, FALSE, 'demo_staff_ahmad'),

    ('Electronics Lab', 'EL-01', 'Digital Oscilloscope',
     'Oscilloscope display flickers during operation.', 16, FALSE, 'demo_staff_lina'),
    ('Electronics Lab', 'EL-02', 'Soldering Station',
     'Soldering station does not maintain stable temperature.', 11, TRUE, 'demo_staff_lina'),
    ('Electronics Lab', 'EL-03', 'Function Generator',
     'Function generator produces unstable output signals.', 4, FALSE, 'demo_staff_lina'),

    ('Circuits Lab', 'CR-01', 'Breadboard',
     'Several breadboard connection points are loose.', 14, FALSE, 'demo_staff_lina'),
    ('Circuits Lab', 'CR-02', 'Digital Multimeter',
     'Multimeter readings are inconsistent.', 8, TRUE, 'demo_staff_lina'),
    ('Circuits Lab', 'CR-03', NULL,
     'Laboratory table surface requires maintenance.', 1, FALSE, 'demo_staff_lina'),

    ('Networking Lab', 'NW-01', 'Network Switch',
     'Several network switch ports are not responding.', 19, FALSE, 'demo_staff_samer'),
    ('Networking Lab', 'NW-02', 'Ethernet Cable',
     'Ethernet cable connector is physically damaged.', 9, TRUE, 'demo_staff_samer'),
    ('Networking Lab', 'NW-03', 'Network Router',
     'Router restarts unexpectedly during operation.', 2, FALSE, 'demo_staff_samer'),

    ('Architecture Lab', 'AR-01', 'Drawing Board',
     'Drawing board surface is damaged.', 13, FALSE, 'demo_staff_samer'),
    ('Architecture Lab', 'AR-02', 'Cutting Mat',
     'Cutting mat surface is heavily worn.', 7, TRUE, 'demo_staff_samer'),
    ('Architecture Lab', 'AR-03', NULL,
     'Table drawer is broken and needs repair.', 1, FALSE, 'demo_staff_samer')
)
INSERT INTO maintenance_issue (
    table_id,
    item_id,
    description,
    reported_date,
    is_resolved,
    reported_by_user_id
)
SELECT
    lt.table_id,
    i.item_id,
    s.description,
    CURRENT_DATE - s.days_ago,
    s.is_resolved,
    u.user_id
FROM sample_issues s
JOIN laboratory l
    ON l.name = s.lab_name
JOIN lab_table lt
    ON lt.lab_id = l.lab_id
   AND lt.table_number = s.table_number
LEFT JOIN item i
    ON i.name = s.item_name
JOIN app_user u
    ON u.username = s.reporter_username
   AND u.role = 'STAFF'
WHERE NOT EXISTS (
    SELECT 1
    FROM maintenance_issue existing
    WHERE existing.table_id = lt.table_id
      AND existing.description = s.description
);

COMMIT;

