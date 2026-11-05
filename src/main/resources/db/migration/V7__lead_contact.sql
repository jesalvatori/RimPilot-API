-- Optional customer identification, stored privately in the local database.
ALTER TABLE sales_leads
  ADD COLUMN customer_name VARCHAR(160),
  ADD COLUMN customer_email VARCHAR(254),
  ADD COLUMN customer_phone VARCHAR(50);
