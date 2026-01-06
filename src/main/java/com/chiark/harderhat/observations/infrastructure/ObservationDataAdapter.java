package com.chiark.harderhat.observations.infrastructure;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ObservationDataAdapter {

  private final DataSource dataSource;

  private ObservationDataAdapter(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  public static ObservationDataAdapter create(ObservationRepository jpaRepository) {
    return new ObservationDataAdapter(new RealDataSource(jpaRepository));
  }

  public static ObservationDataAdapter createNull() {
    return new ObservationDataAdapter(new StubbedDataSource(new HashMap<>()));
  }

  public static ObservationDataAdapter createNull(Map<UUID, ObservationEntity> initialData) {
    return new ObservationDataAdapter(new StubbedDataSource(initialData));
  }

  public List<ObservationEntity> findAll() {
    return dataSource.findAll();
  }

  public Optional<ObservationEntity> findById(UUID id) {
    return dataSource.findById(id);
  }

  public ObservationEntity save(ObservationEntity entity) {
    return dataSource.save(entity);
  }

  public void clear() {
    dataSource.clear();
  }

  private interface DataSource {
    List<ObservationEntity> findAll();

    Optional<ObservationEntity> findById(UUID id);

    ObservationEntity save(ObservationEntity entity);

    void clear();
  }

  private record RealDataSource(ObservationRepository jpaRepository) implements DataSource {

    @Override
    public List<ObservationEntity> findAll() {
      return jpaRepository.findAll();
    }

    @Override
    public Optional<ObservationEntity> findById(UUID id) {
      return jpaRepository.findById(id);
    }

    @Override
    public ObservationEntity save(ObservationEntity entity) {
      return jpaRepository.save(entity);
    }

    @Override
    public void clear() {
      jpaRepository.deleteAll();
    }
  }

  private record StubbedDataSource(Map<UUID, ObservationEntity> data) implements DataSource {
    private StubbedDataSource(Map<UUID, ObservationEntity> data) {
      this.data = new ConcurrentHashMap<>(data);
    }

    @Override
    public List<ObservationEntity> findAll() {
      return new ArrayList<>(data.values());
    }

    @Override
    public Optional<ObservationEntity> findById(UUID id) {
      return Optional.ofNullable(data.get(id));
    }

    @Override
    public ObservationEntity save(ObservationEntity entity) {
      UUID id = entity.getId();

      if (id == null) {
        id = UUID.randomUUID();
        entity.setId(id);
      }

      data.put(id, entity);
      return entity;
    }

    @Override
    public void clear() {
      data.clear();
    }
  }
}
