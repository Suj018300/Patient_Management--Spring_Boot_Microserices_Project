CREATE TABLE IF NOT EXISTS patient (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    address VARCHAR(255) NOT NULL,
    date_of_birth DATE NOT NULL,
    branch_id UUID NOT NULL,
    branch_name VARCHAR(255) NOT NULL,
    doctor_id UUID NOT NULL,
    nurse_id UUID NOT NULL,
    admitted_at TIMESTAMP WITH TIME ZONE NOT NULL,
    discharged_at TIMESTAMP WITH TIME ZONE
);

INSERT INTO patient (id, name, email, address, date_of_birth, branch_id, branch_name, doctor_id, nurse_id, admitted_at)
SELECT '123e4567-e89b-12d3-a456-426614174000', 'John Doe', 'john.doe@example.com', '123 Main St, Springfield', '1985-06-15',
       '223e4567-e89b-12d3-a456-426614174000', 'Springfield Central', '323e4567-e89b-12d3-a456-426614174000', '423e4567-e89b-12d3-a456-426614174000', '2024-01-10T09:00:00Z'
WHERE NOT EXISTS (SELECT 1 FROM patient WHERE id = '123e4567-e89b-12d3-a456-426614174000');

INSERT INTO patient (id, name, email, address, date_of_birth, branch_id, branch_name, doctor_id, nurse_id, admitted_at)
SELECT '123e4567-e89b-12d3-a456-426614174001', 'Jane Smith', 'jane.smith@example.com', '456 Elm St, Shelbyville', '1990-09-23',
       '223e4567-e89b-12d3-a456-426614174001', 'Shelbyville North', '323e4567-e89b-12d3-a456-426614174001', '423e4567-e89b-12d3-a456-426614174001', '2023-12-01T10:30:00Z'
WHERE NOT EXISTS (SELECT 1 FROM patient WHERE id = '123e4567-e89b-12d3-a456-426614174001');

INSERT INTO patient (id, name, email, address, date_of_birth, branch_id, branch_name, doctor_id, nurse_id, admitted_at)
SELECT '123e4567-e89b-12d3-a456-426614174002', 'Alice Johnson', 'alice.johnson@example.com', '789 Oak St, Capital City', '1978-03-12',
       '223e4567-e89b-12d3-a456-426614174002', 'Capital City Main', '323e4567-e89b-12d3-a456-426614174002', '423e4567-e89b-12d3-a456-426614174002', '2022-06-20T08:15:00Z'
WHERE NOT EXISTS (SELECT 1 FROM patient WHERE id = '123e4567-e89b-12d3-a456-426614174002');
