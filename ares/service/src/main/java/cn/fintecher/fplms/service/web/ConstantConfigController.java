package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.req.system.ConstantAddRequest;
import cn.caijiajia.aresplus.dto.req.system.ConstantDeleteRequest;
import cn.caijiajia.aresplus.dto.req.system.ConstantRequest;
import cn.caijiajia.aresplus.dto.req.system.ConstantUpdateRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.system.ConstantDeleteResponse;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.CasePage;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.resultutils.ResultResponse;
import cn.fintecher.fplms.common.resultutils.ResultResponseUtil;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.service.model.request.ConstantConfigRequestBase;
import cn.fintecher.fplms.service.model.response.ConstantConfigResponse;
import cn.fintecher.fplms.service.repository.ConstantConfigRepository;
import cn.fintecher.fplms.service.repository.SystemParamRepository;
import cn.fintecher.fplms.service.service.CommonService;
import cn.fintecher.fplms.service.service.ConstantConfigService;
import cn.fintecher.fplms.service.service.MultiCallService;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/**
 * @Author: jpp
 * @Date: 2021-6-21
 * @Description:
 */

@RestController
@RequestMapping("api/constantconfig")
@Api(value = "常量配置管理")
public class ConstantConfigController {

    private static final Logger logger = LoggerFactory.getLogger(ConstantConfigController.class);

    @Autowired
    ConstantConfigRepository constantConfigRepository;
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;
    @Autowired
    ModelMapper modelMapper;
    @Autowired
    private SystemParamRepository systemParamRepository;
    @Autowired
    private MultiCallService multiCallService;
    @Resource
    private CommonService commonService;

    @Autowired
    private ConstantConfigService constantConfigService;

