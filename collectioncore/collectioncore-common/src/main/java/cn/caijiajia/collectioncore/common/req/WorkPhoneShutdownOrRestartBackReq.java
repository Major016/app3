package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author admin
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "WorkPhoneShutdownOrRestartReq",description = "工作手机关机或重启回调请求实体")
public class WorkPhoneShutdownOrRestartBackReq {

    private String taskId;

    private String deviceId;

    private String deviceOwnerId;

    private String rebootReason;

    private Date rebootTime;

    private Date bootCompletedTime;

    private String originalSim1iccid;

    private String originalSim2iccid;

    private String sim1iccid;

    private String sim2iccid;

    private String status;
}
