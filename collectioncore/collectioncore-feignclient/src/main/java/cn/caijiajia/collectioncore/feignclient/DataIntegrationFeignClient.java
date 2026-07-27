package cn.caijiajia.collectioncore.feignclient;

import cn.caijiajia.collectioncore.common.ServiceConstant;
import cn.caijiajia.collectioncore.common.resp.dataintegration.DataIntegrationTemplateResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * 数据组合FeignClient
 *
 * @author zengfan
 * @date 2024/10/21
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface DataIntegrationFeignClient {
    /**
     * 按上下文查询可用模板列表
     *
     * @param context 上下文
     * @return {@link List }<{@link DataIntegrationTemplateResp }>
     */
    @GetMapping("/data_integration/{context}/templates")
    List<DataIntegrationTemplateResp> queryAvailableTemplateListByContext(@PathVariable(value = "context") String context);

    /**
     * 按键查询可用模板
     *
     * @param tmpKey TMP 键
     * @return {@link DataIntegrationTemplateResp }
     */
    @GetMapping("/data_integration/templates/{tmpKey}")
    DataIntegrationTemplateResp queryAvailableTemplateByKey(@PathVariable(value = "tmpKey") String tmpKey);
}
