package com.chiark.harderhat.observations.internal;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class ObservationConfig {

    @Bean
    ObservationDataAdapter observationRepository(ObservationRepository jpaRepository) {
        return ObservationDataAdapter.create(jpaRepository);
    }
}
