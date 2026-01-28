-- V9__create_geographic_regions_table.sql

-- ===================================================================
--  GEOGRAPHIC REGIONS TABLE - States, Provinces, Districts
-- ===================================================================

CREATE TABLE geographic_regions (
                                    id BIGSERIAL PRIMARY KEY,
                                    pid VARCHAR(20) UNIQUE NOT NULL,                        -- TSID (Time-Sorted Unique Identifier)
                                    region_code VARCHAR(20), -- ISO 3166-2 subdivision code
                                    region_name VARCHAR(200) NOT NULL,
                                    region_type VARCHAR(30) NOT NULL, -- STATE, PROVINCE, DISTRICT, COUNTY, REGION
                                    country_code VARCHAR(2) NOT NULL,
                                    parent_region_id VARCHAR(30) REFERENCES geographic_regions(pid),

    -- Geographic data
                                    latitude DECIMAL(10, 8),
                                    longitude DECIMAL(11, 8),
                                    timezone VARCHAR(50),

    -- Status
                                    is_active BOOLEAN DEFAULT TRUE,
                                    version_number INTEGER DEFAULT 1,

    -- Audit fields
                                    created_by VARCHAR(100) NOT NULL,
                                    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                                    updated_by VARCHAR(100),
                                    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Performance indexes
CREATE INDEX idx_geographic_regions_country ON geographic_regions(country_code, is_active);
CREATE INDEX idx_geographic_regions_parent ON geographic_regions(parent_region_id) WHERE parent_region_id IS NOT NULL;
CREATE INDEX idx_geographic_regions_pid ON geographic_regions(pid);