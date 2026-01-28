-- Insert categories
INSERT INTO public.categories (id, icon_url, name) VALUES (1, 'https://cdn.example.com/icons/rides.svg', 'Rides');
INSERT INTO public.categories (id, icon_url, name) VALUES (2, 'https://cdn.example.com/icons/delivery.svg', 'Delivery');

-- Insert preferences
INSERT INTO public.preferences (id, icon_url, name) VALUES (1, 'https://cdn.example.com/icons/schedule.svg', 'Schedule');
INSERT INTO public.preferences (id, icon_url, name) VALUES (2, 'https://cdn.example.com/icons/hourly.svg', 'Hourly');
INSERT INTO public.preferences (id, icon_url, name) VALUES (3, 'https://cdn.example.com/icons/rentals.svg', 'Rentals');
INSERT INTO public.preferences (id, icon_url, name) VALUES (4, 'https://cdn.example.com/icons/body-rent.svg', 'Body Rent');
INSERT INTO public.preferences (id, icon_url, name) VALUES (5, 'https://cdn.example.com/icons/intercity.svg', 'Intercity');
INSERT INTO public.preferences (id, icon_url, name) VALUES (6, 'https://cdn.example.com/icons/airport-rentals.svg', 'Airport Rentals');
INSERT INTO public.preferences (id, icon_url, name) VALUES (7, 'https://cdn.example.com/icons/forward-dispatch.svg', 'Forward Dispatch');
INSERT INTO public.preferences (id, icon_url, name) VALUES (8, 'https://cdn.example.com/icons/economic.svg', 'Economic');

-- Insert service category rules
INSERT INTO public.service_category_rules (id, is_enabled, is_selected, service_type, category_id) VALUES (1, true, true, 'CAR', 1);
INSERT INTO public.service_category_rules (id, is_enabled, is_selected, service_type, category_id) VALUES (2, true, true, 'CAR', 2);
INSERT INTO public.service_category_rules (id, is_enabled, is_selected, service_type, category_id) VALUES (3, true, true, 'BIKE', 1);
INSERT INTO public.service_category_rules (id, is_enabled, is_selected, service_type, category_id) VALUES (4, true, true, 'BIKE', 2);
INSERT INTO public.service_category_rules (id, is_enabled, is_selected, service_type, category_id) VALUES (5, true, true, 'CNG', 1);
INSERT INTO public.service_category_rules (id, is_enabled, is_selected, service_type, category_id) VALUES (6, true, true, 'CNG', 2);
INSERT INTO public.service_category_rules (id, is_enabled, is_selected, service_type, category_id) VALUES (8, true, true, 'WALKER', 2);
INSERT INTO public.service_category_rules (id, is_enabled, is_selected, service_type, category_id) VALUES (9, true, true, 'CYCLIST', 1);
INSERT INTO public.service_category_rules (id, is_enabled, is_selected, service_type, category_id) VALUES (10, true, true, 'CYCLIST', 2);

-- Insert category preference rules
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (78, true, true, 6, 10);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (19, true, true, 3, 3);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (79, true, true, 7, 10);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (27, true, true, 3, 4);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (24, true, true, 8, 3);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (39, true, true, 7, 5);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (38, true, true, 6, 5);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (76, true, true, 4, 10);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (73, true, true, 1, 10);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (8, true, true, 8, 1);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (75, true, true, 3, 10);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (72, true, true, 8, 9);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (71, true, true, 7, 9);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (70, true, true, 6, 9);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (65, true, true, 1, 9);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (16, true, true, 8, 2);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (18, true, true, 2, 3);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (46, true, true, 6, 6);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (47, true, true, 7, 6);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (44, true, true, 4, 6);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (64, false, false, 8, 8);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (63, false, false, 7, 8);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (59, false, false, 3, 8);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (57, false, false, 1, 8);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (60, false, false, 4, 8);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (61, false, false, 5, 8);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (41, true, true, 1, 6);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (48, true, true, 8, 6);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (21, true, true, 5, 3);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (17, true, true, 1, 3);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (10, true, true, 2, 2);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (14, true, true, 6, 2);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (32, true, true, 8, 4);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (25, true, true, 1, 4);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (33, true, true, 1, 5);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (26, true, true, 2, 4);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (9, true, true, 1, 2);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (30, true, true, 6, 4);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (29, true, true, 5, 4);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (36, true, true, 4, 5);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (37, true, true, 5, 5);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (11, true, true, 3, 2);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (15, true, true, 7, 2);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (13, true, true, 5, 2);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (6, true, true, 6, 1);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (7, true, true, 7, 1);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (4, true, true, 4, 1);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (5, true, true, 5, 1);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (1, true, true, 1, 1);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (3, true, true, 3, 1);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (2, true, true, 2, 1);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (23, true, true, 7, 3);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (12, true, true, 4, 2);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (77, true, true, 5, 10);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (34, true, true, 2, 5);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (74, true, true, 2, 10);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (35, true, true, 3, 5);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (31, true, true, 7, 4);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (28, true, true, 4, 4);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (22, true, true, 6, 3);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (20, true, true, 4, 3);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (67, true, true, 3, 9);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (66, true, true, 2, 9);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (68, true, true, 4, 9);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (45, true, true, 5, 6);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (40, true, true, 8, 5);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (42, true, true, 2, 6);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (69, true, true, 5, 9);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (43, true, true, 3, 6);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (80, true, true, 8, 10);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (62, false, false, 6, 8);
INSERT INTO public.category_preference_rules (id, is_enabled, is_selected, preference_id, service_category_rule_id) VALUES (58, false, false, 2, 8);

-- Update sequences to match the manually inserted IDs
SELECT setval('categories_id_seq', (SELECT MAX(id) FROM categories));
SELECT setval('preferences_id_seq', (SELECT MAX(id) FROM preferences));
SELECT setval('service_category_rules_id_seq', (SELECT MAX(id) FROM service_category_rules));
SELECT setval('category_preference_rules_id_seq', (SELECT MAX(id) FROM category_preference_rules));

