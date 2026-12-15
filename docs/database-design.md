# CEMS 数据库详细设计 V1.0

输入：CEMS_01_开发基线与需求规格_V1.0（P2–P8）、JavaWeb 期末专项方案。MySQL 8.0.16+；原生验证待执行；SQLite 兼容检查已执行。

所有列和约束与 schema.sql 同源生成。ASCII 表示 CHARACTER SET ascii COLLATE ascii_bin；所有外键引用主键，默认无级联。

## ER 收件及公共基础数据
```mermaid
erDiagram
  sys_role ||--o{ sys_user : "role_id"
  express_company ||--o{ receive_order : "company_id"
  sys_user ||--o{ receive_order : "student_id"
  sys_user ||--o{ receive_order : "created_by"
  sys_user o|--o{ receive_order : "archived_by"
  shelf ||--o{ receive_order : "shelf_id"
  receive_order ||--o| pickup_record : "receive_order_id"
  sys_user ||--o{ pickup_record : "picked_up_by"
  sys_user o|--o{ pickup_record : "signed_by"
  receive_order ||--o{ notification : "receive_order_id"
  sys_user ||--o{ notification : "recipient_id"
  sys_user ||--o{ notification : "created_by"
  receive_order ||--o{ pickup_attempt : "receive_order_id"
  sys_user ||--o{ pickup_attempt : "staff_id"
  receive_order ||--o{ receive_status_log : "receive_order_id"
  sys_user ||--o{ receive_status_log : "actor_id"
```

## ER 寄件业务
```mermaid
erDiagram
  sys_user ||--o{ send_order : "student_id"
  express_company ||--o{ send_order : "company_id"
  send_order ||--o{ send_record : "send_order_id"
  sys_user ||--o{ send_record : "actor_id"
  send_order ||--o{ send_status_log : "send_order_id"
  sys_user ||--o{ send_status_log : "actor_id"
```

## ER 异常业务
```mermaid
erDiagram
  receive_order ||--o{ exception_order : "receive_order_id"
  sys_user ||--o{ exception_order : "opened_by"
  sys_user o|--o{ exception_order : "resolved_by"
  exception_order ||--o{ exception_record : "exception_order_id"
  sys_user ||--o{ exception_record : "actor_id"
  notification o|--o| exception_record : "notification_id"
  exception_order ||--o{ exception_status_log : "exception_order_id"
  sys_user ||--o{ exception_status_log : "actor_id"
```

## sys_role（角色字典）
负责人：C；种子行数：3

| 字段 | 完整类型与默认 | 业务含义 |
|---|---|---|
| id | BIGINT NOT NULL AUTO_INCREMENT | 主键，自增；Java Long |
| code | VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL | 角色编码；固定三值 |
| name | VARCHAR(32) NOT NULL | 角色名称 |

主键：`id`。

| 键或索引 | 字段 / 表达式 |
|---|---|
| uq_sys_role_code | code |
| chk_sys_role_code | `code IN ('STUDENT','STAFF','ADMIN')` |

## sys_user（用户账号）
负责人：C；种子行数：16

| 字段 | 完整类型与默认 | 业务含义 |
|---|---|---|
| id | BIGINT NOT NULL AUTO_INCREMENT | 主键，自增；Java Long |
| role_id | BIGINT NOT NULL | 所属角色；创建后不可修改 |
| username | VARCHAR(40) CHARACTER SET ascii COLLATE ascii_bin NOT NULL | 登录账号；统一小写 ASCII |
| password_hash | VARCHAR(60) CHARACTER SET ascii COLLATE ascii_bin NOT NULL | BCrypt 哈希；绝不返回前端 |
| display_name | VARCHAR(64) NOT NULL | 显示名称（模拟） |
| enabled | TINYINT NOT NULL DEFAULT 1 | 1 启用 / 0 禁用 |
| created_at | DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) | 创建时间 |
| updated_at | DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) | 最后修改时间，由 Service 更新 |

主键：`id`。

| 键或索引 | 字段 / 表达式 |
|---|---|
| fk_sys_user_role_id | role_id → sys_role.id |
| uq_sys_user_username | username |
| idx_sys_user_role_id_enabled_id | role_id, enabled, id |
| chk_sys_user_enabled | `enabled IN (0,1)` |
| chk_sys_user_username | `CHAR_LENGTH(username) BETWEEN 3 AND 40 AND username = LOWER(username)` |
| chk_sys_user_hash_len | `CHAR_LENGTH(password_hash)=60` |
| chk_sys_user_time | `updated_at >= created_at` |

