package cn.fintecher.fplms.service.bo.allot;

import cn.fintecher.fplms.common.enums.TurnGoal;
import cn.fintecher.fplms.common.enums.TurnProperty;
import cn.fintecher.fplms.common.enums.TurnType;
import lombok.Data;

import java.util.Date;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: CaseTurnRecordBO
 *
 * @author: feiyang.duan
 * @date: 2022/12/12 4:20 PM
 * @description:
 */
@Data
public class CaseTurnRecordBO {

    /**
     * 转入类型
     */
    private TurnType turnTypeIn;

    private TurnGoal turnGoal;

    private TurnProperty turnProperty;

    /**
     * 转出类型
     */
    private TurnType turnTypeOut;

    /**
     * 案件过期时间
     */
    private Date caseExpireDate;
}
