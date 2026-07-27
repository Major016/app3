package cn.caijiajia.aresplus.controller.approval;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.approval.Approval;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.approval.*;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.approval.*;
import cn.caijiajia.framework.exceptions.CjjException;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 审批
 *
 * @author shijianpeng
 */
@Slf4j
@RestController
@RequestMapping("/approval")
public class ApprovalController {
    @Resource
    private Approval approval;

    /**
     * 审批文件上传
     *
     * @param req req
     * @return ApprovalUploadFileResp
     */
    @ApiOperation("审批文件上传")
    @PostMapping("/file/upload")
    public ApprovalUploadFileResp uploadFile(@Valid @RequestBody ApprovalUploadFileReq req) {
        return approval.uploadFile(req);
    }

    /**
     * 创建审批
     *
     * @param req req
     * @return ApprovalCreateResp
     */
    @ApiOperation("创建审批")
    @PostMapping("/create")
    public ApprovalCreateResp createApproval(@Valid @RequestBody ApprovalCreateReq req) {
        return approval.createApproval(req);
    }

    /**
     * 创建并且自动审批
     *
     * @param req req
     * @return ApprovalResultResp
     */
    @ApiOperation("创建并且自动审批")
    @PostMapping("/auto/create/approve")
    public ApprovalResultResp createAndAutoApproval(@Valid @RequestBody ApprovalCreateReq req) {
        return approval.createAndAutoApproval(req);
    }

    /**
     * 更新审批
     *
     * @param req req
     * @return ApprovalUpdateResp
     */
    @ApiOperation("更新审批")
    @PostMapping("/update")
    public ApprovalUpdateResp updateApproval(@Valid @RequestBody ApprovalUpdateReq req) {
        return approval.updateApproval(req);
    }

    /**
     * 获取审批申请
     *
     * @param applyNo 审批号
     * @return ApprovalDetailResp
     */
    @ApiOperation("获取审批申请")
    @GetMapping("/detail")
    public ApprovalDetailResp getApproval(@RequestParam("applyNo") String applyNo) {
        return approval.getApproval(applyNo);
    }

    /**
     * 获取审批敏感数据
     *
     * @param req req
     * @return ApprovalSensitiveDetailResp
     */
    @ApiOperation("获取审批敏感数据")
    @PostMapping("/sensitive/data/get")
    public ApprovalSensitiveDetailResp getApprovalSensitiveData(@RequestBody @Valid ApprovalSensitiveDetailReq req) {
        return approval.getApprovalSensitiveData(req);
    }

    /**
     * 获取审批文件
     *
     * @param req ApprovalFileReq
     * @return ApprovalFileResp
     */
    @ApiOperation("获取审批文件")
    @PostMapping("/file/get")
    public ApprovalFileResp getApprovalFile(@RequestBody @Valid ApprovalFileReq req) {
        return approval.getApprovalFile(req);
    }

    /**
     * 审批
     *
     * @param req       req
     * @param userModel userModel
     * @return ApprovalResultResp
     */
    @ApiOperation("审批")
    @PostMapping("/approve")
    public ApprovalResultResp approve(@Valid @RequestBody ApprovalReq req,
                                      @ApiIgnore @CurrentOperator UserModel userModel) {
        return approval.approve(req, userModel);
    }

    /**
     * 尝试自动审批
     *
     * @param req req
     * @return ApprovalResultResp
     */
    @ApiOperation("尝试自动审批")
    @PostMapping("/approve/auto")
    public ApprovalResultResp tryAutoApprove(@Valid @RequestBody ApprovalAutoReq req) {
        return approval.tryAutoApprove(req);
    }

    /**
     * 系统审批动作
     *
     * @param req req
     * @return CommonResult<ApprovalResultResp>
     */
    @ApiOperation(value = "系统审批动作", notes = "系统审批动作", httpMethod = "POST")
    @PostMapping(value = "/approve/auto/action")
    public CommonResult<ApprovalResultResp> tryAutoApproveAction(@RequestBody ApproveActionReq req) {
        try {
            return CommonResultUtil.success(approval.tryAutoApproveAction(req));
        } catch (CjjException e) {
            return CommonResultUtil.fail(e.getCode(), e.getMessage());
        } catch (Exception e) {
            return CommonResultUtil.fail(ErrorResponseConstant.COMMON_CODE, e.getMessage());
        }
    }

    /**
     * 系统审批拒绝
     *
     * @param req req
     * @return CommonResult
     */
    @ApiOperation("系统审批拒绝")
    @PostMapping("/reject")
    public CommonResult<?> rejectApproval(@Valid @RequestBody ApprovalRejectReq req) {
        approval.rejectApproval(req);
        return CommonResultUtil.success();
    }

    /**
     * 系统审批过期
     *
     * @param req req
     * @return CommonResult
     */
    @ApiOperation("系统审批过期")
    @PostMapping("/overdue")
    public CommonResult<?> overdueApproval(@Valid @RequestBody ApprovalOverdueReq req) {
        approval.overdueApproval(req.getApplyNo());
        return CommonResultUtil.success();
    }

    /**
     * 我的申请
     *
     * @param req req
     * @return PageResponse<ApprovalMyRecordResp>
     */
    @ApiOperation(value = "我的申请", notes = "我的申请")
    @PostMapping(value = "/my/record")
    public PageResponse<ApprovalMyRecordResp> getMyApprovalRecord(@RequestBody ApprovalMyRecordReq req) {
        return approval.getMyApprovalRecord(req);
    }
}
