-- 只读核对：修改日期及阈值以匹配 HTTP 请求。避免同时执行其他写入操作。
USE cems;
SET @from = '2000-01-01 00:00:00';
SET @to = '2099-01-01 00:00:00';
SET @hours = 72;
-- 可将 @as_of 改为 overview 返回 asOf 的本地日期时间（去掉 +08:00）。
SET @as_of = CURRENT_TIMESTAMP(3);
SELECT @as_of AS as_of, @hours AS overdue_threshold_hours,
 (SELECT COUNT(*) FROM receive_order WHERE status='NOTIFIED' AND first_notified_at <= DATE_SUB(@as_of, INTERVAL @hours HOUR)) AS overdue_count,
 (SELECT COUNT(*) FROM receive_order WHERE status='PICKED_UP') AS pending_signature_count,
 (SELECT COUNT(*) FROM receive_order WHERE created_at >= @from AND created_at < @to) AS receive_count,
 (SELECT COUNT(*) FROM send_order WHERE created_at >= @from AND created_at < @to) AS send_application_count,
 (SELECT COUNT(*) FROM send_order WHERE status='DISPATCHED' AND dispatched_at >= @from AND dispatched_at < @to) AS dispatched_count,
 (SELECT COUNT(*) FROM receive_order WHERE status IN ('SIGNED','ARCHIVED') AND created_at >= @from AND created_at < @to) AS signed_or_archived_count,
 (SELECT CAST(COALESCE(ROUND(100.0*SUM(status IN ('SIGNED','ARCHIVED'))/NULLIF(COUNT(*),0),2),0) AS DECIMAL(5,2)) FROM receive_order WHERE created_at >= @from AND created_at < @to) AS signature_rate;
WITH states AS (SELECT 1 AS seq,'IN_STOCK' AS status UNION ALL SELECT 2,'NOTIFIED' UNION ALL SELECT 3,'PICKED_UP' UNION ALL SELECT 4,'SIGNED' UNION ALL SELECT 5,'ARCHIVED')
SELECT s.status,COALESCE(d.cnt,0) AS count FROM states s LEFT JOIN (SELECT status,COUNT(*) cnt FROM receive_order WHERE created_at >= @from AND created_at < @to GROUP BY status) d ON CONVERT(s.status USING utf8mb4) COLLATE utf8mb4_bin=CONVERT(d.status USING utf8mb4) COLLATE utf8mb4_bin ORDER BY s.seq;
WITH states AS (SELECT 1 AS seq,'PENDING' AS status UNION ALL SELECT 2,'ACCEPTED' UNION ALL SELECT 3,'VERIFIED' UNION ALL SELECT 4,'COLLECTED' UNION ALL SELECT 5,'DISPATCHED' UNION ALL SELECT 6,'CANCELLED' UNION ALL SELECT 7,'REJECTED')
SELECT s.status,COALESCE(d.cnt,0) AS count FROM states s LEFT JOIN (SELECT status,COUNT(*) cnt FROM send_order WHERE created_at >= @from AND created_at < @to GROUP BY status) d ON CONVERT(s.status USING utf8mb4) COLLATE utf8mb4_bin=CONVERT(d.status USING utf8mb4) COLLATE utf8mb4_bin ORDER BY s.seq;
SELECT id,receive_order_id,from_status,to_status,action,actor_id,occurred_at,remark FROM receive_status_log WHERE receive_order_id=1 ORDER BY occurred_at,id;
SELECT id,send_order_id,from_status,to_status,action,actor_id,occurred_at,remark FROM send_status_log WHERE send_order_id=1 ORDER BY occurred_at,id;
SELECT id,exception_order_id,from_status,to_status,action,actor_id,occurred_at,remark FROM exception_status_log WHERE exception_order_id=1 ORDER BY occurred_at,id;
