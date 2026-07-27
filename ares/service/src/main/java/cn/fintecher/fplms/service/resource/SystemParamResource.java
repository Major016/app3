package cn.fintecher.fplms.service.resource;

import cn.fintecher.fplms.service.service.SystemParamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @Author: qijigui
 * @Date: 2018-09-06 19:25
 * @Description:
 */
@Service("systemParamResource")
public class SystemParamResource {

    @Autowired
    private SystemParamService systemParamService;

    public String getSystemParamValue(@RequestParam(value = "paramCode") String paramCode, @RequestParam(value = "companyCode") String companyCode) {
        return systemParamService.getSystemParamByCode(paramCode, companyCode);
    }
}
