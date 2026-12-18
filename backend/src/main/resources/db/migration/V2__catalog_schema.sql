CREATE TABLE brands (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE,
    slug VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE cities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE,
    state_name VARCHAR(80) NOT NULL
);

CREATE TABLE models (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    brand_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    slug VARCHAR(140) NOT NULL UNIQUE,
    body_type VARCHAR(40) NOT NULL,
    launch_year INT NOT NULL,
    image_status VARCHAR(40) NOT NULL DEFAULT 'COMING_SOON',
    CONSTRAINT fk_model_brand FOREIGN KEY (brand_id) REFERENCES brands(id)
);

CREATE TABLE variants (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    model_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    slug VARCHAR(180) NOT NULL UNIQUE,
    ex_showroom_price BIGINT NOT NULL,
    fuel_type VARCHAR(30) NOT NULL,
    transmission VARCHAR(30) NOT NULL,
    engine_cc INT NOT NULL,
    mileage_kmpl DECIMAL(5,2) NOT NULL,
    seating INT NOT NULL,
    image_status VARCHAR(40) NOT NULL DEFAULT 'COMING_SOON',
    CONSTRAINT fk_variant_model FOREIGN KEY (model_id) REFERENCES models(id)
);

INSERT INTO brands (name, slug) VALUES
 ('Ardent','ardent'),('Bharat Motors','bharat-motors'),('Citara','citara'),('Drivon','drivon'),
 ('Elara','elara'),('Futura','futura'),('Gaia','gaia'),('Horizon','horizon'),
 ('Indigo','indigo'),('Jovian','jovian'),('Kestrel','kestrel'),('Lumina','lumina');

INSERT INTO cities (name,state_name) VALUES
 ('Mumbai','Maharashtra'),('Delhi','Delhi'),('Bengaluru','Karnataka'),('Hyderabad','Telangana'),
 ('Chennai','Tamil Nadu'),('Pune','Maharashtra'),('Ahmedabad','Gujarat'),('Kolkata','West Bengal'),
 ('Jaipur','Rajasthan'),('Lucknow','Uttar Pradesh'),('Chandigarh','Chandigarh'),('Kochi','Kerala');

INSERT INTO models (brand_id,name,slug,body_type,launch_year) VALUES
 (1,'Ardent Neo','ardent-neo','Hatchback',2024),(1,'Ardent Crest','ardent-crest','SUV',2025),(1,'Ardent Pace','ardent-pace','Sedan',2023),(1,'Ardent Volt','ardent-volt','Electric',2025),
 (2,'Bharat One','bharat-one','Hatchback',2023),(2,'Bharat Cross','bharat-cross','SUV',2024),(2,'Bharat Prime','bharat-prime','Sedan',2022),(2,'Bharat Eco','bharat-eco','Electric',2025),
 (3,'Citara Lite','citara-lite','Hatchback',2024),(3,'Citara Urban','citara-urban','SUV',2023),(3,'Citara Edge','citara-edge','Sedan',2025),
 (4,'Drivon Mini','drivon-mini','Hatchback',2022),(4,'Drivon Trail','drivon-trail','SUV',2024),(4,'Drivon Motion','drivon-motion','Sedan',2023),(4,'Drivon Charge','drivon-charge','Electric',2025),
 (5,'Elara Bloom','elara-bloom','Hatchback',2024),(5,'Elara Rise','elara-rise','SUV',2025),(5,'Elara Glide','elara-glide','Sedan',2023),
 (6,'Futura Spark','futura-spark','Hatchback',2023),(6,'Futura Nova','futura-nova','SUV',2024),(6,'Futura Aura','futura-aura','Sedan',2025),(6,'Futura Eon','futura-eon','Electric',2024),
 (7,'Gaia Leaf','gaia-leaf','Hatchback',2022),(7,'Gaia Terra','gaia-terra','SUV',2024),(7,'Gaia Flow','gaia-flow','Sedan',2023),
 (8,'Horizon Swift','horizon-swift','Hatchback',2025),(8,'Horizon Roam','horizon-roam','SUV',2024),(8,'Horizon Line','horizon-line','Sedan',2023),
 (9,'Indigo Start','indigo-start','Hatchback',2023),(9,'Indigo Peak','indigo-peak','SUV',2025),(9,'Indigo Quiet','indigo-quiet','Sedan',2024),
 (10,'Jovian Comet','jovian-comet','Hatchback',2024),(10,'Jovian Orbit','jovian-orbit','SUV',2025),(10,'Jovian Signal','jovian-signal','Sedan',2023),
 (11,'Kestrel Dawn','kestrel-dawn','Hatchback',2023),(11,'Kestrel Wild','kestrel-wild','SUV',2024),(11,'Kestrel Air','kestrel-air','Sedan',2025),
 (12,'Lumina Sun','lumina-sun','Hatchback',2024),(12,'Lumina Field','lumina-field','SUV',2025),(12,'Lumina Ray','lumina-ray','Electric',2024);

INSERT INTO variants (model_id,name,slug,ex_showroom_price,fuel_type,transmission,engine_cc,mileage_kmpl,seating)
SELECT id, CONCAT(name,' Base'), CONCAT(slug,'-base'), 650000 + id * 10000, 'Petrol', 'Manual', 1197, 20.40, 5 FROM models;

INSERT INTO variants (model_id,name,slug,ex_showroom_price,fuel_type,transmission,engine_cc,mileage_kmpl,seating)
SELECT id, CONCAT(name,' Smart'), CONCAT(slug,'-smart'), 820000 + id * 12000, 'Petrol', 'Automatic', 1498, 18.75, 5 FROM models;

INSERT INTO variants (model_id,name,slug,ex_showroom_price,fuel_type,transmission,engine_cc,mileage_kmpl,seating)
SELECT id, CONCAT(name,' Max'), CONCAT(slug,'-max'), 1050000 + id * 15000,
       CASE WHEN body_type = 'Electric' THEN 'Electric' ELSE 'Diesel' END,
       'Automatic', CASE WHEN body_type = 'Electric' THEN 0 ELSE 1993 END,
       CASE WHEN body_type = 'Electric' THEN 19.50 ELSE 21.20 END, 5
FROM models;
