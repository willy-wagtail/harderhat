package com.chiark.harderhat.observations.internal;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

class ObservationDataAdapter {

  private final DataSource dataSource;

  private ObservationDataAdapter(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  static ObservationDataAdapter create(ObservationRepository jpaRepository) {
    return new ObservationDataAdapter(new RealDataSource(jpaRepository));
  }

  static ObservationDataAdapter createNull() {
    return new ObservationDataAdapter(new StubbedDataSource(new HashMap<>()));
  }

  static ObservationDataAdapter createNull(Map<UUID, ObservationEntity> initialData) {
    return new ObservationDataAdapter(new StubbedDataSource(initialData));
  }

  List<ObservationEntity> findAll() {
    return dataSource.findAll();
  }

  Optional<ObservationEntity> findById(UUID id) {
    return dataSource.findById(id);
  }

  ObservationEntity save(ObservationEntity entity) {
    return dataSource.save(entity);
  }

  private interface DataSource {
    List<ObservationEntity> findAll();

    Optional<ObservationEntity> findById(UUID id);

    ObservationEntity save(ObservationEntity entity);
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
  }
}