    @ApiOperation(value = "常量查询/子常量进入接口", notes = "常量查询/子常量进入接口")
    @GetMapping(value = "/query")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query", value = "页数(0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query", value = "每页大小"),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序:属性名(asc|desc)")
    })
    public ResponseEntity<Page<?>> query(ConstantConfigRequestBase constantConfigRequest, @RequestParam(value = "page",required = false) Integer page,
                                                              @RequestParam(value = "size",required = false)Integer size) {
        if (null == page || null == size) {
            // 未分页时，均为页面下拉选项等使用全量数据
            ConstantRequest req = new ConstantRequest();
            // 所有页面均按照常量编码、父级常量编码查询
            req.setParamCode(constantConfigRequest.getParamCode());
            req.setParentParamCode(constantConfigRequest.getParentParamCode());
            // 查询缓存
            List<cn.caijiajia.aresplus.dto.resp.constant.ConstantConfigResponse> respList = systemBasisFeignClient.queryConstantByParamCache(req);
            if (CollectionUtils.isEmpty(respList)) {
                // 空处理
                return ResponseEntity.ok().body(Page.empty());
            }
            // 组装数据
            Page<cn.caijiajia.aresplus.dto.resp.constant.ConstantConfigResponse> pages = new PageImpl<>(respList, PageRequest.of(0, respList.size()), respList.size());
            return ResponseEntity.ok().body(pages);
        }
        // 常量管理列表使用
        logger.info("REST request to get all system logs query : {}", constantConfigRequest);
        BooleanBuilder booleanBuilder = constantConfigRequest.generateQueryBuilder();
        Sort sort = Sort.by(Sort.Direction.DESC, "updatedAt");
        Pageable pageable = PageRequest.of(page,size,sort);
        Page<ConstantConfig> search = constantConfigRepository.findAll(booleanBuilder, pageable);
        Type type = new TypeToken<List<ConstantConfigResponse>>() {
        }.getType();
        List<ConstantConfigResponse> constantConfigResponse = modelMapper.map(search.getContent(), type);
        Page<ConstantConfigResponse> result = new CasePage<>(constantConfigResponse, search.getPageable(), search.getTotalElements());
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "并发数查询", notes = "并发数查询")
    @GetMapping(value = "/getMultiCallConcNo")
    public ResponseEntity<HashMap<Object, Object>> getMultiCallConcNo(@ApiIgnore @CurrentOperator UserModel userModel) {
        logger.info("REST request to get all system logs : getMultiCallConcNo : {}", userModel);
        HashMap<Object, Object> objectObjectHashMap = new HashMap<>();
        String multiCallConcNo = multiCallService.getMultiCallConcNo(userModel);
        objectObjectHashMap.put("value",multiCallConcNo);
        return ResponseEntity.ok().body(objectObjectHashMap);
    }

    @ApiOperation(value = "常量值查询", notes = "常量值查询")
    @GetMapping(value = "/queryByCode")
    public ResponseEntity<HashMap<Object, Object>> queryByCode(@RequestParam(value = "code") String code) {
        HashMap<Object, Object> objectObjectHashMap = new HashMap<>();
        logger.info("REST request to get all system logs : queryByCode : {}", code);
        String num= systemParamRepository.findParamValueByParamCode(code);
        objectObjectHashMap.put("value",num);
        return ResponseEntity.ok().body(objectObjectHashMap);
    }

    @ApiOperation(value = "常量配置新增", notes = "常量配置新增")
    @PostMapping(value = "/add")
    public void add(@Validated @RequestBody ConstantAddRequest request,
                    @ApiIgnore @CurrentOperator UserModel userModel) {
        systemBasisFeignClient.addConstantConfig(request, userModel.getToken());
    }

    @ApiOperation(value = "常量配置编辑", notes = "常量配置编辑")
    @PostMapping(value = "/update")
    public void update(@RequestBody ConstantUpdateRequest request,
                       @ApiIgnore @CurrentOperator UserModel userModel) {
        systemBasisFeignClient.updateConstantConfig(request, userModel.getToken());
    }

    @ApiOperation(value = "常量配置删除", notes = "常量配置删除")
    @PostMapping(value = "/delete")
    public List<String> deleteCodeConfigInfo(@RequestBody ConstantConfigRequestBase request,
                                             @ApiIgnore @CurrentOperator UserModel userModel) {
        String[] idArrStr = request.getIdArr().split(",");
        Long[] idArrLong = new Long[idArrStr.length];
        for( int i = 0; i < idArrLong.length; i++){
            idArrLong[i] = new Long(idArrStr[i]);
        }
        ConstantDeleteRequest req = new ConstantDeleteRequest();
        req.setIdList(Arrays.asList(idArrLong));
        CommonResult<ConstantDeleteResponse> commonResult = systemBasisFeignClient.deleteConstantConfig(req, userModel.getToken());
        if (commonResult == null || !commonResult.isSuccess()) {
            return Collections.emptyList();
        }
        ConstantDeleteResponse resp = commonResult.getData();
        if (resp == null) {
            return Collections.emptyList();
        }
        return resp.getErrorList();
    }

    /**
     * 根据fieldName获取配置信息
     *
     * @param fieldName fieldName
     * @return ResultResponse
     */
    @ApiOperation(value = "根据fieldName获取配置信息", notes = "根据fieldName获取配置信息")
    @GetMapping("/getConfig/{fieldName}")
    public ResultResponse<?> getConfigByKey(@PathVariable String fieldName) {
        return ResultResponseUtil.success(commonService.getConfig(fieldName));
    }


    /**
     * 根据ParentParamCode获取配置信息
     * @param parentParamCode parentParamCode
     * @return ResultResponse<List<ConstantConfig>>
     */
    @ApiOperation(value = "根据ParentParamCode获取配置信息", notes = "根据ParentParamCode获取配置信息")
    @GetMapping("/queryListByParentParamCode")
    public ResultResponse<List<ConstantConfig>> queryListByParentParamCode(@RequestParam("parentParamCode") String parentParamCode) {
        List<ConstantConfig> constantConfigs = constantConfigService.queryListByParentParamCode(parentParamCode);
        return ResultResponseUtil.success(constantConfigs);
    }

}
