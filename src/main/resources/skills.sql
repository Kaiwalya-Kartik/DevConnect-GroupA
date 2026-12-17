-- Sample reference skills for the lab. Safe to run repeatedly.
INSERT INTO skills (name, category) SELECT 'Java', 'Programming' WHERE NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Java');
INSERT INTO skills (name, category) SELECT 'Spring Boot', 'Backend' WHERE NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Spring Boot');
INSERT INTO skills (name, category) SELECT 'Python', 'Programming' WHERE NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Python');