## express_company（快递公司）
负责人：B；种子行数：10

| 字段 | 完整类型与默认 | 业务含义 |
|---|---|---|
| id | BIGINT NOT NULL AUTO_INCREMENT | 主键，自增；Java Long |
| code | VARCHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL | 不可变业务编码 |
| name | VARCHAR(64) NOT NULL | 当前名称，可编辑 |
| enabled | TINYINT NOT NULL DEFAULT 1 | 1 启用 / 0 停用 |
| created_at | DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) | 创建时间 |
| updated_at | DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) | 最后修改时间，由 Service 更新 |

主键：`id`。

| 键或索引 | 字段 / 表达式 |
|---|---|
| uq_express_company_code | code |
| idx_express_company_enabled_id | enabled, id |
| chk_express_company_enabled | `enabled IN (0,1)` |
| chk_express_company_time | `updated_at >= created_at` |

## shelf（货架）
负责人：B；种子行数：10

| 字段 | 完整类型与默认 | 业务含义 |
|---|---|---|
| id | BIGINT NOT NULL AUTO_INCREMENT | 主键，自增；Java Long |
| code | VARCHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL | 不可变业务编码 |
| name | VARCHAR(64) NOT NULL | 当前名称，可编辑 |
| enabled | TINYINT NOT NULL DEFAULT 1 | 1 启用 / 0 停用 |
| created_at | DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) | 创建时间 |
| updated_at | DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) | 最后修改时间，由 Service 更新 |

主键：`id`。

| 键或索引 | 字段 / 表达式 |
|---|---|
| uq_shelf_code | code |
| idx_shelf_enabled_id | enabled, id |
| chk_shelf_enabled | `enabled IN (0,1)` |
| chk_shelf_time | `updated_at >= created_at` |

## receive_order（收件订单）
负责人：A；种子行数：22

| 字段 | 完整类型与默认 | 业务含义 |
|---|---|---|
| id | BIGINT NOT NULL AUTO_INCREMENT | 主键，自增；Java Long |
| company_id | BIGINT NOT NULL | 快递公司 |
| company_name | VARCHAR(64) NOT NULL | 入库时公司名称快照 |
| tracking_no | VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL | 运单号；大小写敏感，去首尾空白 |
| student_id | BIGINT NOT NULL | 已知收件学生；不可改归属 |
| student_name | VARCHAR(64) NOT NULL | 收件学生名称快照 |
| address | VARCHAR(255) NOT NULL | 当前收件地址；仅地址异常结案可修正 |
| shelf_id | BIGINT NOT NULL | 货架 |
| shelf_code | VARCHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL | 货架编码快照 |
| shelf_name | VARCHAR(64) NOT NULL | 货架名称快照 |
| status | VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL | 收件状态；见状态字典 |
| pickup_code | VARCHAR(6) CHARACTER SET ascii COLLATE ascii_bin NULL | 有效六位数字；取件成功置 NULL |
| created_by | BIGINT NOT NULL | 入库工作人员 |
| created_at | DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) | 入库时间 |
| first_notified_at | DATETIME(3) NULL | 首次通知时间；不可重置 |
| archived_by | BIGINT NULL | 归档管理员 |
| archived_at | DATETIME(3) NULL | 归档时间 |

主键：`id`。

| 键或索引 | 字段 / 表达式 |
|---|---|
| fk_receive_order_company_id | company_id → express_company.id |
| fk_receive_order_student_id | student_id → sys_user.id |
| fk_receive_order_shelf_id | shelf_id → shelf.id |
| fk_receive_order_created_by | created_by → sys_user.id |
| fk_receive_order_archived_by | archived_by → sys_user.id |
| uq_receive_order_company_id_tracking_no | company_id, tracking_no |
| uq_receive_order_pickup_code | pickup_code |
| idx_receive_order_student_id_created_at_id | student_id, created_at, id |
| idx_receive_order_status_first_notified_at_id | status, first_notified_at, id |
| idx_receive_order_created_at_id | created_at, id |
| idx_receive_order_tracking_no | tracking_no |
| idx_receive_order_shelf_id_status | shelf_id, status |
| idx_receive_order_created_by | created_by |
| idx_receive_order_archived_by | archived_by |
| chk_receive_order_status | `status IN ('IN_STOCK','NOTIFIED','PICKED_UP','SIGNED','ARCHIVED')` |
| chk_receive_order_code_state | `((status IN ('IN_STOCK','NOTIFIED') AND pickup_code IS NOT NULL AND CHAR_LENGTH(pickup_code)=6 AND pickup_code NOT REGEXP '[^0-9]') OR (status IN ('PICKED_UP','SIGNED','ARCHIVED') AND pickup_code IS NULL))` |
| chk_receive_order_notify_state | `((status='IN_STOCK' AND first_notified_at IS NULL) OR (status<>'IN_STOCK' AND first_notified_at IS NOT NULL AND first_notified_at >= created_at))` |
| chk_receive_order_archive_state | `((status='ARCHIVED' AND archived_by IS NOT NULL AND archived_at IS NOT NULL AND archived_at >= first_notified_at) OR (status<>'ARCHIVED' AND archived_by IS NULL AND archived_at IS NULL))` |

