-- V24__create_questionnaire_table.sql

CREATE TABLE questionnaire (
    id BIGSERIAL PRIMARY KEY,
    question_type VARCHAR(50) NOT NULL,              -- e.g., "MULTIPLE_CHOICE", "SHORT_ANSWER", "TEXT"
    question_key VARCHAR(100) UNIQUE NOT NULL,       -- used as input name (e.g., id_name_match)
    question_text TEXT NOT NULL,
    required BOOLEAN DEFAULT TRUE,
    options TEXT,                                    -- JSON array like '["yes", "no", "na"]'
    order_index INT NOT NULL DEFAULT 0,

    -- Auditing
    created_by VARCHAR(50),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_by VARCHAR(50),
    updated_at TIMESTAMP WITH TIME ZONE
);

-- 🪪 Identity Verification
INSERT INTO questionnaire (question_type, question_key, question_text, options, order_index, created_at)
VALUES
('MULTIPLE_CHOICE', 'id_name_match', 'Does the name on the identity document match the driver’s declared name?', '["yes", "no"]', 1, CURRENT_TIMESTAMP),
('MULTIPLE_CHOICE', 'id_valid', 'Is the identity document valid and not expired?', '["yes", "no"]', 2, CURRENT_TIMESTAMP);

-- 🚘 License Verification
INSERT INTO questionnaire (question_type, question_key, question_text, options, order_index, created_at)
VALUES
('MULTIPLE_CHOICE', 'license_category_match', 'Does the license category match the declared service type (Car/Bike/CNG)?', '["yes", "no", "na"]', 1, CURRENT_TIMESTAMP),
('MULTIPLE_CHOICE', 'license_valid', 'Is the license currently valid and not expired?', '["yes", "no", "na"]', 2, CURRENT_TIMESTAMP);

-- 📑 Additional Info Verification
INSERT INTO questionnaire (question_type, question_key, question_text, options, order_index, created_at)
VALUES
('MULTIPLE_CHOICE', 'additional_info_match', 'If additional documents are provided, do they match the driver’s details?', '["yes", "no", "na"]', 1, CURRENT_TIMESTAMP);

-- 📊 Overall Assessment
INSERT INTO questionnaire (question_type, question_key, question_text, options, order_index, created_at)
VALUES
('MULTIPLE_CHOICE', 'overall_recommendation', 'Based on your review, what is your final recommendation for this driver?', '["approve", "reject", "review"]', 1, CURRENT_TIMESTAMP);
