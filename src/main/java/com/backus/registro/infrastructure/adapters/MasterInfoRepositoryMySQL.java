package com.backus.registro.infrastructure.adapters;

import com.backus.registro.domain.model.MasterProductInfo;
import com.backus.registro.domain.model.Stores;
import com.backus.registro.domain.ports.MasterInfoRepository;
import com.backus.registro.infrastructure.entity.MasterInfoEntity;
import com.backus.registro.infrastructure.rest.mapper.MasterInfoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MasterInfoRepositoryMySQL implements MasterInfoRepository {

    private final MasterInfoCrudRepositoryMySQL repositoryMySQL;
    private final MasterInfoMapper masterInfoMapper;

    @Autowired // Forzamos la detección
    public MasterInfoRepositoryMySQL(MasterInfoMapper masterInfoMapper, MasterInfoCrudRepositoryMySQL repositoryMySQL) {
        this.masterInfoMapper = masterInfoMapper;
        this.repositoryMySQL = repositoryMySQL;
    }

    @Override
    @Transactional
    public void deleteByStore(Stores store) {
        this.repositoryMySQL.deleteByStore(store.toString());
    }

    @Override
    @Transactional
    public MasterProductInfo save(MasterProductInfo masterProductInfo) {
        MasterInfoEntity masterInfoEntity = this.masterInfoMapper.toEntity(masterProductInfo);
        return this.masterInfoMapper.toDomain(this.repositoryMySQL.save(masterInfoEntity));
    }

    @Override
    @Transactional
    public Optional<MasterProductInfo> getByStore(Stores store) {
        MasterInfoEntity masterInfoEntity = this.repositoryMySQL.findByStore(store.toString());
        return Optional.ofNullable(this.masterInfoMapper.toDomain(masterInfoEntity));
    }
}
