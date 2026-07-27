package cn.caijiajia.themis.application.service.law;

import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.converter.law.RepaymentRecordConverter;
import cn.caijiajia.themis.application.manager.system.OperationLogManger;
import cn.caijiajia.themis.application.manager.system.SysRoleDataAuthManger;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.utils.EasyExcelUtil;
import cn.caijiajia.themis.application.utils.OldDateUtil;
import cn.caijiajia.themis.application.utils.StringConvertUtil;
import cn.caijiajia.themis.domain.config.ThemisCaseConfig;
import cn.caijiajia.themis.domain.enums.LogOperation;
import cn.caijiajia.themis.domain.enums.RepaymentRecordStatusEnum;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.domain.law.ConsultRepaymentExportBO;
import cn.caijiajia.themis.domain.law.RepaymentRecordExportBO;
import cn.caijiajia.themis.dto.req.law.RepaymentRecordCheckReq;
import cn.caijiajia.themis.dto.req.law.RepaymentRecordEditReq;
import cn.caijiajia.themis.dto.req.law.RepaymentRecordPageReq;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.law.RepaymentRecordPageResp;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.RepaymentRecordDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.ConsultRepayment;
import cn.caijiajia.themis.infrastructure.themis.pojo.RepaymentRecord;
import cn.caijiajia.themis.infrastructure.themis.pojo.RepaymentRecordExample;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * The type Repayment record service.
 *
 * @author andone1024
 */
@Slf4j
@Service
public class RepaymentRecordService {
    @Resource
    private RepaymentRecordDAO repaymentRecordDAO;
    @Resource
    private RepaymentRecordConverter repaymentRecordConverter;
    @Resource
    private SysRoleDataAuthManger userRoleDataAuthManger;
    @Resource
    private OperationLogManger operationLogManger;
    @Resource
    private Configs configs;

    /**
     * List page resp.
     *
     * @param req the req
     * @return the page resp
     */
    public PageResp<RepaymentRecordPageResp> list(RepaymentRecordPageReq req) {
        RepaymentRecordExample example = this.buildQueryExample(req);
        // 排序
        example.setOrderByClause("created_at desc");
        Page<ConsultRepayment> page = PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<RepaymentRecord> repaymentRecords = repaymentRecordDAO.selectByExample(example);
        if (CollectionUtils.isEmpty(repaymentRecords)) {
            return PageResp.empty();
        }
        List<RepaymentRecordPageResp> pageDate = repaymentRecords.stream().map(repaymentRecordConverter::toRepaymentRecordPageResp).collect(Collectors.toList());
        return PageResp.of(page.getTotal(), page.getPages(), pageDate);

    }

    private RepaymentRecordExample buildQueryExample(RepaymentRecordPageReq req) {
        RepaymentRecordExample example = new RepaymentRecordExample();
        RepaymentRecordExample.Criteria criteria = example.createCriteria();
        if (StringUtils.isNotBlank(req.getRepayNo())) {
            criteria.andRepayNoEqualTo(req.getRepayNo());
        }
        if (StringUtils.isNotBlank(req.getBatchNo())) {
            criteria.andBatchNoEqualTo(req.getBatchNo());
        }
        if (StringUtils.isNotBlank(req.getOrderNo())) {
            criteria.andOrderNoEqualTo(req.getOrderNo());
        }
        if (StringUtils.isNotBlank(req.getUid())) {
            criteria.andUidEqualTo(req.getUid());
        }

        if (Objects.nonNull(req.getRepayDateBegin())) {
            criteria.andRepayDateGreaterThanOrEqualTo(req.getRepayDateBegin());
        }
        if (Objects.nonNull(req.getRepayDateEnd())) {
            criteria.andRepayDateLessThanOrEqualTo(req.getRepayDateEnd());
        }

        if (Objects.nonNull(req.getCreatedAtBegin())) {
            criteria.andCreatedAtGreaterThanOrEqualTo(req.getCreatedAtBegin());
        }
        if (Objects.nonNull(req.getCreatedAtEnd())) {
            criteria.andCreatedAtLessThanOrEqualTo(req.getCreatedAtEnd());
        }

        if (StringUtils.isNotBlank(req.getStatus())) {
            criteria.andStatusEqualTo(req.getStatus());
        }
        if (StringUtils.isNotBlank(req.getCompanyShortName())) {
            criteria.andCompanyShortNameLike(StringConvertUtil.escapeAllLike_(req.getCompanyShortName()));
        }
        //数据权限
        if (userRoleDataAuthManger.isDataAuthSelf()) {
            criteria.andCreatedByEqualTo(UserContext.get().getRealName());
        }
        if (userRoleDataAuthManger.isDataAuthDepartment()) {
            List<String> dataAuthCompanyCode = UserContext.get().getDataAuthCompanyCode();
            criteria.andCompanyCodeIn(dataAuthCompanyCode);
        }
        criteria.andDeleteFlagEqualTo(CommonFlag.NO.getCode());
        return example;
    }