## send_order（寄件订单）
负责人：B；种子行数：15

| 字段 | 完整类型与默认 | 业务含义 |
|---|---|---|
| id | BIGINT NOT NULL AUTO_INCREMENT | 主键，自增；Java Long |
| student_id | BIGINT NOT NULL | 申请学生；不可改归属 |
| company_id | BIGINT NOT NULL | 申请时快递公司 |
| company_name | VARCHAR(64) NOT NULL | 公司名称快照 |
| sender_name | VARCHAR(64) NOT NULL | 寄件人姓名快照 |
| sender_phone | VARCHAR(32) NOT NULL | 寄件人联系号码（模拟） |
| sender_address | VARCHAR(255) NOT NULL | 寄件地址 |
| recipient_name | VARCHAR(64) NOT NULL | 收件人姓名（模拟） |
| recipient_phone | VARCHAR(32) NOT NULL | 收件人联系号码（模拟） |
| recipient_address | VARCHAR(255) NOT NULL | 收件地址 |
| item_description | VARCHAR(255) NOT NULL | 物品描述 |
| status | VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL | 寄件状态 |
| weight_kg | DECIMAL(10,3) NULL | 核验实测重量 kg，正数 |
| fee | DECIMAL(10,2) NULL | 登记费用（元），非支付记录 |
| tracking_no | VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL | 揽收前 NULL；公司内唯一 |
| created_at | DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) | 申请时间 |
| dispatched_at | DATETIME(3) NULL | 发出时间；仅 DISPATCHED 有值 |

主键：`id`。

| 键或索引 | 字段 / 表达式 |
|---|---|
| fk_send_order_student_id | student_id → sys_user.id |
| fk_send_order_company_id | company_id → express_company.id |
| uq_send_order_company_id_tracking_no | company_id, tracking_no |
| idx_send_order_student_id_created_at_id | student_id, created_at, id |
| idx_send_order_status_created_at_id | status, created_at, id |
| idx_send_order_created_at_id | created_at, id |
| idx_send_order_dispatched_at_id | dispatched_at, id |
| idx_send_order_tracking_no | tracking_no |
| chk_send_order_status | `status IN ('PENDING','ACCEPTED','VERIFIED','COLLECTED','DISPATCHED','CANCELLED','REJECTED')` |
| chk_send_order_tracking | `((status IN ('COLLECTED','DISPATCHED') AND tracking_no IS NOT NULL AND CHAR_LENGTH(tracking_no)>0) OR (status NOT IN ('COLLECTED','DISPATCHED') AND tracking_no IS NULL))` |
| chk_send_order_weight_fee | `((status IN ('VERIFIED','COLLECTED','DISPATCHED') AND weight_kg IS NOT NULL AND fee IS NOT NULL AND weight_kg>0 AND fee>=0) OR (status IN ('PENDING','ACCEPTED','CANCELLED') AND weight_kg IS NULL AND fee IS NULL) OR (status='REJECTED' AND ((weight_kg IS NULL AND fee IS NULL) OR (weight_kg IS NOT NULL AND fee IS NOT NULL AND weight_kg>0 AND fee>=0))))` |
| chk_send_order_dispatch | `((status='DISPATCHED' AND dispatched_at IS NOT NULL AND dispatched_at>=created_at) OR (status<>'DISPATCHED' AND dispatched_at IS NULL))` |

## pickup_record（取件与签收记录）
负责人：A；种子行数：12

