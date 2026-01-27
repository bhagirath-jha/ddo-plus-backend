-- Migration Script: Add isDeleted column for soft delete functionality
-- This script adds the isDeleted column to all master and project tables
-- Run this script in your database before using the updated application

-- Add isDeleted to WTT_Project table
ALTER TABLE "WTT_Project" 
ADD COLUMN IF NOT EXISTS "isDeleted" character varying(255) DEFAULT 'false';

-- Update existing records to have isDeleted = 'false'
UPDATE "WTT_Project" 
SET "isDeleted" = 'false' 
WHERE "isDeleted" IS NULL;

-- Add isDeleted to WTT_Customer table
ALTER TABLE "WTT_Customer" 
ADD COLUMN IF NOT EXISTS "isDeleted" character varying(255) DEFAULT 'false';

-- Update existing records to have isDeleted = 'false'
UPDATE "WTT_Customer" 
SET "isDeleted" = 'false' 
WHERE "isDeleted" IS NULL;

-- Add isDeleted to WTT_BusinessUnit table
ALTER TABLE "WTT_BusinessUnit" 
ADD COLUMN IF NOT EXISTS "isDeleted" character varying(255) DEFAULT 'false';

-- Update existing records to have isDeleted = 'false'
UPDATE "WTT_BusinessUnit" 
SET "isDeleted" = 'false' 
WHERE "isDeleted" IS NULL;

-- Add isDeleted to WTT_Currency table
ALTER TABLE "WTT_Currency" 
ADD COLUMN IF NOT EXISTS "isDeleted" character varying(255) DEFAULT 'false';

-- Update existing records to have isDeleted = 'false'
UPDATE "WTT_Currency" 
SET "isDeleted" = 'false' 
WHERE "isDeleted" IS NULL;

-- Add isDeleted to WTT_PaymentTerm table
ALTER TABLE "WTT_PaymentTerm" 
ADD COLUMN IF NOT EXISTS "isDeleted" character varying(255) DEFAULT 'false';

-- Update existing records to have isDeleted = 'false'
UPDATE "WTT_PaymentTerm" 
SET "isDeleted" = 'false' 
WHERE "isDeleted" IS NULL;

-- Verification: Check that columns were added
SELECT 
    table_name, 
    column_name, 
    data_type 
FROM information_schema.columns 
WHERE table_name IN ('WTT_Project', 'WTT_Customer', 'WTT_BusinessUnit', 'WTT_Currency', 'WTT_PaymentTerm')
    AND column_name = 'isDeleted'
ORDER BY table_name;
