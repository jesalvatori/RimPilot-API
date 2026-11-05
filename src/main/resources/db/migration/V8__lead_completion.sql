-- Completion is independent of the sales outcome: SENT, ACCEPTED or REJECTED.
-- Keeps the inquiry history and allows reopening without losing its stage.
ALTER TABLE sales_leads ADD COLUMN completed_at TIMESTAMP;
CREATE INDEX idx_sales_leads_completed_at ON sales_leads(completed_at);
