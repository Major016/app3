package cn.caijiajia.collectioncore.controller.cycle;

import cn.caijiajia.collectioncore.common.resp.TemplateConfigResp;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author liuxiang2640
 * @date 2022/4/15
 * description: 获取配置信息controller
 */
@RestController
@RequestMapping("/config")
@Api(tags = "配置信息获取接口")
@Slf4j
public class ConfigController {

    @Autowired
    private Configs config;

    @GetMapping("/business-plan/template")
    @ApiOperation("查询经营计划模板配置")
    public TemplateConfigResp getConfig() {
        TemplateConfigResp templateConfigResp = new TemplateConfigResp();
        templateConfigResp.setData(config.getTemplateConfigs());
        return templateConfigResp;
    }

}
