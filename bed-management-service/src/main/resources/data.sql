INSERT INTO bed_management.beds (id, code, room_number, ward_code, type, status, current_patient_id, last_updated)
SELECT 'BED-001', 'BED-001', '101', 'URG', 'STANDARD', 'FREE', NULL, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM bed_management.beds WHERE id = 'BED-001');

INSERT INTO bed_management.beds (id, code, room_number, ward_code, type, status, current_patient_id, last_updated)
SELECT 'BED-002', 'BED-002', '102', 'URG', 'STANDARD', 'OCCUPIED', 'PAT-202', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM bed_management.beds WHERE id = 'BED-002');

INSERT INTO bed_management.beds (id, code, room_number, ward_code, type, status, current_patient_id, last_updated)
SELECT 'BED-003', 'BED-003', '201', 'CHIR', 'ICU', 'OCCUPIED', 'PAT-303', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM bed_management.beds WHERE id = 'BED-003');

INSERT INTO bed_management.beds (id, code, room_number, ward_code, type, status, current_patient_id, last_updated)
SELECT 'BED-004', 'BED-004', '202', 'CHIR', 'STANDARD', 'CLEANING', NULL, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM bed_management.beds WHERE id = 'BED-004');

INSERT INTO bed_management.beds (id, code, room_number, ward_code, type, status, current_patient_id, last_updated)
SELECT 'BED-005', 'BED-005', '301', 'CARD', 'STANDARD', 'FREE', NULL, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM bed_management.beds WHERE id = 'BED-005');

INSERT INTO bed_management.beds (id, code, room_number, ward_code, type, status, current_patient_id, last_updated)
SELECT 'BED-006', 'BED-006', '302', 'CARD', 'STANDARD', 'MAINTENANCE', NULL, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM bed_management.beds WHERE id = 'BED-006');

INSERT INTO bed_management.beds (id, code, room_number, ward_code, type, status, current_patient_id, last_updated)
SELECT 'BED-007', 'BED-007', '203', 'CHIR', 'STANDARD', 'FREE', NULL, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM bed_management.beds WHERE id = 'BED-007');
