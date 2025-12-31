package com.chiark.harderhat.observations.infrastructure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class ObservationConfig {

    @Bean
    ObservationDataAdapter observationDataAdapter(ObservationRepository jpaRepository) {
        return ObservationDataAdapter.create(jpaRepository);
    }
}
