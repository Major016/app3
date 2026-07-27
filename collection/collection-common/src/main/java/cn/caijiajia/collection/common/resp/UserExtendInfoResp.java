package cn.caijiajia.collection.common.resp;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author xiongzixuan
 * @date 2021/6/24 10:32 AM
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserExtendInfoResp {

    /**
     * 用户管制码
     */
    private String blockCode;

    /**
     * 重资产过审时间
     */
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date heavyAuditPassTime;

    /**
     * 默认卡银行
     */
    private String defaultDeductCardBank;

    /**
     * 默认卡号
     */
    private String defaultDeductCardNo;

    /**
     * 疫情风险标识
     */
    private String epidemicRiskLevel;

    /**
     * 特殊资方更新完成状态
     */
    private String specialCapitalUpdateDoneStatus;

    /**
     * 年龄
     */
    private String age;


}
