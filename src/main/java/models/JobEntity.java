package models;

import jakarta.persistence.*;
import lombok.*;
import models.common.BaseEntity;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.UUID;

@Entity(name = "job")
@Table(name = "`job`")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class JobEntity extends BaseEntity implements Serializable {
    @Id
    @Column(name = "`id`", columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "`job_name`", nullable = false)
    private String jobName;

}