| 字段 | 完整类型与默认 | 业务含义 |
|---|---|---|
| id | BIGINT NOT NULL AUTO_INCREMENT | 主键，自增；Java Long |
| receive_order_id | BIGINT NOT NULL | 对应收件单；每单最多一条 |
| picked_up_by | BIGINT NOT NULL | 核验工作人员 |
| picked_up_at | DATETIME(3) NOT NULL | 实际交付时间 |
| signed_by | BIGINT NULL | 本人签收学生；未签收为空 |
| signed_at | DATETIME(3) NULL | 签收时间 |

主键：`id`。

| 键或索引 | 字段 / 表达式 |
|---|---|
| fk_pickup_record_receive_order_id | receive_order_id → receive_order.id |
| fk_pickup_record_picked_up_by | picked_up_by → sys_user.id |
| fk_pickup_record_signed_by | signed_by → sys_user.id |
| uq_pickup_record_receive_order_id | receive_order_id |
| idx_pickup_record_picked_up_by | picked_up_by |
| idx_pickup_record_signed_by | signed_by |
| chk_pickup_record_sign | `((signed_by IS NULL AND signed_at IS NULL) OR (signed_by IS NOT NULL AND signed_at IS NOT NULL)) AND (signed_at IS NULL OR signed_at>=picked_up_at)` |

## notification（站内通知）
负责人：A；种子行数：30

| 字段 | 完整类型与默认 | 业务含义 |
|---|---|---|
| id | BIGINT NOT NULL AUTO_INCREMENT | 主键，自增；Java Long |
| receive_order_id | BIGINT NOT NULL | 关联收件订单 |
| recipient_id | BIGINT NOT NULL | 收件学生 |
| kind | VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL | FIRST / OVERDUE_REMINDER / ADDRESS_UPDATED |
| title | VARCHAR(100) NOT NULL | 通知标题，不含取件码 |
| content | VARCHAR(500) NOT NULL | 消息正文，不含取件码 |
| created_by | BIGINT NOT NULL | 通知触发者 |
| created_at | DATETIME(3) NOT NULL | 消息产生时间 |
| read_at | DATETIME(3) NULL | 本人已读时间；未读 NULL |
| first_flag | TINYINT GENERATED ALWAYS AS (CASE WHEN kind='FIRST' THEN 1 ELSE NULL END) STORED | 派生：首次通知标记；禁止应用写入 |

主键：`id`。

| 键或索引 | 字段 / 表达式 |
|---|---|
| fk_notification_receive_order_id | receive_order_id → receive_order.id |
| fk_notification_recipient_id | recipient_id → sys_user.id |
| fk_notification_created_by | created_by → sys_user.id |
| uq_notification_receive_order_id_first_flag | receive_order_id, first_flag |
| idx_notification_recipient_id_read_at_created_at_id | recipient_id, read_at, created_at, id |
| idx_notification_receive_order_id_created_at_id | receive_order_id, created_at, id |
| idx_notification_created_by | created_by |
| chk_notification_kind | `kind IN ('FIRST','OVERDUE_REMINDER','ADDRESS_UPDATED')` |
| chk_notification_read_time | `read_at IS NULL OR read_at>=created_at` |

## pickup_attempt（取件码尝试限制）
负责人：A；种子行数：10

| 字段 | 完整类型与默认 | 业务含义 |
|---|---|---|
| id | BIGINT NOT NULL AUTO_INCREMENT | 主键，自增；Java Long |
| receive_order_id | BIGINT NOT NULL | 收件单 |
| staff_id | BIGINT NOT NULL | 尝试核验的工作人员 |
| failed_count | TINYINT NOT NULL DEFAULT 0 | 连续错误次数 0~5 |
| last_failed_at | DATETIME(3) NULL | 最后一次失败时间；清零时 NULL |
| locked_until | DATETIME(3) NULL | 第五次失败后锁定截止时间 |
| updated_at | DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) | 最近一次更新 |

主键：`id`。

| 键或索引 | 字段 / 表达式 |
|---|---|
| fk_pickup_attempt_receive_order_id | receive_order_id → receive_order.id |
| fk_pickup_attempt_staff_id | staff_id → sys_user.id |
| uq_pickup_attempt_receive_order_id_staff_id | receive_order_id, staff_id |
| idx_pickup_attempt_staff_id_locked_until | staff_id, locked_until |
| chk_pickup_attempt_counter | `((failed_count=0 AND last_failed_at IS NULL AND locked_until IS NULL) OR (failed_count BETWEEN 1 AND 4 AND last_failed_at IS NOT NULL AND locked_until IS NULL) OR (failed_count=5 AND last_failed_at IS NOT NULL AND locked_until IS NOT NULL AND locked_until>last_failed_at))` |
| chk_pickup_attempt_time | `last_failed_at IS NULL OR updated_at>=last_failed_at` |

