-- CEMS 02 / V1.0 / MySQL 8.0.16+ (recommended MySQL 8.0)
-- Empty database only. Do not run over existing production data.
CREATE DATABASE IF NOT EXISTS cems CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE cems;
SET NAMES utf8mb4;
SET SESSION time_zone = '+08:00';

-- sys_role / 角色字典 / C
CREATE TABLE sys_role (
  id BIGINT NOT NULL AUTO_INCREMENT,
  code VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  name VARCHAR(32) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_sys_role_code (code),
  CONSTRAINT chk_sys_role_code CHECK (code IN ('STUDENT','STAFF','ADMIN'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- sys_user / 用户账号 / C
CREATE TABLE sys_user (
  id BIGINT NOT NULL AUTO_INCREMENT,
  role_id BIGINT NOT NULL,
  username VARCHAR(40) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  password_hash VARCHAR(60) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  display_name VARCHAR(64) NOT NULL,
  enabled TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  UNIQUE KEY uq_sys_user_username (username),
  KEY idx_sys_user_role_id_enabled_id (role_id, enabled, id),
  CONSTRAINT fk_sys_user_role_id FOREIGN KEY (role_id) REFERENCES sys_role (id),
  CONSTRAINT chk_sys_user_enabled CHECK (enabled IN (0,1)),
  CONSTRAINT chk_sys_user_username CHECK (CHAR_LENGTH(username) BETWEEN 3 AND 40 AND username = LOWER(username)),
  CONSTRAINT chk_sys_user_hash_len CHECK (CHAR_LENGTH(password_hash)=60),
  CONSTRAINT chk_sys_user_time CHECK (updated_at >= created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- express_company / 快递公司 / B
CREATE TABLE express_company (
  id BIGINT NOT NULL AUTO_INCREMENT,
  code VARCHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  name VARCHAR(64) NOT NULL,
  enabled TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  UNIQUE KEY uq_express_company_code (code),
  KEY idx_express_company_enabled_id (enabled, id),
  CONSTRAINT chk_express_company_enabled CHECK (enabled IN (0,1)),
  CONSTRAINT chk_express_company_time CHECK (updated_at >= created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- shelf / 货架 / B
CREATE TABLE shelf (
  id BIGINT NOT NULL AUTO_INCREMENT,
  code VARCHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  name VARCHAR(64) NOT NULL,
  enabled TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  UNIQUE KEY uq_shelf_code (code),
  KEY idx_shelf_enabled_id (enabled, id),
  CONSTRAINT chk_shelf_enabled CHECK (enabled IN (0,1)),
  CONSTRAINT chk_shelf_time CHECK (updated_at >= created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- receive_order / 收件订单 / A
CREATE TABLE receive_order (
  id BIGINT NOT NULL AUTO_INCREMENT,
  company_id BIGINT NOT NULL,
  company_name VARCHAR(64) NOT NULL,
  tracking_no VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  student_id BIGINT NOT NULL,
  student_name VARCHAR(64) NOT NULL,
  address VARCHAR(255) NOT NULL,
  shelf_id BIGINT NOT NULL,
  shelf_code VARCHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  shelf_name VARCHAR(64) NOT NULL,
  status VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  pickup_code VARCHAR(6) CHARACTER SET ascii COLLATE ascii_bin NULL,
  created_by BIGINT NOT NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  first_notified_at DATETIME(3) NULL,
  archived_by BIGINT NULL,
  archived_at DATETIME(3) NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_receive_order_company_id_tracking_no (company_id, tracking_no),
  UNIQUE KEY uq_receive_order_pickup_code (pickup_code),
  KEY idx_receive_order_student_id_created_at_id (student_id, created_at, id),
  KEY idx_receive_order_status_first_notified_at_id (status, first_notified_at, id),
  KEY idx_receive_order_created_at_id (created_at, id),
  KEY idx_receive_order_tracking_no (tracking_no),
  KEY idx_receive_order_shelf_id_status (shelf_id, status),
  KEY idx_receive_order_created_by (created_by),
  KEY idx_receive_order_archived_by (archived_by),
  CONSTRAINT fk_receive_order_company_id FOREIGN KEY (company_id) REFERENCES express_company (id),
  CONSTRAINT fk_receive_order_student_id FOREIGN KEY (student_id) REFERENCES sys_user (id),
  CONSTRAINT fk_receive_order_shelf_id FOREIGN KEY (shelf_id) REFERENCES shelf (id),
  CONSTRAINT fk_receive_order_created_by FOREIGN KEY (created_by) REFERENCES sys_user (id),
  CONSTRAINT fk_receive_order_archived_by FOREIGN KEY (archived_by) REFERENCES sys_user (id),
  CONSTRAINT chk_receive_order_status CHECK (status IN ('IN_STOCK','NOTIFIED','PICKED_UP','SIGNED','ARCHIVED')),
  CONSTRAINT chk_receive_order_code_state CHECK (((status IN ('IN_STOCK','NOTIFIED') AND pickup_code IS NOT NULL AND CHAR_LENGTH(pickup_code)=6 AND pickup_code NOT REGEXP '[^0-9]') OR (status IN ('PICKED_UP','SIGNED','ARCHIVED') AND pickup_code IS NULL))),
  CONSTRAINT chk_receive_order_notify_state CHECK (((status='IN_STOCK' AND first_notified_at IS NULL) OR (status<>'IN_STOCK' AND first_notified_at IS NOT NULL AND first_notified_at >= created_at))),
  CONSTRAINT chk_receive_order_archive_state CHECK (((status='ARCHIVED' AND archived_by IS NOT NULL AND archived_at IS NOT NULL AND archived_at >= first_notified_at) OR (status<>'ARCHIVED' AND archived_by IS NULL AND archived_at IS NULL)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- send_order / 寄件订单 / B
CREATE TABLE send_order (
  id BIGINT NOT NULL AUTO_INCREMENT,
  student_id BIGINT NOT NULL,
  company_id BIGINT NOT NULL,
  company_name VARCHAR(64) NOT NULL,
  sender_name VARCHAR(64) NOT NULL,
  sender_phone VARCHAR(32) NOT NULL,
  sender_address VARCHAR(255) NOT NULL,
  recipient_name VARCHAR(64) NOT NULL,
  recipient_phone VARCHAR(32) NOT NULL,
  recipient_address VARCHAR(255) NOT NULL,
  item_description VARCHAR(255) NOT NULL,
  status VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  weight_kg DECIMAL(10,3) NULL,
  fee DECIMAL(10,2) NULL,
  tracking_no VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  dispatched_at DATETIME(3) NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_send_order_company_id_tracking_no (company_id, tracking_no),
  KEY idx_send_order_student_id_created_at_id (student_id, created_at, id),
  KEY idx_send_order_status_created_at_id (status, created_at, id),
  KEY idx_send_order_created_at_id (created_at, id),
  KEY idx_send_order_dispatched_at_id (dispatched_at, id),
  KEY idx_send_order_tracking_no (tracking_no),
  CONSTRAINT fk_send_order_student_id FOREIGN KEY (student_id) REFERENCES sys_user (id),
  CONSTRAINT fk_send_order_company_id FOREIGN KEY (company_id) REFERENCES express_company (id),
  CONSTRAINT chk_send_order_status CHECK (status IN ('PENDING','ACCEPTED','VERIFIED','COLLECTED','DISPATCHED','CANCELLED','REJECTED')),
  CONSTRAINT chk_send_order_tracking CHECK (((status IN ('COLLECTED','DISPATCHED') AND tracking_no IS NOT NULL AND CHAR_LENGTH(tracking_no)>0) OR (status NOT IN ('COLLECTED','DISPATCHED') AND tracking_no IS NULL))),
  CONSTRAINT chk_send_order_weight_fee CHECK (((status IN ('VERIFIED','COLLECTED','DISPATCHED') AND weight_kg IS NOT NULL AND fee IS NOT NULL AND weight_kg>0 AND fee>=0) OR (status IN ('PENDING','ACCEPTED','CANCELLED') AND weight_kg IS NULL AND fee IS NULL) OR (status='REJECTED' AND ((weight_kg IS NULL AND fee IS NULL) OR (weight_kg IS NOT NULL AND fee IS NOT NULL AND weight_kg>0 AND fee>=0))))),
  CONSTRAINT chk_send_order_dispatch CHECK (((status='DISPATCHED' AND dispatched_at IS NOT NULL AND dispatched_at>=created_at) OR (status<>'DISPATCHED' AND dispatched_at IS NULL)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- pickup_record / 取件与签收记录 / A
CREATE TABLE pickup_record (
  id BIGINT NOT NULL AUTO_INCREMENT,
  receive_order_id BIGINT NOT NULL,
  picked_up_by BIGINT NOT NULL,
  picked_up_at DATETIME(3) NOT NULL,
  signed_by BIGINT NULL,
  signed_at DATETIME(3) NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_pickup_record_receive_order_id (receive_order_id),
  KEY idx_pickup_record_picked_up_by (picked_up_by),
  KEY idx_pickup_record_signed_by (signed_by),
  CONSTRAINT fk_pickup_record_receive_order_id FOREIGN KEY (receive_order_id) REFERENCES receive_order (id),
  CONSTRAINT fk_pickup_record_picked_up_by FOREIGN KEY (picked_up_by) REFERENCES sys_user (id),
  CONSTRAINT fk_pickup_record_signed_by FOREIGN KEY (signed_by) REFERENCES sys_user (id),
  CONSTRAINT chk_pickup_record_sign CHECK (((signed_by IS NULL AND signed_at IS NULL) OR (signed_by IS NOT NULL AND signed_at IS NOT NULL)) AND (signed_at IS NULL OR signed_at>=picked_up_at))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- notification / 站内通知 / A
CREATE TABLE notification (
  id BIGINT NOT NULL AUTO_INCREMENT,
  receive_order_id BIGINT NOT NULL,
  recipient_id BIGINT NOT NULL,
  kind VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  title VARCHAR(100) NOT NULL,
  content VARCHAR(500) NOT NULL,
  created_by BIGINT NOT NULL,
  created_at DATETIME(3) NOT NULL,
  read_at DATETIME(3) NULL,
  first_flag TINYINT GENERATED ALWAYS AS (CASE WHEN kind='FIRST' THEN 1 ELSE NULL END) STORED,
  PRIMARY KEY (id),
  UNIQUE KEY uq_notification_receive_order_id_first_flag (receive_order_id, first_flag),
  KEY idx_notification_recipient_id_read_at_created_at_id (recipient_id, read_at, created_at, id),
  KEY idx_notification_receive_order_id_created_at_id (receive_order_id, created_at, id),
  KEY idx_notification_created_by (created_by),
  CONSTRAINT fk_notification_receive_order_id FOREIGN KEY (receive_order_id) REFERENCES receive_order (id),
  CONSTRAINT fk_notification_recipient_id FOREIGN KEY (recipient_id) REFERENCES sys_user (id),
  CONSTRAINT fk_notification_created_by FOREIGN KEY (created_by) REFERENCES sys_user (id),
  CONSTRAINT chk_notification_kind CHECK (kind IN ('FIRST','OVERDUE_REMINDER','ADDRESS_UPDATED')),
  CONSTRAINT chk_notification_read_time CHECK (read_at IS NULL OR read_at>=created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- pickup_attempt / 取件码尝试限制 / A
CREATE TABLE pickup_attempt (
  id BIGINT NOT NULL AUTO_INCREMENT,
  receive_order_id BIGINT NOT NULL,
  staff_id BIGINT NOT NULL,
  failed_count TINYINT NOT NULL DEFAULT 0,
  last_failed_at DATETIME(3) NULL,
  locked_until DATETIME(3) NULL,
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  UNIQUE KEY uq_pickup_attempt_receive_order_id_staff_id (receive_order_id, staff_id),
  KEY idx_pickup_attempt_staff_id_locked_until (staff_id, locked_until),
  CONSTRAINT fk_pickup_attempt_receive_order_id FOREIGN KEY (receive_order_id) REFERENCES receive_order (id),
  CONSTRAINT fk_pickup_attempt_staff_id FOREIGN KEY (staff_id) REFERENCES sys_user (id),
  CONSTRAINT chk_pickup_attempt_counter CHECK (((failed_count=0 AND last_failed_at IS NULL AND locked_until IS NULL) OR (failed_count BETWEEN 1 AND 4 AND last_failed_at IS NOT NULL AND locked_until IS NULL) OR (failed_count=5 AND last_failed_at IS NOT NULL AND locked_until IS NOT NULL AND locked_until>last_failed_at))),
  CONSTRAINT chk_pickup_attempt_time CHECK (last_failed_at IS NULL OR updated_at>=last_failed_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- exception_order / 收件异常工单 / C
CREATE TABLE exception_order (
  id BIGINT NOT NULL AUTO_INCREMENT,
  receive_order_id BIGINT NOT NULL,
  type VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  status VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  reason VARCHAR(500) NOT NULL,
  opened_by BIGINT NOT NULL,
  opened_at DATETIME(3) NOT NULL,
  resolved_by BIGINT NULL,
  resolved_at DATETIME(3) NULL,
  result_summary VARCHAR(255) NULL,
  active_flag TINYINT GENERATED ALWAYS AS (CASE WHEN status IN ('OPEN','PROCESSING') THEN 1 ELSE NULL END) STORED,
  PRIMARY KEY (id),
  UNIQUE KEY uq_exception_order_receive_order_id_type_active_flag (receive_order_id, type, active_flag),
  KEY idx_exception_order_status_type_opened_at_id (status, type, opened_at, id),
  KEY idx_exception_order_receive_order_id_opened_at_id (receive_order_id, opened_at, id),
  KEY idx_exception_order_opened_by (opened_by),
  KEY idx_exception_order_resolved_by (resolved_by),
  CONSTRAINT fk_exception_order_receive_order_id FOREIGN KEY (receive_order_id) REFERENCES receive_order (id),
  CONSTRAINT fk_exception_order_opened_by FOREIGN KEY (opened_by) REFERENCES sys_user (id),
  CONSTRAINT fk_exception_order_resolved_by FOREIGN KEY (resolved_by) REFERENCES sys_user (id),
  CONSTRAINT chk_exception_order_type CHECK (type IN ('ADDRESS_ERROR','OVERDUE')),
  CONSTRAINT chk_exception_order_status CHECK (status IN ('OPEN','PROCESSING','RESOLVED')),
  CONSTRAINT chk_exception_order_resolved CHECK (((status='RESOLVED' AND resolved_by IS NOT NULL AND resolved_at IS NOT NULL AND resolved_at>=opened_at AND result_summary IS NOT NULL) OR (status<>'RESOLVED' AND resolved_by IS NULL AND resolved_at IS NULL AND result_summary IS NULL)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- exception_record / 异常处理记录 / C
CREATE TABLE exception_record (
  id BIGINT NOT NULL AUTO_INCREMENT,
  exception_order_id BIGINT NOT NULL,
  action VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  actor_id BIGINT NOT NULL,
  occurred_at DATETIME(3) NOT NULL,
  remark VARCHAR(500) NOT NULL,
  old_address VARCHAR(255) NULL,
  new_address VARCHAR(255) NULL,
  notification_id BIGINT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_exception_record_notification_id (notification_id),
  KEY idx_exception_record_exception_order_id_occurred_at_id (exception_order_id, occurred_at, id),
  KEY idx_exception_record_actor_id (actor_id),
  CONSTRAINT fk_exception_record_exception_order_id FOREIGN KEY (exception_order_id) REFERENCES exception_order (id),
  CONSTRAINT fk_exception_record_actor_id FOREIGN KEY (actor_id) REFERENCES sys_user (id),
  CONSTRAINT fk_exception_record_notification_id FOREIGN KEY (notification_id) REFERENCES notification (id),
  CONSTRAINT chk_exception_record_action CHECK (action IN ('REGISTER','START','REMIND','CORRECT_ADDRESS','AUTO_START','AUTO_RESOLVE')),
  CONSTRAINT chk_exception_record_address CHECK (((action='CORRECT_ADDRESS' AND old_address IS NOT NULL AND new_address IS NOT NULL AND old_address<>new_address) OR (action<>'CORRECT_ADDRESS' AND old_address IS NULL AND new_address IS NULL))),
  CONSTRAINT chk_exception_record_notification CHECK (((action='REMIND' AND notification_id IS NOT NULL) OR action='CORRECT_ADDRESS' OR (action NOT IN ('REMIND','CORRECT_ADDRESS') AND notification_id IS NULL)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- send_record / 寄件处理记录 / B
CREATE TABLE send_record (
  id BIGINT NOT NULL AUTO_INCREMENT,
  send_order_id BIGINT NOT NULL,
  action VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  actor_id BIGINT NOT NULL,
  occurred_at DATETIME(3) NOT NULL,
  remark VARCHAR(500) NOT NULL,
  physical_received TINYINT NULL,
  parcel_returned TINYINT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_send_record_send_order_id_action (send_order_id, action),
  KEY idx_send_record_send_order_id_occurred_at_id (send_order_id, occurred_at, id),
  KEY idx_send_record_actor_id (actor_id),
  CONSTRAINT fk_send_record_send_order_id FOREIGN KEY (send_order_id) REFERENCES send_order (id),
  CONSTRAINT fk_send_record_actor_id FOREIGN KEY (actor_id) REFERENCES sys_user (id),
  CONSTRAINT chk_send_record_action CHECK (action IN ('SUBMIT','ACCEPT','VERIFY','COLLECT','DISPATCH','CANCEL','REJECT')),
  CONSTRAINT chk_send_record_return CHECK (((action='REJECT' AND physical_received IS NOT NULL AND parcel_returned IS NOT NULL AND ((physical_received=0 AND parcel_returned=0) OR (physical_received=1 AND parcel_returned=1))) OR (action<>'REJECT' AND physical_received IS NULL AND parcel_returned IS NULL)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- receive_status_log / 收件状态日志 / C/A
CREATE TABLE receive_status_log (
  id BIGINT NOT NULL AUTO_INCREMENT,
  receive_order_id BIGINT NOT NULL,
  from_status VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NULL,
  to_status VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  action VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  actor_id BIGINT NOT NULL,
  occurred_at DATETIME(3) NOT NULL,
  remark VARCHAR(500) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_receive_status_log_receive_order_id_to_status (receive_order_id, to_status),
  KEY idx_receive_status_log_receive_order_id_occurred_at_id (receive_order_id, occurred_at, id),
  KEY idx_receive_status_log_actor_id_occurred_at (actor_id, occurred_at),
  CONSTRAINT fk_receive_status_log_receive_order_id FOREIGN KEY (receive_order_id) REFERENCES receive_order (id),
  CONSTRAINT fk_receive_status_log_actor_id FOREIGN KEY (actor_id) REFERENCES sys_user (id),
  CONSTRAINT chk_receive_status_log_transition CHECK (((action='CREATE' AND from_status IS NULL AND to_status='IN_STOCK') OR (action='NOTIFY' AND from_status IS NOT NULL AND from_status='IN_STOCK' AND to_status='NOTIFIED') OR (action='PICKUP' AND from_status IS NOT NULL AND from_status='NOTIFIED' AND to_status='PICKED_UP') OR (action='SIGN' AND from_status IS NOT NULL AND from_status='PICKED_UP' AND to_status='SIGNED') OR (action='ARCHIVE' AND from_status IS NOT NULL AND from_status='SIGNED' AND to_status='ARCHIVED')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- send_status_log / 寄件状态日志 / C/B
CREATE TABLE send_status_log (
  id BIGINT NOT NULL AUTO_INCREMENT,
  send_order_id BIGINT NOT NULL,
  from_status VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NULL,
  to_status VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  action VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  actor_id BIGINT NOT NULL,
  occurred_at DATETIME(3) NOT NULL,
  remark VARCHAR(500) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_send_status_log_send_order_id_to_status (send_order_id, to_status),
  KEY idx_send_status_log_send_order_id_occurred_at_id (send_order_id, occurred_at, id),
  KEY idx_send_status_log_actor_id_occurred_at (actor_id, occurred_at),
  CONSTRAINT fk_send_status_log_send_order_id FOREIGN KEY (send_order_id) REFERENCES send_order (id),
  CONSTRAINT fk_send_status_log_actor_id FOREIGN KEY (actor_id) REFERENCES sys_user (id),
  CONSTRAINT chk_send_status_log_transition CHECK (((action='SUBMIT' AND from_status IS NULL AND to_status='PENDING') OR (action='ACCEPT' AND from_status IS NOT NULL AND from_status='PENDING' AND to_status='ACCEPTED') OR (action='VERIFY' AND from_status IS NOT NULL AND from_status='ACCEPTED' AND to_status='VERIFIED') OR (action='COLLECT' AND from_status IS NOT NULL AND from_status='VERIFIED' AND to_status='COLLECTED') OR (action='DISPATCH' AND from_status IS NOT NULL AND from_status='COLLECTED' AND to_status='DISPATCHED') OR (action='CANCEL' AND from_status IS NOT NULL AND from_status='PENDING' AND to_status='CANCELLED') OR (action='REJECT' AND from_status IS NOT NULL AND from_status='PENDING' AND to_status='REJECTED') OR (action='REJECT' AND from_status IS NOT NULL AND from_status='ACCEPTED' AND to_status='REJECTED') OR (action='REJECT' AND from_status IS NOT NULL AND from_status='VERIFIED' AND to_status='REJECTED')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- exception_status_log / 异常状态日志 / C
CREATE TABLE exception_status_log (
  id BIGINT NOT NULL AUTO_INCREMENT,
  exception_order_id BIGINT NOT NULL,
  from_status VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NULL,
  to_status VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  action VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  actor_id BIGINT NOT NULL,
  occurred_at DATETIME(3) NOT NULL,
  remark VARCHAR(500) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_exception_status_log_exception_order_id_to_status (exception_order_id, to_status),
  KEY idx_exception_status_log_exception_order_id_occurred_at_id (exception_order_id, occurred_at, id),
  KEY idx_exception_status_log_actor_id_occurred_at (actor_id, occurred_at),
  CONSTRAINT fk_exception_status_log_exception_order_id FOREIGN KEY (exception_order_id) REFERENCES exception_order (id),
  CONSTRAINT fk_exception_status_log_actor_id FOREIGN KEY (actor_id) REFERENCES sys_user (id),
  CONSTRAINT chk_exception_status_log_transition CHECK (((action='REGISTER' AND from_status IS NULL AND to_status='OPEN') OR (action='START' AND from_status IS NOT NULL AND from_status='OPEN' AND to_status='PROCESSING') OR (action='AUTO_START' AND from_status IS NOT NULL AND from_status='OPEN' AND to_status='PROCESSING') OR (action='CORRECT_ADDRESS' AND from_status IS NOT NULL AND from_status='PROCESSING' AND to_status='RESOLVED') OR (action='AUTO_RESOLVE' AND from_status IS NOT NULL AND from_status='PROCESSING' AND to_status='RESOLVED')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
