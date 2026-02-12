
CREATE TABLE credit_applications (
                                     id UUID PRIMARY KEY,
                                     client_id VARCHAR(255) NOT NULL,
                                     amount DECIMAL(19, 2) NOT NULL,
                                     duration_months INTEGER NOT NULL,
                                     annual_rate DECIMAL(5, 4) NOT NULL,
                                     monthly_income DECIMAL(19, 2) NOT NULL,
                                     monthly_charges DECIMAL(19, 2) NOT NULL,
                                     dti DECIMAL(5, 4) NOT NULL,
                                     pre_eligible BOOLEAN NOT NULL,
                                     monthly_payment DECIMAL(19, 2) NOT NULL,
                                     status VARCHAR(50) NOT NULL,
                                     rejection_reason VARCHAR(255),
                                     created_at TIMESTAMP NOT NULL,
                                     updated_at TIMESTAMP NOT NULL
);

CREATE TABLE loans (
                       id UUID PRIMARY KEY,
                       client_id VARCHAR(255) NOT NULL,
                       application_id UUID NOT NULL,
                       principal DECIMAL(19, 2) NOT NULL,
                       annual_rate DECIMAL(5, 4) NOT NULL,
                       duration_months INTEGER NOT NULL,
                       monthly_payment DECIMAL(19, 2) NOT NULL,
                       remaining_balance DECIMAL(19, 2) NOT NULL,
                       status VARCHAR(50) NOT NULL,
                       created_at TIMESTAMP NOT NULL
);

CREATE TABLE payments (
                          id UUID PRIMARY KEY,
                          loan_id UUID NOT NULL,
                          amount DECIMAL(19, 2) NOT NULL,
                          payment_date DATE NOT NULL,
                          created_at TIMESTAMP NOT NULL
);
