
-- Associate synthetic CV files with demonstration applications.

UPDATE placement_student
SET cv_application = 'DEMO002.pdf'
WHERE placement_id = 101
  AND student_id = 2;

UPDATE placement_student
SET cv_application = 'DEMO013.pdf'
WHERE placement_id = 107
  AND student_id = 13;
