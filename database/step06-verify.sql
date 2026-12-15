USE cems;
-- 主脚本新建的订单：应 ARCHIVED，两张 ADDRESS_ERROR 均 RESOLVED。
SELECT r.id,r.tracking_no,r.status,r.address,r.first_notified_at,
       (SELECT COUNT(*) FROM exception_order e WHERE e.receive_order_id=r.id AND e.type='ADDRESS_ERROR' AND e.status='RESOLVED') AS resolved_address_count,
       (SELECT COUNT(*) FROM notification n WHERE n.receive_order_id=r.id AND n.kind='FIRST') AS first_count,
       (SELECT COUNT(*) FROM notification n WHERE n.receive_order_id=r.id AND n.kind='ADDRESS_UPDATED') AS address_updated_count
FROM receive_order r WHERE r.tracking_no LIKE 'STEP06-%' ORDER BY r.id DESC;
-- 主脚本完整执行后，每单应 2 个异常，各 3 个处理记录、3 个状态日志。
SELECT e.id,e.receive_order_id,e.type,e.status,
       (SELECT COUNT(*) FROM exception_record x WHERE x.exception_order_id=e.id) AS record_count,
       (SELECT COUNT(*) FROM exception_status_log l WHERE l.exception_order_id=e.id) AS log_count,
       (SELECT COUNT(*) FROM exception_record x WHERE x.exception_order_id=e.id AND x.action='CORRECT_ADDRESS' AND x.notification_id IS NOT NULL) AS correction_with_notice
FROM exception_order e JOIN receive_order r ON r.id=e.receive_order_id WHERE r.tracking_no LIKE 'STEP06-%' ORDER BY e.id DESC;
-- 可选超期脚本（未执行时无结果）；预期 RESOLVED、2 次提醒、3 条状态日志。
SELECT e.id,e.status,
       (SELECT COUNT(*) FROM exception_record x WHERE x.exception_order_id=e.id AND x.action='REMIND') AS remind_count,
       (SELECT COUNT(*) FROM exception_status_log l WHERE l.exception_order_id=e.id) AS log_count
FROM exception_order e WHERE e.receive_order_id=18 AND e.type='OVERDUE' AND e.reason='Step06 overdue integration';
