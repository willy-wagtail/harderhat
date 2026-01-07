package com.chiark.harderhat.contractors.infrastructure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class ContractorConfig {

  @Bean
  ContractorDataAdapter contractorDataAdapter(ContractorRepository jpaRepository) {
    return ContractorDataAdapter.create(jpaRepository);
  }
}
