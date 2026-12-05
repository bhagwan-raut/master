-- V2 (dev profile only): sample departments and employees.
-- Employee 1 (IT) and 2 (HR) are linked to the admin and HR logins in auth-service (Phase 3).

INSERT INTO department (id, name, description, location, created_at, updated_at) VALUES
    (1, 'IT',      'Software development and infrastructure', 'Pune',   NOW(6), NOW(6)),
    (2, 'HR',      'Hiring, people operations and policies',  'Mumbai', NOW(6), NOW(6)),
    (3, 'Finance', 'Accounts, payroll and budgeting',         'Mumbai', NOW(6), NOW(6));

-- Managers first, so their subordinates can reference them.
INSERT INTO employee (id, employee_code, first_name, last_name, email, phone, date_of_birth, gender,
                      date_of_joining, salary, designation, status, address, department_id, manager_id,
                      deleted, created_at, updated_at) VALUES
    (1,  'EMP0001', 'Bhagwan', 'Raut',     'bhagwan.raut@ems.local',     '9800000001', '1995-05-10', 'MALE',   '2019-06-01', 150000.00, 'Engineering Manager',       'ACTIVE',   'Pune',   1, NULL, FALSE, NOW(6), NOW(6)),
    (2,  'EMP0002', 'Rahul',   'Sharma',   'rahul.sharma@ems.local',     '9800000002', '1988-03-22', 'MALE',   '2018-01-15', 120000.00, 'HR Manager',                'ACTIVE',   'Mumbai', 2, NULL, FALSE, NOW(6), NOW(6)),
    (3,  'EMP0003', 'Priya',   'Patil',    'priya.patil@ems.local',      '9800000003', '1990-11-02', 'FEMALE', '2018-07-01', 125000.00, 'Finance Manager',           'ACTIVE',   'Mumbai', 3, NULL, FALSE, NOW(6), NOW(6)),
    (4,  'EMP0004', 'Amit',    'Desai',    'amit.desai@ems.local',       '9800000004', '1993-08-14', 'MALE',   '2020-02-10', 110000.00, 'Senior Software Engineer',  'ACTIVE',   'Pune',   1, 1,    FALSE, NOW(6), NOW(6)),
    (5,  'EMP0005', 'Sneha',   'Kulkarni', 'sneha.kulkarni@ems.local',   '9800000005', '1997-01-30', 'FEMALE', '2022-07-18',  80000.00, 'Software Engineer',         'ACTIVE',   'Pune',   1, 1,    FALSE, NOW(6), NOW(6)),
    (6,  'EMP0006', 'Rohan',   'Joshi',    'rohan.joshi@ems.local',      '9800000006', '1996-04-09', 'MALE',   '2021-09-01',  75000.00, 'QA Engineer',               'ON_LEAVE', 'Pune',   1, 1,    FALSE, NOW(6), NOW(6)),
    (7,  'EMP0007', 'Anjali',  'Mehta',    'anjali.mehta@ems.local',     '9800000007', '1998-12-12', 'FEMALE', '2023-03-06',  55000.00, 'HR Executive',              'ACTIVE',   'Mumbai', 2, 2,    FALSE, NOW(6), NOW(6)),
    (8,  'EMP0008', 'Vikram',  'Singh',    'vikram.singh@ems.local',     '9800000008', '1992-06-25', 'MALE',   '2019-11-11',  70000.00, 'Accountant',                'ACTIVE',   'Mumbai', 3, 3,    FALSE, NOW(6), NOW(6)),
    (9,  'EMP0009', 'Neha',    'Gupta',    'neha.gupta@ems.local',       '9800000009', '1999-02-17', 'FEMALE', '2024-01-08',  60000.00, 'Financial Analyst',         'INACTIVE', 'Mumbai', 3, 3,    FALSE, NOW(6), NOW(6)),
    (10, 'EMP0010', 'Karan',   'Verma',    'karan.verma@ems.local',      '9800000010', '1995-10-03', 'MALE',   '2021-05-24',  95000.00, 'DevOps Engineer',           'ACTIVE',   'Pune',   1, 4,    FALSE, NOW(6), NOW(6));

UPDATE department SET head_employee_id = 1 WHERE id = 1;
UPDATE department SET head_employee_id = 2 WHERE id = 2;
UPDATE department SET head_employee_id = 3 WHERE id = 3;
