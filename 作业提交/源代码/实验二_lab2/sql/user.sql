CREATE USER IF NOT EXISTS 'lab_user'@'localhost' IDENTIFIED BY 'ChangeMe@123';
GRANT SELECT, INSERT, UPDATE, DELETE ON lab_db.* TO 'lab_user'@'localhost';
FLUSH PRIVILEGES;
