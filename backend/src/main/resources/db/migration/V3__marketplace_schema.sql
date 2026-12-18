CREATE TABLE used_cars (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dealer_id BIGINT,
    title VARCHAR(180) NOT NULL,
    slug VARCHAR(220) NOT NULL UNIQUE,
    brand VARCHAR(80) NOT NULL,
    model_name VARCHAR(120) NOT NULL,
    variant_name VARCHAR(120),
    city VARCHAR(80) NOT NULL,
    manufacture_year INT NOT NULL,
    kilometers INT NOT NULL,
    fuel_type VARCHAR(30) NOT NULL,
    transmission VARCHAR(30) NOT NULL,
    owners INT NOT NULL,
    price BIGINT NOT NULL,
    description VARCHAR(2000),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    image_status VARCHAR(40) NOT NULL DEFAULT 'COMING_SOON',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE used_car_images (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    used_car_id BIGINT NOT NULL,
    storage_key VARCHAR(255) NOT NULL,
    original_name VARCHAR(255),
    sort_order INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_used_car_image FOREIGN KEY (used_car_id) REFERENCES used_cars(id)
);

CREATE TABLE leads (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    type VARCHAR(30) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(180),
    phone VARCHAR(20) NOT NULL,
    city VARCHAR(80),
    variant_id BIGINT,
    used_car_id BIGINT,
    message VARCHAR(2000),
    status VARCHAR(30) NOT NULL DEFAULT 'NEW',
    dealer_id BIGINT,
    assigned_to BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE test_drives (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    lead_id BIGINT,
    dealer_id BIGINT NOT NULL,
    variant_id BIGINT,
    used_car_id BIGINT,
    customer_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    city VARCHAR(80) NOT NULL,
    scheduled_at TIMESTAMP NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'REQUESTED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE inventory_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dealer_id BIGINT NOT NULL,
    used_car_id BIGINT,
    title VARCHAR(180) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    added_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dealer_id BIGINT,
    variant_id BIGINT,
    used_car_id BIGINT,
    customer_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    amount BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO used_cars (title,slug,brand,model_name,variant_name,city,manufacture_year,kilometers,fuel_type,transmission,owners,price,description,status) VALUES
 ('Ardent Neo Base 2023','ardent-neo-base-2023','Ardent','Neo','Base','Mumbai',2023,28000,'Petrol','Manual',1,625000,'A well-maintained city hatchback with complete service history.','ACTIVE'),
 ('Bharat Cross Smart 2024','bharat-cross-smart-2024','Bharat Motors','Cross','Smart','Delhi',2024,18000,'Petrol','Automatic',1,1180000,'Family SUV with recently renewed insurance.','ACTIVE'),
 ('Citara Urban Smart 2023','citara-urban-smart-2023','Citara','Urban','Smart','Bengaluru',2023,35000,'Petrol','Automatic',2,1420000,'Comfortable automatic SUV with regular maintenance.','ACTIVE'),
 ('Drivon Trail Max 2022','drivon-trail-max-2022','Drivon','Trail','Max','Pune',2022,48000,'Diesel','Automatic',2,1680000,'Highway-ready SUV with documented service records.','ACTIVE'),
 ('Elara Rise Base 2024','elara-rise-base-2024','Elara','Rise','Base','Hyderabad',2024,22000,'Petrol','Manual',1,960000,'Low-mileage compact SUV with factory warranty.','ACTIVE'),
 ('Futura Aura Smart 2023','futura-aura-smart-2023','Futura','Aura','Smart','Ahmedabad',2023,41000,'Petrol','Automatic',1,1100000,'Sedan prepared for city and highway use.','ACTIVE'),
 ('Gaia Terra Base 2022','gaia-terra-base-2022','Gaia','Terra','Base','Chennai',2022,52000,'Diesel','Manual',3,890000,'Reliable diesel SUV with service history.','ACTIVE'),
 ('Horizon Roam Max 2024','horizon-roam-max-2024','Horizon','Roam','Max','Jaipur',2024,16000,'Diesel','Automatic',1,1940000,'Single-owner premium SUV.','ACTIVE'),
 ('Indigo Peak Smart 2023','indigo-peak-smart-2023','Indigo','Peak','Smart','Lucknow',2023,39000,'Petrol','Automatic',1,1360000,'Feature-rich automatic SUV.','ACTIVE'),
 ('Lumina Field Base 2024','lumina-field-base-2024','Lumina','Field','Base','Kochi',2024,12000,'Electric','Automatic',1,2050000,'Electric SUV with charger and complete paperwork.','ACTIVE');
