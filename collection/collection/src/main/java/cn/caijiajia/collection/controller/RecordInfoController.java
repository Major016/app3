package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.common.req.ColRecordCallbackReq;
import cn.caijiajia.collection.common.req.RecordInfoReq;
import cn.caijiajia.collection.common.req.yundianmao.StopCallReq;
import cn.caijiajia.collection.common.resp.ColRecordCallbackResp;
import cn.caijiajia.collection.common.resp.Page;
import cn.caijiajia.collection.common.resp.RecordInfoDateResp;
import cn.caijiajia.collection.common.resp.yundianmao.UpdateCaseResp;
import cn.caijiajia.collection.service.RecordInfoService;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

/**
 *
 * @author changyong
 * @date 2018/11/12 | 下午5:29
 *
 * @Description
 *  催收和电销录音文件管理
 */
@RestController
@RequestMapping(value = "/record")
@Api(description = "提供录音文件调用的接口")
public class RecordInfoController {

    @Autowired
    private RecordInfoService recordInfoService;

    /**
     *
     * @auther: changyong
     * @date: 2018/8/14 下午5:28
     *
     * @Description:客户综合信息查询
     */
    @ApiOperation(value = "录音文件列表信息", notes = "根据条件查询录音文件列表信息", httpMethod = "POST")
    @RequestMapping(value = "/info", method = RequestMethod.POST)
    public RecordInfoDateResp listRecordInfo(@RequestBody RecordInfoReq recordInfoReq) {
        return recordInfoService.listRecordInfo(recordInfoReq);
    }

    @ApiOperation(value = "下载录音文件", notes = "根据id下载录音文件", httpMethod = "GET")
    @ApiImplicitParam(name = "id", value = "文件ID", required = true, dataType = "LONG")
    @RequestMapping(value = "/info/id", method = RequestMethod.GET)
    public void getRecordInfo(@RequestParam Long id, HttpServletResponse response) throws IOException {
       recordInfoService.getRecordInfo(id, "record_info", response);
    }

    @ApiOperation(value = "下载录音文件", notes = "根据s3地址下载录音文件", httpMethod = "GET")
    @ApiImplicitParam(name = "s3", value = "文件ID", required = true, dataType = "STRING")
    @RequestMapping(value = "/info/s3", method = RequestMethod.GET)
    public void getRecordInfo(@RequestParam String s3, HttpServletResponse response) throws IOException {
        recordInfoService.getRecordInfoByS3(s3, response);
    }

    @ApiOperation(value = "下载录音文件", notes = "根据id下载录音文件", httpMethod = "GET")
    @ApiImplicitParam(name = "id", value = "文件ID", required = true, dataType = "LONG")
    @RequestMapping(value = "/info/{id}", method = RequestMethod.GET)
    public void getRecordInfoById(@PathVariable Long id, HttpServletResponse response) throws IOException {
        recordInfoService.getRecordInfo(id, "record_info", response);
    }

    /** 通话记录 */
    @ApiOperation(value = "通话记录列表信息", notes = "根据条件查询通话记录列表信息", httpMethod = "POST")
    @RequestMapping(value = "/call/info", method = RequestMethod.POST)
    public Page callRecordInfo(@RequestBody RecordInfoReq recordInfoReq) {
        return recordInfoService.getCallRecordInfo(recordInfoReq);
    }

    @ApiOperation(value = "下载录音文件", notes = "根据avaya_record的id下载录音文件", httpMethod = "GET")
    @RequestMapping(value = "/call/info/{id}", method = RequestMethod.GET)
    public void getAvayaRecordInfoById(@PathVariable Long id, HttpServletResponse response) throws IOException {
        recordInfoService.getRecordInfo(id, "avaya_record", response);
    }


    @ApiOperation(value = "催记实时回调接口", notes = "催记实时回调接口-供应商回调保存催记", httpMethod = "POST")
    @RequestMapping(value = "/colRecord/callback", method = RequestMethod.POST)
    public ColRecordCallbackResp colRecordCallback(@RequestBody List<ColRecordCallbackReq> callBackList){
        return recordInfoService.colRecordCallback(callBackList);
    }

    @ApiOperation(value = "ai停催", notes = "ai停催接口(目前只提供给ares项目，只有kunli这个供应商可以停催)", httpMethod = "POST")
    @PostMapping(value = "/stopCall")
    public String stopCall(@RequestBody @Valid StopCallReq stopCallReq) {
        // 目前只支持kunli
        if (Objects.equals(stopCallReq.getSourceCode(),"94AI") || stopCallReq.getSourceCode().toLowerCase().startsWith("kunli") ||
        stopCallReq.getSourceCode().startsWith("KL")){
            UpdateCaseResp updateCaseResp = recordInfoService.stopCall(stopCallReq);
            return JSON.toJSONString(updateCaseResp);
        }else {
            UpdateCaseResp updateCaseResp = new UpdateCaseResp();
            updateCaseResp.setSuccess(false);
            updateCaseResp.setMsg("不支持的ai供应商");
            return JSON.toJSONString(updateCaseResp);
        }
    }

    @ApiOperation(value = "ai停催", notes = "ares客户停催同步停催AI", httpMethod = "POST")
    @PostMapping(value = "/stopCallByCaseNumber")
    public String stopCallByCaseNumber(@RequestBody @Valid StopCallReq req) {
        UpdateCaseResp updateCaseResp = recordInfoService.stopCallByCaseNumber(req.getCaseNumber());
        return JSON.toJSONString(updateCaseResp);
    }
}
