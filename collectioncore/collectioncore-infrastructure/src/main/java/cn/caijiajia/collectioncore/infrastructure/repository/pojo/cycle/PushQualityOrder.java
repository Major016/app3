package cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/03/31
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Table(name = "push_quality_order")
public class PushQualityOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String actionSerial;

    private String bizSerial;

    private String taskId;

    private String uid;

    private String staffId;

    private String qualityDataId;

    private String qualityDataSource;

    private String session;

    private Integer priority;

    private String customParam;

    private String aiParseResult;

    private String aiParseMsg;

    private Boolean isManual;

    private String asrResult;

    private Boolean pushStatus;

    private Integer pushNum;

    private String dataType;

    private String remark;

    private Date createdAt;

    private Date updatedAt;
}
