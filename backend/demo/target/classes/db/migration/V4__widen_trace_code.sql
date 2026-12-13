ALTER TABLE transport_batches
  DROP FOREIGN KEY fk_transport_batches_milk_source_records_trace_code;

ALTER TABLE processing_batch_sources
  DROP FOREIGN KEY fk_pbs_trace;

ALTER TABLE milk_source_records
  MODIFY COLUMN trace_code VARCHAR(78) NOT NULL;

ALTER TABLE transport_batches
  MODIFY COLUMN trace_code VARCHAR(78) NOT NULL;

ALTER TABLE processing_batch_sources
  MODIFY COLUMN trace_code VARCHAR(78) NOT NULL;

ALTER TABLE transport_batches
  ADD CONSTRAINT fk_transport_batches_milk_source_records_trace_code FOREIGN KEY (trace_code) REFERENCES milk_source_records (trace_code)
    ON UPDATE CASCADE
    ON DELETE RESTRICT;

ALTER TABLE processing_batch_sources
  ADD CONSTRAINT fk_pbs_trace FOREIGN KEY (trace_code) REFERENCES milk_source_records (trace_code)
    ON UPDATE CASCADE
    ON DELETE RESTRICT;
