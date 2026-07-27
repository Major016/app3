package cn.caijiajia.textengine.chat.graph.common.converter;

import cn.caijiajia.textengine.chat.graph.common.domain.CanvasFlowJson;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;

import java.util.Map;

/**
 * 画布 JSON 与 YAML 双向转换器。
 *
 * @author AI
 * @date 2026-05-07
 */
@Component
public class FlowYamlJsonConverter {

    /** 画布 JSON 校验器。 */
    @Autowired
    private FlowCanvasJsonValidator validator;

    /**
     * 将 JSON 字符串解析为 CanvasFlowJson 对象。
     *
     * @param json JSON字符串
     * @return 画布流程JSON对象
     */
    public CanvasFlowJson parseJson(String json) {
        CanvasFlowJson canvasFlowJson = JSON.parseObject(json, CanvasFlowJson.class);
        validator.validate(canvasFlowJson);
        return canvasFlowJson;
    }

    /**
     * 将画布 JSON 转换为 YAML 字符串。
     *
     * @param canvasFlowJson 画布JSON对象
     * @return YAML字符串
     */
    public String jsonToYaml(CanvasFlowJson canvasFlowJson) {
        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        options.setPrettyFlow(true);
        Yaml yaml = new Yaml(options);
        String jsonString = JSON.toJSONString(canvasFlowJson, SerializerFeature.WriteNullStringAsEmpty);
        Map<String, Object> map = JSON.parseObject(jsonString, Map.class);
        return yaml.dump(map);
    }

    /**
     * 将 YAML 字符串转换为画布 JSON 对象。
     *
     * @param yaml YAML字符串
     * @return 画布JSON对象
     */
    public CanvasFlowJson yamlToJson(String yaml) {
        Yaml yamlParser = new Yaml();
        Map<String, Object> map = yamlParser.load(yaml);
        String jsonString = JSON.toJSONString(map);
        return JSON.parseObject(jsonString, CanvasFlowJson.class);
    }
}
