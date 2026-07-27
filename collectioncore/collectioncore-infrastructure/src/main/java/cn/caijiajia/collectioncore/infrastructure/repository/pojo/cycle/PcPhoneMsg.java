package cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Table(name = "t_pc_phone_msg")
public class PcPhoneMsg {

    private String phoneMsgId;

    private String tenantId;

    private String imei;

    private String deviceOwnerId;

    private String phone;

    private String devicePhone;

    private String msgContent;

    private long sendOrReceiveDate;

    private boolean isSend;
}
