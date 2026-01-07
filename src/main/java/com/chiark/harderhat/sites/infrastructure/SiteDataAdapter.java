package com.chiark.harderhat.sites.infrastructure;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SiteDataAdapter {

  private final DataSource dataSource;

  private SiteDataAdapter(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  public static SiteDataAdapter create(SiteRepository jpaRepository) {
    return new SiteDataAdapter(new RealDataSource(jpaRepository));
  }

  public static SiteDataAdapter createNull() {
    return new SiteDataAdapter(new StubbedDataSource(new HashMap<>()));
  }

  public static SiteDataAdapter createNull(Map<UUID, SiteEntity> initialData) {
    return new SiteDataAdapter(new StubbedDataSource(initialData));
  }

  public List<SiteEntity> findAll() {
    return dataSource.findAll();
  }

  public Optional<SiteEntity> findById(UUID id) {
    return dataSource.findById(id);
  }

  public SiteEntity save(SiteEntity entity) {
    return dataSource.save(entity);
  }

  public void clear() {
    dataSource.clear();
  }

  public List<SiteEntity> findByPrimaryContractorId(UUID primaryContractorId) {
    return dataSource.findByPrimaryContractorId(primaryContractorId);
  }

  private interface DataSource {
    List<SiteEntity> findAll();

    Optional<SiteEntity> findById(UUID id);

    SiteEntity save(SiteEntity entity);

    void clear();

    List<SiteEntity> findByPrimaryContractorId(UUID primaryContractorId);
  }

  private record RealDataSource(SiteRepository jpaRepository) implements DataSource {

    @Override
    public List<SiteEntity> findAll() {
      return jpaRepository.findAll();
    }

    @Override
    public Optional<SiteEntity> findById(UUID id) {
      return jpaRepository.findById(id);
    }

    @Override
    public SiteEntity save(SiteEntity entity) {
      return jpaRepository.save(entity);
    }

    @Override
    public void clear() {
      jpaRepository.deleteAll();
    }

    @Override
    public List<SiteEntity> findByPrimaryContractorId(UUID primaryContractorId) {
      return jpaRepository.findByPrimaryContractorId(primaryContractorId);
    }
  }

  private record StubbedDataSource(Map<UUID, SiteEntity> data) implements DataSource {
    private StubbedDataSource(Map<UUID, SiteEntity> data) {
      this.data = new ConcurrentHashMap<>(data);
    }

    @Override
    public List<SiteEntity> findAll() {
      return new ArrayList<>(data.values());
    }

    @Override
    public Optional<SiteEntity> findById(UUID id) {
      return Optional.ofNullable(data.get(id));
    }

    @Override
    public SiteEntity save(SiteEntity entity) {
      UUID id = entity.getId();

      if (id == null) {
        id = UUID.randomUUID();
        entity.setId(id);
      }

      if (entity.getLocations() != null) {
        for (var location : entity.getLocations()) {
          if (location.getId() == null) {
            location.setId(UUID.randomUUID());
          }
        }
      }

      data.put(id, entity);
      return entity;
    }

    @Override
    public void clear() {
      data.clear();
    }

    @Override
    public List<SiteEntity> findByPrimaryContractorId(UUID primaryContractorId) {
      return data.values().stream()
          .filter(site -> primaryContractorId.equals(site.getPrimaryContractorId()))
          .toList();
    }
  }
}