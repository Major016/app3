package cn.caijiajia.collectionengine.controller;

import cn.caijiajia.collectioncore.domain.exception.CjjClientException;
import cn.caijiajia.collectionengine.consumer.WorkPhoneSendMsgConsumer;
import cn.caijiajia.collectionengine.domain.collectionengine.TSmsActionRecord;
import cn.caijiajia.collectionengine.dto.OutSourceAttendanceConfigDto;
import cn.caijiajia.collectionengine.form.BaseResponse;
import cn.caijiajia.collectionengine.form.CommonResult;
import cn.caijiajia.collectionengine.mapper.ares.PlcPersonalContactMapper;
import cn.caijiajia.collectionengine.req.SendWorkPhoneSmsActionReq;
import cn.caijiajia.collectionengine.req.WorkPhoneQueryReq;
import cn.caijiajia.collectionengine.resp.WorkPhoneQueryResp;
import cn.caijiajia.collectionengine.service.SmsService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 固定出勤率接口
 * Created by xxx on 2021/05/11.
 */
@Slf4j
@RestController
@RequestMapping(value = "/sms")
@Api(description = "短信相关接口")
public class SmsController {

    @Autowired
    public SmsService smsService;

    @Autowired
    public WorkPhoneSendMsgConsumer workPhoneSendMsgConsumer;

    /**
     * 获取短信模板
     * @return BaseResponse<List<SmsTemplateResp>>
     */
    @ApiOperation(value = "获取短信模板", notes = "获取短信模板", httpMethod = "POST")
    @RequestMapping(value = "/getWorkPhoneTemplateList", method = RequestMethod.POST)
    public WorkPhoneQueryResp getWorkPhoneTemplateList(@RequestBody WorkPhoneQueryReq req) {
            return smsService.getWorkPhoneTemplateList(req);
    }

    /**
     * 获取短信模板-get
     * @return BaseResponse<List<SmsTemplateResp>>
     */
    @ApiOperation(value = "获取短信模板-get", notes = "获取短信模板-get", httpMethod = "GET")
    @RequestMapping(value = "/getWorkPhoneTemplateList", method = RequestMethod.GET)
    public WorkPhoneQueryResp getWorkPhoneTemplateListGet() {
        return smsService.getWorkPhoneTemplateListGet();
    }

    /**
     * 工作手机的动作
     *
     * @return CommonResult
     * @throws Exception
     */
    @ApiOperation(value = "工作手机的动作", notes = "工作手机的动作", httpMethod = "POST")
    @RequestMapping(value = "/sendWorkPhoneSmsAction", method = RequestMethod.POST)
    public CommonResult sendWorkPhoneSmsAction(@RequestBody SendWorkPhoneSmsActionReq req) throws Exception {
        try {
             smsService.sendWorkPhoneSmsAction(req);
        } catch (CjjClientException e) {
            return new CommonResult(false, e.getCode(), e.getMessage());
        } catch (Exception e) {
            return new CommonResult(false, 500, "记录工作手机失败" + e.getMessage());
        }
        return new CommonResult(true, 200, "记录工作手机成功");
    }


    /**
     * 工作手机的动作
     *
     * @return CommonResult
     * @throws Exception
     */
    @ApiOperation(value = "test", notes = "test", httpMethod = "GET")
    @RequestMapping(value = "/test", method = RequestMethod.GET)
    public CommonResult test(@RequestParam("id") Long id) throws Exception {
        workPhoneSendMsgConsumer.consumer(id);
        return new CommonResult(true, 200, "记录工作手机成功");
    }


    /**
     * 获取云手机模板列表
     *
     * 该方法用于查询云手机模板信息，根据查询请求中的条件返回匹配的云手机模板列表
     * 主要涉及对云手机模板数据的检索和筛选
     *
     * @param req 查询请求对象，包含查询云手机模板所需的参数，如模板ID、模板名称等
     * @return 返回一个包含查询结果的响应对象，主要包括匹配的云手机模板列表
     */
    @ApiOperation(value = "获取云短信模板", notes = "获取云短信模板", httpMethod = "POST")
    @RequestMapping(value = "/getCloudPhoneTemplateList", method = RequestMethod.POST)
    public WorkPhoneQueryResp getCloudPhoneTemplateList(@RequestBody WorkPhoneQueryReq req) {
        return smsService.getCloudPhoneTemplateList(req);
    }

    /**
     * 获取云手机模板列表
     *
     * 该方法通过GET请求处理"/getCloudPhoneTemplateList"路径的请求，用于获取云手机模板列表
     * 主要用于展示云手机模板的界面或提供云手机模板数据
     */
    @ApiOperation(value = "获取短信模板-get", notes = "获取短信模板-get", httpMethod = "GET")
    @RequestMapping(value = "/getCloudPhoneTemplateList", method = RequestMethod.GET)
    public WorkPhoneQueryResp getCloudPhoneTemplateListGet() {
        return smsService.getCloudPhoneTemplateListGet();
    }

    /**
     * 执行发送云手机短信的操作
     *
     * 该方法接收一个SendWorkPhoneSmsActionReq对象作为请求参数，用于发送短信到云手机
     * 它负责处理发送短信的请求，根据请求中的信息进行处理，并返回处理结果
     *
     * @param req 包含发送短信所需信息的请求对象，包括短信内容、接收者等信息
     * @return 返回一个CommonResult对象，表示发送短信操作的结果，包括是否成功和相关消息
     * @throws Exception 如果发送短信过程中发生错误，抛出异常
     */
    @ApiOperation(value = "云手机的动作", notes = "云手机的动作", httpMethod = "POST")
    @RequestMapping(value = "/sendCloudPhoneSmsAction", method = RequestMethod.POST)
    public CommonResult sendCloudPhoneSmsAction(@RequestBody SendWorkPhoneSmsActionReq req) throws Exception {
        try {
            smsService.sendCloudPhoneSmsAction(req);
        } catch (CjjClientException e) {
            return new CommonResult(false, e.getCode(), e.getMessage());
        } catch (Exception e) {
            return new CommonResult(false, 500, "记录工作手机失败" + e.getMessage());
        }
        return new CommonResult(true, 200, "记录工作手机成功");
    }




}
