package com.wheelo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class CarCsvImporter {
    private static final Logger log = LoggerFactory.getLogger(CarCsvImporter.class);
    private static final String CSV_RESOURCE = "classpath:data/additional_car_variants.csv";
    private static final List<String> HEADERS = List.of(
        "make", "model", "variant", "fuel_type", "transmission", "engine_cc",
        "power_bhp", "power_rpm", "torque_nm", "torque_rpm", "drivetrain",
        "length_mm", "width_mm", "height_mm", "seating_capacity", "fuel_tank_l"
    );
    private static final String UPSERT_VARIANT = """
        INSERT INTO variants (
            model_id, name, slug, ex_showroom_price, fuel_type, transmission,
            engine_cc, mileage_kmpl, seating, image_status, power_bhp, power_rpm,
            torque_nm, torque_rpm, drivetrain, length_mm, width_mm, height_mm, fuel_tank_l
        ) VALUES (?, ?, ?, NULL, ?, ?, ?, NULL, ?, 'COMING_SOON', ?, ?, ?, ?, ?, ?, ?, ?, ?)
        ON DUPLICATE KEY UPDATE
            engine_cc = VALUES(engine_cc),
            seating = VALUES(seating),
            power_bhp = VALUES(power_bhp),
            power_rpm = VALUES(power_rpm),
            torque_nm = VALUES(torque_nm),
            torque_rpm = VALUES(torque_rpm),
            drivetrain = VALUES(drivetrain),
            length_mm = VALUES(length_mm),
            width_mm = VALUES(width_mm),
            height_mm = VALUES(height_mm),
            fuel_tank_l = VALUES(fuel_tank_l)
        """;

    private final JdbcTemplate jdbcTemplate;
    private final ResourceLoader resourceLoader;
    private final boolean enabled;

    public CarCsvImporter(JdbcTemplate jdbcTemplate, ResourceLoader resourceLoader,
                          @Value("${app.import.cars.enabled:false}") boolean enabled) {
        this.jdbcTemplate = jdbcTemplate;
        this.resourceLoader = resourceLoader;
        this.enabled = enabled;
    }

    @Transactional
    public void runIfEligible() {
        Long variantCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM variants", Long.class);
        if (!enabled && variantCount != null && variantCount > 0) {
            log.info("Car CSV import not run: variants table contains {} rows and app.import.cars.enabled is false",
                variantCount);
            return;
        }

        ImportStats stats = importCsv(resourceLoader.getResource(CSV_RESOURCE));
        log.info("Car CSV import complete: rowsRead={}, inserted={}, updated={}, skipped={}, skipReasons={}",
            stats.rowsRead(), stats.inserted(), stats.updated(), stats.skipped(), stats.skipReasons());
    }

    @Transactional
    public ImportStats importCsv(Resource resource) {
        if (!resource.exists()) {
            throw new IllegalStateException("Car CSV resource does not exist: " + resource.getDescription());
        }

        int rowsRead = 0;
        int inserted = 0;
        int updated = 0;
        Map<String, Integer> skippedReasons = new LinkedHashMap<>();

        try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            if (header == null || !parseCsvRecord(header).stream()
                .map(String::trim)
                .map(value -> value.replace("\uFEFF", ""))
                .map(value -> value.toLowerCase(Locale.ROOT))
                .toList()
                .equals(HEADERS)) {
                throw new IllegalStateException("Unexpected car CSV header in " + resource.getDescription());
            }

            String line;
            while ((line = reader.readLine()) != null) {
                rowsRead++;
                try {
                    List<String> cells = parseCsvRecord(line);
                    if (cells.size() != HEADERS.size()) {
                        throw new RowProblem("expected 16 columns but found " + cells.size());
                    }

                    CarRow row = CarRow.from(cells);
                    long brandId = getOrCreateBrand(row.make());
                    long modelId = getOrCreateModel(brandId, row);
                    if ("electric".equalsIgnoreCase(row.fuelType())) {
                        jdbcTemplate.update("UPDATE models SET is_electric = TRUE WHERE id = ?", modelId);
                    }

                    boolean exists = variantExists(modelId, row);
                    jdbcTemplate.update(UPSERT_VARIANT,
                        modelId, row.variant(), slugFor(
                            row.make() + "\u0000" + row.model() + "\u0000" + row.variant()
                                + "\u0000" + row.fuelType() + "\u0000" + row.transmission(), 180),
                        row.fuelType(), row.transmission(), row.engineCc(), row.seatingCapacity(),
                        row.powerBhp(), row.powerRpm(), row.torqueNm(), row.torqueRpm(), row.drivetrain(),
                        row.lengthMm(), row.widthMm(), row.heightMm(), row.fuelTankL());
                    if (exists) {
                        updated++;
                    } else {
                        inserted++;
                    }
                } catch (RowProblem problem) {
                    skippedReasons.merge(problem.getMessage(), 1, Integer::sum);
                }
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read car CSV resource " + resource.getDescription(), exception);
        }

        int skipped = skippedReasons.values().stream().mapToInt(Integer::intValue).sum();
        return new ImportStats(rowsRead, inserted, updated, skipped, Map.copyOf(skippedReasons));
    }

    private long getOrCreateBrand(String make) {
        make = canonicalMake(make);
        List<Long> existing = jdbcTemplate.query(
            "SELECT id FROM brands WHERE name = ?", (resultSet, rowNumber) -> resultSet.getLong(1), make);
        if (!existing.isEmpty()) {
            return existing.getFirst();
        }

        jdbcTemplate.update("INSERT INTO brands (name, slug) VALUES (?, ?)",
            make, slugFor(make, 100));
        return jdbcTemplate.queryForObject("SELECT id FROM brands WHERE name = ?", Long.class, make);
    }

    private static String canonicalMake(String make) {
        if ("MG".equalsIgnoreCase(make)) {
            return "MG Motor";
        }
        if ("Tata".equalsIgnoreCase(make)) {
            return "Tata Motors";
        }
        return make;
    }

    private long getOrCreateModel(long brandId, CarRow row) {
        List<Long> existing = jdbcTemplate.query(
            "SELECT id FROM models WHERE brand_id = ? AND name = ?",
            (resultSet, rowNumber) -> resultSet.getLong(1), brandId, row.model());
        if (!existing.isEmpty()) {
            return existing.getFirst();
        }

        jdbcTemplate.update(
            "INSERT INTO models (brand_id, name, slug, is_electric) VALUES (?, ?, ?, ?)",
            brandId, row.model(), slugFor(row.make() + "\u0000" + row.model(), 140),
            "electric".equalsIgnoreCase(row.fuelType()));
        return jdbcTemplate.queryForObject(
            "SELECT id FROM models WHERE brand_id = ? AND name = ?", Long.class, brandId, row.model());
    }

    private boolean variantExists(long modelId, CarRow row) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM variants WHERE model_id = ? AND name = ? AND fuel_type = ? AND transmission = ?",
            Integer.class, modelId, row.variant(), row.fuelType(), row.transmission());
        return count != null && count > 0;
    }

    private static String slugFor(String value, int maxLength) {
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
            .replaceAll("\\p{M}+", "")
            .toLowerCase(Locale.ROOT);
        String base = normalized.replaceAll("[^a-z0-9]+", "-").replaceAll("(^-+|-+$)", "");
        if (base.isEmpty()) {
            base = "car";
        }
        String suffix = UUID.nameUUIDFromBytes(value.getBytes(StandardCharsets.UTF_8))
            .toString().replace("-", "").substring(0, 10);
        int baseLength = maxLength - suffix.length() - 1;
        if (base.length() > baseLength) {
            base = base.substring(0, baseLength).replaceAll("-+$", "");
        }
        return base + "-" + suffix;
    }

    private static List<String> parseCsvRecord(String line) {
        List<String> cells = new ArrayList<>();
        StringBuilder cell = new StringBuilder();
        boolean quoted = false;
        for (int index = 0; index < line.length(); index++) {
            char current = line.charAt(index);
            if (current == '"') {
                if (quoted && index + 1 < line.length() && line.charAt(index + 1) == '"') {
                    cell.append('"');
                    index++;
                } else {
                    quoted = !quoted;
                }
            } else if (current == ',' && !quoted) {
                cells.add(cell.toString().trim());
                cell.setLength(0);
            } else {
                cell.append(current);
            }
        }
        if (quoted) {
            throw new RowProblem("unterminated quoted field");
        }
        cells.add(cell.toString().trim());
        return cells;
    }

    private record CarRow(
        String make,
        String model,
        String variant,
        String fuelType,
        String transmission,
        Integer engineCc,
        BigDecimal powerBhp,
        Integer powerRpm,
        BigDecimal torqueNm,
        Integer torqueRpm,
        String drivetrain,
        Integer lengthMm,
        Integer widthMm,
        Integer heightMm,
        Integer seatingCapacity,
        BigDecimal fuelTankL
    ) {
        private static CarRow from(List<String> cells) {
            List<String> values = cells.stream().map(String::trim)
                .map(value -> value.isEmpty() ? null : value)
                .toList();
            String make = required(values, 0, "make");
            String model = required(values, 1, "model");
            String variant = required(values, 2, "variant");
            String fuelType = required(values, 3, "fuel_type");
            String transmission = required(values, 4, "transmission");
            validateLength(make, 80, "make");
            validateLength(model, 120, "model");
            validateLength(variant, 120, "variant");
            validateLength(fuelType, 30, "fuel_type");
            validateLength(transmission, 30, "transmission");
            String drivetrain = optional(values, 10);
            validateLength(drivetrain, 20, "drivetrain");
            return new CarRow(make, model, variant, fuelType, transmission,
                integer(values, 5, "engine_cc"), decimal(values, 6, "power_bhp"),
                integer(values, 7, "power_rpm"), decimal(values, 8, "torque_nm"),
                integer(values, 9, "torque_rpm"), drivetrain,
                integer(values, 11, "length_mm"), integer(values, 12, "width_mm"),
                integer(values, 13, "height_mm"), integer(values, 14, "seating_capacity"),
                decimal(values, 15, "fuel_tank_l"));
        }

        private static String required(List<String> values, int index, String field) {
            String value = values.get(index);
            if (value == null) {
                throw new RowProblem("missing required " + field);
            }
            return value;
        }

        private static String optional(List<String> values, int index) {
            return values.get(index);
        }

        private static Integer integer(List<String> values, int index, String field) {
            String value = optional(values, index);
            if (value == null) {
                return null;
            }
            try {
                return new BigDecimal(value).intValueExact();
            } catch (ArithmeticException | NumberFormatException exception) {
                throw new RowProblem("invalid integer " + field);
            }
        }

        private static BigDecimal decimal(List<String> values, int index, String field) {
            String value = optional(values, index);
            if (value == null) {
                return null;
            }
            try {
                return new BigDecimal(value);
            } catch (NumberFormatException exception) {
                throw new RowProblem("invalid decimal " + field);
            }
        }

        private static void validateLength(String value, int maxLength, String field) {
            if (value != null && value.length() > maxLength) {
                throw new RowProblem(field + " exceeds " + maxLength + " characters");
            }
        }
    }

    private static final class RowProblem extends RuntimeException {
        private RowProblem(String message) {
            super(message);
        }
    }

    public record ImportStats(int rowsRead, int inserted, int updated, int skipped,
                              Map<String, Integer> skipReasons) {}
}
