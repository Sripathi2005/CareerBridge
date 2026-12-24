-- =============================================================================
-- CareerBridge - Development Sample Data
-- Run order: schema.sql -> views.sql -> procedures.sql -> triggers.sql -> sample_data.sql
--
-- DEVELOPMENT-ONLY DEMO CREDENTIALS (BCrypt hashes generated via Spring Security 6.4.5):
--   Placement Officer: officer@careerbridge.edu   / Officer@123
--   Demo Student 1:    ananya.sharma@college.edu  / Student@123  (CSE, verified, 2 offers)
--   Demo Student 2:    rohan.verma@college.edu    / Student@123  (IT, verified)
--   Demo Student 3:    meera.iyer@college.edu     / Student@123  (CSE, unverified)
--   Inactive Student:  inactive.user@college.edu  / Student@123  (INACTIVE account)
-- =============================================================================

SET NAMES utf8mb4;

-- 1. Roles
INSERT INTO roles (role_id, role_name) VALUES
(1, 'STUDENT'),
(2, 'PLACEMENT_OFFICER');

-- 2. Departments (6)
INSERT INTO departments (department_id, code, name) VALUES
(1, 'CSE', 'Computer Science and Engineering'),
(2, 'IT', 'Information Technology'),
(3, 'ECE', 'Electronics and Communication Engineering'),
(4, 'EEE', 'Electrical and Electronics Engineering'),
(5, 'MECH', 'Mechanical Engineering'),
(6, 'CIVIL', 'Civil Engineering');

