package dev.ruancmm.restaurant;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

public class ModularityTest {

    ApplicationModules modules = ApplicationModules.of(RestaurantApplication.class);

    @Test
    void shouldVerifyModularStructure() {
        modules.verify();
    }

    @Test
    void shouldWriteDocumentation() {
        new Documenter(modules).writeModulesAsPlantUml();
    }

    @Test
    void shouldPrintDetectedModules() {
        modules.forEach(System.out::println);
    }
}
