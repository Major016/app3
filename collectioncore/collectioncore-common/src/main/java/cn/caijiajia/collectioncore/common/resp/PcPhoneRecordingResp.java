package cn.caijiajia.collectioncore.common.resp;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

/**
 * 手机号
 * @author pengfeng
 * @version 1.0
 * @date 2024/06/13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PcPhoneRecordingResp {

    /*
     * 创建时间
     */
    private String callBeginTime;
    /*
     * 手机卡iccid
     */
    private String iccid;
    /*
     * 主叫号码
     */
    private String phone;
    /*
     * 被叫号码
     */
    private String devicePhone;

    /*
     * 接收时间
     */
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createDate;
}
