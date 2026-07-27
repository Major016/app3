package cn.caijiajia.themis.application.service.asset.impl;

import cn.caijiajia.aresplus.dto.req.outsource.OutSourceCompanyRequest;
import cn.caijiajia.aresplus.dto.resp.outsource.OutSourceCompanyResponse;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.themis.application.service.asset.AssigneeQueryService;
import cn.caijiajia.themis.domain.enums.AssetCaseStatus;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.asset.AssigneeInfoResp;
import cn.caijiajia.themis.infrastructure.themis.dao.AssetBatchInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.AssetCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.CompanyExtraInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetBatchInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.CompanyExtraInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;

/**
 * 订单受让方信息查询服务实现
 */
@Service
@Slf4j
public class AssigneeQueryServiceImpl implements AssigneeQueryService {

    @Resource
    private AssetCaseInfoDAO assetCaseInfoDAO;

    @Resource
    private AssetBatchInfoDAO assetBatchInfoDAO;

    @Resource
    private CompanyExtraInfoDAO companyExtraInfoDAO;

    @Resource
    private AresPlusFeignClient aresPlusFeignClient;

    @Override
    public CommonResp<AssigneeInfoResp> queryAssigneeInfo(String orderNo) {
        log.info("查询订单受让方信息 - 订单号: {}", orderNo);

        // 1. 参数校验
        if (StringUtils.isBlank(orderNo)) {
            log.warn("订单号为空");
            return CommonResp.<AssigneeInfoResp>builder()
                .code(10001)
                .message("订单号不能为空")
                .build();
        }

        try {
            // 2. 查询订单信息
            AssetCaseInfo caseInfo = assetCaseInfoDAO.selectByOrderNo(orderNo);

            // 3. 订单不存在
            if (caseInfo == null) {
                log.info("订单不存在 - 订单号: {}", orderNo);
                return CommonResp.<AssigneeInfoResp>builder()
                    .code(10004)
                    .message("订单不存在")
                    .data(null)
                    .build();
            }

            // 4. 获取资产包批次号
            String batchNo = caseInfo.getBatchNo();

            // 5. 订单未关联资产包
            if (StringUtils.isBlank(batchNo)) {
                log.info("订单未关联资产包 - 订单号: {}", orderNo);
                AssigneeInfoResp resp = AssigneeInfoResp.builder()
                    .orderNo(orderNo)
                    .caseStatus(caseInfo.getCaseStatus())
                    .build();
                return CommonResp.<AssigneeInfoResp>builder()
                    .code(10004)
                    .message("订单未关联资产包")
                    .data(resp)
                    .build();
            }

            // 6. 查询资产包信息x
            AssetBatchInfo batch = assetBatchInfoDAO.selectByBatchNo(batchNo);

            // 7. 资产包不存在（数据异常）
            if (batch == null) {
                log.warn("资产包不存在 - 批次号: {}, 订单号: {}", batchNo, orderNo);
                AssigneeInfoResp resp = AssigneeInfoResp.builder()
                    .orderNo(orderNo)
                    .caseStatus(caseInfo.getCaseStatus())
                    .build();
                return CommonResp.<AssigneeInfoResp>builder()
                    .code(10004)
                    .message("资产包不存在")
                    .data(resp)
                    .build();
            }

            // 8. 判断案件状态是否为已出让
            if (!AssetCaseStatus.SOLD.getCode().equals(caseInfo.getCaseStatus())) {
                log.info("案件状态不是已出让 - 订单号: {}, 案件状态: {}", orderNo, caseInfo.getCaseStatus());
                AssigneeInfoResp resp = AssigneeInfoResp.builder()
                    .orderNo(orderNo)
                    .caseStatus(caseInfo.getCaseStatus())
                    .build();
                return CommonResp.<AssigneeInfoResp>builder()
                    .code(10004)
                    .message("案件状态不是已出让")
                    .data(resp)
                    .build();
            }

            // 10. 查询受让方信息
            String companyCode = batch.getCompanyCode();
            String assigneeName = null;
            String assigneePhone = "";

            if (StringUtils.isNotBlank(companyCode)) {
                // 获取 assigneeName - 从本地 company_extra_info.full_name
                CompanyExtraInfo extraInfo = companyExtraInfoDAO.selectByCompanyCode(companyCode);
                if (extraInfo != null) {
                    assigneeName = extraInfo.getFullName();
                    assigneePhone = extraInfo.getOfficialTel();
                }
            }

            // 12. 组装返回数据
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            AssigneeInfoResp resp = AssigneeInfoResp.builder()
                .orderNo(orderNo)
                .caseStatus(caseInfo.getCaseStatus())
                .assetPackageBatchNo(caseInfo.getBatchNo())
                .assigneeCode(companyCode)
                .assigneeName(assigneeName)
                .transferTime(caseInfo.getSoldTime() != null ?
                    sdf.format(caseInfo.getSoldTime()) : null)
                .assigneePhone(assigneePhone)
                .supportAppRepay(batch.getSupportAppRepay() == null ? null :
                    batch.getSupportAppRepay() == 1 ? true : false)
                .build();

            log.info("查询成功 - 订单号: {}, 资产包: {}, 支持APP还款: {}",
                orderNo, batch.getBatchNo(), resp.getSupportAppRepay());

            return CommonResp.<AssigneeInfoResp>builder()
                .code(0)
                .message("success")
                .data(resp)
                .build();

        } catch (Exception e) {
            log.warn("查询订单受让方信息异常 - 订单号: {}", orderNo, e);
            return CommonResp.<AssigneeInfoResp>builder()
                .code(10003)
                .message("系统异常，请稍后重试")
                .build();
        }
    }
}


