package cn.caijiajia.collection.bo.spiegel;

import lombok.*;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SpiUserAudit {
    private Long id;

    private String targetId;

    private String targetName;

    private String markConclusion;
    private String markConclusionCode;
    private String markReason;
    private String markReasonCode;
    private String caseNumber;
    private String operateUsername;
    private String customReason;
    private String specialType;
    private String userType;
    private String batchId;

    private String portraitTag;// 用户画像标签

    private Date createTime;

    private Date updateTime;
}
