package cn.fintecher.fplms.service.service.casedistribute.allotv2.utils;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.service.service.enums.AlgorithmAmountTypeEnum;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: AlgorithmUtils
 *
 * @author: feiyang.duan
 * @date: 2022/10/26 4:49 PM
 * @description: 算法工具类
 */
public class AlgorithmUtils {

    /**
     * 根据配置金额枚举返回案件响应的金额
     * 注：若传入type匹配不上则默认返回逾期总金额
     *
     * @param caseInfo   案件
     * @param amountType 金额类型
     * @return
     */
    public static BigDecimal getAmountByAmountType(CaseInfo caseInfo, String amountType) {
        if(StringUtils.isBlank(amountType)){
            return caseInfo.getTotalOverdueAmount();
        }
        if (Objects.equals(amountType, AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType())) {
            return caseInfo.getTotalOverdueAmount();
        } else if (Objects.equals(amountType, AlgorithmAmountTypeEnum.OVERDUE_PRINCIPAL.getType())) {
//            return caseInfo.getTotalOverduePrincipal();
            return caseInfo.getTotalOverduePrincipal() == null ? caseInfo.getTotalOverdueAmount() : caseInfo.getTotalOverduePrincipal();
        }else if(Objects.equals(amountType, AlgorithmAmountTypeEnum.TOTAL_UNPAID_PRINCIPAL.getType())){
            return caseInfo.getTotalUnpaidPrincipal();
        } else {
//            return caseInfo.getTotalUnpaidAmount();
            return caseInfo.getTotalUnpaidAmount() == null ? caseInfo.getTotalOverdueAmount() : caseInfo.getTotalUnpaidAmount();
        }

    }
}
