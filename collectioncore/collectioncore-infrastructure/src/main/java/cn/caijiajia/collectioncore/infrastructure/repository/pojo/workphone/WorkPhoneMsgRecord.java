package cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name="work_phone_msg_record")
public class WorkPhoneMsgRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String uid;

    private String msgId;

    private String externalMsgId;

    private String imei;

    private String deviceId;

    private String deviceOwnerId;

    private String phone;

    private String devicePhone;

    private String msgContent;

    private String errorMsg;

    private Date sendOrReceiveDate;

    private Integer isSend;

    private String sendStatus;

    private String taskId;

    private Date createdAt;

    private Date updatedAt;

}
