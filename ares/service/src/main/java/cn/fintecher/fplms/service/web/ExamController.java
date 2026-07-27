package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.req.exam.ExamCreateReq;
import cn.caijiajia.aresplus.dto.req.exam.ExamInfoReq;
import cn.caijiajia.aresplus.dto.req.exam.ExamStartReq;
import cn.caijiajia.aresplus.dto.req.exam.ExamSubmitReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.exam.ExamCreateResp;
import cn.caijiajia.aresplus.dto.resp.exam.ExamInfoResp;
import cn.caijiajia.aresplus.dto.resp.exam.ExamStartResp;
import cn.caijiajia.aresplus.dto.resp.exam.ExamSubmitResp;
import cn.caijiajia.aresplus.feignclient.AresUserFeignClient;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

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
    private AresUserFeignClient aresUserFeignClient;

    /**
     * 添加待考记录
     *
     * @param req req
     * @param userModel userModel
     * @return CommonResult<ExamCreateResp>
     */
    @ApiOperation(value = "添加待考记录", notes = "添加待考记录")
    @PostMapping("/api/exam/create")
    public CommonResult<ExamCreateResp> createExam(@Valid @RequestBody ExamCreateReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        // 创建一个BaseUserModel
        BaseUserModel baseUserModel = new BaseUserModel();
        baseUserModel.setUserId(userModel.getUserId());
        baseUserModel.setIsAdmin(userModel.getIsAdmin());
        baseUserModel.setDataAuthDeptIds(userModel.getDataAuthDeptIds());
        baseUserModel.setSelectTenantCode(userModel.getSelectTenantCode());
        baseUserModel.setDeptId(userModel.getDeptId());
        baseUserModel.setDeptAllUserId(userModel.getDeptAllUserId());
        req.setUserModel(baseUserModel);

        return aresUserFeignClient.createExam(req);
    }

    /**
     * 开始考试
     *
     * @param req req
     * @return CommonResult<ExamStartResp>
     */
    @ApiOperation(value = "开始考试", notes = "开始考试")
    @PostMapping("/api/exam/start")
    public CommonResult<ExamStartResp> startExam(@Valid @RequestBody ExamStartReq req) {
        return aresUserFeignClient.startExam(req);
    }

    /**
     * 获取考试试卷
     *
     * @param req req
     * @return CommonResult<ExamInfoResp>
     */
    @ApiOperation(value = "获取考试试卷", notes = "获取考试试卷")
    @PostMapping("/api/exam/get")
    public CommonResult<ExamInfoResp> getExam(@Valid @RequestBody ExamInfoReq req) {
        return aresUserFeignClient.getExam(req);
    }

    /**
     * 提交考试试卷
     *
     * @param req req
     * @return CommonResult<ExamSubmitResp>
     */
    @ApiOperation(value = "提交考试试卷", notes = "提交考试试卷")
    @PostMapping("/api/exam/submit")
    public CommonResult<ExamSubmitResp> submitExam(@Valid @RequestBody ExamSubmitReq req) {
        return aresUserFeignClient.submitExam(req);
    }

}
