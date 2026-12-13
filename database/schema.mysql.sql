CREATE DATABASE IF NOT EXISTS dairy_trace
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE dairy_trace;

CREATE TABLE IF NOT EXISTS enterprises (
  id VARCHAR(64) NOT NULL,
  name VARCHAR(191) NOT NULL,
  license_name VARCHAR(255) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  UNIQUE KEY uk_enterprises_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS users (
  id VARCHAR(64) NOT NULL,
  email VARCHAR(191) NOT NULL,
  phone VARCHAR(32) NULL,
  password VARCHAR(255) NOT NULL,
  role ENUM('farm','factory','logistics','sales','consumer','admin') NOT NULL,
  enterprise_id VARCHAR(64) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  UNIQUE KEY uk_users_email (email),
  UNIQUE KEY uk_users_phone (phone),
  KEY idx_users_role (role),
  KEY idx_users_enterprise_id (enterprise_id),
  CONSTRAINT fk_users_enterprises_enterprise_id FOREIGN KEY (enterprise_id) REFERENCES enterprises (id)
    ON UPDATE CASCADE
    ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS sessions (
  token VARCHAR(64) NOT NULL,
  user_id VARCHAR(64) NOT NULL,
  expires_at DATETIME(3) NOT NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (token),
  KEY idx_sessions_user_id (user_id),
  KEY idx_sessions_expires_at (expires_at),
  CONSTRAINT fk_sessions_users_user_id FOREIGN KEY (user_id) REFERENCES users (id)
    ON UPDATE CASCADE
    ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS milk_source_records (
  id VARCHAR(64) NOT NULL,
  trace_code VARCHAR(64) NOT NULL,
  cow_id VARCHAR(64) NOT NULL,
  farm_id VARCHAR(64) NOT NULL,
  milking_time DATETIME(3) NOT NULL,
  fat DECIMAL(6,2) NOT NULL,
  protein DECIMAL(6,2) NOT NULL,
  bacteria INT NOT NULL,
  qualified TINYINT(1) NOT NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  UNIQUE KEY uk_milk_source_records_trace_code (trace_code),
  KEY idx_milk_source_records_farm_id (farm_id),
  KEY idx_milk_source_records_cow_id (cow_id),
  KEY idx_milk_source_records_milking_time (milking_time),
  KEY idx_milk_source_records_qualified (qualified)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS transport_batches (
  id VARCHAR(64) NOT NULL,
  trace_code VARCHAR(64) NOT NULL,
  cold_chain_temp DECIMAL(5,2) NOT NULL,
  vehicle_info VARCHAR(255) NOT NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  KEY idx_transport_batches_trace_code (trace_code),
  KEY idx_transport_batches_created_at (created_at),
  CONSTRAINT fk_transport_batches_milk_source_records_trace_code FOREIGN KEY (trace_code) REFERENCES milk_source_records (trace_code)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS processing_batches (
  id VARCHAR(64) NOT NULL,
  batch_no VARCHAR(64) NOT NULL,
  additives VARCHAR(255) NOT NULL DEFAULT '',
  microbe_index VARCHAR(64) NOT NULL DEFAULT '',
  nutrition_index VARCHAR(64) NOT NULL DEFAULT '',
  report_name VARCHAR(255) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  UNIQUE KEY uk_processing_batches_batch_no (batch_no),
  KEY idx_processing_batches_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS processing_batch_sources (
  processing_batch_id VARCHAR(64) NOT NULL,
  trace_code VARCHAR(64) NOT NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (processing_batch_id, trace_code),
  KEY idx_processing_batch_sources_trace_code (trace_code),
  CONSTRAINT fk_processing_batch_sources_processing_batches_processing_batch_id FOREIGN KEY (processing_batch_id) REFERENCES processing_batches (id)
    ON UPDATE CASCADE
    ON DELETE CASCADE,
  CONSTRAINT fk_processing_batch_sources_milk_source_records_trace_code FOREIGN KEY (trace_code) REFERENCES milk_source_records (trace_code)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS quality_reports (
  id VARCHAR(64) NOT NULL,
  processing_batch_id VARCHAR(64) NOT NULL,
  report_name VARCHAR(255) NULL,
  microbe_index VARCHAR(64) NULL,
  nutrition_index VARCHAR(64) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  KEY idx_quality_reports_processing_batch_id (processing_batch_id),
  KEY idx_quality_reports_created_at (created_at),
  CONSTRAINT fk_quality_reports_processing_batches_processing_batch_id FOREIGN KEY (processing_batch_id) REFERENCES processing_batches (id)
    ON UPDATE CASCADE
    ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS warehouse_records (
  id VARCHAR(64) NOT NULL,
  batch_no VARCHAR(64) NOT NULL,
  temperature DECIMAL(5,2) NOT NULL,
  humidity DECIMAL(5,2) NOT NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  KEY idx_warehouse_records_batch_no (batch_no),
  KEY idx_warehouse_records_created_at (created_at),
  CONSTRAINT fk_warehouse_records_processing_batches_batch_no FOREIGN KEY (batch_no) REFERENCES processing_batches (batch_no)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS delivery_updates (
  id VARCHAR(64) NOT NULL,
  batch_no VARCHAR(64) NOT NULL,
  receiver_info VARCHAR(255) NOT NULL,
  geo_info VARCHAR(255) NOT NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  KEY idx_delivery_updates_batch_no (batch_no),
  KEY idx_delivery_updates_created_at (created_at),
  CONSTRAINT fk_delivery_updates_processing_batches_batch_no FOREIGN KEY (batch_no) REFERENCES processing_batches (batch_no)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS sales_links (
  id VARCHAR(64) NOT NULL,
  batch_no VARCHAR(64) NOT NULL,
  shelf_location VARCHAR(255) NOT NULL,
  promotion VARCHAR(255) NOT NULL DEFAULT '',
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  KEY idx_sales_links_batch_no (batch_no),
  KEY idx_sales_links_created_at (created_at),
  CONSTRAINT fk_sales_links_processing_batches_batch_no FOREIGN KEY (batch_no) REFERENCES processing_batches (batch_no)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS complaints (
  id VARCHAR(64) NOT NULL,
  trace_or_batch VARCHAR(64) NOT NULL,
  content TEXT NOT NULL,
  status ENUM('待处理','处理中','已解决') NOT NULL DEFAULT '待处理',
  reporter_user_id VARCHAR(64) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  KEY idx_complaints_trace_or_batch (trace_or_batch),
  KEY idx_complaints_status (status),
  KEY idx_complaints_created_at (created_at),
  CONSTRAINT fk_complaints_users_reporter_user_id FOREIGN KEY (reporter_user_id) REFERENCES users (id)
    ON UPDATE CASCADE
    ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS complaint_status_logs (
  id BIGINT NOT NULL AUTO_INCREMENT,
  complaint_id VARCHAR(64) NOT NULL,
  old_status ENUM('待处理','处理中','已解决') NULL,
  new_status ENUM('待处理','处理中','已解决') NOT NULL,
  changed_by_user_id VARCHAR(64) NULL,
  changed_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  KEY idx_complaint_status_logs_complaint_id (complaint_id),
  KEY idx_complaint_status_logs_changed_at (changed_at),
  CONSTRAINT fk_complaint_status_logs_complaints_complaint_id FOREIGN KEY (complaint_id) REFERENCES complaints (id)
    ON UPDATE CASCADE
    ON DELETE CASCADE,
  CONSTRAINT fk_complaint_status_logs_users_changed_by_user_id FOREIGN KEY (changed_by_user_id) REFERENCES users (id)
    ON UPDATE CASCADE
    ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS alerts (
  id VARCHAR(64) NOT NULL,
  type ENUM('原奶不合格','运输温度异常','仓储环境异常') NOT NULL,
  ref VARCHAR(64) NOT NULL,
  message VARCHAR(255) NOT NULL,
  resolved TINYINT(1) NOT NULL DEFAULT 0,
  resolved_at DATETIME(3) NULL,
  resolved_by_user_id VARCHAR(64) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  KEY idx_alerts_ref (ref),
  KEY idx_alerts_type (type),
  KEY idx_alerts_resolved_created_at (resolved, created_at),
  CONSTRAINT fk_alerts_users_resolved_by_user_id FOREIGN KEY (resolved_by_user_id) REFERENCES users (id)
    ON UPDATE CASCADE
    ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS trace_queries (
  id BIGINT NOT NULL AUTO_INCREMENT,
  query_code VARCHAR(64) NOT NULL,
  queried_by_user_id VARCHAR(64) NULL,
  result_event_count INT NOT NULL DEFAULT 0,
  result_json JSON NULL,
  queried_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  KEY idx_trace_queries_query_code (query_code),
  KEY idx_trace_queries_queried_at (queried_at),
  CONSTRAINT fk_trace_queries_users_queried_by_user_id FOREIGN KEY (queried_by_user_id) REFERENCES users (id)
    ON UPDATE CASCADE
    ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS dashboard_metrics_daily (
  day DATE NOT NULL,
  milk_total INT NOT NULL DEFAULT 0,
  milk_unqualified INT NOT NULL DEFAULT 0,
  transport_abnormal INT NOT NULL DEFAULT 0,
  warehouse_abnormal INT NOT NULL DEFAULT 0,
  complaints_new INT NOT NULL DEFAULT 0,
  alerts_new INT NOT NULL DEFAULT 0,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (day)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
