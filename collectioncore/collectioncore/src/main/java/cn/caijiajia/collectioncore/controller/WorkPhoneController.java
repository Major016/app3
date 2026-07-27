package cn.caijiajia.collectioncore.controller;

import cn.caijiajia.collectioncore.common.req.*;
import cn.caijiajia.collectioncore.common.req.cycle.CallInfoReq;
import cn.caijiajia.collectioncore.common.resp.*;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.service.quality.CloudWorkPhoneSmsService;
import cn.caijiajia.collectioncore.service.workphone.WorkPhoneService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Date;
import java.util.List;

@RestController
@Api(tags = "工作手机")
@Slf4j
public class WorkPhoneController {

    @Autowired
    private WorkPhoneService workPhoneService;
    @Autowired
    private CloudWorkPhoneSmsService cloudWorkPhoneSmsService;

    @ApiOperation("外呼发起")
    @PostMapping("/workphone/call")
    public String call(@RequestBody @Valid WorkPhoneCallReq workPhoneCallReq){
        return workPhoneService.call(workPhoneCallReq);
    }

    @ApiOperation("短信发起")
    @PostMapping("/workphone/msg")
    public void msg(@RequestBody@Valid WorkPhoneMsgReq workPhoneMsgReq){
        if(CollectionUtils.isEmpty(workPhoneMsgReq.getPhones())){
            throw new CjjClientException(ErrorResponseConstant.WORK_PHONE_MSG_ERROR_CODE,ErrorResponseConstant.WORK_PHONE_MSG_ERROR_CODE_MSG );
        }
        workPhoneService.msg(workPhoneMsgReq);
    }

    @ApiOperation("关机或重启")
    @PostMapping("/workphone/shutdownOrRestart")
    public ResultDto shutdownOrRestart(@RequestBody@Valid WorkPhoneShutdownOrRestartReq shutdownOrRestartReq){
        return workPhoneService.shutdownOrRestart(shutdownOrRestartReq);
    }

    /**
     * http://wiki.caijj.net/pages/viewpage.action?pageId=255765327
     * 工作手机客户回复后发送次数
     */
    @ApiOperation("工作手机客户回复后发送次数输入项")
    @GetMapping("/workphone/msg/replyCount/{phone}")
    public String replyCount(@PathVariable String phone){
        try{
            return workPhoneService.replyCount(phone);
        } catch (Exception e){
            log.error("replyCount",e);
        }
        return "D#999";
    }

    /**
     * 短信接收列表
     * @Param: [anis, dnis] param
     * @Return: java.util.List<cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PcPhoneMsg>
     * @Author: pengfeng
     * @Date: 2024/6/13 15:13
     */

    @ApiOperation("短信接收明细")
    @PostMapping("/workphone/msg/list")
    public ResultDto<List<PcPhoneMsgResp>> getPhoneMsgList(@RequestBody MsgInfoReq req){
        return new ResultDto().setData(workPhoneService.getPhoneMsgList(req.getAnis(),req.getDnis()));
    }

    /**
     * 通过API操作，查询话务接收明细列表。
     * 此API用于根据指定的主叫号码（Ani）和被叫号码（Dnis）获取电话通话记录列表。
     *
     * @param req 包含查询所需信息的请求体，如主叫号码和被叫号码。
     * @return 返回符合查询条件的电话通话记录列表。
     */
    @ApiOperation("话务接收明细")
    @PostMapping("/workphone/call/list")
    public ResultDto<List<PcPhoneRecordingResp>> getCallList(@RequestBody CallInfoReq req){
        // 调用工作电话服务，根据Anis和Dnis获取电话通话记录列表
        return new ResultDto().setData(workPhoneService.getPhoneCallList(req.getAnis(), req.getDnis()));
    }



    /**
     * 工作手机云短信会话推送接口
     * 该接口用于接收并处理工作手机的云短信会话推送请求
     * 主要作用是将短信会话数据同步到系统中，以便进行后续处理和分析
     *
     * @param req 云短信会话请求对象，包含短信会话的相关信息和参数
     *            该对象经过验证注解处理，以确保请求数据的合法性
     * @return 返回一个ResultDto对象，表示处理结果
     *         由于方法的实现细节未给出，具体的返回内容和格式需要根据实际情况进行定义
     */
    @ApiOperation("工作手机云短信会话推送接口")
    @PostMapping("/workphone/cloud/msg/session")
    public ResultDto pushMsgSession(@RequestBody @Valid CloudWorkPhoneMsgSessionReq req){
        cloudWorkPhoneSmsService.pushMsgSession(req);
        return new ResultDto();
    }

    /**
     * 查询通话记录
     *
     * @param uid       uid
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 列表<工作电话记录>
     */
    @ApiOperation("外呼记录查询")
    @GetMapping("/workphone/call/record")
    public List<WorkPhoneCallRecordResp> queryCallRecords(@RequestParam(value = "uid",required = false) String uid,
                                                         @RequestParam(value = "startDate",required = false) Date startDate,
                                                         @RequestParam(value = "endDate",required = false) Date endDate){
        return workPhoneService.queryCallRecords(uid,startDate,endDate);
    }

    /**
     * 统计当日工作手机发送的短信计费
     *
     * @param req req
     * @return WorkPhoneSmsCountResp
     */
    @ApiOperation("统计当日工作手机发送的短信计费")
    @PostMapping("/workphone/sms/today/count")
    public WorkPhoneSmsCountResp getWorkPhoneSmsTodayCount(@RequestBody @Valid WorkPhoneSmsCountReq req) {
        return workPhoneService.getWorkPhoneSmsTodayCount(req);
    }

}
