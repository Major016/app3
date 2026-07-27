package cn.fintecher.fplms.service.resource;

import cn.fintecher.fplms.service.service.ApplyCategoryConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

/**
 *  @author
 */
@Service("flowTaskResource")
public class FlowTaskResource {

    @Autowired
    private ApplyCategoryConfigService applyCategoryConfigService;

    /**
     * 创建审批设置
     *
     * @param companyCode
     */
    public void createApplyCategoryConfig(@RequestParam String companyCode) {
        applyCategoryConfigService.createApplyCategoryConfig(companyCode);
    }

}
