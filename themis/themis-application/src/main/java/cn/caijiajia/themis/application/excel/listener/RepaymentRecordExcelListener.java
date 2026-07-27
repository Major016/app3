package cn.caijiajia.themis.application.excel.listener;

import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.excel.ExcelFieldValidTool;
import cn.caijiajia.themis.application.excel.model.RepaymentStatementExcelData;
import cn.caijiajia.themis.application.manager.law.LawBatchAuthManager;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.domain.enums.RepaymentRecordStatusEnum;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.LawCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.RepaymentRecordDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.RepaymentRecord;
import cn.hutool.core.date.DateUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * The type Repayment record excel listener.
 *
 * @author liuxiang2640
 * @date 2023 /11/8 description: 还款流水导入
 */
@Slf4j
public class RepaymentRecordExcelListener extends ExcelAbstractListener<RepaymentStatementExcelData> {

    private LawBatchAuthManager lawBatchAuthManager;
    private LawCaseInfoDAO lawCaseInfoDAO;
    private RepaymentRecordDAO repaymentRecordDAO;
    private Configs configs;

    /**
     * Instantiates a new Repayment record excel listener.
     *
     * @param lawBatchAuthManager the law batch auth manager
     * @param lawCaseInfoDAO      the law case info dao
     * @param repaymentRecordDAO  the repayment record dao
     * @param configs             the configs
     */
    public RepaymentRecordExcelListener(LawBatchAuthManager lawBatchAuthManager, LawCaseInfoDAO lawCaseInfoDAO, RepaymentRecordDAO repaymentRecordDAO, Configs configs) {
        this.lawBatchAuthManager = lawBatchAuthManager;
        this.lawCaseInfoDAO = lawCaseInfoDAO;
        this.repaymentRecordDAO = repaymentRecordDAO;
        this.configs = configs;
    }

    /**
     * The Data containers.
     */
    List<RepaymentRecord> dataContainers = new ArrayList<>();

    @Override
    List<String> getHeaderDefinition() {
        return Arrays.asList("订单号", "还款日期", "还款总额", "官费金额", "是否结清");
    }

    @Override
    List getDataContainers() {
        return dataContainers;
    }

    @Override
    public void invoke(RepaymentStatementExcelData repaymentStatementExcelData, AnalysisContext analysisContext) {
        log.info("repaymentStatementExcelData:{}", JSON.toJSONString(repaymentStatementExcelData));
        try{
            //校验数据完整性
            ExcelFieldValidTool.valid(repaymentStatementExcelData);
            if(!"是".equals(repaymentStatementExcelData.getPaidOffFlag()) && !"否".equals(repaymentStatementExcelData.getPaidOffFlag())){
                throw new CjjClientException(ResponseCode.EXCEL_DATA_ILLEGAL.getCode(),  "是否结清，只能填是或者否");
            }
            //校验数据合法性后转换至pojo
            RepaymentRecord record = convertPojoAfterDataAuthCheck(repaymentStatementExcelData);
            dataContainers.add(record);
            checkDataCountLimit(dataContainers, configs.getExcelDataCountLimit());
        } catch (Exception e){
            log.error("RepaymentRecordExcelListener",e);
            clearData();
            throw new CjjClientException(ResponseCode.EXCEL_DATA_ILLEGAL.getCode(), "【第" + (analysisContext.readRowHolder().getRowIndex() + 1) + "行】，" + e.getMessage());
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        List<List<RepaymentRecord>> repaymentPartitionList = Lists.partition(dataContainers, 50);
        repaymentPartitionList.forEach(repaymentPartition -> repaymentRecordDAO.batchInsertSelective(repaymentPartition));
        clearData();
    }

    private RepaymentRecord convertPojoAfterDataAuthCheck(RepaymentStatementExcelData excelData) {
        LawCaseInfo lawCaseInfo = lawCaseInfoDAO.selectByOrderNo(excelData.getOrderNo());
        if (lawCaseInfo == null) {
            throw new CjjClientException(ResponseCode.CASE_NOT_EXISTS.getCode(), ResponseCode.CASE_NOT_EXISTS.getMsg());
        }
        lawBatchAuthManager.checkBatchAuth(lawCaseInfo.getCompanyCode());
        RepaymentRecord repaymentRecord = new RepaymentRecord();
        //HK+毫秒时间戳+3位0~9随机数
        String repayNo = "HK" + System.currentTimeMillis() + String.format("%03d", new Random().nextInt(1000));
        repaymentRecord.setRepayNo(repayNo);
        repaymentRecord.setBatchNo(lawCaseInfo.getBatchNo());
        repaymentRecord.setCompanyCode(lawCaseInfo.getCompanyCode());
        repaymentRecord.setCompanyShortName(lawCaseInfo.getCompanyShortName());
        repaymentRecord.setOrderNo(excelData.getOrderNo());
        repaymentRecord.setUid(lawCaseInfo.getUid());
        repaymentRecord.setRepayDate(DateUtil.parse(excelData.getRepayDate(), "yyyy-MM-dd"));
        repaymentRecord.setRepayAmt(excelData.getRepayAmt());
        repaymentRecord.setGovernmentFee(excelData.getGovernmentFee());
        repaymentRecord.setPaidOffFlag(CommonFlag.YES.getDesc().equals(excelData.getPaidOffFlag()) ? CommonFlag.YES.getCode() : CommonFlag.NO.getCode());
        repaymentRecord.setStatus(RepaymentRecordStatusEnum.TO_BE_VERIFIED.getCode());
        repaymentRecord.setDeleteFlag(CommonFlag.NO.getCode());
        repaymentRecord.setCreatedBy(UserContext.get().getRealName());
        return repaymentRecord;
    }
}
