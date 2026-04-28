INSERT INTO patient_flow.patient_flows (patient_id, hospital_number, full_name, priority, origin, current_ward, status, expected_discharge_date, assigned_bed_id)
SELECT 'PAT-101', 'HN-1001', 'Amine El Idrissi', 'HIGH', 'EMERGENCY', 'URG', 'WAITING_ADMISSION', CURRENT_DATE + INTERVAL '2 day', NULL
WHERE NOT EXISTS (SELECT 1 FROM patient_flow.patient_flows WHERE patient_id = 'PAT-101');

INSERT INTO patient_flow.patient_flows (patient_id, hospital_number, full_name, priority, origin, current_ward, status, expected_discharge_date, assigned_bed_id)
SELECT 'PAT-202', 'HN-1002', 'Salma Bennis', 'MEDIUM', 'EMERGENCY', 'URG', 'ADMITTED', CURRENT_DATE + INTERVAL '1 day', 'BED-002'
WHERE NOT EXISTS (SELECT 1 FROM patient_flow.patient_flows WHERE patient_id = 'PAT-202');

INSERT INTO patient_flow.patient_flows (patient_id, hospital_number, full_name, priority, origin, current_ward, status, expected_discharge_date, assigned_bed_id)
SELECT 'PAT-303', 'HN-1003', 'Youssef Tazi', 'CRITICAL', 'ICU', 'CHIR', 'DISCHARGE_PLANNED', CURRENT_DATE, 'BED-003'
WHERE NOT EXISTS (SELECT 1 FROM patient_flow.patient_flows WHERE patient_id = 'PAT-303');
