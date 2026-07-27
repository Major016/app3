package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.service.config.Configs;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ai供应商服务
 */
@RestController
@RequestMapping("/api/aiSupplier")
public class AiSupplierController {

    @Autowired
    private Configs configs;

    /**
     * 查询供应商code列表
     */
    @GetMapping("/code/list")
    public List<String> querySupplierList() {
        List<String> result = new ArrayList<>();
        Map<String, String> aiSourceCodeMap = configs.getAiSourceCodeMap();
        String outSourceConfMap = aiSourceCodeMap.get("outSourceConfMap");
        HashMap<String,JSONObject> map = JSON.parseObject(outSourceConfMap, HashMap.class);
        if (null == map || map.isEmpty()) {
            return result;
        }
        map.forEach((key, value) -> {
            result.add(value.getString("sourceId"));
        });
        return result;
    }


}
