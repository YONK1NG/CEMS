-- CEMS / MySQL 8 native read-only acceptance queries; run after schema.sql + seed.sql.
-- All violation_count values must be 0. Compare fresh-seed counts to the PDF.
USE cems;
SET SESSION time_zone = '+08:00';
SELECT VERSION() AS mysql_version, @@session.time_zone AS session_time_zone;
SELECT TABLE_NAME, ENGINE FROM information_schema.TABLES WHERE TABLE_SCHEMA='cems' AND TABLE_TYPE='BASE TABLE' ORDER BY TABLE_NAME;
SELECT CONSTRAINT_TYPE, COUNT(*) AS constraint_count FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA='cems' GROUP BY CONSTRAINT_TYPE;
SELECT CONSTRAINT_NAME, ENFORCED FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA='cems' AND CONSTRAINT_TYPE='CHECK' AND ENFORCED<>'YES';
-- Fresh seed row counts
SELECT 'sys_role' AS table_name, COUNT(*) AS row_count FROM sys_role
UNION ALL
SELECT 'sys_user' AS table_name, COUNT(*) AS row_count FROM sys_user
UNION ALL
SELECT 'express_company' AS table_name, COUNT(*) AS row_count FROM express_company
UNION ALL
SELECT 'shelf' AS table_name, COUNT(*) AS row_count FROM shelf
UNION ALL
SELECT 'receive_order' AS table_name, COUNT(*) AS row_count FROM receive_order
UNION ALL
SELECT 'send_order' AS table_name, COUNT(*) AS row_count FROM send_order
UNION ALL
SELECT 'pickup_record' AS table_name, COUNT(*) AS row_count FROM pickup_record
UNION ALL
SELECT 'notification' AS table_name, COUNT(*) AS row_count FROM notification
UNION ALL
SELECT 'pickup_attempt' AS table_name, COUNT(*) AS row_count FROM pickup_attempt
UNION ALL
SELECT 'exception_order' AS table_name, COUNT(*) AS row_count FROM exception_order
UNION ALL
SELECT 'exception_record' AS table_name, COUNT(*) AS row_count FROM exception_record
UNION ALL
SELECT 'send_record' AS table_name, COUNT(*) AS row_count FROM send_record
UNION ALL
SELECT 'receive_status_log' AS table_name, COUNT(*) AS row_count FROM receive_status_log
UNION ALL
SELECT 'send_status_log' AS table_name, COUNT(*) AS row_count FROM send_status_log
UNION ALL
SELECT 'exception_status_log' AS table_name, COUNT(*) AS row_count FROM exception_status_log;