## exception_order（收件异常工单）
负责人：C；种子行数：16

| 字段 | 完整类型与默认 | 业务含义 |
|---|---|---|
| id | BIGINT NOT NULL AUTO_INCREMENT | 主键，自增；Java Long |
| receive_order_id | BIGINT NOT NULL | 只关联收件单，不关联寄件 |
| type | VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL | ADDRESS_ERROR / OVERDUE |
| status | VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL | OPEN / PROCESSING / RESOLVED |
| reason | VARCHAR(500) NOT NULL | 登记原因（内部备注） |
| opened_by | BIGINT NOT NULL | 登记工作人员 |
| opened_at | DATETIME(3) NOT NULL | 登记时间 |
| resolved_by | BIGINT NULL | 地址结案管理员或触发取件的工作人员 |
| resolved_at | DATETIME(3) NULL | 结案时间 |
| result_summary | VARCHAR(255) NULL | 结案对学生可见的业务结果（不含内部备注） |
| active_flag | TINYINT GENERATED ALWAYS AS (CASE WHEN status IN ('OPEN','PROCESSING') THEN 1 ELSE NULL END) STORED | 未结标记；禁止应用写入 |

主键：`id`。

| 键或索引 | 字段 / 表达式 |
|---|---|
| fk_exception_order_receive_order_id | receive_order_id → receive_order.id |
| fk_exception_order_opened_by | opened_by → sys_user.id |
| fk_exception_order_resolved_by | resolved_by → sys_user.id |
| uq_exception_order_receive_order_id_type_active_flag | receive_order_id, type, active_flag |
| idx_exception_order_status_type_opened_at_id | status, type, opened_at, id |
| idx_exception_order_receive_order_id_opened_at_id | receive_order_id, opened_at, id |
| idx_exception_order_opened_by | opened_by |
| idx_exception_order_resolved_by | resolved_by |
| chk_exception_order_type | `type IN ('ADDRESS_ERROR','OVERDUE')` |
| chk_exception_order_status | `status IN ('OPEN','PROCESSING','RESOLVED')` |
| chk_exception_order_resolved | `((status='RESOLVED' AND resolved_by IS NOT NULL AND resolved_at IS NOT NULL AND resolved_at>=opened_at AND result_summary IS NOT NULL) OR (status<>'RESOLVED' AND resolved_by IS NULL AND resolved_at IS NULL AND result_summary IS NULL))` |

## exception_record（异常处理记录）
负责人：C；种子行数：43

| 字段 | 完整类型与默认 | 业务含义 |
|---|---|---|
| id | BIGINT NOT NULL AUTO_INCREMENT | 主键，自增；Java Long |
| exception_order_id | BIGINT NOT NULL | 异常工单 |
| action | VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL | REGISTER / START / REMIND / CORRECT_ADDRESS / AUTO_START / AUTO_RESOLVE |
| actor_id | BIGINT NOT NULL | 操作人；系统联动记触发者 |
| occurred_at | DATETIME(3) NOT NULL | 处理时间 |
| remark | VARCHAR(500) NOT NULL | 内部处理备注 |
| old_address | VARCHAR(255) NULL | 仅修正地址动作：修改前快照 |
| new_address | VARCHAR(255) NULL | 仅修正地址动作：修改后快照 |
| notification_id | BIGINT NULL | 重通知或地址更新通知；未通知地址修正为空 |

主键：`id`。

| 键或索引 | 字段 / 表达式 |
|---|---|
| fk_exception_record_exception_order_id | exception_order_id → exception_order.id |
| fk_exception_record_actor_id | actor_id → sys_user.id |
| fk_exception_record_notification_id | notification_id → notification.id |
| uq_exception_record_notification_id | notification_id |
| idx_exception_record_exception_order_id_occurred_at_id | exception_order_id, occurred_at, id |
| idx_exception_record_actor_id | actor_id |
| chk_exception_record_action | `action IN ('REGISTER','START','REMIND','CORRECT_ADDRESS','AUTO_START','AUTO_RESOLVE')` |
| chk_exception_record_address | `((action='CORRECT_ADDRESS' AND old_address IS NOT NULL AND new_address IS NOT NULL AND old_address<>new_address) OR (action<>'CORRECT_ADDRESS' AND old_address IS NULL AND new_address IS NULL))` |
| chk_exception_record_notification | `((action='REMIND' AND notification_id IS NOT NULL) OR action='CORRECT_ADDRESS' OR (action NOT IN ('REMIND','CORRECT_ADDRESS') AND notification_id IS NULL))` |

