-- Always execute after fault mode (including when it fails).
USE cems;
DROP TRIGGER IF EXISTS cems_step10_fault_notify;
SHOW TRIGGERS WHERE `Trigger`='cems_step10_fault_notify';
