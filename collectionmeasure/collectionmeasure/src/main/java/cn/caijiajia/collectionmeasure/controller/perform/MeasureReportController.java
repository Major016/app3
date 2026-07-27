package cn.caijiajia.collectionmeasure.controller.perform;

import cn.caijiajia.collectionmeasure.application.service.perform.MeasureReportService;
import cn.caijiajia.collectionmeasure.application.utils.DownloadUtil;
import cn.caijiajia.collectionmeasure.application.utils.EasyExcelUtil;
import cn.caijiajia.collectionmeasure.application.utils.easyExcel.CellStyleModel;
import cn.caijiajia.collectionmeasure.dto.req.MeasureReportAddOrUpdateReq;
import cn.caijiajia.collectionmeasure.dto.req.MeasureReportPageReq;
import cn.caijiajia.collectionmeasure.dto.req.MeasureReportSendReq;
import cn.caijiajia.collectionmeasure.dto.resp.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 绩效详单
 * @author qiumingli
 */
@RestController
@Api(value = "绩效详单管理")
@RequestMapping("/report")
public class MeasureReportController {
    @Resource
    private MeasureReportService measureReportService;

    @ApiOperation("绩效详单新增")
    @PostMapping("/add")
    public CommonResult add(@RequestBody@Valid MeasureReportAddOrUpdateReq req){
        measureReportService.add(req);
        return CommonResult.ok();
    }

    @ApiOperation("绩效详单修改")
    @PostMapping("/update")
    public CommonResult update(@RequestBody@Valid MeasureReportAddOrUpdateReq req){
        measureReportService.update(req);
        return CommonResult.ok();
    }

    @ApiOperation("绩效详单详情")
    @GetMapping("/detail")
    public CommonResult detail(@RequestParam(name = "id") Long id){
        MeasureReportResp res = measureReportService.detail(id);
        return CommonResult.ok(res);
    }

    @ApiOperation("绩效详单类列表")
    @PostMapping("/list")
    public CommonResult list(@RequestBody@Valid MeasureReportPageReq req){
        PageResponse<MeasureReportPageResp> res = measureReportService.list(req);
        return CommonResult.ok(res);
    }

    @ApiOperation("绩效详单删除")
    @GetMapping("/delete")
    public CommonResult delete(@RequestParam(name = "id") Long id){
        measureReportService.delete(id);
        return CommonResult.ok();
    }

    @ApiOperation("绩效详单发送")
    @PostMapping("/send")
    public CommonResult send(@Valid @RequestBody MeasureReportSendReq req){
        measureReportService.send(req);
        return CommonResult.ok();
    }

    @ApiOperation("绩效详单执行")
    @GetMapping("/run")
    public CommonResult run(@RequestParam(name = "reportId") Long id){
        MeasureTaskRunResp resp = measureReportService.run(id);
        return CommonResult.ok(resp);
    }

    @ApiOperation("根据绩效id获取task的状态")
    @GetMapping("/latest/get")
    public CommonResult statusByReportId(@RequestParam(name = "id") Long id){
        MeasureReportStatusResp resp = measureReportService.statusByReportId(id);
        return CommonResult.ok(resp);
    }

    @ApiOperation("详单任务状态")
    @GetMapping("/status")
    public CommonResult status(@RequestParam(name = "taskId") String taskId){
        MeasureReportStatusResp resp = measureReportService.status(taskId);
        return CommonResult.ok(resp);
    }

    @ApiOperation(" 详单导出")
    @GetMapping("/detail/download")
    public void download(@RequestParam(name = "taskId") String taskId, HttpServletResponse response){
        MeasureReportDownloadResp resp ;
        List<CellStyleModel> cellStyleList;
        try{
            resp = measureReportService.download(taskId);
            cellStyleList = measureReportService.buildCsvHeadStyle(resp.getHead());
        } catch (Exception e) {
            DownloadUtil.downloadStringAsTxt(response, "error", e.getMessage());
            return;
        }

        EasyExcelUtil.downloadXlsxByStyle(response, resp.getFileName(), resp.getHead(), resp.getData(), cellStyleList);
    }

}