    /**
     * Check.
     *
     * @param req the req
     */
    public void check(RepaymentRecordCheckReq req) {
        verifyParameters(req);
        updateCheckStatus(req.getRepayNos(),req.getStatus());
    }

    private void verifyParameters(RepaymentRecordCheckReq req) {
        List<String> distinctRepayNos = req.getRepayNos().stream().distinct().collect(Collectors.toList());
        //校验提交的流水条数
        if(distinctRepayNos.size() != req.getRepaymentRecords()){
            throw new CjjClientException(ResponseCode.REPAYMENT_RECORDS_NOT_EQUAL_PREPAYMENTS.getCode(), ResponseCode.REPAYMENT_RECORDS_NOT_EQUAL_PREPAYMENTS.getMsg());
        }
        RepaymentRecordExample example = new RepaymentRecordExample();
        RepaymentRecordExample.Criteria criteria = example.createCriteria();
        criteria.andRepayNoIn(distinctRepayNos);
        criteria.andStatusEqualTo(RepaymentRecordStatusEnum.TO_BE_VERIFIED.getCode());
        criteria.andDeleteFlagEqualTo(CommonFlag.NO.getCode());
        List<RepaymentRecord> repaymentRecords = repaymentRecordDAO.selectByExample(example);
        log.info("repaymentRecords:{}", JSON.toJSONString(repaymentRecords));
        //校验提交的流水条数与查询的流水条数
        if(repaymentRecords.size() != req.getRepaymentRecords()){
            throw new CjjClientException(ResponseCode.REPAYMENT_RECORDS_NOT_EQUAL_PREPAYMENTS.getCode(), ResponseCode.REPAYMENT_RECORDS_NOT_EQUAL_PREPAYMENTS.getMsg());
        }
        //校验批次数
        List<String> batchNos = repaymentRecords.stream().map(RepaymentRecord::getBatchNo).distinct().collect(Collectors.toList());
        if(batchNos.size() != req.getBatchTotalNum()){
            throw new CjjClientException(ResponseCode.BATCH_TOTAL_NUM_INCORRECT.getCode(), ResponseCode.BATCH_TOTAL_NUM_INCORRECT.getMsg());
        }
        //校验案件数
        List<String> orderNos = repaymentRecords.stream().map(RepaymentRecord::getOrderNo).distinct().collect(Collectors.toList());
        if(orderNos.size() != req.getCaseTotalNum()){
            throw new CjjClientException(ResponseCode.CASE_TOTAL_NUM_INCORRECT.getCode(), ResponseCode.CASE_TOTAL_NUM_INCORRECT.getMsg());
        }
        //校验客户总数
        List<String> uIds = repaymentRecords.stream().map(RepaymentRecord::getUid).distinct().collect(Collectors.toList());
        if(uIds.size() != req.getCustomerTotalNum()){
            throw new CjjClientException(ResponseCode.CASE_UID_TOTAL_NUM_INCORRECT.getCode(), ResponseCode.CASE_UID_TOTAL_NUM_INCORRECT.getMsg());
        }
        //校验还款总额
        BigDecimal caseTotalAmt =  repaymentRecords.stream().map(RepaymentRecord::getRepayAmt).reduce(BigDecimal.ZERO, BigDecimal::add);
        if(caseTotalAmt.compareTo(req.getRepayTotalAmt()) != 0){
            throw new CjjClientException(ResponseCode.REPAY_TOTAL_AMT_INCORRECT.getCode(), ResponseCode.REPAY_TOTAL_AMT_INCORRECT.getMsg());
        }
    }