## send_record（寄件处理记录）
负责人：B；种子行数：53

| 字段 | 完整类型与默认 | 业务含义 |
|---|---|---|
| id | BIGINT NOT NULL AUTO_INCREMENT | 主键，自增；Java Long |
| send_order_id | BIGINT NOT NULL | 寄件订单 |
| action | VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL | SUBMIT / ACCEPT / VERIFY / COLLECT / DISPATCH / CANCEL / REJECT |
| actor_id | BIGINT NOT NULL | 操作人 |
| occurred_at | DATETIME(3) NOT NULL | 操作时间 |
| remark | VARCHAR(500) NOT NULL | 操作备注；取消、拒绝原因必填 |
| physical_received | TINYINT NULL | 拒绝动作：此前是否已接收实物 |
| parcel_returned | TINYINT NULL | 拒绝动作：是否已退还实物 |

主键：`id`。

| 键或索引 | 字段 / 表达式 |
|---|---|
| fk_send_record_send_order_id | send_order_id → send_order.id |
| fk_send_record_actor_id | actor_id → sys_user.id |
| uq_send_record_send_order_id_action | send_order_id, action |
| idx_send_record_send_order_id_occurred_at_id | send_order_id, occurred_at, id |
| idx_send_record_actor_id | actor_id |
| chk_send_record_action | `action IN ('SUBMIT','ACCEPT','VERIFY','COLLECT','DISPATCH','CANCEL','REJECT')` |
| chk_send_record_return | `((action='REJECT' AND physical_received IS NOT NULL AND parcel_returned IS NOT NULL AND ((physical_received=0 AND parcel_returned=0) OR (physical_received=1 AND parcel_returned=1))) OR (action<>'REJECT' AND physical_received IS NULL AND parcel_returned IS NULL))` |

## receive_status_log（收件状态日志）
负责人：C/A；种子行数：70

| 字段 | 完整类型与默认 | 业务含义 |
|---|---|---|
| id | BIGINT NOT NULL AUTO_INCREMENT | 主键，自增；Java Long |
| receive_order_id | BIGINT NOT NULL | 所属业务单据；真实外键 |
| from_status | VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NULL | 原状态；创建时 NULL |
| to_status | VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL | 目标状态 |
| action | VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL | 动作编码；AUTO_* 为系统联动 |
| actor_id | BIGINT NOT NULL | 触发操作的登录用户 |
| occurred_at | DATETIME(3) NOT NULL | 服务器事件时间 |
| remark | VARCHAR(500) NOT NULL | 审计备注；学生接口不得透出内部备注 |

主键：`id`。

| 键或索引 | 字段 / 表达式 |
|---|---|
| fk_receive_status_log_receive_order_id | receive_order_id → receive_order.id |
| fk_receive_status_log_actor_id | actor_id → sys_user.id |
| uq_receive_status_log_receive_order_id_to_status | receive_order_id, to_status |
| idx_receive_status_log_receive_order_id_occurred_at_id | receive_order_id, occurred_at, id |
| idx_receive_status_log_actor_id_occurred_at | actor_id, occurred_at |
| chk_receive_status_log_transition | `((action='CREATE' AND from_status IS NULL AND to_status='IN_STOCK') OR (action='NOTIFY' AND from_status IS NOT NULL AND from_status='IN_STOCK' AND to_status='NOTIFIED') OR (action='PICKUP' AND from_status IS NOT NULL AND from_status='NOTIFIED' AND to_status='PICKED_UP') OR (action='SIGN' AND from_status IS NOT NULL AND from_status='PICKED_UP' AND to_status='SIGNED') OR (action='ARCHIVE' AND from_status IS NOT NULL AND from_status='SIGNED' AND to_status='ARCHIVED'))` |

## send_status_log（寄件状态日志）
负责人：C/B；种子行数：53

| 字段 | 完整类型与默认 | 业务含义 |
|---|---|---|
| id | BIGINT NOT NULL AUTO_INCREMENT | 主键，自增；Java Long |
| send_order_id | BIGINT NOT NULL | 所属业务单据；真实外键 |
| from_status | VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NULL | 原状态；创建时 NULL |
| to_status | VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL | 目标状态 |
| action | VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL | 动作编码；AUTO_* 为系统联动 |
| actor_id | BIGINT NOT NULL | 触发操作的登录用户 |
| occurred_at | DATETIME(3) NOT NULL | 服务器事件时间 |
| remark | VARCHAR(500) NOT NULL | 审计备注；学生接口不得透出内部备注 |

