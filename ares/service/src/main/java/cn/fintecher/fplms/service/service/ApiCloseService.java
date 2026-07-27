package cn.fintecher.fplms.service.service;


import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * API下线
 *
 * @author shijianpeng
 */
@Service
public class ApiCloseService {

    @Resource
    private SwitchConfigs switchConfigs;

    /**
     * 下线开关判断
     */
    public void checkCloseSwitch() {
        Integer aresApiCloseSwitch = switchConfigs.getAresApiCloseSwitch();
        // ares接口下线开关：0-关，1-开
        if (CommonFlag.NO.getCode().equals(aresApiCloseSwitch)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "当前系统功能已下线，请联系管理员！");
        }
    }

}