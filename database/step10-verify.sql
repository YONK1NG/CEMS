-- Read-only post-acceptance evidence. Run original verify.sql too: all violation_count=0.
-- Set @tag to the exact `tag` in the normal JSON report (default returns no fixture rows).
USE cems;
SET SESSION time_zone='+08:00';
SET @tag='REPLACE_WITH_REPORT_TAG';
SELECT r.id,r.tracking_no,r.status,r.pickup_code IS NULL AS code_cleared,
 (SELECT COUNT(*) FROM receive_status_log l WHERE l.receive_order_id=r.id) AS log_count,
 (SELECT COUNT(*) FROM notification n WHERE n.receive_order_id=r.id AND n.kind='FIRST') AS first_count,
 (SELECT COUNT(*) FROM pickup_record p WHERE p.receive_order_id=r.id AND p.signed_at IS NOT NULL) AS signed_count
 FROM receive_order r WHERE r.tracking_no=CONCAT(@tag,'-R');
SELECT p.receive_order_id,p.staff_id,p.failed_count,p.locked_until
 FROM pickup_attempt p JOIN receive_order r ON r.id=p.receive_order_id WHERE r.tracking_no=CONCAT(@tag,'-R');
SELECT e.id,e.type,e.status,
 (SELECT COUNT(*) FROM exception_record x WHERE x.exception_order_id=e.id) AS record_count,
 (SELECT COUNT(*) FROM exception_status_log l WHERE l.exception_order_id=e.id) AS log_count
 FROM exception_order e JOIN receive_order r ON r.id=e.receive_order_id WHERE r.tracking_no=CONCAT(@tag,'-R');
SELECT s.id,s.item_description,s.status,s.weight_kg,s.fee,s.tracking_no,
 (SELECT COUNT(*) FROM send_record x WHERE x.send_order_id=s.id) AS record_count,
 (SELECT COUNT(*) FROM send_status_log l WHERE l.send_order_id=s.id) AS log_count
 FROM send_order s WHERE s.item_description IN (CONCAT(@tag,'-MAIN'),CONCAT(@tag,'-DUP'),CONCAT(@tag,'-CANCEL'),CONCAT(@tag,'-RACE')) ORDER BY s.id;
-- Optional fault evidence: use id from fault report; no pickup code selected.
SET @fault_id=0;
SELECT r.id,r.status,r.first_notified_at,
 (SELECT COUNT(*) FROM notification n WHERE n.receive_order_id=r.id) AS notification_count,
 (SELECT COUNT(*) FROM receive_status_log l WHERE l.receive_order_id=r.id) AS log_count
 FROM receive_order r WHERE r.id=@fault_id AND r.tracking_no LIKE 'S10-FAULT-%';
-- Optional overdue evidence.
SET @overdue_id=0;
SELECT r.id,r.status,e.id AS exception_id,e.status AS exception_status,
 (SELECT COUNT(*) FROM exception_record x WHERE x.exception_order_id=e.id AND x.action='REMIND') AS reminders,
 (SELECT COUNT(*) FROM exception_status_log l WHERE l.exception_order_id=e.id) AS exception_log_count
 FROM receive_order r JOIN exception_order e ON e.receive_order_id=r.id AND e.type='OVERDUE'
 WHERE r.id=@overdue_id AND r.tracking_no LIKE 'S10-OD-%';
SHOW TRIGGERS WHERE `Trigger`='cems_step10_fault_notify';
