package cn.caijiajia.aresjob.model;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import lombok.Data;

import java.util.LinkedList;
import java.util.List;

@Data
public class AllotInputDTO {

    /**
     * 规则码
     */
    private String ruleCode;

    /**
     * 待分配案件
     */
    private List<PlcCaseInfo> caseInfoList;

    /**
     * 待分配对象(用Long来代表某个表的主键id)
     */
    private List<Long> allocatedList;

    /**
     * 待分配对象(经办场景)
     */
    private LinkedList<AllotRunningModel> distributeModels;

    /**
     * 指定分案时的金额类型
     * 注：目前仅支持了电催场景下的户数均分切片算法
     */
    private String amountType;
}
