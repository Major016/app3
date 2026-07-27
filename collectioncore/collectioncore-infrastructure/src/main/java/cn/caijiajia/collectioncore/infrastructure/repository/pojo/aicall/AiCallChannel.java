package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall;

import lombok.*;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/7 20:45
 */

@Getter
@Setter
@Builder
@Table(name = "ai_call_channel")
@NoArgsConstructor
@AllArgsConstructor
public class AiCallChannel {

    @Id
    private Long id;
    private String tenant;
    private String channelName;
    private String channelCode;
    private String status;
    private Boolean delFlag;
    private Date updatedAt;
    private String createdBy;
    private String updatedBy;
    private Date createdAt;
}
