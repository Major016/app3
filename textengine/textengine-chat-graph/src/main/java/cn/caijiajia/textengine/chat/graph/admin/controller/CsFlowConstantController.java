package cn.caijiajia.textengine.chat.graph.admin.controller;

import cn.caijiajia.textengine.chat.graph.admin.service.FlowConstantService;
import cn.caijiajia.textengine.common.resp.EnumOptionResp;
import cn.caijiajia.textengine.common.resp.ResultResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 流程枚举常量 Controller。
 * <p>
 * 提供流程相关的枚举字典查询接口，返回包含样式属性的枚举选项列表。
 * 枚举配置从配置中心获取，支持按类型筛选。
 *
 * @author wuyongle
 * @date 2026-05-21
 */
@Slf4j
@RestController
@RequestMapping("/flow/constant")
@Api(tags = "流程枚举常量")
public class CsFlowConstantController {

    @Autowired
    private FlowConstantService flowConstantService;

    /**
     * 获取枚举常量配置。
     * <p>
     * 从配置中心获取枚举常量配置。types 为空时返回所有枚举，有值时返回指定类型的枚举选项。
     *
     * @param types 枚举类型列表（如 VERSION_STATUS、NODE_TYPE 等），为空则返回全部
     * @return 枚举常量映射（key 为枚举类型，value 为选项列表）
     */
    @GetMapping("/enums")
    @ApiOperation(value = "获取枚举常量配置", notes = "types 为空返回所有枚举，有值则按类型筛选")
    public ResultResp<Map<String, List<EnumOptionResp>>> getEnumConstants(
            @ApiParam(value = "枚举类型列表（如 VERSION_STATUS、NODE_TYPE），为空返回全部")
            @RequestParam(value = "types", required = false) Set<String> types) {
        return ResultResp.success(flowConstantService.getEnumConstants(types));
    }
}
