
CREATE TABLE policy (
                        policy_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                        policy_number VARCHAR(50) NOT NULL UNIQUE,
                        customer_name VARCHAR(150) NOT NULL,
                        insurance_type VARCHAR(20) NOT NULL
                            CHECK (insurance_type IN ('MOTOR', 'HEALTH')),
                        start_date TIMESTAMP NOT NULL,
                        end_date TIMESTAMP NOT NULL,
                        premium_amount NUMERIC(12,2) NOT NULL CHECK (premium_amount > 0),
                        coverage_amount NUMERIC(12,2) NOT NULL CHECK (coverage_amount > 0),

                        CONSTRAINT chk_policy_dates CHECK (end_date >= start_date)
);


CREATE TABLE claim (
                       claim_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       claim_reference VARCHAR(50) NOT NULL UNIQUE,
                       policy_id BIGINT NOT NULL,
                       incident_date TIMESTAMP NOT NULL,
                       submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       claim_amount NUMERIC(12,2) NOT NULL CHECK (claim_amount > 0),
                       claim_reason VARCHAR(150) NOT NULL,
                       description TEXT,
                       status VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED'
                           CHECK (status IN (
                                             'SUBMITTED',
                                             'UNDER_REVIEW',
                                             'APPROVED',
                                             'REJECTED',
                                             'SETTLED'
                               )),

                       CONSTRAINT fk_claim_policy
                           FOREIGN KEY (policy_id)
                               REFERENCES policy(policy_id)
);


CREATE TABLE claim_status_history (
                                      history_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                      claim_id BIGINT NOT NULL,
                                      old_status VARCHAR(30),
                                      new_status VARCHAR(30) NOT NULL
                                          CHECK (new_status IN (
                                                                'SUBMITTED',
                                                                'UNDER_REVIEW',
                                                                'APPROVED',
                                                                'REJECTED',
                                                                'SETTLED'
                                              )),
                                      changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                      note TEXT,

                                      CONSTRAINT fk_history_claim
                                          FOREIGN KEY (claim_id)
                                              REFERENCES claim(claim_id),

                                      CONSTRAINT chk_old_status CHECK (
                                          old_status IS NULL OR old_status IN (
                                                                               'SUBMITTED',
                                                                               'UNDER_REVIEW',
                                                                               'APPROVED',
                                                                               'REJECTED',
                                                                               'SETTLED'
                                              )
                                          )
);


-- Indexes

-- CREATE INDEX idx_claim_reference
--     ON claim(claim_reference);
--
-- CREATE INDEX idx_policy_number
--     ON policy(policy_number);
--
-- CREATE INDEX idx_claim_status
--     ON claim(status);
--
-- CREATE INDEX idx_claim_submitted_at
--     ON claim(submitted_at);
--
-- CREATE INDEX idx_claim_policy_id
--     ON claim(policy_id);
--
-- CREATE INDEX idx_history_claim_id
--     ON claim_status_history(claim_id);
