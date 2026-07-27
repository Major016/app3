package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.entity.domain.ApplyCategoryConfig;
import cn.fintecher.fplms.entity.domain.FlowTask;
import cn.fintecher.fplms.entity.domain.QApplyCategoryConfig;
import cn.fintecher.fplms.service.repository.ApplyCategoryConfigRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @Author: jian.li
 * @Description: 审批类型service
 * @Date 2018/10/23
 */
@Service("applyCategoryConfigService")
public class ApplyCategoryConfigService {

    @Autowired
    private ApplyCategoryConfigRepository applyCategoryConfigRepository;


    /**
     * 创建审批类型设置
     *
     * @param companyCode
     */
    public void createApplyCategoryConfig(String companyCode) {
        if (StringUtils.isBlank(companyCode)) {
            return;
        }
        companyCode = StringUtils.trim(companyCode);
        boolean exists = applyCategoryConfigRepository.exists(QApplyCategoryConfig.applyCategoryConfig.companyCode.eq(companyCode));
        if (exists) {
            return;
        }
        List<ApplyCategoryConfig> configList = new ArrayList<>();
        for (ApplyCategory value : ApplyCategory.values()) {
            ApplyCategoryConfig categoryConfig = new ApplyCategoryConfig();
            categoryConfig.setCommonState(CommonState.ENABLED);
            categoryConfig.setApplyCategory(value);
            categoryConfig.setCompanyCode(companyCode);
            categoryConfig.setOperatorId(null);
            categoryConfig.setOperatorRealName(null);
            categoryConfig.setTimeCreated(new Date());
            configList.add(categoryConfig);
        }
        applyCategoryConfigRepository.saveAll(configList);
    }

}
