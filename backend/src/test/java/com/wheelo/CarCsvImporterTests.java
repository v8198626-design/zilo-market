package com.wheelo;

import com.wheelo.service.CarCsvImporter;
import com.wheelo.service.CarCsvImporter.ImportStats;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

@JdbcTest(properties = {
    "spring.flyway.enabled=false",
    "spring.datasource.url=jdbc:h2:mem:car-import-tests;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver"
})
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(CarCsvImporter.class)
class CarCsvImporterTests {
    private static final String CSV_HEADER =
        "make,model,variant,fuel_type,transmission,engine_cc,power_bhp,power_rpm,torque_nm,torque_rpm,drivetrain,length_mm,width_mm,height_mm,seating_capacity,fuel_tank_l";

    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private DataSource dataSource;
    @Autowired private CarCsvImporter importer;

    @BeforeEach
    void createPreImportSchemaAndApplyV6() {
        jdbcTemplate.execute("DROP TABLE IF EXISTS variants");
        jdbcTemplate.execute("DROP TABLE IF EXISTS models");
        jdbcTemplate.execute("DROP TABLE IF EXISTS brands");
        jdbcTemplate.execute("""
            CREATE TABLE brands (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(80) NOT NULL UNIQUE,
                slug VARCHAR(100) NOT NULL UNIQUE
            )
            """);
        jdbcTemplate.execute("""
            CREATE TABLE models (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                brand_id BIGINT NOT NULL,
                name VARCHAR(120) NOT NULL,
                slug VARCHAR(140) NOT NULL UNIQUE,
                body_type VARCHAR(40) NOT NULL,
                launch_year INT NOT NULL,
                image_status VARCHAR(40) NOT NULL DEFAULT 'COMING_SOON',
                category VARCHAR(80),
                is_electric BOOLEAN NOT NULL DEFAULT FALSE,
                indicative_start_price BIGINT,
                price_is_approx BOOLEAN NOT NULL DEFAULT FALSE,
                price_note VARCHAR(255)
            )
            """);
        jdbcTemplate.execute("""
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
                image_status VARCHAR(40) NOT NULL DEFAULT 'COMING_SOON'
            )
            """);
        new ResourceDatabasePopulator(new ClassPathResource("db/migration/V6__importable_car_variants.sql"))
            .execute(dataSource);
    }

    @Test
    void importsRowsAndUpsertsThemWithoutDuplicates() {
        ImportStats firstRun = importer.importCsv(new ClassPathResource("data/additional_car_variants.csv"));
        int countAfterFirstRun = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM variants", Integer.class);
        ImportStats secondRun = importer.importCsv(new ClassPathResource("data/additional_car_variants.csv"));
        int countAfterSecondRun = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM variants", Integer.class);

        assertEquals(254, firstRun.rowsRead());
        assertEquals(0, firstRun.skipped());
        assertEquals(254, firstRun.inserted() + firstRun.updated());
        assertEquals(0, secondRun.inserted());
        assertEquals(254, secondRun.updated());
        assertEquals(countAfterFirstRun, countAfterSecondRun);

        assertEquals(1, jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM variants v JOIN models m ON m.id = v.model_id "
                + "JOIN brands b ON b.id = m.brand_id "
                + "WHERE b.name = 'Honda' AND m.name = 'Amaze' AND v.name = '1.2 S i-VTEC' "
                + "AND v.engine_cc = 1198 AND v.power_bhp = 87 AND v.fuel_tank_l = 35",
            Integer.class));
        assertEquals(1, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM brands WHERE name = 'MG Motor'", Integer.class));
        assertEquals(1, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM brands WHERE name = 'Tata Motors'", Integer.class));
        assertEquals(0, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM brands WHERE name IN ('MG', 'Tata')", Integer.class));
    }

    @Test
    void startupImportsWhenTheVariantsTableIsEmpty() {
        importer.runIfEligible();

        assertEquals(254, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM variants", Integer.class));
        importer.runIfEligible();
        assertEquals(254, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM variants", Integer.class));
    }

    @Test
    void convertsEmptySpecsToNullAndSkipsInvalidRowsWithReasons() {
        String electricRow = String.join(",", "Honda", "Test EV", "Electric", "Electric", "Automatic",
            "", "", "", "", "", "", "", "", "", "5", "");
        String invalidRow = String.join(",", "Honda", "Test EV", "Bad Engine", "Petrol", "Manual",
            "not-a-number", "", "", "", "", "", "", "", "", "5", "");
        String csv = CSV_HEADER + "\n" + electricRow + "\n" + invalidRow + "\n";

        ImportStats stats = importer.importCsv(new ByteArrayResource(csv.getBytes(StandardCharsets.UTF_8)));

        assertEquals(2, stats.rowsRead());
        assertEquals(1, stats.inserted());
        assertEquals(1, stats.skipped());
        assertEquals(1, stats.skipReasons().get("invalid integer engine_cc"));
        assertEquals(1, jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM variants WHERE engine_cc IS NULL AND power_bhp IS NULL "
                + "AND fuel_tank_l IS NULL AND drivetrain IS NULL", Integer.class));
    }
}
