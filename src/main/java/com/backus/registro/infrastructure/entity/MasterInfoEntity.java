package com.backus.registro.infrastructure.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "master_info")
@Getter
@Setter
@NoArgsConstructor
public class MasterInfoEntity {

    @Id
    @Column(name = "store", nullable = false)
    private String store;

    @OneToMany(
            mappedBy = "masterInfo",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<MasterInfoDetailEntity> details;

    public MasterInfoEntity(String store, List<MasterInfoDetailEntity> details) {
        this.store = store;
        this.details = details;
        details.forEach(d -> d.setMasterInfo(this));
    }
}
