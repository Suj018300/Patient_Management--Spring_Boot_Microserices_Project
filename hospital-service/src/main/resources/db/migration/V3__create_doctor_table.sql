CREATE TABLE doctors (
    doctor_id UUID PRIMARY KEY,
    branch_id UUID NOT NULL,
    name VARCHAR(150) NOT NULL,
    specialization VARCHAR(150) NOT NULL,
    email VARCHAR(150),
    phone VARCHAR(30),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_doctors_branch FOREIGN KEY (branch_id) REFERENCES branches(branch_id)
);

CREATE INDEX idx_doctors_branch_id ON doctors(branch_id);
