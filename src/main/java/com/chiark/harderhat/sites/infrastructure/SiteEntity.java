package com.chiark.harderhat.sites.infrastructure;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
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

  @OneToMany(mappedBy = "site", cascade = CascadeType.ALL, orphanRemoval = true)
  @Builder.Default
  private List<SiteLocationEntity> locations = new ArrayList<>();

  private UUID primaryContractorId;
}
