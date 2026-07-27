package cn.caijiajia.collectionmeasure.controller.constantconfig;

import cn.caijiajia.collectionmeasure.application.service.constantconfig.ConstantConfigService;
import cn.caijiajia.collectionmeasure.dto.resp.QueryConstantConfigResp;
import cn.caijiajia.collectionmeasure.dto.resp.CommonResult;
import cn.caijiajia.collectionmeasure.dto.resp.SelectElementResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 常量配置
 *
 * @author fanwenhao
 */
@Api(value = "常量配置")
@RestController
@RequestMapping("/constantConfig")
public class ConstantConfigController {
    @Resource
    private ConstantConfigService constantConfigService;

    @ApiOperation("查询子常量")
    @GetMapping("/queryConstantConfig")
    public CommonResult<List<QueryConstantConfigResp>> queryConstantConfig(@RequestParam(value = "paramCode", required = false) String paramCode) {
        //如果paramCode为空，返回空字符串
        if (StringUtils.isEmpty(paramCode)) {
            return CommonResult.ok(new ArrayList<>());
        }
        return CommonResult.ok(constantConfigService.queryByParentParamCode(paramCode));
    }

    /**
     * 查询枚举值
     * @param code  code
     * @return CommonResult<List<SelectElementResp>>
     */
    @ApiOperation("查询枚举值")
    @GetMapping("/queryEnum")
    public CommonResult<List<SelectElementResp>> queryEnum(@RequestParam("code") String code) {
        try {
            String fqcn = "cn.caijiajia.collectionmeasure.domain.enums." + code;
            Class<?> enumClz = Class.forName(fqcn);

            if (!enumClz.isEnum()) {
                return CommonResult.fail("invalid enumType: " + code);
            }

            Object[] constants = enumClz.getEnumConstants();
            Method getCode = findMethod(enumClz, "getCode");
            Method getDesc = findMethod(enumClz, "getDesc");

            List<SelectElementResp> list = Arrays.stream(constants)
                    .map(c -> {
                        String value = invokeOrFallback(getCode, c, ((Enum<?>) c).name());
                        String name  = invokeOrFallback(getDesc, c, c.toString());
                        SelectElementResp r = new SelectElementResp();
                        r.setValue(value);
                        r.setName(name);
                        return r;
                    })
                    .collect(Collectors.toList());

            return CommonResult.ok(list);

        } catch (ClassNotFoundException e) {
            return CommonResult.fail("enum not found: " + code);
        }
    }


    private Method findMethod(Class<?> clazz, String name) {
        try {
            return clazz.getMethod(name);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private String invokeOrFallback(Method m, Object target, String fallback) {
        if (m == null) return fallback;
        try {
            Object r = m.invoke(target);
            return r == null ? fallback : String.valueOf(r);
        } catch (Exception e) {
            return fallback;
        }
    }
}