    private void updateCheckStatus(List<String> repayNos, String status) {
        RepaymentRecordExample example = new RepaymentRecordExample();
        RepaymentRecordExample.Criteria criteria = example.createCriteria();
        criteria.andRepayNoIn(repayNos);
        RepaymentRecord repaymentRecord = new RepaymentRecord();
        repaymentRecord.setUpdatedBy(UserContext.get().getRealName());
        repaymentRecord.setStatus(status);
        repaymentRecordDAO.updateByExampleSelective(repaymentRecord,example);
    }


    /**
     * Edit.
     *
     * @param req the req
     */
    public void edit(RepaymentRecordEditReq req) {
        RepaymentRecord  repaymentRecord = repaymentRecordDAO.selectRepayNo(req.getRepayNo());
        if (Objects.isNull(repaymentRecord) || !RepaymentRecordStatusEnum.VERIFIED_FAIL.getCode().equals(repaymentRecord.getStatus())) {
            throw new CjjClientException(ResponseCode.CHECK_STATUS_INCORRECT.getCode(), ResponseCode.CHECK_STATUS_INCORRECT.getMsg());
        }

        RepaymentRecord updateRecord = new RepaymentRecord();
        updateRecord.setId(repaymentRecord.getId());
        updateRecord.setRepayDate(req.getRepayDate());
        updateRecord.setRepayAmt(req.getRepayAmt());
        updateRecord.setGovernmentFee(req.getGovernmentFee());
        updateRecord.setPaidOffFlag(req.getPaidOffFlag());
        updateRecord.setStatus(RepaymentRecordStatusEnum.TO_BE_VERIFIED.getCode());
        updateRecord.setUpdatedBy(UserContext.get().getRealName());
        repaymentRecordDAO.updateByPrimaryKeySelective(updateRecord);

    }

    /**
     * Delete by repay no.
     *
     * @param repayNo the repay no
     */
    public void deleteByRepayNo(String repayNo) {
        RepaymentRecord  repaymentRecord = repaymentRecordDAO.selectRepayNo(repayNo);
        if (Objects.isNull(repaymentRecord) || !RepaymentRecordStatusEnum.VERIFIED_FAIL.getCode().equals(repaymentRecord.getStatus())) {
            throw new CjjClientException(ResponseCode.CHECK_STATUS_INCORRECT.getCode(), ResponseCode.CHECK_STATUS_INCORRECT.getMsg());
        }
        RepaymentRecord updateRecord = new RepaymentRecord();
        updateRecord.setId(repaymentRecord.getId());
        updateRecord.setDeleteFlag(CommonFlag.YES.getCode());
        updateRecord.setUpdatedBy(UserContext.get().getRealName());
        repaymentRecordDAO.updateByPrimaryKeySelective(updateRecord);
    }

    /**
     * 还款流水-导出
     *
     * @param response response
     * @param req      req
     */
    public void exportCsv(HttpServletResponse response, RepaymentRecordPageReq req) {
        // 添加导出操作日志
        operationLogManger.addOperationLog(LogOperation.REPAYMENT_EXPORT);
        // 设置导出上限
        ThemisCaseConfig themisCaseConfig = configs.getThemisCaseConfig();
        req.setPageSize(themisCaseConfig.getExportLimit());
        req.setPageNum(1);
        // 查询
        RepaymentRecordExample repaymentRecordExample = this.buildQueryExample(req);
        // 排序
        repaymentRecordExample.setOrderByClause("order_no,created_at asc");
        // 查询所有数据
        List<RepaymentRecord> repaymentRecordList;
        try (Page<RepaymentRecord> ignored = PageHelper.startPage(req.getPageNum(), req.getPageSize())) {
            repaymentRecordList = repaymentRecordDAO.selectByExample(repaymentRecordExample);
        }
        // 文件名构建
        String fileName = "法诉-还款流水-导出-" +
                OldDateUtil.format(new Date(), OldDateUtil.YMDHMS) + "-" +
                RandomStringUtils.randomNumeric(4) +
                ExcelTypeEnum.CSV.getValue();
        if (CollectionUtils.isEmpty(repaymentRecordList)) {
            // 导出
            EasyExcelUtil.exportCsv(response, fileName, ConsultRepaymentExportBO.class, new ArrayList<>());
            return;
        }
        // 转换
        List<RepaymentRecordExportBO> repaymentRecordExportBOList = repaymentRecordConverter.repaymentRecord2RepaymentRecordExportBo(repaymentRecordList);
        // 导出
        EasyExcelUtil.exportCsv(response, fileName, RepaymentRecordExportBO.class, repaymentRecordExportBOList);
    }

}
