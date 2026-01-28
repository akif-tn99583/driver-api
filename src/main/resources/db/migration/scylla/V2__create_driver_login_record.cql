-- V2_create_driver_login_record.cql

CREATE TABLE IF NOT EXISTS driver_login_record (
    identifier_type text,
    identifier text,
    login_session_id text,
    event_timestamp timestamp,
    event_type text,
    login_channel text,
    login_medium text,
    campaign_name text,
    preferred_language text,
    city text,
    state text,
    country text,
    device_type text,
    os_version text,
    app_version text,
    first_login_at timestamp,
    kyc_verified boolean,
    kyc_verification_at timestamp,
    kyc_rejection_count int,
    email_verified boolean,
    email_verification_at timestamp,
    mobile_verified boolean,
    mobile_verification_at timestamp,
    referral_login boolean,
    referrer_driver_id text,
    PRIMARY KEY ((identifier_type, identifier), login_session_id, event_timestamp)
);