主键：`id`。

| 键或索引 | 字段 / 表达式 |
|---|---|
| fk_send_status_log_send_order_id | send_order_id → send_order.id |
| fk_send_status_log_actor_id | actor_id → sys_user.id |
| uq_send_status_log_send_order_id_to_status | send_order_id, to_status |
| idx_send_status_log_send_order_id_occurred_at_id | send_order_id, occurred_at, id |
| idx_send_status_log_actor_id_occurred_at | actor_id, occurred_at |
| chk_send_status_log_transition | `((action='SUBMIT' AND from_status IS NULL AND to_status='PENDING') OR (action='ACCEPT' AND from_status IS NOT NULL AND from_status='PENDING' AND to_status='ACCEPTED') OR (action='VERIFY' AND from_status IS NOT NULL AND from_status='ACCEPTED' AND to_status='VERIFIED') OR (action='COLLECT' AND from_status IS NOT NULL AND from_status='VERIFIED' AND to_status='COLLECTED') OR (action='DISPATCH' AND from_status IS NOT NULL AND from_status='COLLECTED' AND to_status='DISPATCHED') OR (action='CANCEL' AND from_status IS NOT NULL AND from_status='PENDING' AND to_status='CANCELLED') OR (action='REJECT' AND from_status IS NOT NULL AND from_status='PENDING' AND to_status='REJECTED') OR (action='REJECT' AND from_status IS NOT NULL AND from_status='ACCEPTED' AND to_status='REJECTED') OR (action='REJECT' AND from_status IS NOT NULL AND from_status='VERIFIED' AND to_status='REJECTED'))` |

## exception_status_log（异常状态日志）
负责人：C；种子行数：38

| 字段 | 完整类型与默认 | 业务含义 |
|---|---|---|
| id | BIGINT NOT NULL AUTO_INCREMENT | 主键，自增；Java Long |
| exception_order_id | BIGINT NOT NULL | 所属业务单据；真实外键 |
| from_status | VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NULL | 原状态；创建时 NULL |
| to_status | VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL | 目标状态 |
| action | VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL | 动作编码；AUTO_* 为系统联动 |
| actor_id | BIGINT NOT NULL | 触发操作的登录用户 |
| occurred_at | DATETIME(3) NOT NULL | 服务器事件时间 |
| remark | VARCHAR(500) NOT NULL | 审计备注；学生接口不得透出内部备注 |

主键：`id`。

| 键或索引 | 字段 / 表达式 |
|---|---|
| fk_exception_status_log_exception_order_id | exception_order_id → exception_order.id |
| fk_exception_status_log_actor_id | actor_id → sys_user.id |
| uq_exception_status_log_exception_order_id_to_status | exception_order_id, to_status |
| idx_exception_status_log_exception_order_id_occurred_at_id | exception_order_id, occurred_at, id |
| idx_exception_status_log_actor_id_occurred_at | actor_id, occurred_at |
| chk_exception_status_log_transition | `((action='REGISTER' AND from_status IS NULL AND to_status='OPEN') OR (action='START' AND from_status IS NOT NULL AND from_status='OPEN' AND to_status='PROCESSING') OR (action='AUTO_START' AND from_status IS NOT NULL AND from_status='OPEN' AND to_status='PROCESSING') OR (action='CORRECT_ADDRESS' AND from_status IS NOT NULL AND from_status='PROCESSING' AND to_status='RESOLVED') OR (action='AUTO_RESOLVE' AND from_status IS NOT NULL AND from_status='PROCESSING' AND to_status='RESOLVED'))` |

## 事务与服务约束
收件写操作：先锁 receive_order，再按 ID 锁 exception_order，随后 pickup_attempt、记录/通知、日志。寄件先锁 send_order。失败计数独立顶层事务提交，不在持有父锁的事务中另开子事务；成功取件原子清码、写记录及日志、联动超期结案。
角色、归属、首次通知不可改、状态实际转换、历史删除限制、快照不可改等均由 Service 保证。

## 初始化
空库依次运行 schema.sql、seed.sql、verify.sql；不要使用 --force。MySQL 原生测试未执行。
种子时间相对导入基准。三角色字典不虚增；其余表均≥10行。

