-- Remove COURSE and ANNOUNCEMENT from PostCategory
-- These values are no longer valid since courses are now created via POST /courses
-- and community posts are the only type that uses categories

UPDATE posts SET category = 'GENERAL' WHERE category IN ('COURSE', 'ANNOUNCEMENT');

-- Make category nullable so COURSE_ANNOUNCEMENT posts (created via /courses)
-- don't require a category
ALTER TABLE posts MODIFY category VARCHAR(30) NULL;