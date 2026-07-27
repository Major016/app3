package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall;

import lombok.*;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/8 16:12
 */

@Getter
@Setter
@Builder
@Table(name = "ai_call_channel_account")
@NoArgsConstructor
@AllArgsConstructor
public class AiCallChannelAccount {

    @Id
    private Long id;
    private String tenant;
    private String channelCode;
    private String accountName;
    private String memo;
    private String status;
    private Boolean delFlag;
    private Date updatedAt;
    private String createdBy;
    private String updatedBy;
    private Date createdAt;
}
