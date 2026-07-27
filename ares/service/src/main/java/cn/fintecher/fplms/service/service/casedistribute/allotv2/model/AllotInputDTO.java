package cn.fintecher.fplms.service.service.casedistribute.allotv2.model;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import lombok.Data;

import java.util.LinkedList;
import java.util.List;

/**
 * Copyright (C), 2022, 上海数禾科技有限公司
 * FileName: AllotInputDTO
 *
 * @author: feiyang.duan
 * @date: 2022/8/29 10:04 PM
 * @description: 案件分配输入
 */
@Data
public class AllotInputDTO {

    /**
     * 规则码
     */
    private String ruleCode;

    /**
     * 待分配案件
     */
    private List<CaseInfo> caseInfoList;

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
