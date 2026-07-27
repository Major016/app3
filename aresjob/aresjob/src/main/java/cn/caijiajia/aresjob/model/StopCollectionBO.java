package cn.caijiajia.aresjob.model;

import cn.caijiajia.aresjob.ares.domain.PlcPersonalContact;
import cn.caijiajia.aresjob.ares.domain.PlcStopCollection;
import cn.caijiajia.aresjob.req.CasePauseActiveRequest;
import cn.caijiajia.aresplus.dto.enums.StopActionEnum;
import cn.caijiajia.aresplus.dto.enums.StopTypeEnum;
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
    private PlcPersonalContact personalContact;

    /**
     * 客户号
     */
    private String caseNumber;

    /**
     * 停催管理对象
     */
    private PlcStopCollection stopCollection;

    /**
     * 停催前端传参
     */
    private CasePauseActiveRequest casePauseActiveRequest;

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
