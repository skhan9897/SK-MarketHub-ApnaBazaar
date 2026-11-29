-- V7: SK BazaarHub Multi-Vendor Marketplace PostgreSQL & MySQL Compatible Schema

-- 1. Seller Documents
CREATE TABLE IF NOT EXISTS seller_documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    seller_id BIGINT NOT NULL,
    document_type VARCHAR(100) NOT NULL,
    document_number VARCHAR(100),
    document_url VARCHAR(500) NOT NULL,
    verification_status VARCHAR(30) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (seller_id) REFERENCES sellers(id)
);

-- 2. Seller Payouts
CREATE TABLE IF NOT EXISTS seller_payouts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    seller_id BIGINT NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    bank_account_number VARCHAR(50),
    bank_ifsc VARCHAR(20),
    payout_status VARCHAR(30) DEFAULT 'PROCESSING',
    reference_number VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (seller_id) REFERENCES sellers(id)
);

-- 3. Delivery Partner Fleet Management
CREATE TABLE IF NOT EXISTS delivery_partners (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    vehicle_type VARCHAR(50),
    vehicle_number VARCHAR(30),
    driving_license_number VARCHAR(50),
    active_status VARCHAR(30) DEFAULT 'AVAILABLE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 4. Order Delivery Assignments
CREATE TABLE IF NOT EXISTS delivery_assignments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    delivery_partner_id BIGINT NOT NULL,
    assignment_status VARCHAR(30) DEFAULT 'ASSIGNED',
    picked_up_at DATETIME,
    delivered_at DATETIME,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (delivery_partner_id) REFERENCES delivery_partners(id)
);
