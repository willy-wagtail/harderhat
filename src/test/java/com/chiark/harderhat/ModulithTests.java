package com.chiark.harderhat;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

class ModulithTests {

  @Test
  void verifiesModularStructure() {
    ApplicationModules modules = ApplicationModules.of(HarderhatApplication.class);
    modules.forEach(System.out::println);
    modules.verify();
  }

  @Test
  void createModuleDocumentation() {
    ApplicationModules modules = ApplicationModules.of(HarderhatApplication.class);
    new Documenter(modules)
        .writeDocumentation()
        .writeIndividualModulesAsPlantUml();
  }
}
