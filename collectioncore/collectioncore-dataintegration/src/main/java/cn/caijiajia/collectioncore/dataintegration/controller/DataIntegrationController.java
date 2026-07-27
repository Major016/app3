package cn.caijiajia.collectioncore.dataintegration.controller;

import cn.caijiajia.collectioncore.common.resp.dataintegration.DataIntegrationTemplateResp;
import cn.caijiajia.collectioncore.dataintegration.service.DataIntegrationService;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 数据集成控制器
 *
 * @author zengfan
 * @date 2024/10/29
 */
@Api(tags = "数据组合")
@RestController
@RequestMapping(path = "/data_integration")
public class DataIntegrationController {

    @Autowired
    private DataIntegrationService dataIntegrationService;

    /**
     * 按上下文查询可用模板列表
     *
     * @param context 上下文
     * @return {@link List }<{@link DataIntegrationTemplateResp }>
     */
    @GetMapping("/{context}/templates")
    public List<DataIntegrationTemplateResp> queryAvailableTemplateListByContext(@PathVariable(value = "context") String context) {
        return dataIntegrationService.queryAvailableTemplateListByContext(context);
    }

    /**
     * 按上下文查询可用模板列表
     *
     * @param tmpKey TMP 键
     * @return {@link List }<{@link DataIntegrationTemplateResp }>
     */
    @GetMapping("/templates/{tmpKey}")
    public DataIntegrationTemplateResp queryAvailableTemplateByKey(@PathVariable(value = "tmpKey") String tmpKey) {
        return dataIntegrationService.queryAvailableTemplateByKey(tmpKey);
    }
}
