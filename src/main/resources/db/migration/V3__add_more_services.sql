-- Add more beauty services

-- Hair Services
INSERT INTO services (name, category, description, duration_minutes, price_cents, image_url) VALUES
('Hair Coloring', 'Hair', 'Full hair coloring with premium ammonia-free colors. Includes wash and style.', 120, 249900, ''),
('Hair Highlights', 'Hair', 'Partial or full highlights to add dimension and depth to your hair.', 90, 199900, ''),
('Hair Spa Treatment', 'Hair', 'Deep conditioning treatment for damaged and dry hair. Restores shine and softness.', 45, 149900, ''),
('Keratin Treatment', 'Hair', 'Smoothing keratin treatment for frizz-free, silky straight hair lasting up to 3 months.', 180, 499900, ''),
('Hair Straightening', 'Hair', 'Temporary hair straightening with heat protection.', 60, 99900, ''),
('Bridal Hair Styling', 'Hair', 'Elegant bridal hairstyle with accessories. Includes trial session.', 120, 349900, '');

-- Facial & Skin Care
INSERT INTO services (name, category, description, duration_minutes, price_cents, image_url) VALUES
('Gold Facial', 'Facial', 'Luxurious gold-infused facial for radiant, youthful skin.', 75, 179900, ''),
('Anti-Aging Facial', 'Facial', 'Advanced anti-aging treatment with collagen boosting serums.', 90, 249900, ''),
('Acne Treatment Facial', 'Facial', 'Deep cleansing facial targeting acne and blemishes.', 60, 129900, ''),
('Hydrating Facial', 'Facial', 'Intense hydration therapy for dry and dull skin.', 60, 119900, ''),
('Fruit Facial', 'Facial', 'Natural fruit extracts facial for a fresh, glowing complexion.', 45, 89900, ''),
('Diamond Facial', 'Facial', 'Premium diamond dust facial for ultimate skin rejuvenation.', 90, 299900, '');

-- Makeup Services
INSERT INTO services (name, category, description, duration_minutes, price_cents, image_url) VALUES
('Party Makeup', 'Makeup', 'Glamorous makeup look perfect for parties and events.', 60, 199900, ''),
('Bridal Makeup', 'Makeup', 'Complete bridal makeup with airbrush technique. Includes touch-up kit.', 120, 599900, ''),
('Engagement Makeup', 'Makeup', 'Stunning makeup for your engagement ceremony.', 90, 399900, ''),
('Natural/Everyday Makeup', 'Makeup', 'Subtle, natural-looking makeup for everyday elegance.', 45, 149900, ''),
('HD Makeup', 'Makeup', 'High-definition makeup perfect for photography and video.', 75, 249900, '');

-- Nail Services
INSERT INTO services (name, category, description, duration_minutes, price_cents, image_url) VALUES
('Classic Manicure', 'Nails', 'Basic manicure with nail shaping, cuticle care, and polish.', 30, 49900, ''),
('Gel Manicure', 'Nails', 'Long-lasting gel polish manicure with UV curing.', 45, 89900, ''),
('Nail Art', 'Nails', 'Creative nail art designs on all nails.', 60, 129900, ''),
('Classic Pedicure', 'Nails', 'Relaxing pedicure with foot soak, scrub, and polish.', 45, 69900, ''),
('Spa Pedicure', 'Nails', 'Luxury spa pedicure with massage and premium products.', 60, 119900, ''),
('Acrylic Nail Extensions', 'Nails', 'Full set of acrylic nail extensions with your choice of shape.', 90, 199900, '');

-- Waxing & Threading
INSERT INTO services (name, category, description, duration_minutes, price_cents, image_url) VALUES
('Full Body Wax', 'Waxing', 'Complete body waxing for smooth, hair-free skin.', 120, 249900, ''),
('Half Leg Wax', 'Waxing', 'Waxing for lower legs (knee to ankle).', 30, 49900, ''),
('Full Leg Wax', 'Waxing', 'Complete leg waxing from thigh to ankle.', 45, 89900, ''),
('Arm Wax', 'Waxing', 'Full arm waxing including underarms.', 30, 59900, ''),
('Bikini Wax', 'Waxing', 'Basic bikini line waxing.', 20, 39900, ''),
('Eyebrow Threading', 'Threading', 'Precise eyebrow shaping using threading technique.', 15, 19900, ''),
('Upper Lip Threading', 'Threading', 'Quick and precise upper lip hair removal.', 10, 9900, ''),
('Full Face Threading', 'Threading', 'Complete facial threading including eyebrows, upper lip, and chin.', 30, 39900, '');

-- Spa & Massage
INSERT INTO services (name, category, description, duration_minutes, price_cents, image_url) VALUES
('Swedish Massage', 'Massage', 'Classic relaxation massage with long, flowing strokes.', 60, 179900, ''),
('Deep Tissue Massage', 'Massage', 'Therapeutic massage targeting deep muscle tension.', 60, 199900, ''),
('Aromatherapy Massage', 'Massage', 'Relaxing massage with essential oils for mind and body wellness.', 75, 219900, ''),
('Hot Stone Massage', 'Massage', 'Soothing massage using heated volcanic stones.', 90, 279900, ''),
('Head & Shoulder Massage', 'Massage', 'Stress-relieving massage focusing on head, neck, and shoulders.', 30, 79900, ''),
('Foot Reflexology', 'Massage', 'Therapeutic foot massage targeting pressure points.', 45, 99900, '');

-- Bridal Packages
INSERT INTO services (name, category, description, duration_minutes, price_cents, image_url) VALUES
('Bridal Package - Silver', 'Bridal', 'Includes facial, manicure, pedicure, and basic makeup.', 240, 799900, ''),
('Bridal Package - Gold', 'Bridal', 'Includes gold facial, full body wax, manicure, pedicure, hair styling, and HD makeup.', 360, 1499900, ''),
('Bridal Package - Platinum', 'Bridal', 'Premium package with diamond facial, keratin treatment, full body spa, nail extensions, and airbrush bridal makeup.', 480, 2499900, ''),
('Pre-Bridal Package', 'Bridal', '4-week pre-bridal skin and hair care program.', 120, 999900, '');

-- Men''s Services
INSERT INTO services (name, category, description, duration_minutes, price_cents, image_url) VALUES
('Men''s Haircut', 'Men', 'Stylish haircut with wash and styling.', 30, 39900, ''),
('Beard Trim & Styling', 'Men', 'Professional beard grooming and shaping.', 20, 29900, ''),
('Men''s Facial', 'Men', 'Deep cleansing facial designed for men''s skin.', 45, 89900, ''),
('Men''s Hair Color', 'Men', 'Natural-looking hair color for men.', 45, 99900, ''),
('Men''s Grooming Package', 'Men', 'Complete grooming: haircut, facial, and beard trim.', 75, 149900, '');


