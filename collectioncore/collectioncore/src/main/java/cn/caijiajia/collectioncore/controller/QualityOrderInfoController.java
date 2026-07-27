package cn.caijiajia.collectioncore.controller;

import cn.caijiajia.collectioncore.common.req.QualityFinalPageReq;
import cn.caijiajia.collectioncore.common.req.QualityOrderInfoQueryReq;
import cn.caijiajia.collectioncore.common.req.QualityOrderInfoReq;
import cn.caijiajia.collectioncore.common.req.QualityOrderInfoSaveReq;
import cn.caijiajia.collectioncore.common.req.QualityOrderReq;
import cn.caijiajia.collectioncore.common.resp.*;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.common.vo.*;

import cn.caijiajia.collectioncore.service.quality.QualityOrderInfoService;
import cn.caijiajia.innersso.vo.User;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;


/**
 * @description: 质检单定义控制
 * @author wdy
 * @date 2022-02-17
 */
@Api(tags = "质检单定义控制服务")
@RequestMapping("/quality")
@RestController
public class QualityOrderInfoController {

    @Autowired
    private QualityOrderInfoService orderInfoService;

    @PostMapping("/qualityOrder/responsibleList")
    @ApiOperation("质检单列表搜索下拉框列表")
    public ResultDto responsibleList(@RequestBody @Validated QualityOrderReq qualityOrderReq){
        QualityOrderInfoQueryVo orderInfoQueryVo = orderInfoService.responsibleList(qualityOrderReq);
        return new ResultDto().setData(orderInfoQueryVo);
    }

    @PostMapping("/qualityOrder/qualityOrderInfoList")
    @ApiOperation("质检单列表")
    public ResultDto<PageBean<QualityOrderInfoQueryResp>> qualityOrderInfoList(@RequestBody @Validated QualityOrderInfoQueryReq queryReq){
        ResultDto<PageBean<QualityOrderInfoQueryResp>> resultDto = new ResultDto();
        resultDto.setData(orderInfoService.qualityOrderInfoList(queryReq));
        return resultDto;
    }

    @PostMapping("/qualityOrder/saveQualityOrderInfo")
    @ApiOperation("质检单保存")
    public ResultDto saveQualityOrderInfo(@RequestBody@Validated QualityOrderInfoSaveReq saveReq){
        orderInfoService.saveQualityOrderInfo(saveReq);
        return new ResultDto();
    }

    @PostMapping("/qualityOrder/queryItemBindSelfParam")
    @ApiOperation("质检项绑定的自定义参数")
    public ResultDto queryItemBindSelfParam(@RequestParam String qualityItemCode){
        List<QualitySelfParamVo> selfParamNames = orderInfoService.queryItemBindSelfParam(qualityItemCode);
        return new ResultDto().setData(selfParamNames);
    }

    @GetMapping("/qualityOrder/getStaffNameList")
    @ApiOperation("当前处理人列表")
    public ResultDto getStaffNameList(){
        QualityStaffNameResp resList=orderInfoService.getStaffNameList();
        return new ResultDto().setData(resList);
    }

    @GetMapping("/qualityOrder/getLiableStaffNameList")
    @ApiOperation("质检单新增责任人下拉列表")
    public ResultDto getLiableStaffNameList(){
         List<User> userList=orderInfoService.getLiableStaffNameList();
         return new ResultDto().setData(userList);
    }

    @PostMapping("/qualityOrder/getQualityOrderInfo")
    @ApiOperation("质检单详情")
    public ResultDto getQualityOrderInfo(@RequestBody @Validated QualityOrderInfoReq orderInfoReq){
        QualityOrderInfoVo orderInfoVo=orderInfoService.getQualityOrderInfo(orderInfoReq);
        return new ResultDto().setData(orderInfoVo);
    }

    @ApiOperation(value = "流方式下载录音文件", notes = "流方式下载录音文件")
    @PostMapping(value = "/getCallRecordFile")
    public void getCallRecordFile(@RequestParam String callId,HttpServletResponse response){
        if (StringUtils.isEmpty(callId)) {
            return;
        }
        orderInfoService.getCallRecordFile(callId,response);
    }

    @ApiOperation(value = "审批信息详情", notes = "审批信息详情")
    @GetMapping("/getOrderFlowRecord")
    public ResultDto getOrderFlowRecord(@RequestParam String qualityOrderNo){
        QualityOrderFlowRecordResp recordResp=orderInfoService.getOrderFlowRecord(qualityOrderNo);
        return new ResultDto().setData(recordResp);
    }

    @ApiOperation(value = "获取关联主键名称", notes = "获取关联主键名称")
    @GetMapping("/getUnionName")
    public ResultDto getUnionName(@RequestParam String qualityItemCode){
        UnionNameResp unionName = orderInfoService.getUnionName(qualityItemCode);
        return new ResultDto().setData(unionName);
    }

    @ApiOperation(value = "获取质检单流程实例id", notes = "获取质检单流程实例id")
    @GetMapping("/getQualityDetailUrl")
    public ResultDto getQualityDetailUrl(@RequestParam String qualityOrderNo){
        String qualityDetailUrl=orderInfoService.getQualityDetailUrl(qualityOrderNo);
        return new ResultDto().setData(qualityDetailUrl);
    }

    @ApiOperation(value = "处理进入bpm", notes = "处理进入bpm")
    @GetMapping("/getBpmTodoUrl")
    public ResultDto getBpmTodoUrl(@RequestParam String processInstIds){
        String bpmUrl = orderInfoService.getBpmTodoUrl(processInstIds);
        return new ResultDto().setData(bpmUrl);
    }

    @ApiOperation(value = "查看进入bpm", notes = "查看进入bpm")
    @GetMapping("/getProcessInstIdUrl")
    public ResultDto getProcessInstIdUrl(@RequestParam String processInstId){
        String processInstIdUrl = orderInfoService.getProcessInstIdUrl(processInstId);
        return new ResultDto().setData(processInstIdUrl);
    }

    @ApiOperation(value = "最终违规项", notes = "最终违规项")
    @PostMapping("/getFinalResultPage")
    public ResultDto<PageBean<QualityItemCodeInfoVo>> getFinalResultPage(@RequestBody @Validated QualityFinalPageReq req){
        PageBean<QualityItemCodeInfoVo> resultPage=orderInfoService.getFinalResultPage(req);
        return new ResultDto<>().setData(resultPage);
    }

    @ApiOperation(value = "根据违规分类获取违规项列表", notes = "根据违规分类获取违规项列表")
    @GetMapping("/getIllegalItemDefineList")
    public ResultDto getIllegalItemDefineList(@RequestParam String classifyCode){
        List<QualityIllegalItemVo> itemDefineList = orderInfoService.getIllegalItemDefineList(classifyCode);
        return new ResultDto().setData(itemDefineList);
    }

    @ApiOperation(value = "根据违规分类获取违规项列表", notes = "根据违规分类获取违规项列表")
    @PostMapping("/getIllegalClassifyTree")
    public ResultDto getIllegalClassifyTree(@RequestBody QualityOrderReq orderReq){
        List<QualityIllegalClassifyVo> illegalClassifyTree = orderInfoService.getIllegalClassifyTree(orderReq);
        return new ResultDto().setData(illegalClassifyTree);
    }
}
