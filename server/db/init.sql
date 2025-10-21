CREATE TABLE IF NOT EXISTS organizations (
  id BIGSERIAL PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  coord_x INTEGER NOT NULL,
  coord_y DOUBLE PRECISION NOT NULL,
  creation_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  official_street VARCHAR(255),
  official_zip_code VARCHAR(30) NOT NULL,
  annual_turnover BIGINT NOT NULL,
  employees_count BIGINT NOT NULL,
  rating DOUBLE PRECISION,
  full_name VARCHAR(1040) UNIQUE,
  type VARCHAR(50),
  postal_street VARCHAR(255),
  postal_zip_code VARCHAR(30) NOT NULL
);

CREATE OR REPLACE FUNCTION count_postal_zip_less_than(p_zip VARCHAR)
RETURNS INTEGER AS $$
BEGIN
  RETURN (SELECT COUNT(*) FROM organizations WHERE postal_zip_code < p_zip);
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

CREATE OR REPLACE FUNCTION swap_addresses_top2()
RETURNS VOID AS $$
DECLARE
  id1 BIGINT;
  id2 BIGINT;
  addr1_street TEXT; addr1_zip TEXT;
BEGIN
  SELECT id INTO id1 FROM organizations ORDER BY annual_turnover DESC LIMIT 1 OFFSET 0;
  SELECT id INTO id2 FROM organizations ORDER BY annual_turnover DESC LIMIT 1 OFFSET 1;
  IF id1 IS NULL OR id2 IS NULL THEN
    RAISE NOTICE 'Not enough organizations to swap';
    RETURN;
  END IF;
  SELECT postal_street, postal_zip_code INTO addr1_street, addr1_zip FROM organizations WHERE id = id1;
  UPDATE organizations SET postal_street = o2.postal_street, postal_zip_code = o2.postal_zip_code FROM (SELECT postal_street, postal_zip_code FROM organizations WHERE id = id2) o2 WHERE id = id1;
  UPDATE organizations SET postal_street = addr1_street, postal_zip_code = addr1_zip WHERE id = id2;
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
BEGIN
  IF p1_zip IS NULL OR length(p1_zip) > 30 OR p2_zip IS NULL OR length(p2_zip) > 30 THEN
    RAISE EXCEPTION 'Invalid zip length (must be 1..30)';
  END IF;

  SELECT id INTO id1 FROM organizations ORDER BY annual_turnover DESC LIMIT 1 OFFSET 0;
  SELECT id INTO id2 FROM organizations ORDER BY annual_turnover DESC LIMIT 1 OFFSET 1;
  IF id1 IS NULL OR id2 IS NULL THEN
    RAISE EXCEPTION 'Not enough organizations to set addresses';
  END IF;

  UPDATE organizations SET postal_street = p1_street, postal_zip_code = p1_zip WHERE id = id1;
  UPDATE organizations SET postal_street = p2_street, postal_zip_code = p2_zip WHERE id = id2;
END;
$$ LANGUAGE plpgsql;
