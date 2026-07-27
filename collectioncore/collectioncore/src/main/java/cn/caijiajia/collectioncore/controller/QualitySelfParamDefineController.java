package cn.caijiajia.collectioncore.controller;

import cn.caijiajia.collectioncore.common.req.QualityBizSceneAuthUnionReq;
import cn.caijiajia.collectioncore.common.req.QualitySelfParamDefineQueryReq;
import cn.caijiajia.collectioncore.common.req.QualitySelfParamDefineSaveReq;
import cn.caijiajia.collectioncore.common.req.QualitySelfParamReq;
import cn.caijiajia.collectioncore.common.resp.QualityAuthBizSceneResp;
import cn.caijiajia.collectioncore.common.resp.QualitySelfParamDefineResp;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.service.quality.QualitySelfParamService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @description: 自定义参数定义控制
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-02-07 11:35
 **/

@Api(tags = "质检自定义参数定义服务")
@RequestMapping("/quality")
@RestController
public class QualitySelfParamDefineController {

    @Autowired
    private QualitySelfParamService qualitySelfParamService;


    @PostMapping("/querySelfParamDefine")
    @ApiOperation("自定义参数列表查询")
    public ResultDto<PageBean<QualitySelfParamDefineResp>> queryIllegalItem(@RequestBody QualitySelfParamDefineQueryReq req) {
        ResultDto<PageBean<QualitySelfParamDefineResp>> resultDto = new ResultDto();
        resultDto.setData(qualitySelfParamService.querySelfParamDefinePageBean(req));
        return resultDto;
    }

    @PostMapping("/selfParamDefine/detail")
    @ApiOperation("自定义参数详情查询")
    public QualitySelfParamDefineResp getSelfParamDefine(@RequestBody QualitySelfParamReq req) {
        return qualitySelfParamService.getSelfParamDefineByCode(req.getSelfParamCode());
    }

    @PostMapping("/selfParamDefine")
    @ApiOperation(value = "自定义参数新增")
    public ResultDto addSelfParamDefine(@RequestBody @Validated QualitySelfParamDefineSaveReq req) {
        qualitySelfParamService.addSelfParamDefine(req);
        return new ResultDto();
    }

    @PutMapping("/selfParamDefine")
    @ApiOperation(value = "自定义参数编辑")
    public ResultDto updateSelfParamDefine(@RequestBody @Validated QualitySelfParamDefineSaveReq req) {
        qualitySelfParamService.updateSelfParamDefine(req);
        return new ResultDto();
    }

    @PostMapping("/selfParamAuth")
    @ApiOperation(value = "自定义参数授权")
    public ResultDto selfParamAuthBizScene(@RequestBody @Validated QualityBizSceneAuthUnionReq req) {
        qualitySelfParamService.selfParamAuthBizScene(req);
        return new ResultDto();
    }

    @PostMapping("/selfParamAuthList/query")
    @ApiOperation("自定义参数授权列表查询")
    public List<QualityAuthBizSceneResp> getSelfParamAuthList(@RequestBody QualitySelfParamReq req) {
        return qualitySelfParamService.getSelfParamAuthList(req.getSelfParamCode());
    }
}
