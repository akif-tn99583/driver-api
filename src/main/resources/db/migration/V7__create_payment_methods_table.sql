-- V7__create_payment_methods_table.sql

-- ===================================================================
--  PAYMENT METHODS TABLE - ISO 20022 compliant
-- ===================================================================

CREATE TABLE payment_methods (
                                 id BIGSERIAL PRIMARY KEY,
                                 pid VARCHAR(20) UNIQUE NOT NULL,                        -- TSID (Time-Sorted Unique Identifier)
                                 method_code VARCHAR(20) NOT NULL,                       -- ISO 20022 codes: CARD, WIRE, TRAN, etc.
                                 method_name VARCHAR(100) NOT NULL,
                                 method_type VARCHAR(20) NOT NULL CHECK (method_type IN ('BANK_TRANSFER', 'MOBILE_MONEY', 'DIGITAL_WALLET', 'CARD', 'CRYPTOCURRENCY')),
                                 method_category VARCHAR(30) NOT NULL, -- CREDIT_TRANSFER, DIRECT_DEBIT, CARD_PAYMENT
                                 country_code VARCHAR(2) NOT NULL,
                                 provider_name VARCHAR(100),
                                 provider_bic VARCHAR(11), -- SWIFT BIC if applicable

    -- Regulatory and compliance
                                 regulatory_status VARCHAR(20) DEFAULT 'APPROVED' CHECK (regulatory_status IN ('APPROVED', 'PENDING', 'SUSPENDED', 'REVOKED')),
                                 compliance_level VARCHAR(20) DEFAULT 'STANDARD', -- STANDARD, ENHANCED, PREMIUM
                                 kyc_required BOOLEAN DEFAULT TRUE,
                                 aml_monitoring BOOLEAN DEFAULT TRUE,
                                 transaction_limit_daily DECIMAL(15,2),
                                 transaction_limit_monthly DECIMAL(15,2),

    -- Technical specifications
                                 api_version VARCHAR(10),
                                 webhook_support BOOLEAN DEFAULT FALSE,
                                 real_time_settlement BOOLEAN DEFAULT FALSE,
                                 settlement_time_hours INTEGER DEFAULT 24,

    -- Display and UX
                                 icon_url VARCHAR(500),
                                 display_order INTEGER DEFAULT 999,
                                 is_active BOOLEAN DEFAULT TRUE,
                                 version_number INTEGER DEFAULT 1,

    -- Audit fields
                                 created_by VARCHAR(100) NOT NULL,
                                 created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                                 updated_by VARCHAR(100),
                                 updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

                                 CONSTRAINT chk_bic_format CHECK (provider_bic IS NULL OR provider_bic ~ '^[A-Z]{6}[A-Z0-9]{2}([A-Z0-9]{3})?$')
);

-- Performance indexes
CREATE INDEX idx_payment_methods_country_active ON payment_methods(country_code, is_active, display_order);
CREATE INDEX idx_payment_methods_type_country ON payment_methods(method_type, country_code) WHERE is_active = TRUE;
CREATE INDEX idx_payment_methods_pid ON payment_methods(pid);