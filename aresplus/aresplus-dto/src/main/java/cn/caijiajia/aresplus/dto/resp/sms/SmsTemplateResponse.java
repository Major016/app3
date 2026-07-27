package cn.caijiajia.aresplus.dto.resp.sms;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SmsTemplateResponse {

    private String strategySwitch;

    List<SmsTemplateInfo> data;



    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SmsTemplateInfo{

        private Long id;

        private Date createdAt;

        private Long operatorId;

        private String operatorRealName;

        private Date updatedAt;

        private Short archive;

        private String templateCode;

        private String templateContent;

        private String templateName;

        private Long updatedId;

        private String updatedRealName;

        private String templateType;

        private Integer confinedNumber;

        private Integer startOverdue;

        private Integer endOverdue;

        private Integer deleteStatus;

        private Integer isContent;

        private String channel;

        private Long draftRelationId;

        private String applyNo;

        private Integer sendType;

        private String tenantCode;

        private String contentType;

        private String privatization;

    }
}
