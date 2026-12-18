CREATE TABLE IF NOT EXISTS id_allocations (
    name VARCHAR(100) PRIMARY KEY,
    next_id BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE FUNCTION enforce_next_id_increase() RETURNS trigger
LANGUAGE plpgsql
AS $$
BEGIN
    IF NEW.next_id <= OLD.next_id THEN
        RAISE EXCEPTION 'next_id for allocation % must increase (current: %, requested: %)',
            OLD.name, OLD.next_id, NEW.next_id
            USING ERRCODE = 'check_violation';
    END IF;

    RETURN NEW;
END;
$$;

CREATE TRIGGER trg_id_allocations_next_id_increase
BEFORE UPDATE OF next_id ON id_allocations
FOR EACH ROW
EXECUTE FUNCTION enforce_next_id_increase();
