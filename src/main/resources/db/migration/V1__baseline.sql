-- Baseline migration: deliberately empty schema.
-- Runs one real statement so flyway_schema_history records an executed migration.
COMMENT ON SCHEMA public IS 'TicketFlow application schema';