## 状态矩阵
| 领域 | 动作 | 状态 | 角色 |
|---|---|---|---|
| 收件 | CREATE | ∅ → IN_STOCK | STAFF |
| 收件 | NOTIFY | IN_STOCK → NOTIFIED | STAFF |
| 收件 | PICKUP | NOTIFIED → PICKED_UP | STAFF |
| 收件 | SIGN | PICKED_UP → SIGNED | STUDENT 本人 |
| 收件 | ARCHIVE | SIGNED → ARCHIVED | ADMIN |
| 寄件 | SUBMIT | ∅ → PENDING | STUDENT 本人 |
| 寄件 | ACCEPT | PENDING → ACCEPTED | STAFF |
| 寄件 | VERIFY | ACCEPTED → VERIFIED | STAFF |
| 寄件 | COLLECT | VERIFIED → COLLECTED | STAFF |
| 寄件 | DISPATCH | COLLECTED → DISPATCHED | STAFF |
| 寄件 | CANCEL | PENDING → CANCELLED | STUDENT 本人 |
| 寄件 | REJECT | PENDING / ACCEPTED / VERIFIED → REJECTED | STAFF |
| 异常 | REGISTER | ∅ → OPEN | STAFF |
| 异常 | START / AUTO_START | OPEN → PROCESSING | STAFF |
| 异常 | CORRECT_ADDRESS | PROCESSING → RESOLVED | ADMIN |
| 异常 | AUTO_RESOLVE | PROCESSING → RESOLVED | STAFF（取件联动） |

## 验证记录
SQLite 3.46.1 兼容执行：75/75 通过。非 MySQL 原生验证。
| 检查 | 结果 |
|---|---|
| row_count_sys_role | PASS |
| row_count_sys_user | PASS |
| row_count_express_company | PASS |
| row_count_shelf | PASS |
| row_count_receive_order | PASS |
| row_count_send_order | PASS |
| row_count_pickup_record | PASS |
| row_count_notification | PASS |
| row_count_pickup_attempt | PASS |
| row_count_exception_order | PASS |
| row_count_exception_record | PASS |
| row_count_send_record | PASS |
| row_count_receive_status_log | PASS |
| row_count_send_status_log | PASS |
| row_count_exception_status_log | PASS |
| foreign_key_check | PASS |
| all_16_bcrypt_hashes_verify | PASS |
| receive_pickup_consistency | PASS |
| first_notification_consistency | PASS |
| notification_owner | PASS |
| active_exception_after_pickup | PASS |
| overdue_registration_eligibility | PASS |
| address_history_and_resolution | PASS |
| exception_notification_link | PASS |
| overdue_resolution_matches_pickup | PASS |
| exception_record_role | PASS |
| send_record_role | PASS |
| receive_log_role | PASS |
| student_owner_role | PASS |
| receive_latest_log | PASS |
| receive_log_chain | PASS |
| send_latest_log | PASS |
| send_log_chain | PASS |
| exception_latest_log | PASS |
| exception_log_chain | PASS |
| send_log_record_match | PASS |
| exception_log_record_match | PASS |
| send_rejected_after_verified_return | PASS |
| send_dispatch_record_match | PASS |
| receive_event_times | PASS |
| exception_event_times | PASS |
| verification_attempt_role | PASS |
| duplicate_receive_tracking | PASS |
| duplicate_active_pickup_code | PASS |
| invalid_pickup_code | PASS |
| invalid_state_code | PASS |
| missing_pickup_code | PASS |
| terminal_pickup_code | PASS |
| orphan_student | PASS |
| duplicate_pickup_record | PASS |
| duplicate_first_notice | PASS |
| duplicate_unresolved_exception | PASS |
| duplicate_staff_attempt | PASS |
| attempt_lock_required | PASS |
| send_tracking_before_collection | PASS |
| send_duplicate_tracking | PASS |
| send_negative_fee | PASS |
| send_missing_weight | PASS |
| send_reject_unreturned | PASS |
| illegal_transition_log | PASS |
| duplicate_state_log | PASS |
| unpaired_signature | PASS |
| invalid_exception_result | PASS |
| invalid_notification_read_time | PASS |
| invalid_role | PASS |
| cannot_delete_referenced_user | PASS |
| resolved_history_can_repeat | PASS |
| nullable_tracking_before_collection | PASS |
| historical_code_reusable | PASS |
| cross_direction_tracking_independent | PASS |
| different_active_exception_types_coexist | PASS |
| overdue_count_at_seed_clock | PASS |
| waiting_signature_count | PASS |
| signed_count | PASS |
| atomic_rollback_simulation | PASS |
