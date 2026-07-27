package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.common.constant.AvayaFileTypeEnum;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.collection.delegator.EchoFeignDelegator;
import cn.caijiajia.collection.form.*;
import cn.caijiajia.collection.form.Record;
import cn.caijiajia.collection.service.avaya.AvayaFileProcessService;
import cn.caijiajia.collection.service.avaya.RecordService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.multipart.commons.CommonsMultipartResolver;

import javax.servlet.http.HttpServletRequest;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * 用于接收avaya的回调文件
 * Created by xxx on 2016/12/26.
 */
@RestController
@RequestMapping(value = "/avaya")
@Api(description = "接收avaya回调接口")
public class AvayaController {
    @Autowired
    private AvayaFileProcessService avayaFileProcessService;

    @Autowired
    private RecordService recordService;

    @Autowired
    private EchoFeignDelegator echoDelegator;

    private Logger logger = LoggerFactory.getLogger(AvayaController.class);

    /**
     * 接收结果文件
     *
     * @param request
     * @param filename
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "接收结果文件", notes = "接收结果文件", httpMethod = "POST")
    @RequestMapping(value = "/resultfile", method = RequestMethod.POST)
    @ApiImplicitParam(name = "sourceId", value = "租户id", dataType = "STRING")
    public Object resultFile(HttpServletRequest request, String filename, String sourceId) throws Exception {
        Map returnMap = Maps.newHashMap();
        returnMap.put(CollectionConstants.AVAYA_RETURN_STATUS_CODE, CollectionConstants.AVAYA_SUCC_CODE);

        // 创建一个通用的多部分解析器
        CommonsMultipartResolver multipartResolver = new CommonsMultipartResolver(
                request.getSession().getServletContext());
        // 判断 request 是否有文件上传,即多部分请求
        if (multipartResolver.isMultipart(request)) {
            // 转换成多部分request
            MultipartHttpServletRequest multiRequest = (MultipartHttpServletRequest) request;
            // 取得request中的所有文件名
            Iterator<String> iter = multiRequest.getFileNames();
            MultipartFile file = null;
            while (iter.hasNext()) {
                // 取得上传文件
                file = multiRequest.getFile(iter.next());
            }
            if (file != null) {
                avayaFileProcessService.saveFile(file, returnMap, AvayaFileTypeEnum.REUSLTFILE, "1", sourceId);


            } else {

                returnMap.put(CollectionConstants.AVAYA_RETURN_STATUS_CODE, CollectionConstants.AVAYA_FAIL_EMPTY_FILE_CODE);


            }

        }
        return returnMap;

    }

    /**
     * 接收avaya报表数据
     *
     * @param request
     * @param type
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "接收报表数据", notes = "接收报表数据", httpMethod = "POST")
    @RequestMapping(value = "/report", method = RequestMethod.POST)
    @ApiImplicitParam(name = "sourceId", value = "租户id", dataType = "STRING")
    public Object receiveReport(HttpServletRequest request, String type, String sourceId) throws Exception {
        Map returnMap = Maps.newHashMap();
        returnMap.put(CollectionConstants.AVAYA_RETURN_STATUS_CODE, CollectionConstants.AVAYA_SUCC_CODE);

        // 创建一个通用的多部分解析器
        CommonsMultipartResolver multipartResolver = new CommonsMultipartResolver(
                request.getSession().getServletContext());
        // 判断 request 是否有文件上传,即多部分请求
        if (multipartResolver.isMultipart(request)) {
            // 转换成多部分request
            MultipartHttpServletRequest multiRequest = (MultipartHttpServletRequest) request;
            // 取得request中的所有文件名
            Iterator<String> iter = multiRequest.getFileNames();
            MultipartFile file = null;
            while (iter.hasNext()) {
                // 取得上传文件
                file = multiRequest.getFile(iter.next());
            }
            if (file != null) {
                // 报告5从sftp上获取，这里的不准
                if (!"5".equals(type)) {
                    avayaFileProcessService.saveFile(file, returnMap, AvayaFileTypeEnum.REPORT, type, sourceId);
                }

            } else {

                returnMap.put(CollectionConstants.AVAYA_RETURN_STATUS_CODE, CollectionConstants.AVAYA_FAIL_EMPTY_FILE_CODE);


            }

        }
        return returnMap;

    }


    /**
     * 接收avaya原始拨打结果
     *
     * @param request
     * @param type
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "接收原始拨打结果", notes = "接收原始拨打结果", httpMethod = "POST")
    @RequestMapping(value = "/original", method = RequestMethod.POST)
    @ApiImplicitParam(name = "sourceId", value = "租户id", dataType = "STRING")
    public Object receiveOriginal(HttpServletRequest request, String type, String sourceId) throws Exception {
        Map returnMap = Maps.newHashMap();
        returnMap.put("statusCode", CollectionConstants.AVAYA_SUCC_CODE);

        // 创建一个通用的多部分解析器
        CommonsMultipartResolver multipartResolver = new CommonsMultipartResolver(
                request.getSession().getServletContext());
        // 判断 request 是否有文件上传,即多部分请求
        if (multipartResolver.isMultipart(request)) {
            // 转换成多部分request
            MultipartHttpServletRequest multiRequest = (MultipartHttpServletRequest) request;
            // 取得request中的所有文件名
            Iterator<String> iter = multiRequest.getFileNames();
            MultipartFile file = null;
            while (iter.hasNext()) {
                // 取得上传文件
                file = multiRequest.getFile(iter.next());
            }
            if (file != null) {
                avayaFileProcessService.saveFile(file, returnMap, AvayaFileTypeEnum.ORIGINAL, type, sourceId);


            } else {

                returnMap.put(CollectionConstants.AVAYA_RETURN_STATUS_CODE, CollectionConstants.AVAYA_FAIL_EMPTY_FILE_CODE);


            }

        }
        return returnMap;
    }

    @ApiOperation(value = "接收录音文件", notes = "接收录音文件", httpMethod = "POST")
    @RequestMapping(value = "/records", method = RequestMethod.POST)
    @ApiImplicitParam(name = "sourceId", value = "租户id", dataType = "STRING")
    public CommonResult receiveRecord(@RequestBody RecordForm recordForm) {
        String validateMgs = recordForm.validate();

        if (StringUtils.isNotEmpty(validateMgs)) {
            return new CommonResult(false, 200, validateMgs);
        }
        recordService.storeRecordList(recordForm.getRecordList(), recordForm.getSourceId());
        try {
            // 回调电销，给他们送一份数据
            echoDelegator.updateDurations(recordForm.getRecordList());
        } catch (Exception e) {
            logger.error("请求callbox失败", e);
        }
        return new CommonResult(true, 200, "");
    }

    @ApiOperation(value = "接收录音文件", notes = "接收录音文件，由于电销和催收差异，这里做了适配接口层，做数据映射", httpMethod = "POST")
    @RequestMapping(value = "/records/v2", method = RequestMethod.POST)
    @ApiImplicitParam(name = "sourceId", value = "租户id", dataType = "STRING")
    public CommonResult receiveRecordV2(@RequestBody RecordFormV2 recordFormV2) {
        if (CollectionUtils.isEmpty(recordFormV2.getRecordList())) {
            return new CommonResult("1", ErrorResponseConstants.EMPTY_RECORD_MSG);
        }

        List<Record> recordList = Lists.newArrayList();

        for (RecordV2 recordV2 : recordFormV2.getRecordList()) {
            recordList.add(Record.builder().
                    agentId(recordV2.getAgentid()).
                    antime(recordV2.getAnswerStamp()).
                    called(recordV2.getCalled()).
                    caller(recordV2.getCaller()).
                    callFlag(recordV2.getCallid() + recordV2.getCreatetime()).
                    callId(recordV2.getCallid()).
                    cause(recordV2.getHangupCause()).
                    device(recordV2.getDevice()).
                    dir(recordV2.getDir()).
                    duration(recordV2.getDuration()).
                    etime(recordV2.getEndStamp()).
                    stime(recordV2.getStartStamp()).
                    mediaNo(recordV2.getMediano()).
                    recordUrl(recordV2.getRecordurl())
                    .build());
        }

        recordService.storeRecordList(recordList, "avaya_dianxiao");
        try {
            echoDelegator.updateDurations(recordList);
        } catch (Exception e) {
            logger.error("请求callbox失败", e);
        }
        return new CommonResult("0", "");
    }

    @ApiOperation(value = "接收录音文件", notes = "接收录音文件，由于电销和催收差异，这里做了适配接口层，做数据映射", httpMethod = "POST")
    @RequestMapping(value = "/records/v3", method = RequestMethod.POST)
    @ApiImplicitParam(name = "sourceId", value = "租户id", dataType = "STRING")
    public CommonResult receiveRecordV3(@RequestBody RecordFormV2 recordFormV2) {
        if (CollectionUtils.isEmpty(recordFormV2.getRecordList())) {
            return new CommonResult("1", ErrorResponseConstants.EMPTY_RECORD_MSG);
        }

        List<Record> recordList = Lists.newArrayList();

        for (RecordV2 recordV2 : recordFormV2.getRecordList()) {
            recordList.add(Record.builder().
                    agentId(recordV2.getAgentid()).
                    antime(recordV2.getAnswerStamp()).
                    called(recordV2.getCalled()).
                    caller(recordV2.getCaller()).
                    callFlag(recordV2.getCallid() + recordV2.getCreatetime()).
                    callId(recordV2.getCallid()).
                    cause(recordV2.getHangupCause()).
                    device(recordV2.getDevice()).
                    dir(recordV2.getDir()).
                    duration(recordV2.getDuration()).
                    etime(recordV2.getEndStamp()).
                    stime(recordV2.getStartStamp()).
                    mediaNo(recordV2.getMediano()).
                    recordUrl(recordV2.getRecordurl())
                    .build());
        }

        recordService.storeRecordList(recordList, "avaya_dianxiao_v2");
        try {
            echoDelegator.updateDurations(recordList);
        } catch (Exception e) {
            logger.error("请求callbox失败", e);
        }
        return new CommonResult("0", "");
    }

    @ApiOperation(value = "接收催收录音文件", notes = "接收催收录音文件，接收催收的回调，手动外呼", httpMethod = "POST")
    @RequestMapping(value = "/cuishou/records/v2", method = RequestMethod.POST)
    @ApiImplicitParam(name = "sourceId", value = "租户id", dataType = "STRING")
    public CommonResult receiveCuishouRecordV2(@RequestBody RecordFormV2 recordFormV2) {
        if (CollectionUtils.isEmpty(recordFormV2.getRecordList())) {
            return new CommonResult("1", ErrorResponseConstants.EMPTY_RECORD_MSG);
        }

        List<Record> recordList = Lists.newArrayList();

        for (RecordV2 recordV2 : recordFormV2.getRecordList()) {
            recordList.add(Record.builder().
                    agentId(recordV2.getAgentid()).
                    antime(recordV2.getAnswerStamp()).
                    called(recordV2.getCalled()).
                    caller(recordV2.getCaller()).
                    callFlag(recordV2.getCallid() + recordV2.getCreatetime()).
                    callId(recordV2.getCallid()).
                    cause(recordV2.getHangupCause()).
                    device(recordV2.getDevice()).
                    dir(recordV2.getDir()).
                    duration(recordV2.getDuration()).
                    etime(recordV2.getEndStamp()).
                    stime(recordV2.getStartStamp()).
                    mediaNo(recordV2.getMediano()).
                    recordUrl(recordV2.getRecordurl())
                    .build());
        }

        recordService.storeRecordList(recordList, "avaya_cuishou_v2");

        return new CommonResult("0", "");
    }

    @ApiOperation(value = "接收催收录音文件（外呼和手动不一致，这边兼容）", notes = "接收录音文件，预测外呼", httpMethod = "POST")
    @RequestMapping(value = "/cuishou/records/v3", method = RequestMethod.POST)
    @ApiImplicitParam(name = "sourceId", value = "租户id", dataType = "STRING")
    public CommonResult receiveCuishouRecordV3(@RequestBody RecordForm recordForm) {

        if (recordForm != null && CollectionUtils.isNotEmpty(recordForm.getRecordList())) {
            recordService.storeRecordList(recordForm.getRecordList(), "avaya_cuishou_v2");
        }

        return new CommonResult("0", "");
    }

}
