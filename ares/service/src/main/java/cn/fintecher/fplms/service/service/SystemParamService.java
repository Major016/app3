package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.entity.managentment.QSystemParam;
import cn.fintecher.fplms.entity.managentment.SystemParam;
import cn.fintecher.fplms.service.repository.SystemParamRepository;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @Author: qijigui
 * @Date: 2018-09-06 18:41
 * @Description:
 */
@Service("systemParamService")
public class SystemParamService {

    @Autowired
    private SystemParamRepository systemParamRepository;

    public String getSystemParamByCode(String paramCode, String companyCode) {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QSystemParam qSystemParam = QSystemParam.systemParam;
        booleanBuilder.and(qSystemParam.paramCode.eq(paramCode)).and(qSystemParam.paramStatus.eq(CommonState.ENABLED));
        if (StringUtils.isBlank(companyCode)) {
            booleanBuilder.and(qSystemParam.companyCode.isNull());
        } else {
            booleanBuilder.and(qSystemParam.companyCode.eq(companyCode));
        }
        Optional<SystemParam> systemParam = systemParamRepository.findOne(booleanBuilder);
        if (systemParam.isPresent()){
            return systemParam.get().getParamValue();
        }
        return null;
    }

}
