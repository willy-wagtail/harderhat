package com.chiark.harderhat.sites.infrastructure;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "sites")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SiteEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  private String name;

  @ElementCollection
  @CollectionTable(name = "site_locations", joinColumns = @JoinColumn(name = "site_id"))
  @Column(name = "location_id")
  private List<UUID> siteLocationIds;

  private UUID primaryContractorId;
}
