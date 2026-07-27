package cn.caijiajia.collectioncore.controller;

import cn.caijiajia.collectioncore.common.req.QualityIllegalClassifyQueryReq;
import cn.caijiajia.collectioncore.common.req.QualityIllegalClassifySaveReq;
import cn.caijiajia.collectioncore.common.req.QualityIllegalItemQueryReq;
import cn.caijiajia.collectioncore.common.req.QualityIllegalItemSaveReq;
import cn.caijiajia.collectioncore.common.resp.QualityIllegalItemResp;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.common.vo.QualityIllegalClassifyVo;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.service.quality.QualityIllegalClassifyService;
import cn.caijiajia.collectioncore.service.quality.QualityIllegalItemService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @description: 质检违规定义控制
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-01-28 10:45
 **/

@Api(tags = "质检违规定义服务")
@RequestMapping("/quality")
@RestController
public class QualityIllegalDefineController {

    @Autowired
    private QualityIllegalClassifyService qualityIllegalClassifyService;
    @Autowired
    private QualityIllegalItemService qualityIllegalItemService;


    @PostMapping ("/queryClassify")
    @ApiOperation("获取违规分类树")
    public ResultDto<List<QualityIllegalClassifyVo>> queryIllegalClassifyTree(@RequestBody QualityIllegalClassifyQueryReq req) {
        ResultDto<List<QualityIllegalClassifyVo>> resultDto = new ResultDto();
        resultDto.setData(qualityIllegalClassifyService.queryIllegalClassifyTree(req));
        return resultDto;
    }

    @PostMapping("/illegalClassify")
    @ApiOperation(value = "违规分类新增")
    public ResultDto addIllegalClassify(@RequestBody @Validated QualityIllegalClassifySaveReq req) {
        qualityIllegalClassifyService.addClassifyDefine(req);
        return new ResultDto();
    }

    @PutMapping("/illegalClassify")
    @ApiOperation(value = "违规分类编辑")
    public ResultDto updateIllegalClassify(@RequestBody @Validated QualityIllegalClassifySaveReq req) {
        qualityIllegalClassifyService.updateClassifyDefine(req);
        return new ResultDto();
    }

    @DeleteMapping("/illegalClassify/{id}")
    @ApiOperation(value = "违规分类删除")
    public ResultDto deleteIllegalClassify(@PathVariable Long id) {
        ResultDto resultDto=new ResultDto();
        int count= qualityIllegalClassifyService.deleteIllegalClassifyById(id);
        if(count<=0) {
            resultDto.setCode(ErrorResponseConstant.DELETE_TEMPLATE_FAIL_EXCEPTION_CODE);
            resultDto.setMessage(ErrorResponseConstant.DELETE_TEMPLATE_FAIL_EXCEPTION_MSG);
        }
        return resultDto;
    }

    @GetMapping("/illegalClassify/{classifyCode}")
    @ApiOperation("根据分类编码获取违规分类")
    public ResultDto<QualityIllegalClassifyVo> getIllegalClassifyByCode(@PathVariable @Validated String classifyCode) {
        ResultDto resultDto=new ResultDto();
        resultDto.setData(qualityIllegalClassifyService.getIllegalClassifyByCode(classifyCode));
        return resultDto;
    }

    @PostMapping ("/queryIllegalItem")
    @ApiOperation("违规项列表查询")
    public ResultDto<PageBean<QualityIllegalItemResp>> queryIllegalItem(@RequestBody @Validated QualityIllegalItemQueryReq req) {
        ResultDto<PageBean<QualityIllegalItemResp>> resultDto = new ResultDto();
        resultDto.setData(qualityIllegalItemService.queryIllegalItemPageBean(req));
        return resultDto;
    }

    @GetMapping("/illegalItemDefine/{itemCode}")
    @ApiOperation("获取违规项")
    public QualityIllegalItemResp getIllegalItemDefine(@PathVariable @Validated String itemCode) {
        return qualityIllegalItemService.getIllegalItemDefineByCode(itemCode);
    }

    @PostMapping("/illegalItemDefine")
    @ApiOperation(value = "违规项新增")
    public ResultDto addIllegalItemDefine(@RequestBody @Validated QualityIllegalItemSaveReq req) {
        qualityIllegalItemService.addIllegalItemDefine(req);
        return new ResultDto();
    }

    @PutMapping("/illegalItemDefine")
    @ApiOperation(value = "违规项编辑")
    public ResultDto updateIllegalClassify(@RequestBody @Validated QualityIllegalItemSaveReq req) {
        qualityIllegalItemService.updateIllegalItemDefine(req);
        return new ResultDto();
    }

    @DeleteMapping("/illegalItemDefine/{id}")
    @ApiOperation(value = "违规项删除")
    public ResultDto deleteIllegalItemDefine(@PathVariable Long id) {
        ResultDto resultDto=new ResultDto();
        int count= qualityIllegalItemService.deleteIllegalItemById(id);
        if(count<=0) {
            resultDto.setCode(ErrorResponseConstant.DELETE_TEMPLATE_FAIL_EXCEPTION_CODE);
            resultDto.setMessage(ErrorResponseConstant.DELETE_TEMPLATE_FAIL_EXCEPTION_MSG);
        }
        return resultDto;
    }
}
