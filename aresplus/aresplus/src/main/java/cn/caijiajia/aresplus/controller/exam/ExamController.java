package cn.caijiajia.aresplus.controller.exam;

import cn.caijiajia.aresplus.application.service.exam.ExamService;
import cn.caijiajia.aresplus.dto.req.exam.*;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.exam.*;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 考试
 *
 * @author shijianpeng
 */
@RestController
public class ExamController {
    @Resource
    private ExamService examService;

    /**
     * 添加待考记录
     *
     * @param req req
     * @return CommonResult<ExamCreateResp>
     */
    @ApiOperation(value = "添加待考记录", notes = "添加待考记录")
    @PostMapping("/exam/create")
    public CommonResult<ExamCreateResp> createExam(@Valid @RequestBody ExamCreateReq req) {
        return examService.createExam(req);
    }

    /**
     * 检查并且获取考试
     *
     * @param req req
     * @return CommonResult<ExamCreateResp>
     */
    @ApiOperation(value = "检查并且获取考试", notes = "检查并且获取考试")
    @PostMapping("/exam/checkAndGet")
    public CommonResult<ExamCheckAndGetResp> checkAndGetExam(@Valid @RequestBody ExamCheckAndGetReq req) {
        return examService.checkAndGetExam(req);
    }

    /**
     * 开始考试
     *
     * @param req req
     * @return CommonResult<ExamStartResp>
     */
    @ApiOperation(value = "开始考试", notes = "开始考试")
    @PostMapping("/exam/start")
    public CommonResult<ExamStartResp> startExam(@Valid @RequestBody ExamStartReq req) {
        return examService.startExam(req);
    }

    /**
     * 获取考试试卷
     *
     * @param req req
     * @return CommonResult<ExamInfoResp>
     */
    @ApiOperation(value = "获取考试试卷", notes = "获取考试试卷")
    @PostMapping("/exam/get")
    public CommonResult<ExamInfoResp> getExam(@Valid @RequestBody ExamInfoReq req) {
        return examService.getExam(req);
    }

    /**
     * 提交考试试卷
     *
     * @param req req
     * @return CommonResult<ExamSubmitResp>
     */
    @ApiOperation(value = "提交考试试卷", notes = "提交考试试卷")
    @PostMapping("/exam/submit")
    public CommonResult<ExamSubmitResp> submitExam(@Valid @RequestBody ExamSubmitReq req) {
        return examService.submitExam(req);
    }

}
