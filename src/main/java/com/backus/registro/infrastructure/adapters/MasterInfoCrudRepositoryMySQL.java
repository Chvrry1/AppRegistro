package com.backus.registro.infrastructure.adapters;

import com.backus.registro.infrastructure.entity.MasterInfoEntity;
import org.springframework.data.repository.CrudRepository;


public interface MasterInfoCrudRepositoryMySQL extends CrudRepository<MasterInfoEntity, String> {
    void deleteByStore(String store);

    MasterInfoEntity findByStore(String string);
}
