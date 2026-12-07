package com.nilachakra.data.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Table(name = "model_details")
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ModelDetails extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer modelId;

    @Column(name = "family_name", nullable = false)
    private String familyName;

    @Column(name = "model_name", nullable = false)
    private String modelName;

    @Column(name = "display_name", nullable = false)
    private String displayName;

    @Column(name = "is_default", nullable = false)
    private Boolean isDefault;

    @Column(name = "model_sequence", nullable = false)
    private Integer modelSequence;

    @Column(name = "query_size", nullable = false)
    private Integer querySize;

    @OneToMany(mappedBy = "model")
    private List<ChatMessage> chatMessages = new ArrayList<>();
}
