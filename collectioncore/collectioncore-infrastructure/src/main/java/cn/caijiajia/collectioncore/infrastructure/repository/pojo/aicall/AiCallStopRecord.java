package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall;

import lombok.*;

import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/21 14:51
 */

@Getter
@Setter
@Builder
@Table(name = "ai_call_stop_record")
@NoArgsConstructor
@AllArgsConstructor
public class AiCallStopRecord {

    @Id
    @GeneratedValue()
    private Long id;
    private String uid;
    private String cancelBizSerial;
    private String bizSerial;
    private String status;
    private Boolean delFlag;
    private Date updatedAt;
    private Date createdAt;
    private String tenant;
}
