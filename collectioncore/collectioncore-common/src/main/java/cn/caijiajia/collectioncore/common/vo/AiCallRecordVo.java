package cn.caijiajia.collectioncore.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/21 20:17
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AiCallRecordVo {


    private String  bizSerial;
    private Integer status;
    private Integer answerStatus;
    private String callTime;
    private String answerTime;
    private String hangupTime;
    private String duration;
    private String communicationResult;
    private String customTag;
    private String recordUrl;
    private String hangupPoint;
    private Integer hangupRole;
    private String communicationDesc;
    private List<ChatLogVo> chatLogs;
    private Integer transferType;
    private String callSerial;
    private String phoneCircuitPrefix;
    private String callingNumber;
    private String audioKey;
}
