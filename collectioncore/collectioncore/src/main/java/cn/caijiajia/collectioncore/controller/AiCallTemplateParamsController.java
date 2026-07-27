package cn.caijiajia.collectioncore.controller;


import cn.caijiajia.collectioncore.common.req.AiCallTemplateParamsAddReq;
import cn.caijiajia.collectioncore.common.req.AiCallTemplateParamsQueryReq;
import cn.caijiajia.collectioncore.common.req.AiCallTemplateParamsUpdateReq;
import cn.caijiajia.collectioncore.common.resp.AiCallTemplateParamsDetailResp;
import cn.caijiajia.collectioncore.common.resp.AiCallTemplateParamsListResp;
import cn.caijiajia.collectioncore.common.resp.FetchValueSourceResp;
import cn.caijiajia.collectioncore.domain.enums.FetchValueSource;
import cn.caijiajia.collectioncore.service.aicall.AiCallTemplateParamsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 外呼模板参数服务
 * @author xiongzixuan
 * @date 2021/7/12 11:21 AM
 */
@RestController
@Api(tags = "外呼模板参数服务")
public class AiCallTemplateParamsController {

    @Autowired
    private AiCallTemplateParamsService aiCallTemplateParamsService;

    /**
     * 查询取数来源列表
     */
    @ApiOperation("查询取数来源列表")
    @GetMapping("/template/params/fetch-value-sources")
    public List<FetchValueSourceResp> listFetchValueSources() {
        return Arrays.stream(FetchValueSource.values())
                .map(fetchValueSource -> FetchValueSourceResp.builder()
                        .code(fetchValueSource.getCode())
                        .value(fetchValueSource.name())
                        .label(fetchValueSource.getValue())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 新增模版参数
     */
    @ApiOperation("新增模版参数")
    @PostMapping("/template/params")
    public void addTemplateParams(@Valid@RequestBody AiCallTemplateParamsAddReq aiCallTemplateParamsAddReq){
        aiCallTemplateParamsService.addTemplateParams(aiCallTemplateParamsAddReq);
    }


    /**
     * 更新模板参数
     *
     * @param aiCallTemplateParamsUpdateReq AI 调用模板 params update req
     */
    @ApiOperation("更新模版参数")
    @PutMapping("/template/params")
    public void updateTemplateParams(@Valid@RequestBody AiCallTemplateParamsUpdateReq aiCallTemplateParamsUpdateReq){
        aiCallTemplateParamsService.updateTemplateParams(aiCallTemplateParamsUpdateReq);

    }


    /**
     * 删除模板参数
     *
     * @param id 身份证
     */
    @ApiOperation("删除模版参数")
    @DeleteMapping("/template/params/{id}")
    public void deleteTemplateParams(@PathVariable("id") Long id){
        aiCallTemplateParamsService.deleteTemplateParams(id);
    }

    /**
     * 列表模板参数
     *
     * @param aiCallTemplateParamsQueryReq AI 调用模板参数查询 req
     * @return AI 调用模板 params list resp
     */
    @ApiOperation("查询模版参数列表")
    @GetMapping("/template/params")
    public AiCallTemplateParamsListResp listTemplateParams(@Valid AiCallTemplateParamsQueryReq aiCallTemplateParamsQueryReq){
        return aiCallTemplateParamsService.listTemplateParams(aiCallTemplateParamsQueryReq);
    }

    /**
     * 获取模板参数详细信息
     * @param id 身份证
     * @return AI 调用模板参数详细信息 Resp
     */
    @ApiOperation("获取模版参数详情")
    @GetMapping("/template/params/detail/{id}")
    public AiCallTemplateParamsDetailResp getTemplateParamsDetail(@PathVariable("id") Long id){
        return aiCallTemplateParamsService.getTemplateParamsDetail(id);
    }




}
