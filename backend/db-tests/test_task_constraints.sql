BEGIN;

-- TEST SETUP: create temporary users, project, and memberships.
INSERT INTO users (name, email, password_hash)
VALUES
    ('Test Owner', 'owner@test.local', 'dummy_hash'),
    ('Test Member', 'member@test.local', 'dummy_hash'),
    ('Non Member', 'outsider@test.local', 'dummy_hash');

INSERT INTO projects (name)
VALUES ('Test Project');

INSERT INTO project_members (project_id, user_id, role)
SELECT
    p.id,
    u.id,
    CASE
        WHEN u.email = 'owner@test.local' THEN 'OWNER'
        ELSE 'MEMBER'
    END
FROM projects AS p
CROSS JOIN users AS u
WHERE p.name = 'Test Project'
  AND u.email IN ('owner@test.local', 'member@test.local');

-- TEST 1: A valid task should be inserted with default status/priority.
INSERT INTO tasks (project_id, assignee_id, title)
SELECT p.id, u.id, 'Valid task'
FROM projects AS p
JOIN users AS u ON u.email = 'member@test.local'
WHERE p.name = 'Test Project';

SELECT 'Valid task inserted' AS test_result,
       id, title, status, priority
FROM tasks
WHERE title = 'Valid task';

-- TEST 2: Invalid status must be rejected (CHECK constraint).
DO $$
BEGIN
    INSERT INTO tasks (project_id, title, status)
    SELECT id, 'Invalid status task', 'BLOCKED'
    FROM projects
    WHERE name = 'Test Project';

    RAISE EXCEPTION 'TEST FAILED: invalid status was accepted';
EXCEPTION
    WHEN check_violation THEN
        RAISE NOTICE 'TEST PASSED: invalid status was rejected';
END
$$;

-- TEST 3: Invalid priority must be rejected (CHECK constraint).
DO $$
BEGIN
    INSERT INTO tasks (project_id, title, priority)
    SELECT id, 'Invalid priority task', 'URGENT'
    FROM projects
    WHERE name = 'Test Project';

    RAISE EXCEPTION 'TEST FAILED: invalid priority was accepted';
EXCEPTION
    WHEN check_violation THEN
        RAISE NOTICE 'TEST PASSED: invalid priority was rejected';
END
$$;

-- TEST 4: Blank title must be rejected (CHECK constraint).
DO $$
BEGIN
    INSERT INTO tasks (project_id, title)
    SELECT id, '   '
    FROM projects
    WHERE name = 'Test Project';

    RAISE EXCEPTION 'TEST FAILED: blank title was accepted';
EXCEPTION
    WHEN check_violation THEN
        RAISE NOTICE 'TEST PASSED: blank title was rejected';
END
$$;

-- TEST 5: A user who is not a member of the project cannot be assigned.
DO $$
BEGIN
    INSERT INTO tasks (project_id, assignee_id, title)
    SELECT p.id, u.id, 'Invalid assignee task'
    FROM projects AS p
    CROSS JOIN users AS u
    WHERE p.name = 'Test Project'
      AND u.email = 'outsider@test.local';

    RAISE EXCEPTION 'TEST FAILED: non-member assignment was accepted';
EXCEPTION
    WHEN foreign_key_violation THEN
        RAISE NOTICE 'TEST PASSED: non-member assignment was rejected';
END
$$;

-- ROLLBACK: remove all temporary test data.
ROLLBACK;
