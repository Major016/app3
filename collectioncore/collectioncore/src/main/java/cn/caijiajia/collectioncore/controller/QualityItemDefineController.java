package cn.caijiajia.collectioncore.controller;

import cn.caijiajia.collectioncore.common.req.QualityIllegalItemDefineQueryReq;
import cn.caijiajia.collectioncore.common.req.QualityItemDefineQueryReq;
import cn.caijiajia.collectioncore.common.req.QualityItemDefineSaveReq;
import cn.caijiajia.collectioncore.common.req.QualitySelfParamDefineQueryReq;
import cn.caijiajia.collectioncore.common.resp.*;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.common.vo.QualityBindSelfParamVo;
import cn.caijiajia.collectioncore.common.vo.QualityItemDefineInfoVo;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.service.quality.QualityItemDefineService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @description: 质检项定义控制
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-02-08 10:05
 **/
@Api(tags = "质检项定义控制服务")
@RequestMapping("/quality")
@RestController
public class QualityItemDefineController {

    @Autowired
    private QualityItemDefineService qualityItemDefineService;


    @GetMapping("/itemBindIllegalItem/{qualityItemCode}")
    @ApiOperation("获取质检项绑定的违规项列表")
    public List<QualityIllegalItemResp> getItemBindIllegalItem(@PathVariable String qualityItemCode) {
        return qualityItemDefineService.getItemBindIllegalItemRespList(qualityItemCode);
    }

    @GetMapping("/itemBindSelfParam/{qualityItemCode}")
    @ApiOperation("质检项绑定的自定义参数列表")
    public List<QualityBindSelfParamVo> queryItemBindSelfParam(@PathVariable String qualityItemCode){
        return qualityItemDefineService.queryItemBindSelfParamList(qualityItemCode);
    }

    @PostMapping("/querySampleItemDefine")
    @ApiOperation("质检项简单信息列表查询")
    public List<QualityItemDefineResp> getQualityItemSampleList(@RequestBody QualityItemDefineQueryReq req) {
        return qualityItemDefineService.getQualityItemSampleList(req);
    }

    @PostMapping("/queryItemDefine")
    @ApiOperation("质检项列表查询")
    public ResultDto<PageBean<QualityItemDefineResp>> queryItemDefinePageBean(@RequestBody @Validated QualityItemDefineQueryReq req) {
        ResultDto<PageBean<QualityItemDefineResp>> resultDto = new ResultDto();
        resultDto.setData(qualityItemDefineService.queryItemDefinePageBean(req));
        return resultDto;
    }

    @GetMapping("/itemDefine/getAddInitInfo")
    @ApiOperation(value = "质检项新增页面初始化信息")
    public QualityItemDefinePageInitResp getAddInitInfo() {
        return qualityItemDefineService.getAddItemDefinePageInitInfo();
    }

    @PostMapping("/itemDefine/addItemDefine")
    @ApiOperation(value = "质检项新增")
    public ResultDto addQualityItemDefine(@RequestBody @Validated QualityItemDefineSaveReq req) {
        qualityItemDefineService.addQualityItemDefine(req);
        return new ResultDto();
    }

    @PutMapping("/itemDefine/updateQualityItemDefine")
    @ApiOperation(value = "质检项编辑")
    public ResultDto updateQualityItemDefine(@RequestBody @Validated QualityItemDefineSaveReq req) {
        qualityItemDefineService.updateQualityItemDefine(req);
        return new ResultDto();
    }

    @GetMapping("/itemDefine/{qualityItemCode}")
    @ApiOperation(value = "质检项编辑/查看数据")
    public ResultDto queryQualityItemDefineData(@PathVariable String qualityItemCode){
        if(StringUtils.isEmpty(qualityItemCode)){
            throw new CjjClientException(ErrorResponseConstant.TEMPLATE_CODE_EXIST_EXCEPTION_CODE, "质检项code不能为空");
        }
        QualityItemDefineInfoVo qualityItemDefineData = qualityItemDefineService.queryQualityItemDefineData(qualityItemCode);
        return new ResultDto().setData(qualityItemDefineData);
    }

    @PostMapping("/itemDefine/querySceneCodeList")
    @ApiOperation(value = "查询当前业务场景关联的违规项列表")
    public ResultDto<PageBean<QualityIllegalItemDefineQueryResp>> querySceneCodeList(@RequestBody @Validated QualityIllegalItemDefineQueryReq req){
        ResultDto<PageBean<QualityIllegalItemDefineQueryResp>> resultDto = new ResultDto();
        resultDto.setData(qualityItemDefineService.querySceneCodeList(req));
        return resultDto;
    }

    @PostMapping("/itemDefine/queryParamList")
    @ApiOperation(value = "查询当前业务场景关联的自定义参数列表")
    public ResultDto<PageBean<QualityParamDefineResp>> queryParamList(@RequestBody @Validated QualitySelfParamDefineQueryReq req){
        ResultDto<PageBean<QualityParamDefineResp>> resultDto = new ResultDto();
        resultDto.setData(qualityItemDefineService.queryParamList(req));
        return resultDto;
    }

    @DeleteMapping("/itemDefine/delete/{id}")
    @ApiOperation(value = "质检项删除")
    public ResultDto deleteQualityItemDefine(@PathVariable Long id) {
        ResultDto resultDto=new ResultDto();
        int count= qualityItemDefineService.deleteQualityItemDefine(id);
        if(count<=0) {
            resultDto.setCode(ErrorResponseConstant.DELETE_TEMPLATE_FAIL_EXCEPTION_CODE);
            resultDto.setMessage(ErrorResponseConstant.DELETE_TEMPLATE_FAIL_EXCEPTION_MSG);
        }
        return resultDto;
    }
}
