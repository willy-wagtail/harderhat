package com.chiark.harderhat.contractors.infrastructure;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "contractors")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractorEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  private String name;

  @ElementCollection
  @CollectionTable(
      name = "contractor_persons",
      joinColumns = @JoinColumn(name = "contractor_id")
  )
  @Column(name = "person_id")
  @Builder.Default
  private List<UUID> personIds = new ArrayList<>();
}
