-- 1. Create and select the database
CREATE DATABASE IF NOT EXISTS PayrollDB;
USE PayrollDB;

-- 2. Create employees personal details table
CREATE TABLE IF NOT EXISTS employees (
    emp_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    designation VARCHAR(50),
    mobile VARCHAR(15),
    email VARCHAR(100)
);

-- 3. Create payroll calculations table
CREATE TABLE IF NOT EXISTS payroll (
    payroll_id INT AUTO_INCREMENT PRIMARY KEY,
    emp_id INT,
    basic_salary DOUBLE,
    hra DOUBLE,
    da DOUBLE,
    pf DOUBLE,
    net_salary DOUBLE,
    FOREIGN KEY (emp_id) REFERENCES employees(emp_id) ON DELETE CASCADE
);

-- 4. Stored Procedure to add employee and calculate salary automatically
DELIMITER //
CREATE PROCEDURE add_employee_with_salary(
    IN p_name VARCHAR(100),
    IN p_designation VARCHAR(50),
    IN p_mobile VARCHAR(15),
    IN p_email VARCHAR(100),
    IN p_basic DOUBLE
)
BEGIN
    DECLARE v_emp_id INT;
    DECLARE v_hra DOUBLE;
    DECLARE v_da DOUBLE;
    DECLARE v_pf DOUBLE;
    DECLARE v_net DOUBLE;

    -- Salary Rules: HRA=10%, DA=5%, PF=12% of basic
    SET v_hra = p_basic * 0.10;
    SET v_da = p_basic * 0.05;
    SET v_pf = p_basic * 0.12;
    SET v_net = (p_basic + v_hra + v_da) - v_pf;

    -- Insert into employees table
    INSERT INTO employees (name, designation, mobile, email) 
    VALUES (p_name, p_designation, p_mobile, p_email);
    
    -- Get the last inserted auto-increment ID
    SET v_emp_id = LAST_INSERT_ID();

    -- Insert calculated breakdown into payroll table
    INSERT INTO payroll (emp_id, basic_salary, hra, da, pf, net_salary) 
    VALUES (v_emp_id, p_basic, v_hra, v_da, v_pf, v_net);
END //
DELIMITER ;

-- 5. Stored Procedure to update salary and recalculate breakdown
DELIMITER //
CREATE PROCEDURE update_employee_salary(
    IN p_emp_id INT,
    IN p_new_basic DOUBLE
)
BEGIN
    DECLARE v_hra DOUBLE;
    DECLARE v_da DOUBLE;
    DECLARE v_pf DOUBLE;
    DECLARE v_net DOUBLE;

    -- Recalculate based on new basic salary
    SET v_hra = p_new_basic * 0.10;
    SET v_da = p_new_basic * 0.05;
    SET v_pf = p_new_basic * 0.12;
    SET v_net = (p_new_basic + v_hra + v_da) - v_pf;

    -- Update payroll table
    UPDATE payroll 
    SET basic_salary = p_new_basic, hra = v_hra, da = v_da, pf = v_pf, net_salary = v_net
    WHERE emp_id = p_emp_id;
END //
DELIMITER ;

-- Disable foreign key checks to allow truncating tables with relationships
SET FOREIGN_KEY_CHECKS = 0;

-- Clear all data and reset the Auto-Increment ID back to 1
TRUNCATE TABLE payroll;
TRUNCATE TABLE employees;

-- Re-enable foreign key checks
SET FOREIGN_KEY_CHECKS = 1;

SELECT e.emp_id, e.name, e.designation, p.basic_salary, p.net_salary 
FROM employees e 
JOIN payroll p ON e.emp_id = p.emp_id;

SELECT * FROM employees;

SELECT * FROM payroll;