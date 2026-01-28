-- V29__update_questionnaire_table.sql
-- Purpose: Add is_active column to questionnaire table with default value false

ALTER TABLE questionnaire
ADD COLUMN is_active BOOLEAN DEFAULT TRUE;