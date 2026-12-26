-- ==========================================================
-- AuraCart Manual Sample Seed Data (MySQL 8.0)
-- Note: Running the Spring Boot app automatically seeds all
-- 500 products across 10 collections via DataInitializer.java.
-- This small script is only for quick manual MySQL Workbench tests.
-- ==========================================================

USE auracart_db;

INSERT INTO products (name, category, collection_name, description, price, stock, image_url, featured) VALUES
('Aura Core Over-Ear Headphones (Matte Black)', 'Audio', 'Audio Studio', 'Tuned acoustic hardware in the Audio Studio collection with crisp clarity and low distortion.', 119.00, 18, '/images/headphones.jpg', TRUE),
('Aura Pro Wireless Earbuds (Warm Stone)', 'Audio', 'Audio Studio', 'Compact true wireless earbuds with spatial audio and smooth rounded charging case.', 146.00, 25, '/images/earbuds.jpg', TRUE),
('Aura Core Chronos Smartwatch (Charcoal)', 'Wearables', 'Smart Wearables', 'Lightweight wearable from Smart Wearables featuring heart-rate telemetry and multi-day battery life.', 129.00, 14, '/images/smartwatch.jpg', TRUE),
('Aura Pro Mechanical Keyboard (Sage Green)', 'Workspace', 'Desk & Workspace', 'Minimalist workstation gear from Desk & Workspace crafted for quiet comfort and all-day focus.', 91.00, 16, '/images/keyboard.jpg', TRUE);
