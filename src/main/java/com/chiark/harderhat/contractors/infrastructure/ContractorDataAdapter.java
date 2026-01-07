package com.chiark.harderhat.contractors.infrastructure;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ContractorDataAdapter {

  private final DataSource dataSource;

  private ContractorDataAdapter(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  public static ContractorDataAdapter create(ContractorRepository jpaRepository) {
    return new ContractorDataAdapter(new RealDataSource(jpaRepository));
  }

  public static ContractorDataAdapter createNull() {
    return new ContractorDataAdapter(new StubbedDataSource(new HashMap<>()));
  }

  public static ContractorDataAdapter createNull(Map<UUID, ContractorEntity> initialData) {
    return new ContractorDataAdapter(new StubbedDataSource(initialData));
  }

  public List<ContractorEntity> findAll() {
    return dataSource.findAll();
  }

  public Optional<ContractorEntity> findById(UUID id) {
    return dataSource.findById(id);
  }

  public ContractorEntity save(ContractorEntity entity) {
    return dataSource.save(entity);
  }

  public boolean existsById(UUID id) {
    return dataSource.existsById(id);
  }

  public void clear() {
    dataSource.clear();
  }

  private interface DataSource {
    List<ContractorEntity> findAll();

    Optional<ContractorEntity> findById(UUID id);

    ContractorEntity save(ContractorEntity entity);

    boolean existsById(UUID id);

    void clear();
  }

  private record RealDataSource(ContractorRepository jpaRepository) implements DataSource {

    @Override
    public List<ContractorEntity> findAll() {
      return jpaRepository.findAll();
    }

    @Override
    public Optional<ContractorEntity> findById(UUID id) {
      return jpaRepository.findById(id);
    }

    @Override
    public ContractorEntity save(ContractorEntity entity) {
      return jpaRepository.save(entity);
    }

    @Override
    public boolean existsById(UUID id) {
      return jpaRepository.existsById(id);
    }

    @Override
    public void clear() {
      jpaRepository.deleteAll();
    }
  }

  private record StubbedDataSource(Map<UUID, ContractorEntity> data) implements DataSource {
    private StubbedDataSource(Map<UUID, ContractorEntity> data) {
      this.data = new ConcurrentHashMap<>(data);
    }

    @Override
    public List<ContractorEntity> findAll() {
      return new ArrayList<>(data.values());
    }

    @Override
    public Optional<ContractorEntity> findById(UUID id) {
      return Optional.ofNullable(data.get(id));
    }

    @Override
    public ContractorEntity save(ContractorEntity entity) {
      UUID id = entity.getId();

      if (id == null) {
        id = UUID.randomUUID();
        entity.setId(id);
      }

      data.put(id, entity);
      return entity;
    }

    @Override
    public boolean existsById(UUID id) {
      return data.containsKey(id);
    }

    @Override
    public void clear() {
      data.clear();
    }
  }
}
