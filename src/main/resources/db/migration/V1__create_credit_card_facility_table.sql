CREATE TABLE IF NOT EXISTS credit_card_facility (
    credit_card_facility_reference_id UUID PRIMARY KEY,
    customer_reference_id              VARCHAR(100) NOT NULL,
    product_reference_id               VARCHAR(100) NOT NULL,
    requested_credit_limit             NUMERIC(19, 2) NOT NULL,
    currency                           VARCHAR(3) NOT NULL,
    status                             VARCHAR(20) NOT NULL,
    creation_date_time                 TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_credit_card_facility_customer
    ON credit_card_facility (customer_reference_id);
