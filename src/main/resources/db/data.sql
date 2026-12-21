
-- =========================================
-- SECURELIFE - POLICY SEED DATA
-- =========================================

INSERT INTO policy
(policy_number, customer_name, insurance_type, start_date, end_date, premium_amount, coverage_amount)
VALUES
    ('POL-1001', 'Aarav Sharma', 'MOTOR', '2026-01-01', '2026-12-31', 12000.00, 500000.00),
    ('POL-1002', 'Mira Nair', 'HEALTH', '2026-03-01', '2027-02-28', 18000.00, 800000.00),
    ('POL-1003', 'Kabir Das', 'MOTOR', '2025-07-01', '2026-06-30', 10000.00, 350000.00),
    ('POL-1004', 'Sana Khan', 'HEALTH', '2026-05-15', '2027-05-14', 22000.00, 1000000.00),
    ('POL-1005', 'Rohan Iyer', 'MOTOR', '2026-01-15', '2027-01-14', 15000.00, 600000.00);


-- =========================================
-- SECURELIFE - CLAIM SEED DATA
-- =========================================

INSERT INTO claim
(claim_reference, policy_id, incident_date, submitted_at, claim_amount, claim_reason, description, status)
VALUES
    ('CLM-1001', (SELECT policy_id FROM policy WHERE policy_number = 'POL-1001'), '2026-02-10', '2026-02-12 10:30:00', 50000.00, 'ACCIDENT', 'Minor vehicle accident', 'SUBMITTED'),

    ('CLM-1002', (SELECT policy_id FROM policy WHERE policy_number = 'POL-1001'), '2026-03-15', '2026-03-16 11:00:00', 120000.00, 'ACCIDENT', 'Vehicle collision', 'UNDER_REVIEW'),

    ('CLM-1003', (SELECT policy_id FROM policy WHERE policy_number = 'POL-1001'), '2026-04-20', '2026-04-21 09:00:00', 200000.00, 'ACCIDENT', 'Major vehicle damage', 'APPROVED'),

    ('CLM-1004', (SELECT policy_id FROM policy WHERE policy_number = 'POL-1002'), '2026-04-10', '2026-04-12 14:00:00', 75000.00, 'MEDICAL', 'Hospital admission', 'SETTLED'),

    ('CLM-1005', (SELECT policy_id FROM policy WHERE policy_number = 'POL-1002'), '2026-06-05', '2026-06-06 12:00:00', 150000.00, 'MEDICAL', 'Surgical procedure', 'REJECTED'),

    ('CLM-1006', (SELECT policy_id FROM policy WHERE policy_number = 'POL-1003'), '2026-01-10', '2026-01-11 10:00:00', 80000.00, 'ACCIDENT', 'Vehicle damage', 'SUBMITTED'),

    ('CLM-1007', (SELECT policy_id FROM policy WHERE policy_number = 'POL-1003'), '2026-05-10', '2026-05-11 15:00:00', 100000.00, 'ACCIDENT', 'Road accident', 'APPROVED'),

    ('CLM-1008', (SELECT policy_id FROM policy WHERE policy_number = 'POL-1004'), '2026-07-15', '2026-07-16 09:30:00', 300000.00, 'MEDICAL', 'Hospital treatment', 'UNDER_REVIEW'),

    ('CLM-1009', (SELECT policy_id FROM policy WHERE policy_number = 'POL-1004'), '2026-08-20', '2026-08-21 11:30:00', 850000.00, 'MEDICAL', 'Major medical treatment', 'SUBMITTED'),

    ('CLM-1010', (SELECT policy_id FROM policy WHERE policy_number = 'POL-1005'), '2026-03-25', '2026-03-26 13:00:00', 250000.00, 'ACCIDENT', 'Vehicle accident', 'SETTLED');
