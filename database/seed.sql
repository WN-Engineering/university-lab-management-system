BEGIN;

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

COMMIT;
