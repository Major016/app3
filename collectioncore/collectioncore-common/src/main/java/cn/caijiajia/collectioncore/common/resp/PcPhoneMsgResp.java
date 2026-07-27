package cn.caijiajia.collectioncore.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author pengfeng
 * @version 1.0
 * @date 2024/06/14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PcPhoneMsgResp {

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
