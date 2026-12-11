ALTER TABLE payment DROP CONSTRAINT payment_status_check;
ALTER TABLE payment ADD CONSTRAINT payment_status_check
    CHECK (status IN ('PROCESSING', 'APPROVED', 'DECLINED', 'REFUNDED'));

ALTER TABLE payment ADD COLUMN version bigint NOT NULL DEFAULT 0;