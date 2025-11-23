package com.example.rag.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "kb_metadata")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KbMetadata {

    @Id
    private String kbId;

    @Enumerated(EnumType.STRING)
    private IndexPolicy indexPolicy;

    private String physicalIndex;

    @Enumerated(EnumType.STRING)
    private KbStatus status;

    private Long docCount;

    public enum IndexPolicy {
        SHARED, DEDICATED
    }

    public enum KbStatus {
        ACTIVE, MIGRATING
    }
}
