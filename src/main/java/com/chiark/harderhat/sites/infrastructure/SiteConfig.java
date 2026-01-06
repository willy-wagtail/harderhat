package com.chiark.harderhat.sites.infrastructure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class SiteConfig {

  @Bean
  SiteDataAdapter siteDataAdapter(SiteRepository jpaRepository) {
    return SiteDataAdapter.create(jpaRepository);
  }
}