-- Insert sample users
INSERT INTO users (id, name, email, is_active, created_at, updated_at) VALUES
(1, 'John Doe', 'john.doe@example.com', true, now(), now()),
(2, 'Jane Smith', 'jane.smith@example.com', true, now(), now()),
(3, 'Bob Johnson', 'bob.johnson@example.com', true, now(), now());

-- Insert sample agents
INSERT INTO agents (id, name, email, is_active, is_available, active_ticket_count, expertise_types, max_concurrent_tickets, created_at, updated_at) VALUES
(1, 'Alice Williams', 'alice.williams@paysecure.com', true, true, 0, ARRAY['PAYMENT', 'REFUND'], 10, now(), now()),
(2, 'Charlie Brown', 'charlie.brown@paysecure.com', true, true, 0, ARRAY['TRANSFER', 'DISPUTE'], 10, now(), now()),
(3, 'Diana Prince', 'diana.prince@paysecure.com', true, true, 0, ARRAY['PAYMENT', 'TRANSFER', 'REFUND'], 10, now(), now());

-- Insert sample transactions (10 transactions distributed across 3 users)
INSERT INTO transactions (id, user_id, transaction_amount, transaction_type, transaction_time, note, is_active, created_at, updated_at) VALUES
(1, 1, 1500.00, 'PAYMENT', now() - INTERVAL '5 days', 'Monthly subscription payment', true, now() - INTERVAL '5 days', now() - INTERVAL '5 days'),
(2, 1, 250.75, 'TRANSFER', now() - INTERVAL '4 days', 'Transfer to friend', true, now() - INTERVAL '4 days', now() - INTERVAL '4 days'),
(3, 1, 89.50, 'PAYMENT', now() - INTERVAL '3 days', 'Online purchase', true, now() - INTERVAL '3 days', now() - INTERVAL '3 days'),
(4, 1, 45.00, 'REFUND', now() - INTERVAL '2 days', 'Refund for cancelled order', true, now() - INTERVAL '2 days', now() - INTERVAL '2 days'),
(5, 2, 3200.00, 'PAYMENT', now() - INTERVAL '6 days', 'Business payment', true, now() - INTERVAL '6 days', now() - INTERVAL '6 days'),
(6, 2, 125.25, 'TRANSFER', now() - INTERVAL '4 days', 'Family transfer', true, now() - INTERVAL '4 days', now() - INTERVAL '4 days'),
(7, 2, 67.80, 'PAYMENT', now() - INTERVAL '1 day', 'Service fee', true, now() - INTERVAL '1 day', now() - INTERVAL '1 day'),
(8, 3, 500.00, 'PAYMENT', now() - INTERVAL '7 days', 'Initial deposit', true, now() - INTERVAL '7 days', now() - INTERVAL '7 days'),
(9, 3, 150.00, 'REFUND', now() - INTERVAL '3 days', 'Refund for duplicate charge', true, now() - INTERVAL '3 days', now() - INTERVAL '3 days'),
(10, 3, 75.50, 'TRANSFER', now() - INTERVAL '1 day', 'Quick transfer', true, now() - INTERVAL '1 day', now() - INTERVAL '1 day');