-- Cross-table invariant checks; zero is expected for every row.
SELECT 'receive_pickup_consistency' AS check_name, (SELECT COUNT(*) FROM receive_order r LEFT JOIN pickup_record p ON p.receive_order_id=r.id WHERE (r.status IN ('IN_STOCK','NOTIFIED') AND p.id IS NOT NULL) OR (r.status IN ('PICKED_UP','SIGNED','ARCHIVED') AND p.id IS NULL) OR (r.status='PICKED_UP' AND p.signed_at IS NOT NULL) OR (r.status IN ('SIGNED','ARCHIVED') AND (p.signed_at IS NULL OR p.signed_by<>r.student_id)) OR (p.picked_up_at<r.first_notified_at) OR (r.archived_at<p.signed_at)) AS violation_count
UNION ALL
SELECT 'first_notification_consistency' AS check_name, (SELECT COUNT(*) FROM receive_order r LEFT JOIN notification n ON n.receive_order_id=r.id AND n.kind='FIRST' WHERE (r.status='IN_STOCK' AND n.id IS NOT NULL) OR (r.status<>'IN_STOCK' AND (n.id IS NULL OR n.created_at<>r.first_notified_at))) AS violation_count
UNION ALL
SELECT 'notification_owner' AS check_name, (SELECT COUNT(*) FROM notification n JOIN receive_order r ON r.id=n.receive_order_id WHERE n.recipient_id<>r.student_id OR n.created_at<r.created_at) AS violation_count
UNION ALL
SELECT 'active_exception_after_pickup' AS check_name, (SELECT COUNT(*) FROM exception_order e JOIN receive_order r ON r.id=e.receive_order_id WHERE e.status<>'RESOLVED' AND r.status NOT IN ('IN_STOCK','NOTIFIED')) AS violation_count
UNION ALL
SELECT 'overdue_registration_eligibility' AS check_name, (SELECT COUNT(*) FROM exception_order e JOIN receive_order r ON r.id=e.receive_order_id LEFT JOIN pickup_record p ON p.receive_order_id=r.id WHERE e.type='OVERDUE' AND (r.first_notified_at IS NULL OR e.opened_at<TIMESTAMPADD(HOUR,72,r.first_notified_at) OR (p.picked_up_at IS NOT NULL AND e.opened_at>=p.picked_up_at))) AS violation_count
UNION ALL
SELECT 'address_history_and_resolution' AS check_name, (SELECT COUNT(*) FROM exception_order e JOIN receive_order r ON r.id=e.receive_order_id LEFT JOIN pickup_record p ON p.receive_order_id=r.id WHERE e.type='ADDRESS_ERROR' AND (e.opened_at<r.created_at OR (p.picked_up_at IS NOT NULL AND (e.resolved_at IS NULL OR e.resolved_at>p.picked_up_at)))) AS violation_count
UNION ALL
SELECT 'exception_notification_link' AS check_name, (SELECT COUNT(*) FROM exception_record x JOIN exception_order e ON e.id=x.exception_order_id JOIN notification n ON n.id=x.notification_id WHERE n.receive_order_id<>e.receive_order_id OR n.created_at<>x.occurred_at OR n.created_by<>x.actor_id OR (x.action='REMIND' AND (n.kind<>'OVERDUE_REMINDER' OR e.type<>'OVERDUE')) OR (x.action='CORRECT_ADDRESS' AND (n.kind<>'ADDRESS_UPDATED' OR e.type<>'ADDRESS_ERROR'))) AS violation_count
UNION ALL
SELECT 'overdue_resolution_matches_pickup' AS check_name, (SELECT COUNT(*) FROM exception_order e LEFT JOIN pickup_record p ON p.receive_order_id=e.receive_order_id WHERE e.type='OVERDUE' AND e.status='RESOLVED' AND (p.id IS NULL OR e.resolved_at<>p.picked_up_at OR e.resolved_by<>p.picked_up_by)) AS violation_count
UNION ALL
SELECT 'exception_record_role' AS check_name, (SELECT COUNT(*) FROM exception_record x JOIN exception_order e ON e.id=x.exception_order_id JOIN sys_user u ON u.id=x.actor_id JOIN sys_role r ON r.id=u.role_id WHERE (x.action='CORRECT_ADDRESS' AND (r.code<>'ADMIN' OR e.type<>'ADDRESS_ERROR')) OR (x.action<>'CORRECT_ADDRESS' AND r.code<>'STAFF') OR (x.action IN ('REMIND','AUTO_START','AUTO_RESOLVE') AND e.type<>'OVERDUE')) AS violation_count
UNION ALL
SELECT 'send_record_role' AS check_name, (SELECT COUNT(*) FROM send_record x JOIN send_order s ON s.id=x.send_order_id JOIN sys_user u ON u.id=x.actor_id JOIN sys_role r ON r.id=u.role_id WHERE (x.action IN ('SUBMIT','CANCEL') AND (r.code<>'STUDENT' OR x.actor_id<>s.student_id)) OR (x.action NOT IN ('SUBMIT','CANCEL') AND r.code<>'STAFF')) AS violation_count
UNION ALL
SELECT 'receive_log_role' AS check_name, (SELECT COUNT(*) FROM receive_status_log l JOIN receive_order o ON o.id=l.receive_order_id JOIN sys_user u ON u.id=l.actor_id JOIN sys_role r ON r.id=u.role_id WHERE (l.action IN ('CREATE','NOTIFY','PICKUP') AND r.code<>'STAFF') OR (l.action='SIGN' AND (r.code<>'STUDENT' OR l.actor_id<>o.student_id)) OR (l.action='ARCHIVE' AND r.code<>'ADMIN')) AS violation_count
UNION ALL
SELECT 'student_owner_role' AS check_name, (SELECT COUNT(*) FROM (SELECT student_id FROM receive_order UNION ALL SELECT student_id FROM send_order) x JOIN sys_user u ON u.id=x.student_id JOIN sys_role r ON r.id=u.role_id WHERE r.code<>'STUDENT') AS violation_count
UNION ALL
SELECT 'receive_latest_log' AS check_name, (SELECT COUNT(*) FROM receive_order o LEFT JOIN (SELECT receive_order_id,to_status,ROW_NUMBER() OVER(PARTITION BY receive_order_id ORDER BY occurred_at DESC,id DESC) AS rn FROM receive_status_log) l ON l.receive_order_id=o.id AND l.rn=1 WHERE l.to_status IS NULL OR l.to_status<>o.status) AS violation_count
UNION ALL
SELECT 'receive_log_chain' AS check_name, (SELECT COUNT(*) FROM (SELECT from_status, LAG(to_status) OVER(PARTITION BY receive_order_id ORDER BY occurred_at,id) AS prev_status, ROW_NUMBER() OVER(PARTITION BY receive_order_id ORDER BY occurred_at,id) AS rn FROM receive_status_log) x WHERE (rn=1 AND from_status IS NOT NULL) OR (rn>1 AND (from_status IS NULL OR prev_status IS NULL OR from_status<>prev_status))) AS violation_count
UNION ALL
SELECT 'send_latest_log' AS check_name, (SELECT COUNT(*) FROM send_order o LEFT JOIN (SELECT send_order_id,to_status,ROW_NUMBER() OVER(PARTITION BY send_order_id ORDER BY occurred_at DESC,id DESC) AS rn FROM send_status_log) l ON l.send_order_id=o.id AND l.rn=1 WHERE l.to_status IS NULL OR l.to_status<>o.status) AS violation_count
UNION ALL
SELECT 'send_log_chain' AS check_name, (SELECT COUNT(*) FROM (SELECT from_status, LAG(to_status) OVER(PARTITION BY send_order_id ORDER BY occurred_at,id) AS prev_status, ROW_NUMBER() OVER(PARTITION BY send_order_id ORDER BY occurred_at,id) AS rn FROM send_status_log) x WHERE (rn=1 AND from_status IS NOT NULL) OR (rn>1 AND (from_status IS NULL OR prev_status IS NULL OR from_status<>prev_status))) AS violation_count
UNION ALL
SELECT 'exception_latest_log' AS check_name, (SELECT COUNT(*) FROM exception_order o LEFT JOIN (SELECT exception_order_id,to_status,ROW_NUMBER() OVER(PARTITION BY exception_order_id ORDER BY occurred_at DESC,id DESC) AS rn FROM exception_status_log) l ON l.exception_order_id=o.id AND l.rn=1 WHERE l.to_status IS NULL OR l.to_status<>o.status) AS violation_count
UNION ALL
SELECT 'exception_log_chain' AS check_name, (SELECT COUNT(*) FROM (SELECT from_status, LAG(to_status) OVER(PARTITION BY exception_order_id ORDER BY occurred_at,id) AS prev_status, ROW_NUMBER() OVER(PARTITION BY exception_order_id ORDER BY occurred_at,id) AS rn FROM exception_status_log) x WHERE (rn=1 AND from_status IS NOT NULL) OR (rn>1 AND (from_status IS NULL OR prev_status IS NULL OR from_status<>prev_status))) AS violation_count
UNION ALL
SELECT 'send_log_record_match' AS check_name, (SELECT COUNT(*) FROM send_status_log l LEFT JOIN send_record x ON x.send_order_id=l.send_order_id AND x.action=l.action AND x.actor_id=l.actor_id AND x.occurred_at=l.occurred_at WHERE x.id IS NULL) AS violation_count
UNION ALL
SELECT 'exception_log_record_match' AS check_name, (SELECT COUNT(*) FROM exception_status_log l LEFT JOIN exception_record x ON x.exception_order_id=l.exception_order_id AND x.action=l.action AND x.actor_id=l.actor_id AND x.occurred_at=l.occurred_at WHERE x.id IS NULL) AS violation_count
UNION ALL
SELECT 'send_rejected_after_verified_return' AS check_name, (SELECT COUNT(*) FROM send_order o JOIN send_record r ON r.send_order_id=o.id AND r.action='REJECT' WHERE o.status='REJECTED' AND o.weight_kg IS NOT NULL AND (r.physical_received<>1 OR r.parcel_returned<>1)) AS violation_count
UNION ALL
SELECT 'send_dispatch_record_match' AS check_name, (SELECT COUNT(*) FROM send_order o LEFT JOIN send_record r ON r.send_order_id=o.id AND r.action='DISPATCH' WHERE (o.status='DISPATCHED' AND (r.id IS NULL OR r.occurred_at<>o.dispatched_at)) OR (o.status<>'DISPATCHED' AND r.id IS NOT NULL)) AS violation_count
UNION ALL
SELECT 'receive_event_times' AS check_name, (SELECT COUNT(*) FROM receive_status_log l JOIN receive_order o ON o.id=l.receive_order_id LEFT JOIN pickup_record p ON p.receive_order_id=o.id WHERE (l.action='CREATE' AND (l.occurred_at<>o.created_at OR l.actor_id<>o.created_by)) OR (l.action='NOTIFY' AND l.occurred_at<>o.first_notified_at) OR (l.action='PICKUP' AND (p.id IS NULL OR l.occurred_at<>p.picked_up_at OR l.actor_id<>p.picked_up_by)) OR (l.action='SIGN' AND (p.signed_at IS NULL OR l.occurred_at<>p.signed_at OR l.actor_id<>p.signed_by)) OR (l.action='ARCHIVE' AND (o.archived_at IS NULL OR l.occurred_at<>o.archived_at OR l.actor_id<>o.archived_by))) AS violation_count
UNION ALL
SELECT 'exception_event_times' AS check_name, (SELECT COUNT(*) FROM exception_status_log l JOIN exception_order e ON e.id=l.exception_order_id WHERE (l.action='REGISTER' AND (l.occurred_at<>e.opened_at OR l.actor_id<>e.opened_by)) OR (l.to_status='RESOLVED' AND (e.resolved_at IS NULL OR l.occurred_at<>e.resolved_at OR l.actor_id<>e.resolved_by))) AS violation_count
UNION ALL
SELECT 'verification_attempt_role' AS check_name, (SELECT COUNT(*) FROM pickup_attempt a JOIN sys_user u ON u.id=a.staff_id JOIN sys_role r ON r.id=u.role_id WHERE r.code<>'STAFF') AS violation_count;

-- Statistics (overdue count grows with time; fresh seed expects 6, waiting signature 2).
SELECT SUM(CASE WHEN status='NOTIFIED' AND first_notified_at<=TIMESTAMPADD(HOUR,-72,CURRENT_TIMESTAMP(3)) THEN 1 ELSE 0 END) AS overdue_count, SUM(CASE WHEN status='PICKED_UP' THEN 1 ELSE 0 END) AS waiting_signature, COUNT(*) AS receive_total, SUM(CASE WHEN status IN ('SIGNED','ARCHIVED') THEN 1 ELSE 0 END) AS signed_total FROM receive_order;
SELECT status, COUNT(*) AS order_count FROM send_order GROUP BY status ORDER BY status;
SELECT receive_order_id, COUNT(*) AS active_types FROM exception_order WHERE status<>'RESOLVED' GROUP BY receive_order_id HAVING COUNT(*)>1;
