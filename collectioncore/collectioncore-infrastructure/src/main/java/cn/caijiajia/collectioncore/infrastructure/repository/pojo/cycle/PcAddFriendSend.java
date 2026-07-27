package cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.persistence.Table;
import java.util.Date;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/11/03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Table(name = "T_PC_ADD_FRIEND_SEND")
public class PcAddFriendSend {

    private String sendId;

    private String tenantId;

    private String imei;

    private String keywords;

    private String md5Keywords;

    private String friendRemark;

    private Long addTime;

    private String greetingWords;

    private String createBy;

    private Date createDate;

    private Boolean isSend;

    private String threadId;

    private String accountId;
}
