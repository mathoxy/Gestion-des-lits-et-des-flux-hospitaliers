INSERT INTO notification_ops.notification_alerts (type, priority, status, bed_id, patient_id, message, created_at, updated_at)
SELECT 'CLEANING', 'HIGH', 'OPEN', 'BED-004', NULL, 'Nettoyage en attente pour BED-004', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM notification_ops.notification_alerts
    WHERE bed_id = 'BED-004' AND type = 'CLEANING' AND status = 'OPEN'
);

INSERT INTO notification_ops.notification_alerts (type, priority, status, bed_id, patient_id, message, created_at, updated_at)
SELECT 'TRANSPORT', 'MEDIUM', 'IN_PROGRESS', 'BED-002', 'PAT-202', 'Transport interne en cours pour PAT-202', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM notification_ops.notification_alerts
    WHERE patient_id = 'PAT-202' AND type = 'TRANSPORT' AND status = 'IN_PROGRESS'
);
