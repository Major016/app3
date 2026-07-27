package cn.fintecher.fplms.service.bo.stop;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.PersonalContact;
import cn.fintecher.fplms.entity.domain.StopCollection;
import cn.fintecher.fplms.service.model.request.CasePauseActiveRequest;
import cn.fintecher.fplms.service.service.enums.StopActionEnum;
import cn.fintecher.fplms.service.service.enums.StopApplyStatusEnum;
import cn.fintecher.fplms.service.service.enums.StopTypeEnum;
import lombok.Data;

@Data
public class StopCollectionBO {
    /**
     * 停催类型
     */
    private StopTypeEnum stopTypeEnum;

    /**
     * 停催动作
     */
    private StopActionEnum stopActionEnum;

    /**
     * 联系人信息
     */
    private PersonalContact personalContact;

    /**
     * 案件信息
     */
    private CaseInfo caseInfo;

    /**
     * 停催管理对象
     */
    private StopCollection stopCollection;

    /**
     * 停催前端传参
     */
    private CasePauseActiveRequest CasePauseActiveRequest;

    /**
     * 是否需要审批
     */
    private boolean isNeedApprove = true;

    /**
     * 申请号
     */
    private String applyNo;

    /**
     * 操作人id
     */
    private Long userId;

    /**
     * 操作人用户名
     */
    private String userName;

    /**
     * 操作人真实姓名
     */
    private String realName;

    /**
     * 来源系统，默认ares
     */
    private String system = "ares";

    /**
     * 操作业务号
     */
    private String bizNo;

}
