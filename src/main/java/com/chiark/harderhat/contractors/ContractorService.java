package com.chiark.harderhat.contractors;

import com.chiark.harderhat.contractors.infrastructure.ContractorDataAdapter;
import com.chiark.harderhat.contractors.infrastructure.ContractorEntity;
import com.chiark.harderhat.contractors.infrastructure.ContractorMapper;
import com.chiark.harderhat.contractors.models.Contractor;
import com.chiark.harderhat.contractors.models.requests.CreateContractorRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ContractorService {

  private final ContractorDataAdapter adapter;
  private final ContractorMapper mapper;

  public ContractorService(ContractorDataAdapter adapter, ContractorMapper mapper) {
    this.adapter = adapter;
    this.mapper = mapper;
  }

  public List<Contractor> getAll() {
    return adapter.findAll()
        .stream()
        .map(mapper::toDomain)
        .toList();
  }

  public Optional<Contractor> getById(UUID contractorId) {
    return adapter.findById(contractorId)
        .map(mapper::toDomain);
  }

  public Contractor create(CreateContractorRequest request) {
    ContractorEntity entity = ContractorEntity.builder()
        .name(request.name())
        .personIds(request.personIds() != null ? new ArrayList<>(request.personIds()) : new ArrayList<>())
        .build();

    ContractorEntity saved = adapter.save(entity);
    return mapper.toDomain(saved);
  }

  public boolean existsById(UUID contractorId) {
    return adapter.existsById(contractorId);
  }
}
