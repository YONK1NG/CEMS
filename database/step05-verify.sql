-- Read-only checks for Step 05 test orders. Do not run seed.sql again.
USE cems;
SELECT r.id,r.tracking_no,r.status,(r.pickup_code IS NULL) AS code_cleared,
       (SELECT COUNT(*) FROM receive_status_log l WHERE l.receive_order_id=r.id) AS log_count,
       (SELECT COUNT(*) FROM notification n WHERE n.receive_order_id=r.id AND n.kind='FIRST') AS first_count,
       (SELECT COUNT(*) FROM pickup_record p WHERE p.receive_order_id=r.id AND p.signed_at IS NOT NULL) AS signed_count
FROM receive_order r WHERE r.tracking_no LIKE 'STEP05-%' ORDER BY r.id DESC;
SELECT a.receive_order_id,a.staff_id,a.failed_count,a.locked_until
FROM pickup_attempt a JOIN receive_order r ON r.id=a.receive_order_id WHERE r.tracking_no LIKE 'STEP05-%' ORDER BY a.id DESC;
-- A fully completed test order: ARCHIVED, code_cleared=1, log_count=5, first_count=1, signed_count=1.
-- Staff 13: failed_count=5 after the intentional lock test. Staff 14 succeeds independently.
