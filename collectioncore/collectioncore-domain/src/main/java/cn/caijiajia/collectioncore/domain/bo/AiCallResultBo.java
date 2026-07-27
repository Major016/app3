package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/21 21:41
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AiCallResultBo {

    /*
     *经营活动引擎动作流水，作为外呼记录表的主键
     */
    private String actionSerial;

    /*
     *经营活动引擎流水号
     */
    private String bizSerial;

    private String uid;

    private String taskId;

    private Integer execStatus;

    private Integer callStatus;

    private Integer statusDetail;

    private Integer answerStatus;

    private String communicationResult;

    private String customTag;
}
