package cn.caijiajia.themis.controller.report;

import cn.caijiajia.themis.application.service.system.ReportService;
import cn.caijiajia.themis.dto.req.system.ReportReq;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.system.ReportResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 报表相关接口
 *
 * @author shijianpeng
 */
@Api(value = "报表相关接口")
@Slf4j
@RestController
@RequestMapping("/report")
public class ReportController {
    @Resource
    private ReportService reportService;

    /**
     * Gets guanbi reports.
     *
     * @param req the req
     * @return the guanbi reports
     */
    @ApiOperation(value = "观远报表", notes = "观远报表")
    @GetMapping("/guanbi/get")
    public CommonResp<ReportResp> getGuanbiReports(ReportReq req) {
        return CommonResp.ok(reportService.getGuanbiReports(req));
    }

}
