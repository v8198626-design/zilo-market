ALTER TABLE variants ADD COLUMN power_bhp DECIMAL(6,2) NULL;
ALTER TABLE variants ADD COLUMN power_rpm INT NULL;
ALTER TABLE variants ADD COLUMN torque_nm DECIMAL(7,2) NULL;
ALTER TABLE variants ADD COLUMN torque_rpm INT NULL;
ALTER TABLE variants ADD COLUMN drivetrain VARCHAR(20) NULL;
ALTER TABLE variants ADD COLUMN length_mm INT NULL;
ALTER TABLE variants ADD COLUMN width_mm INT NULL;
ALTER TABLE variants ADD COLUMN height_mm INT NULL;
ALTER TABLE variants ADD COLUMN fuel_tank_l DECIMAL(6,2) NULL;

ALTER TABLE models MODIFY COLUMN body_type VARCHAR(40) NULL;
ALTER TABLE models MODIFY COLUMN launch_year INT NULL;

ALTER TABLE variants MODIFY COLUMN ex_showroom_price BIGINT NULL;
ALTER TABLE variants MODIFY COLUMN engine_cc INT NULL;
ALTER TABLE variants MODIFY COLUMN mileage_kmpl DECIMAL(5,2) NULL;
ALTER TABLE variants MODIFY COLUMN seating INT NULL;

ALTER TABLE models
    ADD CONSTRAINT uq_models_brand_name UNIQUE (brand_id, name);

ALTER TABLE variants
    ADD CONSTRAINT uq_variants_model_name_fuel_transmission
    UNIQUE (model_id, name, fuel_type, transmission);
