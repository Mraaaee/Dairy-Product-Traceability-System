CREATE TABLE IF NOT EXISTS processing_batch_sources (
  processing_batch_id VARCHAR(64) NOT NULL,
  trace_code VARCHAR(78) NOT NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (processing_batch_id, trace_code),
  KEY idx_processing_batch_sources_trace_code (trace_code),
  CONSTRAINT fk_pbs_batch FOREIGN KEY (processing_batch_id) REFERENCES processing_batches (id)
    ON UPDATE CASCADE
    ON DELETE CASCADE,
  CONSTRAINT fk_pbs_trace FOREIGN KEY (trace_code) REFERENCES milk_source_records (trace_code)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
