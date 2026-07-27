package cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.persistence.Table;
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
@Accessors(chain = true)
@Table(name = "t_pc_call_recording")
public class PcPhoneRecording {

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
