-- V8__create_financial_institutions_table.sql

-- ===================================================================
--  FINANCIAL INSTITUTIONS TABLE - Banks, EMIs, Payment Service Providers
-- ===================================================================

CREATE TABLE financial_institutions (
                                        id BIGSERIAL PRIMARY KEY,
                                        pid VARCHAR(20) UNIQUE NOT NULL,                        -- TSID (Time-Sorted Unique Identifier)

    -- Standard identifiers
                                        institution_name VARCHAR(200) NOT NULL,
                                        legal_name VARCHAR(300),
                                        bic_code VARCHAR(11) UNIQUE, -- SWIFT BIC
                                        lei_code VARCHAR(20) UNIQUE, -- Legal Entity Identifier (ISO 17442)
                                        national_id VARCHAR(50), -- National bank code/license number

    -- Classification
                                        institution_type VARCHAR(30) NOT NULL CHECK (institution_type IN ('COMMERCIAL_BANK', 'INVESTMENT_BANK', 'CREDIT_UNION', 'EMI', 'PSP', 'FINTECH')),
                                        institution_category VARCHAR(30), -- TIER_1, TIER_2, CHALLENGER, NEOBANK

    -- Geographic and regulatory
                                        country_code VARCHAR(2) NOT NULL,
                                        headquarters_country VARCHAR(2),
                                        primary_regulator VARCHAR(100), -- e.g., 'FCA', 'CFTC', 'ECB', 'Bangladesh Bank'
                                        license_number VARCHAR(100),
                                        license_type VARCHAR(50),

    -- Operational status
                                        operational_status VARCHAR(20) DEFAULT 'ACTIVE' CHECK (operational_status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED', 'UNDER_REVIEW')),
                                        risk_rating VARCHAR(20) DEFAULT 'MEDIUM',
                                        credit_rating VARCHAR(10), -- Moody's, S&P, Fitch ratings

    -- Technical integration
                                        api_base_url VARCHAR(500),
                                        webhook_url VARCHAR(500),
                                        supports_iso20022 BOOLEAN DEFAULT FALSE,
                                        supports_swift BOOLEAN DEFAULT FALSE,

    -- Contact and website
                                        website_url VARCHAR(500),
                                        support_email VARCHAR(200),
                                        support_phone VARCHAR(50),
                                        version_number INTEGER DEFAULT 1,

    -- Audit fields
                                        created_by VARCHAR(100) NOT NULL,
                                        created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                                        updated_by VARCHAR(100),
                                        updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

                                        CONSTRAINT chk_bic_format_fi CHECK (bic_code IS NULL OR bic_code ~ '^[A-Z]{6}[A-Z0-9]{2}([A-Z0-9]{3})?$'),
                                        CONSTRAINT chk_lei_format CHECK (lei_code IS NULL OR lei_code ~ '^[0-9A-Z]{18}[0-9]{2}$')
);

-- Performance indexes
CREATE INDEX idx_financial_institutions_country ON financial_institutions(country_code, operational_status);
CREATE INDEX idx_financial_institutions_bic ON financial_institutions(bic_code) WHERE bic_code IS NOT NULL;
CREATE INDEX idx_financial_institutions_pid ON financial_institutions(pid);