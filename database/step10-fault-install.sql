-- LOCAL TEST ONLY. Stop other client activity, back up cems before use.
-- Does not alter existing tables/data. Deliberately fails only NOTIFY log inserts
-- for acceptance fixtures named S10-FAULT-*. Run fault mode, then ALWAYS remove.
USE cems;
CREATE TRIGGER cems_step10_fault_notify
BEFORE INSERT ON receive_status_log
FOR EACH ROW
SET NEW.action = CASE
  WHEN NEW.action='NOTIFY' AND EXISTS (
    SELECT 1 FROM receive_order r
    WHERE r.id=NEW.receive_order_id AND r.tracking_no LIKE 'S10-FAULT-%'
  ) THEN 'STEP10_FAULT' ELSE NEW.action END;
SHOW TRIGGERS WHERE `Trigger`='cems_step10_fault_notify';
