package com.wheelo.config;

import com.wheelo.service.CarCsvImporter;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class CarCsvImportRunner implements ApplicationRunner {
    private final CarCsvImporter importer;

    public CarCsvImportRunner(CarCsvImporter importer) {
        this.importer = importer;
    }

    @Override
    public void run(ApplicationArguments args) {
        importer.runIfEligible();
    }
}
