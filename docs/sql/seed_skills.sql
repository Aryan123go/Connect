-- Run AFTER the app has started once (Hibernate creates the tables), against database devconnectb.
-- Skills are reference data: developers are linked to them by skillIds in the API.
INSERT INTO skills (name, category) VALUES
  ('Java',        'Backend'),
  ('Spring Boot', 'Backend'),
  ('PostgreSQL',  'Database'),
  ('React',       'Frontend'),
  ('Python',      'Backend'),
  ('Docker',      'DevOps')
ON CONFLICT (name) DO NOTHING;

SELECT * FROM skills ORDER BY id;
