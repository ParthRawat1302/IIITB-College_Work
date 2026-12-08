-- OAuth test faculty accounts. Their Google account email must exactly match Employees.email.
INSERT INTO employees (employee_id, first_name, last_name, email, title, photograph_path, version)
SELECT 'FAC-1001', 'Asha', 'Verma', 'rawatrawat1302@gmail.com', 'Professor', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM employees WHERE employee_id = 'FAC-1001');
INSERT INTO employees (employee_id, first_name, last_name, email, title, photograph_path, version)
SELECT 'FAC-1002', 'Rohan', 'Mehta', 'parthrawat13022004@gmail.com', 'Associate Professor', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM employees WHERE employee_id = 'FAC-1002');
INSERT INTO employees (employee_id, first_name, last_name, email, title, photograph_path, version)
SELECT 'ADMIN-1001', 'Parth', 'Rawat', 'parthrawat0987654321@gmail.com', 'ADMIN', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM employees WHERE email = 'parthrawat0987654321@gmail.com');

INSERT INTO courses (course_id, course_code, name, faculty, active)
SELECT 101, 'CSE501', 'Advanced Algorithms', 'FAC-1001', TRUE WHERE NOT EXISTS (SELECT 1 FROM courses WHERE course_id = 101);
INSERT INTO courses (course_id, course_code, name, faculty, active)
SELECT 102, 'CSE513', 'Enterprise Software Development', 'FAC-1001', TRUE WHERE NOT EXISTS (SELECT 1 FROM courses WHERE course_id = 102);
INSERT INTO courses (course_id, course_code, name, faculty, active)
SELECT 103, 'CSE521', 'Machine Learning', 'FAC-1002', TRUE WHERE NOT EXISTS (SELECT 1 FROM courses WHERE course_id = 103);
INSERT INTO courses (course_id, course_code, name, faculty, active)
SELECT 104, 'CSE531', 'Distributed Systems', NULL, TRUE WHERE NOT EXISTS (SELECT 1 FROM courses WHERE course_id = 104);
INSERT INTO courses (course_id, course_code, name, faculty, active)
SELECT 105, 'CSE541', 'Database Management Systems', NULL, TRUE WHERE NOT EXISTS (SELECT 1 FROM courses WHERE course_id = 105);
INSERT INTO courses (course_id, course_code, name, faculty, active)
SELECT 106, 'CSE551', 'Computer Networks', NULL, TRUE WHERE NOT EXISTS (SELECT 1 FROM courses WHERE course_id = 106);
INSERT INTO courses (course_id, course_code, name, faculty, active)
SELECT 107, 'CSE561', 'Cloud Computing', NULL, TRUE WHERE NOT EXISTS (SELECT 1 FROM courses WHERE course_id = 107);
INSERT INTO courses (course_id, course_code, name, faculty, active)
SELECT 108, 'CSE571', 'Information Security', NULL, TRUE WHERE NOT EXISTS (SELECT 1 FROM courses WHERE course_id = 108);
INSERT INTO courses (course_id, course_code, name, faculty, active)
SELECT 109, 'CSE581', 'Data Mining', NULL, TRUE WHERE NOT EXISTS (SELECT 1 FROM courses WHERE course_id = 109);

INSERT INTO course_schedule (id, course_id, day_of_week, start_time, end_time, room)
SELECT 1, 101, 'MONDAY', '09:00:00', '10:30:00', 'A-101' WHERE NOT EXISTS (SELECT 1 FROM course_schedule WHERE id = 1);
INSERT INTO course_schedule (id, course_id, day_of_week, start_time, end_time, room)
SELECT 2, 102, 'WEDNESDAY', '11:00:00', '12:30:00', 'B-204' WHERE NOT EXISTS (SELECT 1 FROM course_schedule WHERE id = 2);
INSERT INTO course_schedule (id, course_id, day_of_week, start_time, end_time, room)
SELECT 3, 103, 'MONDAY', '09:30:00', '11:00:00', 'C-303' WHERE NOT EXISTS (SELECT 1 FROM course_schedule WHERE id = 3);
INSERT INTO course_schedule (id, course_id, day_of_week, start_time, end_time, room)
SELECT 4, 104, 'FRIDAY', '14:00:00', '15:30:00', 'A-105' WHERE NOT EXISTS (SELECT 1 FROM course_schedule WHERE id = 4);
INSERT INTO course_schedule (id, course_id, day_of_week, start_time, end_time, room)
SELECT 5, 105, 'TUESDAY', '09:00:00', '10:30:00', 'B-101' WHERE NOT EXISTS (SELECT 1 FROM course_schedule WHERE id = 5);
INSERT INTO course_schedule (id, course_id, day_of_week, start_time, end_time, room)
SELECT 6, 106, 'THURSDAY', '10:00:00', '11:30:00', 'B-102' WHERE NOT EXISTS (SELECT 1 FROM course_schedule WHERE id = 6);
INSERT INTO course_schedule (id, course_id, day_of_week, start_time, end_time, room)
SELECT 7, 107, 'FRIDAY', '09:00:00', '10:30:00', 'C-201' WHERE NOT EXISTS (SELECT 1 FROM course_schedule WHERE id = 7);
INSERT INTO course_schedule (id, course_id, day_of_week, start_time, end_time, room)
SELECT 8, 108, 'WEDNESDAY', '14:00:00', '15:30:00', 'C-202' WHERE NOT EXISTS (SELECT 1 FROM course_schedule WHERE id = 8);
INSERT INTO course_schedule (id, course_id, day_of_week, start_time, end_time, room)
SELECT 9, 109, 'SATURDAY', '10:00:00', '11:30:00', 'D-101' WHERE NOT EXISTS (SELECT 1 FROM course_schedule WHERE id = 9);

INSERT INTO faculty_courses (id, faculty, course_id)
SELECT 1, 'FAC-1001', 101 WHERE NOT EXISTS (SELECT 1 FROM faculty_courses WHERE course_id = 101);
INSERT INTO faculty_courses (id, faculty, course_id)
SELECT 2, 'FAC-1001', 102 WHERE NOT EXISTS (SELECT 1 FROM faculty_courses WHERE course_id = 102);
INSERT INTO faculty_courses (id, faculty, course_id)
SELECT 3, 'FAC-1002', 103 WHERE NOT EXISTS (SELECT 1 FROM faculty_courses WHERE course_id = 103);

INSERT INTO employee_salary (id, employee_id, payment_date, amount, description)
SELECT 1, 'FAC-1001', DATE '2026-01-31', 95000.00, 'January salary' WHERE NOT EXISTS (SELECT 1 FROM employee_salary WHERE id = 1);

-- Upgrade earlier local seed data without overwriting user-edited names or profile details.
UPDATE employees SET email = 'rawatrawat1302@gmail.com' WHERE employee_id = 'FAC-1001' AND email = 'asha.verma@university.edu';
UPDATE employees SET email = 'parthrawat13022004@gmail.com' WHERE employee_id = 'FAC-1002' AND email = 'rohan.mehta@university.edu';
