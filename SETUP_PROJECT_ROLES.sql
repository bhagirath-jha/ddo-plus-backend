-- ============================================
-- SQL Script to Add Project Roles for Testing
-- ============================================
-- 
-- This script adds the required PROJECT_* roles to a user
-- Replace <USER_ID> with your actual user ID
--
-- To find your user ID, run:
-- SELECT id, email FROM users WHERE email = 'your-email@example.com';
--
-- ============================================

-- Example: Add PROJECT_VIEW role (required for GET /api/projects)
INSERT INTO "rolesUsers" ("userId", "roleName", "default", "createdAt", "updatedAt")
VALUES (
    <USER_ID>,  -- Replace with your user ID
    'PROJECT_VIEW',
    false,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
)
ON CONFLICT ("userId", "roleName") DO NOTHING;

-- Example: Add PROJECT_ADD role (required for POST /api/projects)
INSERT INTO "rolesUsers" ("userId", "roleName", "default", "createdAt", "updatedAt")
VALUES (
    <USER_ID>,  -- Replace with your user ID
    'PROJECT_ADD',
    false,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
)
ON CONFLICT ("userId", "roleName") DO NOTHING;

-- Example: Add PROJECT_EDIT role (required for PUT/DELETE /api/projects/{id})
INSERT INTO "rolesUsers" ("userId", "roleName", "default", "createdAt", "updatedAt")
VALUES (
    <USER_ID>,  -- Replace with your user ID
    'PROJECT_EDIT',
    false,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
)
ON CONFLICT ("userId", "roleName") DO NOTHING;

-- ============================================
-- Quick Setup: Add all project roles at once
-- ============================================
-- Replace <USER_ID> with your actual user ID

INSERT INTO "rolesUsers" ("userId", "roleName", "default", "createdAt", "updatedAt")
VALUES 
    (<USER_ID>, 'PROJECT_VIEW', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (<USER_ID>, 'PROJECT_ADD', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (<USER_ID>, 'PROJECT_EDIT', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT ("userId", "roleName") DO NOTHING;

-- ============================================
-- Verify roles were added
-- ============================================
SELECT "userId", "roleName", "default" 
FROM "rolesUsers" 
WHERE "userId" = <USER_ID>;
