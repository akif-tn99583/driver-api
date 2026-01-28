-- V10__create_institution_branches_table.sql

-- ===================================================================
--  INSTITUTION BRANCHES TABLE - Financial Institution Branches/Offices
-- ===================================================================

CREATE TABLE institution_branches (
                                      id BIGSERIAL PRIMARY KEY,
                                      pid VARCHAR(20) UNIQUE NOT NULL,                        -- TSID (Time-Sorted Unique Identifier)

                                      institution_id VARCHAR(30) NOT NULL,
                                      region_id VARCHAR(30) NOT NULL,

    -- Branch details
                                      branch_name VARCHAR(200) NOT NULL,
                                      branch_code VARCHAR(50), -- Internal bank branch code
                                      branch_type VARCHAR(30) DEFAULT 'FULL_SERVICE', -- FULL_SERVICE, LIMITED_SERVICE, ATM_ONLY

    -- SWIFT and routing
                                      bic_code VARCHAR(11), -- Branch-specific BIC if different from institution
                                      routing_number VARCHAR(50), -- ACH routing, sort code, etc.
                                      clearing_code VARCHAR(50), -- Local clearing system code
                                      iban_country_code VARCHAR(2), -- For IBAN generation
                                      iban_check_digits VARCHAR(2),

    -- Address (structured for international compliance)
                                      address_line1 VARCHAR(200),
                                      address_line2 VARCHAR(200),
                                      city VARCHAR(100),
                                      postal_code VARCHAR(20),
                                      region_subdivision VARCHAR(100), -- State/Province within region

    -- Contact
                                      phone_number VARCHAR(50),
                                      email_address VARCHAR(200),
                                      website_url VARCHAR(500),

    -- Operational
                                      operating_hours JSONB, -- Flexible schedule storage
                                      is_active BOOLEAN DEFAULT TRUE,

    -- Geographic
                                      latitude DECIMAL(10, 8),
                                      longitude DECIMAL(11, 8),
                                      version_number INTEGER DEFAULT 1,

    -- Audit fields
                                      created_by VARCHAR(100) NOT NULL,
                                      created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                                      updated_by VARCHAR(100),
                                      updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

                                      CONSTRAINT chk_branch_bic_format CHECK (bic_code IS NULL OR bic_code ~ '^[A-Z]{6}[A-Z0-9]{2}([A-Z0-9]{3})?$')
);

-- Performance indexes
CREATE INDEX idx_institution_branches_institution ON institution_branches(institution_id, is_active);
CREATE INDEX idx_institution_branches_region ON institution_branches(region_id, is_active);
CREATE INDEX idx_institution_branches_pid ON institution_branches(pid);