-- 3. Users (1 officer + 32 students = 33 users)
INSERT INTO users (user_id, full_name, email, password_hash, role_id, account_status) VALUES
(1,  'Dr. Rajesh Kulkarni', 'officer@careerbridge.edu', '$2a$10$TkxpuKbh5tXvFIbmXZM1Lu7aCpYuYntTDSzdVHxmR14.Xq0TZ/OtW', 2, 'ACTIVE'),
(2,  'Ananya Sharma',       'ananya.sharma@college.edu',  '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(3,  'Rohan Verma',         'rohan.verma@college.edu',    '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(4,  'Meera Iyer',          'meera.iyer@college.edu',     '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(5,  'Karthik Reddy',       'karthik.reddy@college.edu',  '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(6,  'Priya Nair',          'priya.nair@college.edu',     '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(7,  'Vikram Desai',        'vikram.desai@college.edu',   '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(8,  'Sneha Patel',         'sneha.patel@college.edu',    '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(9,  'Arjun Menon',         'arjun.menon@college.edu',    '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(10, 'Divya Krishnan',      'divya.krishnan@college.edu', '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(11, 'Siddharth Joshi',     'siddharth.joshi@college.edu','$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(12, 'Neha Gupta',          'neha.gupta@college.edu',     '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(13, 'Aditya Rao',          'aditya.rao@college.edu',     '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(14, 'Kavya Subramanian',   'kavya.s@college.edu',        '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(15, 'Pranav Kulkarni',     'pranav.k@college.edu',       '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(16, 'Ishita Banerjee',     'ishita.b@college.edu',       '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(17, 'Nikhil Agarwal',      'nikhil.a@college.edu',       '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(18, 'Aishwarya Bhat',      'aishwarya.b@college.edu',    '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(19, 'Rahul Tiwari',        'rahul.t@college.edu',        '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(20, 'Pooja Hegde',         'pooja.h@college.edu',        '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(21, 'Manish Pandey',       'manish.p@college.edu',       '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(22, 'Shruti Mishra',       'shruti.m@college.edu',       '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(23, 'Harsh Vardhan',       'harsh.v@college.edu',        '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(24, 'Ritu Choudhary',      'ritu.c@college.edu',         '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(25, 'Deepak Saini',        'deepak.s@college.edu',       '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(26, 'Tanvi Deshmukh',      'tanvi.d@college.edu',        '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(27, 'Varun Malhotra',      'varun.m@college.edu',        '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(28, 'Shreya Sen',          'shreya.s@college.edu',       '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(29, 'Gaurav Khanna',       'gaurav.k@college.edu',       '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(30, 'Bhavana Pillai',      'bhavana.p@college.edu',      '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(31, 'Suresh Kumar',        'suresh.k@college.edu',       '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(32, 'Kiran Gowda',         'kiran.g@college.edu',        '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'ACTIVE'),
(33, 'Inactive Demo',       'inactive.user@college.edu',  '$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y', 1, 'INACTIVE');

-- 4. Students (32)
INSERT INTO students (student_id, user_id, register_number, department_id, phone, date_of_birth, graduation_year, address) VALUES
(1,  2,  'CS2026001', 1, '9876500001', '2004-03-14', 2026, 'Bengaluru, Karnataka'),
(2,  3,  'IT2026001', 2, '9876500002', '2004-07-22', 2026, 'Hyderabad, Telangana'),
(3,  4,  'CS2026002', 1, '9876500003', '2004-01-09', 2026, 'Chennai, Tamil Nadu'),
(4,  5,  'CS2026003', 1, '9876500004', '2004-05-18', 2026, 'Hyderabad, Telangana'),
(5,  6,  'CS2026004', 1, '9876500005', '2004-09-02', 2026, 'Kochi, Kerala'),
(6,  7,  'CS2026005', 1, '9876500006', '2004-11-11', 2026, 'Pune, Maharashtra'),
(7,  8,  'IT2026002', 2, '9876500007', '2004-02-27', 2026, 'Ahmedabad, Gujarat'),
(8,  9,  'IT2026003', 2, '9876500008', '2004-06-15', 2026, 'Thiruvananthapuram, Kerala'),
(9,  10, 'IT2026004', 2, '9876500009', '2004-08-30', 2026, 'Coimbatore, Tamil Nadu'),
(10, 11, 'IT2026005', 2, '9876500010', '2004-04-05', 2026, 'Pune, Maharashtra'),
(11, 12, 'EC2026001', 3, '9876500011', '2004-10-19', 2026, 'New Delhi'),
(12, 13, 'EC2026002', 3, '9876500012', '2004-12-03', 2026, 'Bengaluru, Karnataka'),
(13, 14, 'EC2026003', 3, '9876500013', '2004-03-28', 2026, 'Madurai, Tamil Nadu'),
(14, 15, 'EC2026004', 3, '9876500014', '2004-07-07', 2026, 'Nagpur, Maharashtra'),
(15, 16, 'EC2026005', 3, '9876500015', '2004-05-24', 2026, 'Kolkata, West Bengal'),
(16, 17, 'EE2026001', 4, '9876500016', '2004-09-16', 2026, 'Jaipur, Rajasthan'),
(17, 18, 'EE2026002', 4, '9876500017', '2004-02-12', 2026, 'Mysuru, Karnataka'),
(18, 19, 'EE2026003', 4, '9876500018', '2004-11-29', 2026, 'Lucknow, UP'),
(19, 20, 'EE2026004', 4, '9876500019', '2004-04-21', 2026, 'Mangaluru, Karnataka'),
(20, 21, 'ME2026001', 5, '9876500020', '2004-08-08', 2026, 'Patna, Bihar'),
(21, 22, 'ME2026002', 5, '9876500021', '2004-06-01', 2026, 'Bhopal, MP'),
(22, 23, 'ME2026003', 5, '9876500022', '2004-01-25', 2026, 'Indore, MP'),
(23, 24, 'ME2026004', 5, '9876500023', '2004-10-10', 2026, 'Jaipur, Rajasthan'),
(24, 25, 'CE2026001', 6, '9876500024', '2004-03-03', 2026, 'Chandigarh'),
(25, 26, 'CE2026002', 6, '9876500025', '2004-07-17', 2026, 'Nashik, Maharashtra'),
(26, 27, 'CE2026003', 6, '9876500026', '2004-12-20', 2026, 'Noida, UP'),
(27, 28, 'CS2025001', 1, '9876500027', '2003-05-14', 2025, 'Kolkata, West Bengal'),
(28, 29, 'IT2025001', 2, '9876500028', '2003-09-23', 2025, 'Gurugram, Haryana'),
(29, 30, 'CS2027001', 1, '9876500029', '2005-02-11', 2027, 'Kochi, Kerala'),
(30, 31, 'EC2027001', 3, '9876500030', '2005-06-30', 2027, 'Bengaluru, Karnataka'),
(31, 32, 'ME2025001', 5, '9876500031', '2003-11-05', 2025, 'Mysuru, Karnataka'),
(32, 33, 'CS2026099', 1, '9876500032', '2004-04-04', 2026, 'Bengaluru, Karnataka');

-- 5. Academic Records (mix of verified/unverified and borderline CGPA/backlog cases)
INSERT INTO academic_records (student_id, cgpa, active_backlogs, history_backlogs, tenth_percentage, twelfth_percentage, is_verified, verified_by, verified_at) VALUES
(1,  9.24, 0, 0, 95.40, 94.20, TRUE,  1, NOW()),
(2,  8.65, 0, 0, 91.20, 89.60, TRUE,  1, NOW()),
(3,  8.10, 0, 0, 88.50, 86.00, FALSE, NULL, NULL), -- unverified
(4,  7.45, 0, 1, 82.00, 80.50, TRUE,  1, NOW()),
(5,  8.92, 0, 0, 94.00, 92.50, TRUE,  1, NOW()),
(6,  6.80, 1, 2, 75.00, 72.00, TRUE,  1, NOW()),   -- borderline CGPA + active backlog
(7,  7.95, 0, 0, 87.00, 85.40, TRUE,  1, NOW()),
(8,  6.45, 0, 1, 78.20, 74.00, TRUE,  1, NOW()),   -- below 7.0 cutoff
(9,  8.38, 0, 0, 90.00, 88.80, TRUE,  1, NOW()),
(10, 7.02, 0, 0, 80.10, 79.00, FALSE, NULL, NULL), -- unverified borderline
(11, 8.55, 0, 0, 92.00, 91.00, TRUE,  1, NOW()),
(12, 7.80, 0, 1, 84.50, 81.20, TRUE,  1, NOW()),
(13, 8.15, 0, 0, 89.00, 86.50, TRUE,  1, NOW()),
(14, 6.95, 2, 3, 72.00, 69.50, TRUE,  1, NOW()),   -- high backlogs
(15, 7.60, 0, 0, 85.00, 82.00, FALSE, NULL, NULL),
(16, 7.35, 0, 0, 81.00, 78.50, TRUE,  1, NOW()),
(17, 8.05, 0, 0, 88.00, 87.00, TRUE,  1, NOW()),
(18, 6.20, 1, 2, 70.00, 68.00, TRUE,  1, NOW()),
(19, 7.75, 0, 1, 83.40, 80.10, TRUE,  1, NOW()),
(20, 7.40, 0, 0, 80.00, 77.00, TRUE,  1, NOW()),
(21, 8.20, 0, 0, 88.50, 86.00, TRUE,  1, NOW()),
(22, 6.90, 0, 1, 76.00, 73.50, FALSE, NULL, NULL),
(23, 7.85, 0, 0, 84.00, 81.00, TRUE,  1, NOW()),
(24, 7.50, 0, 0, 82.00, 79.00, TRUE,  1, NOW()),
(25, 7.10, 0, 1, 79.50, 75.00, TRUE,  1, NOW()),
(26, 6.60, 1, 1, 74.00, 71.00, FALSE, NULL, NULL),
(27, 8.80, 0, 0, 92.50, 90.00, TRUE,  1, NOW()),   -- 2025 batch
(28, 8.12, 0, 0, 86.00, 84.00, TRUE,  1, NOW()),   -- 2025 batch
(29, 8.70, 0, 0, 93.00, 91.00, TRUE,  1, NOW()),   -- 2027 batch
(30, 7.90, 0, 0, 85.00, 83.00, TRUE,  1, NOW()),   -- 2027 batch
(31, 7.55, 0, 0, 81.00, 79.00, TRUE,  1, NOW()),   -- 2025 batch
(32, 8.00, 0, 0, 86.00, 84.00, TRUE,  1, NOW());   -- inactive student

-- 6. Skills (15)
INSERT INTO skills (skill_id, skill_name) VALUES
(1, 'Java'),
(2, 'Spring Boot'),
(3, 'SQL'),
(4, 'Python'),
(5, 'Data Structures'),
(6, 'JavaScript'),
(7, 'HTML/CSS'),
(8, 'Docker'),
(9, 'Git'),
(10, 'Linux'),
(11, 'REST APIs'),
(12, 'Machine Learning'),
(13, 'Embedded C'),
(14, 'AutoCAD'),
(15, 'MATLAB');

-- 7. Student Skills
INSERT INTO student_skills (student_id, skill_id, proficiency) VALUES
(1, 1, 'ADVANCED'), (1, 2, 'ADVANCED'), (1, 3, 'ADVANCED'), (1, 5, 'ADVANCED'), (1, 11, 'INTERMEDIATE'),
(2, 1, 'INTERMEDIATE'), (2, 3, 'ADVANCED'), (2, 4, 'INTERMEDIATE'), (2, 6, 'INTERMEDIATE'),
(4, 1, 'INTERMEDIATE'), (4, 3, 'INTERMEDIATE'), (4, 9, 'BEGINNER'),
(5, 4, 'ADVANCED'), (5, 12, 'ADVANCED'), (5, 3, 'INTERMEDIATE'),
(7, 6, 'ADVANCED'), (7, 7, 'ADVANCED'), (7, 9, 'INTERMEDIATE'),
(9, 1, 'ADVANCED'), (9, 2, 'INTERMEDIATE'), (9, 8, 'BEGINNER'),
(11, 13, 'ADVANCED'), (11, 15, 'INTERMEDIATE'), (11, 3, 'BEGINNER'),
(12, 13, 'INTERMEDIATE'), (12, 10, 'INTERMEDIATE'),
(17, 15, 'ADVANCED'), (17, 4, 'INTERMEDIATE'),
(21, 14, 'ADVANCED'), (21, 15, 'INTERMEDIATE'),
(24, 14, 'ADVANCED'),
(27, 1, 'ADVANCED'), (27, 3, 'ADVANCED'), (27, 8, 'INTERMEDIATE'),
(28, 4, 'ADVANCED'), (28, 3, 'INTERMEDIATE');

-- 8. Certifications
INSERT INTO certifications (student_id, title, issuer, issue_date, credential_url) VALUES
(1, 'Oracle Certified Associate Java SE', 'Oracle', '2025-06-15', 'https://example.edu/certs/java-1'),
(1, 'AWS Certified Cloud Practitioner', 'Amazon Web Services', '2025-10-01', 'https://example.edu/certs/aws-1'),
(2, 'SQL Advanced Certification', 'HackerRank', '2025-08-20', NULL),
(5, 'TensorFlow Developer Certificate', 'Google', '2025-09-12', NULL),
(11, 'Embedded Systems Foundations', 'NPTEL', '2025-05-10', NULL),
(21, 'AutoCAD Mechanical Professional', 'Autodesk', '2025-04-02', NULL);

-- 9. Resumes (metadata only for seeded demo records)
INSERT INTO resumes (resume_id, student_id, original_filename, stored_filename, relative_path, content_type, file_size_bytes, is_primary) VALUES
(1,  1,  'Ananya_Sharma_Resume.pdf', 'seed-resume-01.pdf', 'seed-resume-01.pdf', 'application/pdf', 142310, TRUE),
(2,  2,  'Rohan_Verma_Resume.pdf',   'seed-resume-02.pdf', 'seed-resume-02.pdf', 'application/pdf', 128450, TRUE),
(3,  4,  'Karthik_Reddy_Resume.pdf', 'seed-resume-03.pdf', 'seed-resume-03.pdf', 'application/pdf', 119200, TRUE),
(4,  5,  'Priya_Nair_Resume.pdf',    'seed-resume-04.pdf', 'seed-resume-04.pdf', 'application/pdf', 155010, TRUE),
(5,  7,  'Sneha_Patel_Resume.pdf',   'seed-resume-05.pdf', 'seed-resume-05.pdf', 'application/pdf', 132000, TRUE),
(6,  9,  'Divya_Krishnan_Resume.pdf','seed-resume-06.pdf', 'seed-resume-06.pdf', 'application/pdf', 148900, TRUE),
(7,  11, 'Neha_Gupta_Resume.pdf',    'seed-resume-07.pdf', 'seed-resume-07.pdf', 'application/pdf', 124500, TRUE),
(8,  12, 'Aditya_Rao_Resume.pdf',    'seed-resume-08.pdf', 'seed-resume-08.pdf', 'application/pdf', 118000, TRUE),
(9,  17, 'Aishwarya_Bhat_Resume.pdf','seed-resume-09.pdf', 'seed-resume-09.pdf', 'application/pdf', 131000, TRUE),
(10, 21, 'Shruti_Mishra_Resume.pdf', 'seed-resume-10.pdf', 'seed-resume-10.pdf', 'application/pdf', 127000, TRUE),
(11, 24, 'Deepak_Saini_Resume.pdf',  'seed-resume-11.pdf', 'seed-resume-11.pdf', 'application/pdf', 121000, TRUE),
(12, 27, 'Shreya_Sen_Resume.pdf',    'seed-resume-12.pdf', 'seed-resume-12.pdf', 'application/pdf', 141000, TRUE),
(13, 28, 'Gaurav_Khanna_Resume.pdf', 'seed-resume-13.pdf', 'seed-resume-13.pdf', 'application/pdf', 138500, TRUE),
(14, 31, 'Kiran_Gowda_Resume.pdf',   'seed-resume-14.pdf', 'seed-resume-14.pdf', 'application/pdf', 129000, TRUE);

-- 10. Companies (7)
INSERT INTO companies (company_id, company_name, industry, website, location, description, contact_person, contact_email) VALUES
(1, 'Infosys',           'IT Services',            'https://www.infosys.com',     'Bengaluru', 'Global consulting and digital services leader.',       'Sandeep Rao',   'campus@infosys.example'),
(2, 'TCS Digital',       'IT Services',            'https://www.tcs.com',         'Mumbai',    'Digital engineering and enterprise solutions.',        'Anjali Menon',  'talent@tcs.example'),
(3, 'Zoho Corporation',  'Product Software',       'https://www.zoho.com',        'Chennai',   'Cloud-based business software suite.',                 'Prakash Nair',  'careers@zoho.example'),
(4, 'Amazon India',      'E-Commerce & Cloud',     'https://www.amazon.jobs',     'Hyderabad', 'Global technology and AWS engineering hub.',           'Nidhi Kapoor',  'univ@amazon.example'),
(5, 'Bosch Global',      'Automotive & Embedded',  'https://www.bosch.in',        'Bengaluru', 'Mobility solutions and embedded engineering.',         'Vivek Kulkarni','campus@bosch.example'),
(6, 'L&T Engineering',   'Infrastructure & Core',  'https://www.larsentoubro.com','Mumbai',    'Engineering, construction, and heavy manufacturing.',  'Meenakshi Iyer','hr@lnt.example'),
(7, 'Razorpay',          'FinTech',                'https://razorpay.com',        'Bengaluru', 'Payments and banking infrastructure for India.',       'Rohan Mehta',   'grads@razorpay.example');

-- 11. Job Postings (9 drives: mixed statuses including DRAFT, PUBLISHED, CLOSED, CANCELLED, and expired deadline)
INSERT INTO job_postings (job_id, company_id, job_title, job_description, job_location, employment_type, package_min, package_max, graduation_year, application_deadline, status, created_by) VALUES
(1, 4, 'Software Development Engineer I', 'Build scalable backend services for retail and AWS platforms.', 'Hyderabad', 'FULL_TIME',      18.00, 24.00, 2026, '2027-06-30 23:59:00', 'PUBLISHED', 1),
(2, 3, 'Member Technical Staff',          'Full-stack product engineering on Zoho SaaS applications.',     'Chennai',   'FULL_TIME',       8.50, 12.00, 2026, '2027-05-31 23:59:00', 'PUBLISHED', 1),
(3, 1, 'Systems Engineer',                'Enterprise Java, cloud, and database application delivery.',    'Bengaluru', 'FULL_TIME',       4.50,  6.50, 2026, '2027-07-15 23:59:00', 'PUBLISHED', 1),
(4, 2, 'Digital Software Developer',      'Work on analytics, microservices, and web engineering.',        'Mumbai',    'FULL_TIME',       7.00,  9.00, 2026, '2027-06-15 23:59:00', 'PUBLISHED', 1),
(5, 5, 'Embedded Software Engineer',      'Firmware and automotive ECU development in C/MATLAB.',          'Bengaluru', 'INTERNSHIP_PPO',  6.50,  8.50, 2026, '2027-06-20 23:59:00', 'PUBLISHED', 1),
(6, 6, 'Graduate Engineer Trainee',       'Core mechanical and civil design and site engineering.',        'Mumbai',    'FULL_TIME',       6.00,  7.50, 2026, '2027-07-01 23:59:00', 'PUBLISHED', 1),
(7, 7, 'Backend Engineering Intern',      'Build high-throughput payment APIs with Spring Boot and SQL.',  'Bengaluru', 'INTERNSHIP',     10.00, 14.00, 2026, '2025-01-15 23:59:00', 'PUBLISHED', 1), -- expired deadline
(8, 7, 'Platform Engineer (Upcoming)',    'Draft drive for cloud infrastructure engineering role.',        'Bengaluru', 'FULL_TIME',      14.00, 18.00, 2027, '2027-12-31 23:59:00', 'DRAFT',     1),
(9, 1, 'Data Analyst (2025 Batch)',       'Closed drive for 2025 graduating cohort.',                      'Pune',      'FULL_TIME',       6.00,  8.00, 2025, '2025-06-30 23:59:00', 'CLOSED',    1);

-- 12. Job Eligibility
INSERT INTO job_eligibility (job_id, min_cgpa, max_active_backlogs, max_history_backlogs, min_tenth_percentage, min_twelfth_percentage) VALUES
(1, 8.00, 0, 0,    85.00, 85.00),
(2, 7.00, 0, 1,    75.00, 75.00),
(3, 6.50, 0, NULL, NULL,  NULL),
(4, 7.00, 0, 0,    70.00, 70.00),
(5, 7.00, 0, 1,    75.00, 70.00),
(6, 6.50, 0, NULL, NULL,  NULL),
(7, 7.50, 0, 0,    80.00, 80.00),
(8, 7.50, 0, 0,    80.00, 80.00),
(9, 6.50, 0, 1,    NULL,  NULL);

-- 13. Eligible Departments (empty for job 3 = ALL departments!)
INSERT INTO eligible_departments (job_id, department_id) VALUES
(1, 1), (1, 2),
(2, 1), (2, 2), (2, 3),
(4, 1), (4, 2), (4, 3),
(5, 3), (5, 4), (5, 5),
(6, 5), (6, 6),
(7, 1), (7, 2),
(8, 1), (8, 2),
(9, 1), (9, 2), (9, 5);

-- 14. Job Required Skills
INSERT INTO job_required_skills (job_id, skill_id) VALUES
(1, 1), (1, 5), (1, 3), (1, 8), (1, 11),
(2, 1), (2, 3), (2, 6), (2, 7), (2, 9),
(3, 1), (3, 3), (3, 9),
(4, 2), (4, 3), (4, 4), (4, 11),
(5, 13), (5, 15), (5, 10),
(6, 14), (6, 15),
(7, 1), (7, 2), (7, 3), (7, 11),
(8, 8), (8, 10), (8, 4),
(9, 3), (9, 4), (9, 12);

-- 15. Interview Rounds (varying 1–4 rounds per job)
INSERT INTO interview_rounds (round_id, job_id, round_number, round_name, description) VALUES
(1,  1, 1, 'Online Coding Assessment', 'Two DSA problems on arrays, graphs, and DP.'),
(2,  1, 2, 'Technical Interview I',    'Core CS, algorithms, and problem solving.'),
(3,  1, 3, 'Technical Interview II',   'System design fundamentals and databases.'),
(4,  1, 4, 'Bar Raiser / HR Round',    'Leadership principles and final fit.'),
(5,  2, 1, 'Programming Round',        'Aptitude + C/Java coding test.'),
(6,  2, 2, 'Advanced Technical Round', 'Low-level design and SQL queries.'),
(7,  2, 3, 'HR Discussion',            'Offer fitment and joining timeline.'),
(8,  3, 1, 'Aptitude & Technical MCQ', 'Screening test covering SQL and Java.'),
(9,  3, 2, 'Technical & HR Panel',     'Combined final interview.'),
(10, 4, 1, 'Coding & SQL Test',        'Hands-on problem solving.'),
(11, 4, 2, 'Managerial Interview',     'Project deep-dive and behavioral questions.'),
(12, 5, 1, 'Embedded Systems Test',    'Single screening + technical discussion.'),
(13, 6, 1, 'Core Domain Test',         'Mechanical/Civil fundamentals.'),
(14, 6, 2, 'Technical Interview',      'CAD and project evaluation.');

-- 16. Applications (inserted as SELECTED first where offers follow, then updated to OFFERED)
INSERT INTO applications (application_id, student_id, job_id, resume_id, application_status, eligibility_result, eligibility_reasons, cgpa_at_apply, active_backlogs_at_apply, history_backlogs_at_apply, academic_verified_at_apply) VALUES
(1,  1,  1, 1,  'SELECTED',     'ELIGIBLE', NULL, 9.24, 0, 0, TRUE), -- will get Offer 1 (ACCEPTED)
(2,  1,  2, 1,  'SELECTED',     'ELIGIBLE', NULL, 9.24, 0, 0, TRUE), -- will get Offer 2 (PENDING) - student with 2 offers!
(3,  2,  2, 2,  'SELECTED',     'ELIGIBLE', NULL, 8.65, 0, 0, TRUE), -- will get Offer 3 (DECLINED)
(4,  2,  4, 2,  'IN_PROCESS',   'ELIGIBLE', NULL, 8.65, 0, 0, TRUE),
(5,  5,  1, 4,  'SELECTED',     'ELIGIBLE', NULL, 8.92, 0, 0, TRUE), -- will get Offer 4 (EXPIRED)
(6,  5,  4, 4,  'SHORTLISTED',  'ELIGIBLE', NULL, 8.92, 0, 0, TRUE),
(7,  4,  3, 3,  'APPLIED',      'ELIGIBLE', NULL, 7.45, 0, 1, TRUE),
(8,  7,  2, 5,  'NOT_SELECTED', 'ELIGIBLE', NULL, 7.95, 0, 0, TRUE),
(9,  9,  4, 6,  'WITHDRAWN',    'ELIGIBLE', NULL, 8.38, 0, 0, TRUE),
(10, 11, 5, 7,  'IN_PROCESS',   'ELIGIBLE', NULL, 8.55, 0, 0, TRUE),
(11, 12, 3, 8,  'SHORTLISTED',  'ELIGIBLE', NULL, 7.80, 0, 1, TRUE),
(12, 17, 5, 9,  'APPLIED',      'ELIGIBLE', NULL, 8.05, 0, 0, TRUE),
(13, 21, 6, 10, 'SELECTED',     'ELIGIBLE', NULL, 8.20, 0, 0, TRUE),
(14, 24, 6, 11, 'APPLIED',      'ELIGIBLE', NULL, 7.50, 0, 0, TRUE);

-- 17. Offers (every status: ACCEPTED, PENDING, DECLINED, EXPIRED; student 1 holds TWO offers!)
INSERT INTO offers (offer_id, application_id, offered_package, offer_date, joining_date, offer_expiry_date, offer_status, responded_at) VALUES
(1, 1, 22.00, '2026-11-15', '2027-07-01', '2026-12-31', 'ACCEPTED', '2026-11-18 14:30:00'),
(2, 2, 11.50, '2026-12-01', '2027-07-15', '2027-02-28', 'PENDING',  NULL),
(3, 3, 10.00, '2026-11-20', '2027-07-15', '2026-12-20', 'DECLINED', '2026-11-25 11:00:00'),
(4, 5, 20.00, '2026-10-01', '2027-07-01', '2026-10-20', 'EXPIRED',  NULL);

-- Move applications with offers to OFFERED (matching OfferService behavior)
UPDATE applications SET application_status = 'OFFERED' WHERE application_id IN (1, 2, 3, 5);

-- 18. Application Status History (written by service logic; matches all statuses above)
INSERT INTO application_status_history (application_id, old_status, new_status, changed_by, remarks) VALUES
(1, NULL,          'APPLIED',      2, 'Application submitted by student'),
(1, 'APPLIED',     'SHORTLISTED',  1, 'Strong DSA and project portfolio'),
(1, 'SHORTLISTED', 'IN_PROCESS',   1, 'Scheduled Round 1 coding test'),
(1, 'IN_PROCESS',  'SELECTED',     1, 'Cleared all 4 interview rounds'),
(1, 'SELECTED',    'OFFERED',      1, 'Offer released: 22.00 LPA'),
(2, NULL,          'APPLIED',      2, 'Application submitted by student'),
(2, 'APPLIED',     'SHORTLISTED',  1, 'Shortlisted for programming round'),
(2, 'SHORTLISTED', 'IN_PROCESS',   1, 'Interview rounds scheduled'),
(2, 'IN_PROCESS',  'SELECTED',     1, 'Selected by Zoho panel'),
(2, 'SELECTED',    'OFFERED',      1, 'Offer released: 11.50 LPA'),
(3, NULL,          'APPLIED',      3, 'Application submitted by student'),
(3, 'APPLIED',     'SHORTLISTED',  1, 'Shortlisted'),
(3, 'SHORTLISTED', 'IN_PROCESS',   1, 'Moved to interviews'),
(3, 'IN_PROCESS',  'SELECTED',     1, 'Selected'),
(3, 'SELECTED',    'OFFERED',      1, 'Offer released: 10.00 LPA'),
(4, NULL,          'APPLIED',      3, 'Application submitted by student'),
(4, 'APPLIED',     'SHORTLISTED',  1, 'Shortlisted for TCS Digital'),
(4, 'SHORTLISTED', 'IN_PROCESS',   1, 'Coding test scheduled'),
(5, NULL,          'APPLIED',      6, 'Application submitted by student'),
(5, 'APPLIED',     'SHORTLISTED',  1, 'Shortlisted'),
(5, 'SHORTLISTED', 'IN_PROCESS',   1, 'Interviews scheduled'),
(5, 'IN_PROCESS',  'SELECTED',     1, 'Selected'),
(5, 'SELECTED',    'OFFERED',      1, 'Offer released: 20.00 LPA'),
(6, NULL,          'APPLIED',      6, 'Application submitted by student'),
(6, 'APPLIED',     'SHORTLISTED',  1, 'Shortlisted based on ML/SQL skills'),
(7, NULL,          'APPLIED',      5, 'Application submitted by student'),
(8, NULL,          'APPLIED',      8, 'Application submitted by student'),
(8, 'APPLIED',     'NOT_SELECTED', 1, 'Did not clear programming cutoff'),
(9, NULL,          'APPLIED',      10, 'Application submitted by student'),
(9, 'APPLIED',     'WITHDRAWN',    10, 'Withdrawn by student'),
(10, NULL,         'APPLIED',      12, 'Application submitted by student'),
(10, 'APPLIED',    'SHORTLISTED',  1, 'Good embedded projects'),
(10, 'SHORTLISTED','IN_PROCESS',   1, 'Scheduled screening test'),
(11, NULL,         'APPLIED',      13, 'Application submitted by student'),
(11, 'APPLIED',    'SHORTLISTED',  1, 'Shortlisted for aptitude test'),
(12, NULL,         'APPLIED',      18, 'Application submitted by student'),
(13, NULL,         'APPLIED',      22, 'Application submitted by student'),
(13, 'APPLIED',    'SHORTLISTED',  1, 'Strong CAD background'),
(13, 'SHORTLISTED','IN_PROCESS',   1, 'Core domain test completed'),
(13, 'IN_PROCESS', 'SELECTED',     1, 'Selected for GET role'),
(14, NULL,         'APPLIED',      25, 'Application submitted by student');

-- 19. Interview Schedules
INSERT INTO interview_schedules (schedule_id, application_id, round_id, scheduled_at, interview_mode, location_or_link, schedule_status) VALUES
(1, 1,  1,  '2026-11-01 10:00:00', 'ONLINE',  'https://meet.example/amazon-r1', 'COMPLETED'),
(2, 1,  2,  '2026-11-05 14:00:00', 'ONLINE',  'https://meet.example/amazon-r2', 'COMPLETED'),
(3, 2,  5,  '2026-11-10 09:30:00', 'OFFLINE', 'Placement Hall A',               'COMPLETED'),
(4, 3,  5,  '2026-11-10 11:00:00', 'OFFLINE', 'Placement Hall A',               'COMPLETED'),
(5, 4,  10, '2027-01-12 10:00:00', 'ONLINE',  'https://meet.example/tcs-r1',    'SCHEDULED'),
(6, 10, 12, '2027-01-15 15:00:00', 'OFFLINE', 'ECE Seminar Room 204',           'SCHEDULED'),
(7, 13, 13, '2026-12-05 10:00:00', 'OFFLINE', 'Mechanical Block Lab 3',         'COMPLETED');

-- 20. Interview Results (includes unpublished results hidden from students!)
INSERT INTO interview_results (schedule_id, result, feedback, is_published) VALUES
(1, 'PASSED', 'Solved both problems with optimal complexity.', TRUE),
(2, 'PASSED', 'Strong SQL indexing and concurrency answers.',  TRUE),
(3, 'PASSED', 'Clean code and strong debugging skills.',       TRUE),
(4, 'PASSED', 'Good fundamentals and clear communication.',    TRUE),
(5, 'PENDING', 'Evaluation in progress.',                      FALSE), -- unpublished
(6, 'ON_HOLD', 'Panel requested second opinion.',              FALSE), -- unpublished
(7, 'PASSED', 'Excellent AutoCAD and manufacturing basics.',   TRUE);

-- 21. Announcements (ALL, DEPARTMENTS, YEARS, DEPARTMENTS_AND_YEARS)
INSERT INTO announcements (announcement_id, title, message, target_scope, created_by) VALUES
(1, '2026 Placement Season Kickoff', 'All final-year students must verify academic details and upload a PDF resume before applying.', 'ALL', 1),
(2, 'CSE & IT Coding Bootcamp', 'Mandatory mock DSA assessment this Saturday at 10 AM in Lab 1.', 'DEPARTMENTS', 1),
(3, '2026 Batch Pre-Placement Talk', 'Attendance is mandatory for all 2026 graduating students.', 'YEARS', 1),
(4, 'ECE/EEE Embedded Workshop', 'Bosch Global engineers will host a hands-on workshop for 2026 batch.', 'DEPARTMENTS_AND_YEARS', 1);

INSERT INTO announcement_departments (announcement_id, department_id) VALUES
(2, 1), (2, 2),
(4, 3), (4, 4);

INSERT INTO announcement_years (announcement_id, graduation_year) VALUES
(3, 2026),
(4, 2026);

-- 22. Notifications
INSERT INTO notifications (user_id, title, message, type, reference_type, reference_id, is_read) VALUES
(2, 'Congratulations! Offer Received', 'Amazon India offered you 22.00 LPA for Software Development Engineer I.', 'OFFER', 'OFFER', 1, TRUE),
(2, 'Congratulations! Offer Received', 'Zoho Corporation offered you 11.50 LPA for Member Technical Staff.', 'OFFER', 'OFFER', 2, FALSE),
(3, 'Interview Scheduled: Coding & SQL Test', 'TCS Digital (ONLINE) scheduled for 2027-01-12 10:00.', 'INTERVIEW_SCHEDULED', 'INTERVIEW', 5, FALSE),
(4, '2026 Placement Season Kickoff', 'Please submit and verify your academic details to unlock drive applications.', 'ANNOUNCEMENT', 'ANNOUNCEMENT', 1, FALSE),
(12, 'Interview Scheduled: Embedded Systems Test', 'Bosch Global (OFFLINE) scheduled at ECE Seminar Room 204.', 'INTERVIEW_SCHEDULED', 'INTERVIEW', 6, FALSE),
(22, 'Application Status Updated', 'Your application for Graduate Engineer Trainee moved from IN_PROCESS to SELECTED.', 'APPLICATION_STATUS', 'APPLICATION', 13, FALSE);
