package cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * @author admin
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name="work_phone_shutdown_or_restart_record")
public class WorkPhoneShutdownOrRestartRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String bizId;

    private String taskId;

    private String deviceId;

    private String deviceOwnerId;

    private String rebootReason;

    private Date rebootTime;

    private Date bootCompletedTime;

    @Column(name = "original_sim1_iccid")
    private String originalSim1iccid;

    @Column(name = "original_sim2_iccid")
    private String originalSim2iccid;

    @Column(name = "sim1_iccid")
    private String sim1iccid;

    @Column(name = "sim2_iccid")
    private String sim2iccid;

    private String type;

    private String status;

    private Date createdAt;

    private Date updatedAt;

}
