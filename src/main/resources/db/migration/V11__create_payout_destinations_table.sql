-- V11__create_payout_destinations_table.sql

-- ===================================================================
--  PAYOUT DESTINATIONS TABLE - One payout destination per payment method per driver
-- ===================================================================

CREATE TABLE payout_destinations (
                                     id BIGSERIAL PRIMARY KEY,
                                     pid VARCHAR(20) UNIQUE NOT NULL,                        -- TSID (Time-Sorted Unique Identifier)

                                     driver_id VARCHAR(30) NOT NULL,
                                     payment_method_id VARCHAR(30) NOT NULL REFERENCES payment_methods(pid),

    -- Mobile Wallet fields (bKash, Nagad, Upay, Rocket)
                                     mobile_number VARCHAR(20),

    -- Bank Account fields
                                     financial_institution_id VARCHAR(30) REFERENCES financial_institutions(pid),
                                     institution_branch_id VARCHAR(30) REFERENCES institution_branches(pid),
                                     geographic_region_id VARCHAR(30) REFERENCES geographic_regions(pid),

                                     account_number VARCHAR(50),
                                     account_holder_name VARCHAR(100),
                                     routing_number VARCHAR(50),

    -- Status
                                     is_primary BOOLEAN DEFAULT FALSE,
                                     is_active BOOLEAN DEFAULT TRUE,

    -- Audit fields
                                     created_by VARCHAR(100) NOT NULL,
                                     created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                                     updated_by VARCHAR(100),
                                     updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    -- KEY CONSTRAINT: One destination per payment method per driver
                                     CONSTRAINT uk_driver_payment_method UNIQUE (driver_id, payment_method_id)
);

-- Only one primary destination per driver
CREATE UNIQUE INDEX idx_payout_destinations_primary
    ON payout_destinations(driver_id)
    WHERE is_primary = TRUE;

-- Performance indexes
CREATE INDEX idx_payout_destinations_driver ON payout_destinations(driver_id, is_active);
CREATE INDEX idx_payout_destinations_payment_method ON payout_destinations(payment_method_id);