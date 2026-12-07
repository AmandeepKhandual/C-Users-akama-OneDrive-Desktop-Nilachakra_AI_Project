package com.nilachakra.data.repository;

import com.nilachakra.data.DTO.ModelInfoDTO;
import com.nilachakra.data.entity.ModelDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ModelDetailsRepo extends JpaRepository<ModelDetails, Long> {
    @Query("select new com.nilachakra.data.DTO.ModelInfoDTO(m.modelId, m.familyName, m.modelName, m.displayName, m.isDefault) " +
            "from ModelDetails m where m.isActive = :active order by m.modelSequence")
    List<ModelInfoDTO> getAllModels(@Param("active") Boolean active);

    @Query("select new com.nilachakra.data.DTO.ModelInfoDTO(m.modelId, m.familyName, m.modelName, m.displayName, m.isDefault) " +
            "from ModelDetails m where m.modelId = :modelId")
    Optional<ModelInfoDTO> getModelByModelId(Integer modelId);

    Optional<ModelDetails> findByModelName(String modelName);
}
