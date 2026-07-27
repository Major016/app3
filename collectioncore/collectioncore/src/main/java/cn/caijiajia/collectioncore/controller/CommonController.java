package cn.caijiajia.collectioncore.controller;

import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.service.aicall.CommonService;
import cn.caijiajia.collectioncore.service.quality.QualityOrderInfoService;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/8/11 15:12
 */

@Api(tags = "通用服务")
@RestController
public class CommonController {

    @Autowired
    private CommonService commonService;
    @Autowired
    private QualityOrderInfoService orderInfoService;

    @GetMapping ("/getConfig/{key}")
    @ApiOperation("根据key获取配置信息")
    public ResultDto getRecordResultByBizserial(@PathVariable String key) {
        ResultDto resultDto=new ResultDto();
        String config=commonService.getConfig(key);
        resultDto.setData(config);
        return resultDto;
    }
    /**
     * 根据配置键获取配置信息（V2版本）
     * <p>
     * 通过指定的配置键从系统中查询对应的配置值，支持获取各类系统配置项。
     * </p>
     *
     * @param key 配置键，用于唯一标识一个配置项，不能为空
     * @return ResultDto<Object> 返回查询结果，包含配置值对象；如果配置不存在则data为null
     */
    @GetMapping ("/getConfig/V2/{key}")
    @ApiOperation("根据key获取配置信息")
    public ResultDto<Object> getConfigs(@PathVariable String key) {
        ResultDto<Object> resultDto=new ResultDto<Object>();
        Object config=commonService.getConfigValue(key);
        resultDto.setData(config);
        return resultDto;
    }

    /**
     *  查询用户对于某个操作，有权限的资源列表(需指定资源树的编码[resourceTypeCode])
     *  用户取当前用户(根据p_u获得)
     */
    @GetMapping("/quality/getResources")
    @ApiOperation("业务场景列表")
    public ResultDto getResources(String resourceTypeCode, HttpServletRequest httpServletRequest) {
        return new ResultDto().setData(new ArrayList<>());
    }

    /**
     * 配置map转list数组对象
     * @param key 配置key
     * @return 配置信息
     */
    @GetMapping ("/getConfig/mapToList/{key}")
    @ApiOperation("拍平Map配置数据")
    public ResultDto getConfList(@PathVariable String key) {
        ResultDto resultDto=new ResultDto();
        List<JSONObject> returnData = new ArrayList<JSONObject>();
        String config=commonService.getConfig(key);
        Map confData = JSONObject.parseObject(config, Map.class);
        confData.forEach((k, v) -> {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("name", v);
            jsonObject.put("code", k);
            returnData.add(jsonObject);
        });
        return resultDto.setData(returnData);
    }

}
