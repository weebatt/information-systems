-- Coordinates entity table
CREATE TABLE IF NOT EXISTS coordinates (
  id BIGSERIAL PRIMARY KEY,
  x INTEGER NOT NULL,
  y DOUBLE PRECISION NOT NULL
);

-- Address entity table (used for both official and postal addresses)
CREATE TABLE IF NOT EXISTS addresses (
  id BIGSERIAL PRIMARY KEY,
  street VARCHAR(255),
  zip_code VARCHAR(30) NOT NULL
);

-- Organizations with foreign keys to coordinates and addresses
CREATE TABLE IF NOT EXISTS organizations (
  id BIGSERIAL PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  coordinates_id BIGINT NOT NULL REFERENCES coordinates(id) ON DELETE RESTRICT,
  creation_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  official_address_id BIGINT NOT NULL REFERENCES addresses(id) ON DELETE RESTRICT,
  annual_turnover BIGINT NOT NULL,
  employees_count BIGINT NOT NULL,
  rating DOUBLE PRECISION,
  full_name VARCHAR(1040) UNIQUE,
  type VARCHAR(50),
  postal_address_id BIGINT NOT NULL REFERENCES addresses(id) ON DELETE RESTRICT
);

CREATE OR REPLACE FUNCTION count_postal_zip_less_than(p_zip VARCHAR)
RETURNS INTEGER AS $$
BEGIN
  RETURN (
    SELECT COUNT(*)
    FROM organizations o
    JOIN addresses a ON a.id = o.postal_address_id
    WHERE a.zip_code < p_zip
  );
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION find_by_fullname_substring(p_substr VARCHAR)
RETURNS SETOF organizations AS $$
BEGIN
  RETURN QUERY SELECT * FROM organizations WHERE full_name ILIKE '%' || p_substr || '%';
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION unique_ratings()
RETURNS TABLE(val DOUBLE PRECISION) AS $$
BEGIN
  RETURN QUERY SELECT DISTINCT o.rating AS val FROM organizations o WHERE o.rating IS NOT NULL;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION avg_employees_top10()
RETURNS DOUBLE PRECISION AS $$
BEGIN
  RETURN (SELECT AVG(employees_count) FROM (SELECT employees_count FROM organizations ORDER BY annual_turnover DESC LIMIT 10) sub);
END;
$$ LANGUAGE plpgsql;

-- Import jobs history table
CREATE TABLE IF NOT EXISTS import_jobs (
  id BIGSERIAL PRIMARY KEY,
  username VARCHAR(255) NOT NULL,
  status VARCHAR(32) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  finished_at TIMESTAMP,
  items_added INTEGER,
  error_message TEXT
);

-- Store structured per-item errors for failed imports
ALTER TABLE import_jobs ADD COLUMN IF NOT EXISTS errors_json TEXT;
-- File storage columns for imported file metadata
ALTER TABLE import_jobs ADD COLUMN IF NOT EXISTS file_bucket TEXT;
ALTER TABLE import_jobs ADD COLUMN IF NOT EXISTS file_key TEXT;
ALTER TABLE import_jobs ADD COLUMN IF NOT EXISTS file_name TEXT;
ALTER TABLE import_jobs ADD COLUMN IF NOT EXISTS file_size BIGINT;

CREATE OR REPLACE FUNCTION swap_addresses_top2()
RETURNS VOID AS $$
DECLARE
  id1 BIGINT;
  id2 BIGINT;
  a1 BIGINT;
  a2 BIGINT;
BEGIN
  SELECT id INTO id1 FROM organizations ORDER BY annual_turnover DESC LIMIT 1 OFFSET 0;
  SELECT id INTO id2 FROM organizations ORDER BY annual_turnover DESC LIMIT 1 OFFSET 1;
  IF id1 IS NULL OR id2 IS NULL THEN
    RAISE NOTICE 'Not enough organizations to swap';
    RETURN;
  END IF;
  SELECT postal_address_id INTO a1 FROM organizations WHERE id = id1;
  SELECT postal_address_id INTO a2 FROM organizations WHERE id = id2;
  UPDATE organizations SET postal_address_id = a2 WHERE id = id1;
  UPDATE organizations SET postal_address_id = a1 WHERE id = id2;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION swap_addresses_top2_with(
  p1_street VARCHAR,
  p1_zip VARCHAR,
  p2_street VARCHAR,
  p2_zip VARCHAR
)
RETURNS VOID AS $$
DECLARE
  id1 BIGINT;
  id2 BIGINT;
  a1 BIGINT;
  a2 BIGINT;
BEGIN
  IF p1_zip IS NULL OR length(p1_zip) > 30 OR p2_zip IS NULL OR length(p2_zip) > 30 THEN
    RAISE EXCEPTION 'Invalid zip length (must be 1..30)';
  END IF;

  SELECT id INTO id1 FROM organizations ORDER BY annual_turnover DESC LIMIT 1 OFFSET 0;
  SELECT id INTO id2 FROM organizations ORDER BY annual_turnover DESC LIMIT 1 OFFSET 1;
  IF id1 IS NULL OR id2 IS NULL THEN
    RAISE EXCEPTION 'Not enough organizations to set addresses';
  END IF;

  INSERT INTO addresses(street, zip_code) VALUES (p1_street, p1_zip) RETURNING id INTO a1;
  INSERT INTO addresses(street, zip_code) VALUES (p2_street, p2_zip) RETURNING id INTO a2;

  UPDATE organizations SET postal_address_id = a1 WHERE id = id1;
  UPDATE organizations SET postal_address_id = a2 WHERE id = id2;
END;
$$ LANGUAGE plpgsql;
