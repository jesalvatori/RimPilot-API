ALTER TABLE supplier_prices
ADD COLUMN pricing_unit VARCHAR(20) NOT NULL DEFAULT 'UNIT',
ADD COLUMN units_in_price INTEGER NOT NULL DEFAULT 1;

ALTER TABLE supplier_prices
ADD CONSTRAINT chk_units_in_price
CHECK (units_in_price > 0);

ALTER TABLE supplier_prices
ADD CONSTRAINT chk_pricing_unit
CHECK (pricing_unit IN ('UNIT', 'SET', 'LOT'));