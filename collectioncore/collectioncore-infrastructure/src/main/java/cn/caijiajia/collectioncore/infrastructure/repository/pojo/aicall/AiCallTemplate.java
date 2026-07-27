package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall;

import lombok.*;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

@Getter
@Setter
@Builder
@Table(name = "ai_call_template")
@NoArgsConstructor
@AllArgsConstructor
public class AiCallTemplate {
    @Id
    private Long id;
    private String templateCode;
    private String templateName;
    private String channelCode;
    private String channelName;
    private String channelAccount;
    private String channelTemplateCode;
    private String outbondTarget;
    private String bizScene;
    private String tenant;
    private String status;
    private String paramList;
    private String memo;
    private String actionMode;
    private String createdBy;
    private String updatedBy;
    private Boolean delFlag;
    private Date createdAt;
    private Date updatedAt;


}
