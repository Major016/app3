package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.common.utils.RandomUtil;
import cn.fintecher.fplms.common.utils.StringToLong;
import cn.fintecher.fplms.entity.managentment.Company;
import cn.fintecher.fplms.entity.managentment.QCompany;
import cn.fintecher.fplms.entity.managentment.QSystemParam;
import cn.fintecher.fplms.entity.managentment.SystemParam;
import cn.fintecher.fplms.service.repository.CompanyRepository;
import cn.fintecher.fplms.service.repository.SystemParamRepository;
import cn.fintecher.fplms.service.resource.FlowTaskResource;
import org.apache.commons.collections4.IterableUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * @Author:SunHao
 * @Date:Create in 14:24 2018/9/4
 */

@Service("companyService")
public class CompanyService {

    @Autowired
    CompanyRepository companyRepository;

    @Autowired
    private SystemParamRepository systemParamRepository;

    @Autowired
    private FlowTaskResource domainClient;

    /**
     * 获取批次号
     *
     * @return
     * @throws Exception
     */
    public String getCompanyCode() {
        String result;
        boolean exist;
        do {
            Long companyCode = StringToLong.covertStringToLong(UUID.randomUUID().toString().replaceAll("-", ""));
            result = RandomUtil.padRight(String.valueOf(companyCode), 4, '0');
            exist = companyRepository.exists(QCompany.company.companyCode.eq(result));
        } while (exist);
        return result;
    }

    public void createCompany(Company company, UserModel operator) {
        Iterable<SystemParam> all = systemParamRepository.findAll(QSystemParam.systemParam.companyCode.isNull());
        List<SystemParam> systemParams = IterableUtils.toList(all);
        List<SystemParam> newSysParamList = new ArrayList<>();
        for (SystemParam systemParam : systemParams) {
            SystemParam param = new SystemParam();
            MyBeanUtils.copyProperties(systemParam, param, "id");
            param.setCompanyCode(company.getCompanyCode());
            param.setOperatorId(operator.getUserId());
            param.setOperatorRealName(operator.getRealName());
            param.setTimeCreated(new Date());
            newSysParamList.add(param);
        }
        systemParamRepository.saveAll(newSysParamList);
        companyRepository.save(company);
        afterCreateCompany(company.getCompanyCode());
    }

    /**
     * 创建公司后续操作
     *
     * @param companyCode
     */
    @Async
    protected void afterCreateCompany(String companyCode) {
        // 创建审批设置
        domainClient.createApplyCategoryConfig(companyCode);

    }

}
