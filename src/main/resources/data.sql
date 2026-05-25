-- initial test data for H2
INSERT INTO users (id, first_name, last_name, email, phone_number, age, address, created_at, updated_at)
VALUES (1, 'John', 'Doe', 'jdoe@example.com', '555-0100', 35, '123 Main Street', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP());

INSERT INTO loan_applications (id, user_id, loan_amount, loan_duration, loan_purpose, application_date, status, created_at, updated_at)
VALUES (1, 1, 5000, 24, 'Business expansion', CURRENT_TIMESTAMP(), 'PENDING', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP());

