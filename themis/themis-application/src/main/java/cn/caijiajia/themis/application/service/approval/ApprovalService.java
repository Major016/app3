package cn.caijiajia.themis.application.service.approval;

import cn.caijiajia.aresplus.domain.bo.file.FileInfo;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.approval.*;
import cn.caijiajia.aresplus.dto.resp.approval.*;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.converter.approval.ApprovalConverter;
import cn.caijiajia.themis.application.service.system.context.IpContext;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.req.approval.ApprovalMyRecordReq;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.approval.ApprovalMyRecordResp;
import cn.caijiajia.themis.infrastructure.config.Configs;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 审批
 *
 * @author shijianpeng
 */
@Service
public class ApprovalService {
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;
    @Resource
    private ApprovalConverter approvalConverter;
    @Resource
    private Configs configs;

    /**
     * 我的申请
     *
     * @param req req
     * @return PageResp<ApprovalMyRecordResp>
     */
    public PageResp<ApprovalMyRecordResp> getMyApprovalRecord(ApprovalMyRecordReq req) {
        // 组装请求
        cn.caijiajia.aresplus.dto.req.approval.ApprovalMyRecordReq approvalMyRecordReq = approvalConverter.req2Req(req);
        // 当前操作人
        SysUserBO sysUserBO = UserContext.get();
        approvalMyRecordReq.setUserId(sysUserBO.getUserId());
        // 过滤
        List<String> applyCategories = configs.getApplyCategories();
        if (CollectionUtils.isNotEmpty(applyCategories)) {
            approvalMyRecordReq.setApplyCategory(applyCategories);
        }
        // 查询数据
        PageResponse<cn.caijiajia.aresplus.dto.resp.approval.ApprovalMyRecordResp> pageResponse = aresPlusFeignClient.getMyApprovalRecord(approvalMyRecordReq);
        if (pageResponse == null) {
            return PageResp.empty();
        }
        // 转换
        List<cn.caijiajia.aresplus.dto.resp.approval.ApprovalMyRecordResp> approvalMyRecordRespList = pageResponse.getContent();
        if (CollectionUtils.isEmpty(approvalMyRecordRespList)) {
            return PageResp.empty();
        }
        // 转换
        List<ApprovalMyRecordResp> respList = approvalConverter.resp2Resp(approvalMyRecordRespList);
        return PageResp.of(pageResponse.getTotalElements(), pageResponse.getTotalPages(), respList);
    }

    /**
     * 审批详情-鉴权
     *
     * @param applyNo applyNo
     * @return ApprovalDetailResp
     */
    public ApprovalDetailResp getAndCheckApprovalAuth(String applyNo) {
        // 校验权限
        ApprovalDetailResp resp = this.getApproval(applyNo);
        if (resp == null) {
            return null;
        }
        // 校验权限
        SysUserBO sysUserBO = UserContext.get();
        Long userId = sysUserBO.getUserId();
        if (!userId.equals(resp.getApplyUserId())) {
            // 越权
            throw new CjjClientException(ResponseCode.AUTH_ERROR.getCode(), ResponseCode.AUTH_ERROR.getMsg());
        }
        return resp;
    }

    /**
     * 审批详情
     *
     * @param applyNo applyNo
     * @return ApprovalDetailResp
     */
    public ApprovalDetailResp getApproval(String applyNo) {
        return aresPlusFeignClient.getApproval(applyNo);
    }

    /**
     * 获取审批敏感数据
     *
     * @param applyNo applyNo
     * @return ApprovalSensitiveDetailResp
     */
    public ApprovalSensitiveDetailResp getApprovalSensitiveData(String applyNo) {
        // 校验权限
        this.getAndCheckApprovalAuth(applyNo);
        // 登陆用户
        SysUserBO sysUserBO = UserContext.get();
        Long userId = sysUserBO.getUserId();
        // 组装请求
        ApprovalSensitiveDetailReq req = new ApprovalSensitiveDetailReq();
        req.setUserId(userId);
        req.setApplyNo(applyNo);
        req.setIp(IpContext.get());
        // 查询数据
        return aresPlusFeignClient.getApprovalSensitiveData(req);
    }

    /**
     * 获取审批文件
     *
     * @param applyNo  applyNo
     * @param fileIdEn fileIdEn
     * @return FileInfo
     */
    public FileInfo getApprovalFile(String applyNo, String fileIdEn) {
        // 校验权限
        this.getAndCheckApprovalAuth(applyNo);
        // 登陆用户
        SysUserBO sysUserBO = UserContext.get();
        Long userId = sysUserBO.getUserId();
        // 组装请求
        ApprovalFileReq req = new ApprovalFileReq();
        req.setUserId(userId);
        req.setApplyNo(applyNo);
        req.setIp(IpContext.get());
        req.setFileIdEn(fileIdEn);
        // 查询数据
        ApprovalFileResp approvalFileResp = aresPlusFeignClient.getApprovalFile(req);
        if (approvalFileResp == null) {
            throw new CjjClientException(ResponseCode.FILE_DOWNLOAD_ERROR.getCode(), ResponseCode.FILE_DOWNLOAD_ERROR.getMsg());
        }
        return approvalFileResp.getFile();
    }

    /**
     * 创建并且自动审批
     *
     * @param req req
     * @return ApprovalResultResp
     */
    public ApprovalResultResp createAndAutoApproval(ApprovalCreateReq req) {
        return aresPlusFeignClient.createAndAutoApproval(req);
    }

    /**
     * 更新审批
     *
     * @param req req
     * @return ApprovalResultResp
     */
    public ApprovalUpdateResp updateApprove(ApprovalUpdateReq req) {
        return aresPlusFeignClient.updateApproval(req);
    }

    /**
     * 系统审批拒绝
     *
     * @param req req
     */
    public void rejectApproval(ApprovalRejectReq req) {
        aresPlusFeignClient.rejectApproval(req);
    }
}
