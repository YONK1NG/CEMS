USE cems;
-- Read-only: test orders only; reruns produce new rows.
SELECT s.id,s.item_description,s.status,s.weight_kg,s.fee,s.tracking_no,s.dispatched_at,
       (SELECT COUNT(*) FROM send_record r WHERE r.send_order_id=s.id) AS record_count,
       (SELECT COUNT(*) FROM send_status_log l WHERE l.send_order_id=s.id) AS log_count,
       (SELECT COUNT(*) FROM send_record r WHERE r.send_order_id=s.id AND r.action='REJECT' AND r.physical_received=1 AND r.parcel_returned=1) AS returned_count
FROM send_order s WHERE s.item_description LIKE 'STEP07-%' ORDER BY s.id DESC;
-- Each business record has a matching status log; expect 0.
SELECT COUNT(*) AS violation_count FROM send_record r JOIN send_order s ON s.id=r.send_order_id
LEFT JOIN send_status_log l ON l.send_order_id=r.send_order_id AND l.action=r.action AND l.actor_id=r.actor_id AND l.occurred_at=r.occurred_at AND l.remark=r.remark
WHERE s.item_description LIKE 'STEP07-%' AND l.id IS NULL;
SELECT COUNT(*) AS violation_count FROM send_status_log l JOIN send_order s ON s.id=l.send_order_id
LEFT JOIN send_record r ON r.send_order_id=l.send_order_id AND r.action=l.action AND r.actor_id=l.actor_id AND r.occurred_at=l.occurred_at AND r.remark=l.remark
WHERE s.item_description LIKE 'STEP07-%' AND r.id IS NULL;
-- Latest status log matches order state; expect 0.
SELECT COUNT(*) AS violation_count FROM send_order s WHERE s.item_description LIKE 'STEP07-%' AND NOT EXISTS (
  SELECT 1 FROM send_status_log l WHERE l.send_order_id=s.id AND l.to_status=s.status AND l.id=(SELECT MAX(l2.id) FROM send_status_log l2 WHERE l2.send_order_id=s.id)
);
