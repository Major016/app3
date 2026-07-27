package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.constant.MedConstant;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.enums.ErrorResponseConstant;
import cn.caijiajia.aresjob.enums.MedOssTypeEnum;
import cn.caijiajia.aresjob.enums.TurnType;
import cn.caijiajia.aresjob.listener.MedCaseInfoListener;
import cn.caijiajia.aresjob.listener.MedContactInfoListener;
import cn.caijiajia.aresjob.listener.MedCustInfoListener;
import cn.caijiajia.aresjob.listener.MedOrderInfoListener;
import cn.caijiajia.aresjob.model.MedCaseInfoModel;
import cn.caijiajia.aresjob.model.MedContactInfoModel;
import cn.caijiajia.aresjob.model.MedCustInfoModel;
import cn.caijiajia.aresjob.model.MedOrderInfoModel;
import cn.caijiajia.aresjob.service.MedBatchService;
import cn.caijiajia.aresjob.service.auth.CaseAuthService;
import cn.caijiajia.aresjob.util.DateUtils;
import cn.caijiajia.aresjob.util.SplitIndexUtil;
import cn.caijiajia.aresplus.dto.req.TenantMqUidReq;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectionbase.enums.TurnProperty;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import cn.hutool.core.io.FileUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * The type Med case info import service.
 */
@Service
@Slf4j
public class MedCaseInfoImportService {

    @Autowired
    private MedBatchResultMapper medBatchResultMapper;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private OssService ossService;
    @Autowired
    private PlcTenantCustomerMapper plcTenantCustomerMapper;
    @Autowired
    private SystemBasisFeignClient systemBasisFeignClient;
    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Autowired
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Autowired
    private PlcLoanInfoMapper plcLoanInfoMapper;
    @Autowired
    private PlcPersonalContactMapper plcPersonalContactMapper;
    @Autowired
    private PlcRuleCodeMapper plcRuleCodeMapper;
    @Autowired
    private PlcUserMapper plcUserMapper;
    @Autowired
    private PlcDepartmentMapper plcDepartmentMapper;


    @Autowired
    private CaseAuthService caseAuthService;

    @Autowired
    private MedBatchService medBatchService;

    /**
     * Run job.
     *
     * @param externalData    externalData
     * @param shardingContext shardingContext
     */
    public void runJob(String externalData, ShardingContext shardingContext) {
        Long medBatchId ;
        //加锁取一个信息
        String redisKey = RedisConstant.REDIS_KEY_PREFIX+RedisConstant.MED_CASE_INFO_REDIS;
        boolean isLock =distributedLock.tryLock(redisKey);
        if(!isLock){
            return;
        }
        try{
            // 分片数
            Integer shardingItem = shardingContext.getShardingItem();
            Integer shardingTotal = shardingContext.getShardingTotal();
            // 获取今天开始时间
            Date todayStart = DateUtils.getTimeAtStartOfDay(new Date());
            MedBatchResult medBatchResult = medBatchResultMapper.queryMedInfoBySharding(shardingTotal, shardingItem, todayStart);
            if (medBatchResult == null) {
                return;
            }
            //更新状态
            medBatchResult.setUpdatedAt(new Date());
            medBatchResult.setStatus("RUNNING");
            medBatchResultMapper.updateByPrimaryKey(medBatchResult);
            medBatchId = medBatchResult.getId();
        }finally {
            distributedLock.unlock(redisKey);
        }

        MedBatchResult medBatchResult = medBatchResultMapper.selectByPrimaryKey(medBatchId);
        try{

            //下载文件
            JSONObject fileMap = JSONObject.parseObject(medBatchResult.getFileName());
            String medCaseInfoName = fileMap.getString(MedOssTypeEnum.MED_CASE_INFO.getCode());
            InputStream medCaseInfoIns = ossService.downloadFile(medBatchResult.getFileBucket(),medBatchResult.getFilePath(),medCaseInfoName);
            log.warn("medCaseInfoIns:{}",medCaseInfoIns);
            checkMkdir(MedConstant.TMP_MED_FOLDER);
            File medCaseInfoFile = FileUtil.writeFromStream(medCaseInfoIns,MedConstant.TMP_MED_FOLDER+medCaseInfoName);
            List<MedCaseInfoModel> caseInfoList = EasyExcel.read(medCaseInfoFile, MedCaseInfoModel.class, new MedCaseInfoListener()).sheet().doReadSync();
            if (CollectionUtils.isEmpty(caseInfoList)) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "调解案件为空");
            }
            medCaseInfoFile.delete();

            String medCustInfoName = fileMap.getString(MedOssTypeEnum.MED_CUST_INFO.getCode());
            InputStream medCustInfoIns = ossService.downloadFile(medBatchResult.getFileBucket(),medBatchResult.getFilePath(),medCustInfoName);

            File medCustInfoFile = FileUtil.writeFromStream(medCustInfoIns,MedConstant.TMP_MED_FOLDER+medCustInfoName);
            List<MedCustInfoModel> custInfoList =  EasyExcel.read(medCustInfoFile, MedCustInfoModel.class,new MedCustInfoListener()).sheet().doReadSync();
            medCustInfoFile.delete();
            Map<String,MedCustInfoModel> custMap = custInfoList.stream().collect(Collectors.toMap(MedCustInfoModel::getMedSerial,item->item));

            String medOrderInfoName = fileMap.getString(MedOssTypeEnum.MED_ORDER_INFO.getCode());
            InputStream medOrderInfoIns = ossService.downloadFile(medBatchResult.getFileBucket(),medBatchResult.getFilePath(),medOrderInfoName);

            File medOrderInfoFile = FileUtil.writeFromStream(medOrderInfoIns,MedConstant.TMP_MED_FOLDER+medOrderInfoName);
            List<MedOrderInfoModel> orderInfoList =  EasyExcel.read(medOrderInfoFile, MedOrderInfoModel.class,new MedOrderInfoListener()).sheet().doReadSync();
            medOrderInfoFile.delete();
            Map<String,List<MedOrderInfoModel>> orderMap = orderInfoList.stream().collect(Collectors.groupingBy(MedOrderInfoModel::getMedSerial));
            String medContactInfoName = fileMap.getString(MedOssTypeEnum.MED_CONTACT_INFO.getCode());
            InputStream medContactInfoIns = ossService.downloadFile(medBatchResult.getFileBucket(),medBatchResult.getFilePath(),medContactInfoName);
            File medContactInfoFile = FileUtil.writeFromStream(medContactInfoIns,MedConstant.TMP_MED_FOLDER+medContactInfoName);
            List<MedContactInfoModel> contactInfoList =  EasyExcel.read(medContactInfoFile, MedContactInfoModel.class,new MedContactInfoListener()).sheet().doReadSync();
            Map<String,List<MedContactInfoModel>> contactMap = contactInfoList.stream().collect(Collectors.groupingBy(MedContactInfoModel::getMedSerial));

            PlcRuleCodeExample example = new PlcRuleCodeExample();
            log.info("ruleCode:{}",caseInfoList.get(0).getRuleCode());
            example.createCriteria().andRuleCodeEqualTo(caseInfoList.get(0).getRuleCode());
            PlcRuleCode ruleCode = plcRuleCodeMapper.selectByExample(example).get(0);

            // 处理数据
            //根据主表进行分组
            List<List<MedCaseInfoModel>> spiltCaseInfoList = SplitIndexUtil.groupListByQuantity(caseInfoList,200);
            spiltCaseInfoList.forEach(list->{
                dealData(list,custMap,orderMap,contactMap,ruleCode);
            });

            //水平越权
            PlcTenantCustomerExample tenExample = new PlcTenantCustomerExample();
            tenExample.createCriteria().andBizSerialIn(caseInfoList.stream().map(MedCaseInfoModel::getMedSerial).collect(Collectors.toList()));
            List<PlcTenantCustomer> plcTenantCustomerList = plcTenantCustomerMapper.selectByExample(tenExample);
            PlcCaseInfoRecordExample caseInfoRecordExample = new PlcCaseInfoRecordExample();
            caseInfoRecordExample.createCriteria().andCaseNumberIn(plcTenantCustomerList.stream().map(PlcTenantCustomer::getCaseNumber).collect(Collectors.toList()));
            List<PlcCaseInfoRecord> infoRecords = plcCaseInfoRecordMapper.selectByExample(caseInfoRecordExample);
            if(CollectionUtils.isNotEmpty(infoRecords)){
                caseAuthService.tryInitCaseAuthByCaseInfoRecord(infoRecords);
            }
            medBatchResult.setUpdatedAt(new Date());
            medBatchResult.setStatus("DONE");
            medBatchResultMapper.updateByPrimaryKey(medBatchResult);
        } catch (Exception e) {
            log.error("MedCaseInfoImportJob runJob error", e);
            medBatchResult.setUpdatedAt(new Date());
            medBatchResult.setStatus("FAIL");
            medBatchResultMapper.updateByPrimaryKey(medBatchResult);
        }


        log.info("MedCaseInfoImportJob runJob externalData:{}",externalData);
    }

    /**
     * dealData
     *
     * @param caseInfoList caseInfoList
     * @param custMap      custMap
     * @param orderMap     orderMap
     * @param contactMap   contactMap
     * @param ruleCode     ruleCode
     */
    public void dealData(List<MedCaseInfoModel> caseInfoList,Map<String,MedCustInfoModel> custMap,Map<String,List<MedOrderInfoModel>> orderMap,Map<String,List<MedContactInfoModel>> contactMap,PlcRuleCode ruleCode){
        //根据流水号获取批次号列表
        List<String> batchNoList = caseInfoList.stream().map(MedCaseInfoModel::getMedSerial).collect(Collectors.toList());
        PlcTenantCustomerExample example = new PlcTenantCustomerExample();
        example.createCriteria().andBizSerialIn(batchNoList);
        List<PlcTenantCustomer> plcTenantCustomerList = plcTenantCustomerMapper.selectByExample(example);
        if(batchNoList.size()!=plcTenantCustomerList.size()){
            //生成流水号
            List<String> batchNoList2 = plcTenantCustomerList.stream().map(PlcTenantCustomer::getBizSerial).collect(Collectors.toList());
            caseInfoList.stream().filter(item->!batchNoList2.contains(item.getMedSerial())).forEach(item->{
                TenantMqUidReq tenantMqUidReq = new TenantMqUidReq();
                tenantMqUidReq.setTenantCode(item.getTenantCode());
                tenantMqUidReq.setChannel(item.getChannel());
                tenantMqUidReq.setBizSerial(item.getMedSerial());
                tenantMqUidReq.setChannelCustNo(item.getChannelCustNo());
                systemBasisFeignClient.generateUid(tenantMqUidReq);
            });
            plcTenantCustomerList = plcTenantCustomerMapper.selectByExample(example);
        }
        Map<String,PlcTenantCustomer> map = plcTenantCustomerList.stream().collect(Collectors.toMap(PlcTenantCustomer::getBizSerial,item->item));

        List<PlcCaseInfo> plcCaseInfoBatchInsertList = new ArrayList<>();
        List<PlcCaseInfoExt> plcCaseInfoExtBatchInsertList = new ArrayList<>();
        List<MedCaseInfo> medCaseInfoBatchInsertList = new ArrayList<>();

        List<PlcCaseInfo> plcCaseInfoBatchUpdateList = new ArrayList<>();
        List<PlcCaseInfoRecord> plcCaseInfoRecordBatchInsertList = new ArrayList<>();
        List<PlcCaseTurnRecord> plcCaseTurnRecordBatchInsertList = new ArrayList<>();
        List<PlcCaseInfoRecord> plcCaseInfoRecordBatchUpdateList = new ArrayList<>();
        List<PlcLoanInfo> plcLoanInfoBatchInsertList = new ArrayList<>();
        List<PlcLoanInfo> plcLoanInfoBatchUpdateList = new ArrayList<>();

        List<PlcPersonalContact> plcPersonalContactBatchInsertList = new ArrayList<>();
        List<PlcPersonalContact> plcPersonalContactBatchUpdateList = new ArrayList<>();

        //初始化数据
        caseInfoList.forEach(item->{
            //PlcCaseInfo
            PlcTenantCustomer plcTenantCustomer = map.get(item.getMedSerial());
            PlcCaseInfo plcCaseInfo = plcCaseInfoMapper.findByCaseNumber(plcTenantCustomer.getCaseNumber());
            MedCustInfoModel custInfo = custMap.get(item.getMedSerial());
            if(plcCaseInfo==null){
                plcCaseInfo = new PlcCaseInfo();
                plcCaseInfo.setUid(plcTenantCustomer.getUid());
                plcCaseInfo.setAllocatedStatus("ALLOCATED");
                plcCaseInfo.setBatchNumber(item.getBatchNo());
                plcCaseInfo.setCaseNumber(plcTenantCustomer.getCaseNumber());
//                plcCaseInfo.setTotalLimit(item.getMedMoney());//客户总额度(单位:分)
//                plcCaseInfo.setTotalUnpaidAmount(custInfo.getTotalUnpaidPrincipal());//客户总欠款金额(逾期+未抛(单位:分))
                if(custInfo.getTotalOverdueAmount()!=null){
                    plcCaseInfo.setTotalOverdueAmount(custInfo.getTotalOverdueAmount().divide(new BigDecimal("100"),6, RoundingMode.HALF_UP));
                }
                if(custInfo.getTotalUnpaidPrincipal()!=null){
                    plcCaseInfo.setTotalUnpaidPrincipal(custInfo.getTotalUnpaidPrincipal().divide(new BigDecimal("100"),6, RoundingMode.HALF_UP));
                }
//                plcCaseInfo.setTotalOverduePrincipal(custInfo.getTotalOverdueAmount());//客户总逾期本金(单位:分)
//                plcCaseInfo.setLimitRate();//客户额度使用率
//                plcCaseInfo.setHistoryMaxOverdueAmount(custInfo.getHistoryMaxOverdueAmount());//历史最大逾期金额(单位:分)
//                plcCaseInfo.setHistoryMaxOverduePeriodDays();//历史最大逾期天数
                plcCaseInfo.setDueDate(custInfo.getDueDate());
//                plcCaseInfo.setLastRepaymentTime(custInfo.getLastRepaymentTime);//最近一次交款日
                plcCaseInfo.setOverdueStatus(custInfo.getOverdueStatus());
//                plcCaseInfo.setCollectionAllCount(custInfo.getCollectionAllCount);//近6个月内入催次数
//                plcCaseInfo.setCollectionM2Count(custInfo.getCollectionM2Count);//近6个月内M2以上次数
//                plcCaseInfo.setCurrentScheduleTotalAmount(custInfo.getCurrentScheduleTotalAmount);//当前还款计划总额(单位:分)
                if(custInfo.getOverdueDays()!=null){
                    plcCaseInfo.setOverdueDays(Long.parseLong(custInfo.getOverdueDays()+""));
                }
                plcCaseInfo.setCustomerName(custInfo.getRespondentName());
                plcCaseInfo.setCustomerNation(custInfo.getCustomerNation());
                plcCaseInfo.setEducationDegree(custInfo.getEducationDegree());
                plcCaseInfo.setCustomerCity(custInfo.getCustomerCity());
                plcCaseInfo.setIdCard(custInfo.getRespondentIdCard());
                plcCaseInfo.setRuleCode(item.getRuleCode());
                plcCaseInfo.setRuleName(ruleCode.getRuleName());
                plcCaseInfo.setRuleCategory(ruleCode.getRuleCategory());
                plcCaseInfo.setCollectionStatus("入催");
                plcCaseInfo.setCreatedAt(new Date());
                plcCaseInfo.setUpdatedAt(new Date());
                plcCaseInfo.setEntrustEndDate(item.getMedExpiryDate());
                plcCaseInfo.setNewFlag("新户");
                plcCaseInfo.setOrderType(custInfo.getOrderType());
                plcCaseInfo.setTenantCode(item.getTenantCode());
                plcCaseInfoBatchInsertList.add(plcCaseInfo);
//                plcCaseInfoMapper.insertSelective(plcCaseInfo);
                //插入plc_case_info_ext
                PlcCaseInfoExt plcCaseInfoExt = new PlcCaseInfoExt();
                plcCaseInfoExt.setCaseNumber(plcCaseInfo.getCaseNumber());
                plcCaseInfoExt.setChannelCustNo(item.getChannelCustNo());
                plcCaseInfoExtBatchInsertList.add(plcCaseInfoExt);
//                plcCaseInfoExtMapper.insertSelective(plcCaseInfoExt);
                //插入med_case_info
                MedCaseInfo medCaseInfo = new MedCaseInfo();
                medCaseInfo.setCaseNumber(plcCaseInfo.getCaseNumber());
                medCaseInfo.setChannel(item.getChannel());
                medCaseInfo.setChannelCustNo(item.getChannelCustNo());
                medCaseInfo.setMedNo(item.getMedNo());
                medCaseInfo.setApplyName(item.getApplyName());
                medCaseInfo.setMedOperatorId(item.getMedOperatorId());
                medCaseInfo.setMedOperatorName(item.getMedOperatorName());
                medCaseInfo.setCaseStatus(item.getCaseStatus());
                medCaseInfo.setMedMoney(item.getMedMoney());
                medCaseInfo.setMedAcceptDate(item.getMedAcceptDate());
                medCaseInfo.setMedFilingDate(item.getMedFilingDate());
                medCaseInfo.setMedExpiryDate(item.getMedExpiryDate());
                medCaseInfo.setMedReason(item.getMedReason());
                medCaseInfo.setCreatedAt(new Date());
                medCaseInfo.setUpdatedAt(new Date());
                medCaseInfoBatchInsertList.add(medCaseInfo);
//                medCaseInfoMapper.insertSelective(medCaseInfo);


            }else if(!plcCaseInfo.getBatchNumber().equals(item.getBatchNo())){
                PlcCaseInfo newPlcCaseInfo = new PlcCaseInfo();
                newPlcCaseInfo.setId(plcCaseInfo.getId());
                newPlcCaseInfo.setBatchNumber(item.getBatchNo());
                newPlcCaseInfo.setCustomerName(custInfo.getRespondentName());
                if(custInfo.getOverdueDays()!=null){
                    newPlcCaseInfo.setOverdueDays(Long.parseLong(custInfo.getOverdueDays()+""));
                }
                newPlcCaseInfo.setOverdueStatus(custInfo.getOverdueStatus());
                if(custInfo.getTotalUnpaidPrincipal()!=null){
                    newPlcCaseInfo.setTotalUnpaidPrincipal(custInfo.getTotalUnpaidPrincipal().divide(new BigDecimal("100"),6, RoundingMode.HALF_UP));
                }
                if(custInfo.getTotalOverdueAmount()!=null){
                    newPlcCaseInfo.setTotalOverdueAmount(custInfo.getTotalOverdueAmount().divide(new BigDecimal("100"),6, RoundingMode.HALF_UP));
                }

                newPlcCaseInfo.setOrderType(custInfo.getOrderType());
                newPlcCaseInfo.setCustomerCity(custInfo.getCustomerCity());

                plcCaseInfoBatchUpdateList.add(newPlcCaseInfo);
//                plcCaseInfoMapper.updateByPrimaryKeySelective(newPlcCaseInfo);

            }
            //plcCaseInfoRecord
            PlcUser user = plcUserMapper.selectByPrimaryKey(item.getMedOperatorId());
            PlcCaseInfoRecord record = plcCaseInfoRecordMapper.findByCaseNumber(plcTenantCustomer.getCaseNumber());
            PlcDepartment plcDepartment = plcDepartmentMapper.selectByPrimaryKey(user.getDeptId());
            if(record==null){
                record = new PlcCaseInfoRecord();
                record.setCaseNumber(plcTenantCustomer.getCaseNumber());
                record.setCurrentCollectorId(item.getMedOperatorId());
                record.setCurrentCollectorRealName(user.getRealName());
                record.setCurrentCollectorCode(user.getUserName());
                record.setCurrentDeptId(user.getDeptId());
                record.setDeptCode(plcDepartment.getDeptCode());
                record.setCaseExpireDate(item.getMedExpiryDate());
                record.setDistributeTime(item.getAllotDate());
                record.setRuleCode(item.getRuleCode());
                record.setRuleCategory(ruleCode.getRuleCategory());
                record.setOperatorId(0L);
                record.setOperatorRealName("system");
                record.setCreatedAt(new Date());
                record.setUpdatedAt(new Date());
                record.setDeptName(plcDepartment.getDeptName());
                record.setBatchNo(item.getBatchNo());
                int num = 0;
                if(CollectionUtils.isNotEmpty(orderMap.get(item.getMedSerial()))){
                    num = orderMap.get(item.getMedSerial()).size();
                }
                record.setOrderCount(num);
                record.setTenantCode(item.getTenantCode());
                plcCaseInfoRecordBatchInsertList.add(record);
//                plcCaseInfoRecordMapper.insertSelective(record);
                //插入：plc_case_turn_record
                PlcCaseTurnRecord plcCaseTurnRecord = new PlcCaseTurnRecord();
                plcCaseTurnRecord.setCaseNumber(plcTenantCustomer.getCaseNumber());
                plcCaseTurnRecord.setCaseTurnTime(new Date());
                plcCaseTurnRecord.setCurrentCollectorId(item.getMedOperatorId());
                plcCaseTurnRecord.setCurrentCollectorName(item.getMedOperatorName());
                plcCaseTurnRecord.setDeptId(user.getDeptId());
                plcCaseTurnRecord.setDeptName(plcDepartment.getDeptName());
                plcCaseTurnRecord.setTurnGoal("SHIFT_TO");
                plcCaseTurnRecord.setTurnType(TurnType.AUTOMATIC.name());
                plcCaseTurnRecord.setTurnProperty(TurnProperty.MAJOR.name());
                plcCaseTurnRecord.setLeaveDueDate(item.getMedExpiryDate());
                plcCaseTurnRecord.setRuleCode(item.getRuleCode());
                plcCaseTurnRecord.setOperatorId(0L);
                plcCaseTurnRecord.setOperatorRealName("system");
                plcCaseTurnRecord.setCaseTurnInTime(new Date());
                plcCaseTurnRecord.setCreatedAt(new Date());
                plcCaseTurnRecord.setUpdatedAt(new Date());
                plcCaseTurnRecordBatchInsertList.add(plcCaseTurnRecord);
//                plcCaseTurnRecordMapper.insertSelective(plcCaseTurnRecord);

            }else if(!record.getBatchNo().equals(item.getBatchNo())){
                PlcCaseInfoRecord newRecord = new PlcCaseInfoRecord();
                newRecord.setBatchNo(item.getBatchNo());
                newRecord.setId(record.getId());
                plcCaseInfoRecordBatchUpdateList.add(newRecord);
//                plcCaseInfoRecordMapper.updateByPrimaryKeySelective(newRecord);
            }
            //plcLoanInfo
            PlcLoanInfoExample loanInfoExample = new PlcLoanInfoExample();
            loanInfoExample.createCriteria().andCaseNumberEqualTo(plcTenantCustomer.getCaseNumber());
            List<PlcLoanInfo> loanInfoList = plcLoanInfoMapper.selectByExample(loanInfoExample);

            List<MedOrderInfoModel> orderList =orderMap.get(item.getMedSerial());
            Map<String,PlcLoanInfo> loanMap = loanInfoList.stream().collect(Collectors.toMap(PlcLoanInfo::getLoanNo, item1->item1));
            if(CollectionUtils.isNotEmpty(orderList)){
                orderList.forEach(order->{
                    PlcLoanInfo plcLoanInfo = loanMap.get(order.getOrderNo());
                    if(plcLoanInfo==null){
                        //插入
                        plcLoanInfo = new PlcLoanInfo();
                        plcLoanInfo.setLoanNo(order.getOrderNo());
                        plcLoanInfo.setCaseNumber(plcTenantCustomer.getCaseNumber());
//                        plcLoanInfo.setAccountNo(order.getA);
                        if(order.getOverdueDays()!=null){
                            plcLoanInfo.setOverdueDays(Long.parseLong(order.getOverdueDays()+""));
                        }
                        plcLoanInfo.setBatchNo(order.getBatchNo());
//                    plcLoanInfo.setAccountLimit(order.getA);//账户额度(单位:分)
                        plcLoanInfo.setOrderStatus(order.getOrderStatus());
                        plcLoanInfo.setOverdueStatus(order.getOverdueStatus());
                        plcLoanInfo.setCrtTime(order.getCrtTime());
                        plcLoanInfo.setDueDate(order.getDueDate());
//                    plcLoanInfo.setAccountType(order.getAccountType());//账户类型
                        plcLoanInfo.setOrderType(order.getOrderType());
//                    plcLoanInfo.setOrderPrinciple(order.getOrderP);//订单本金(单位:分)
                        plcLoanInfo.setLastRepaymentTime(order.getLastRepaymentTime());
                        plcLoanInfo.setFundChannel(order.getFundChannel());
                        plcLoanInfo.setLoanCardBank(order.getLoanCardBank());
                        plcLoanInfo.setLoanCardNo(order.getLoanCardNo());
                        if(order.getTotalStage()!=null){
                            plcLoanInfo.setTotalStage(Long.parseLong(order.getTotalStage()+""));
                        }
//                    plcLoanInfo.setMinOverdueStage(order.getM);//入逾期数（最早逾期的期数）
//                    plcLoanInfo.setIsSpecialFund(order.getS);//是否特殊资方:Y、N
//                    plcLoanInfo.setOrderAmount(order.getOrderA);//订单本金(单位:分)
//                    plcLoanInfo.setOverDate(order.getOverDate());//出催时间
                        plcLoanInfo.setCollectionStatus("入催");
                        plcLoanInfo.setCreatedAt(new Date());
                        plcLoanInfo.setUpdatedAt(new Date());
                        plcLoanInfo.setOrderChannel(order.getOrderChannel());
//                    plcLoanInfo.setApiUid(item.getApiUid());//API渠道业务号
                        plcLoanInfo.setDataTag(order.getDataTag());
                        plcLoanInfo.setTenantCode(item.getTenantCode());
                        plcLoanInfoBatchInsertList.add(plcLoanInfo);
//                        plcLoanInfoMapper.insertSelective(plcLoanInfo);

                    }if(!order.getBatchNo().equals(plcLoanInfo.getBatchNo())){
                        //更新
                        PlcLoanInfo newLoanInfo = new PlcLoanInfo();
                        newLoanInfo.setId(plcLoanInfo.getId());
                        newLoanInfo.setBatchNo(order.getBatchNo());
                        newLoanInfo.setLastRepaymentTime(order.getLastRepaymentTime());
                        newLoanInfo.setOrderStatus(order.getOrderStatus());
                        if(order.getOverdueDays()!=null){
                            newLoanInfo.setOverdueDays(Long.parseLong(order.getOverdueDays()+""));
                        }
                        newLoanInfo.setOverdueStatus(order.getOverdueStatus());
                        plcLoanInfoBatchUpdateList.add(newLoanInfo);
//                        plcLoanInfoMapper.updateByPrimaryKeySelective(newLoanInfo);
                    }
                });
            }


            //plcPersonalContactMapper
            PlcPersonalContactExample contactExample = new PlcPersonalContactExample();
            contactExample.createCriteria().andCaseNumberEqualTo(plcTenantCustomer.getCaseNumber());
            List<PlcPersonalContact> contactList =plcPersonalContactMapper.selectByExample(contactExample);
            List<MedContactInfoModel> contactModelList = contactMap.get(item.getMedSerial());
            if(CollectionUtils.isNotEmpty(contactModelList)){
                contactModelList.stream().forEach(contactModel->{
                    //判断当前联系人中是否有
                    Optional<PlcPersonalContact>  optional = Optional.empty();
                    if(!CollectionUtils.isEmpty(contactList)){
                        optional = contactList.stream().filter(contact->(
                                contact.getContactRelation().equals(contactModel.getContactRelation())
                                        &&contact.getContValue().equals(contactModel.getContactValue()))).findFirst();
                    }

                    if(optional.isPresent()){//存在
                        //判断批次号是否一样
                        PlcPersonalContact optContact = optional.get();
                        if(!contactModel.getBatchNo().equals(optContact.getBatchNo())){
                            PlcPersonalContact updateContact = new PlcPersonalContact();
                            updateContact.setId(optContact.getId());
                            updateContact.setBatchNo(contactModel.getBatchNo());
                            updateContact.setUpdatedAt(new Date());
                            updateContact.setCustomerName(contactModel.getCustomerName());
                            updateContact.setContName(contactModel.getContactName());
                            updateContact.setSocialRelation(contactModel.getSocialRelation());
                            updateContact.setType(contactModel.getType());
                            plcPersonalContactBatchUpdateList.add(updateContact);
//                            plcPersonalContactMapper.updateByPrimaryKeySelective(updateContact);
                        }
                    }else{//不存在
                        Date date = new Date();
                        PlcPersonalContact contactInfo = new PlcPersonalContact();
                        contactInfo.setContName(contactModel.getContactName());
                        contactInfo.setCaseNumber(plcTenantCustomer.getCaseNumber());
                        contactInfo.setPhoneType("MOBILE");
                        contactInfo.setCustomerName(contactModel.getCustomerName());
                        contactInfo.setContValue(contactModel.getContactValue());
                        contactInfo.setSocialRelation(contactModel.getSocialRelation());
                        contactInfo.setContactRelation(contactModel.getContactRelation());
                        contactInfo.setBatchNo(contactModel.getBatchNo());
                        contactInfo.setType(contactModel.getType());
                        contactInfo.setOperatorId(0L);
                        contactInfo.setOperatorRealName("system");
                        contactInfo.setRelationScore(BigDecimal.ZERO);
                        contactInfo.setSource("ori_sys");
                        contactInfo.setCreatedAt(new Date());
                        contactInfo.setUpdatedAt(new Date());
                        plcPersonalContactBatchInsertList.add(contactInfo);
//                        plcPersonalContactMapper.insertSelective(contactInfo);
                    }
                });
            }

        });

        medBatchService.batchInsertCaseInfo(plcCaseInfoBatchInsertList,plcCaseInfoExtBatchInsertList,medCaseInfoBatchInsertList);
        medBatchService.batchInsertCaseInfoRecord(plcCaseInfoRecordBatchInsertList,plcCaseTurnRecordBatchInsertList);
        medBatchService.batchInsertLoanInfo(plcLoanInfoBatchInsertList);
        medBatchService.batchInsertPersonalContact(plcPersonalContactBatchInsertList);
        medBatchService.batchUpdateCaseInfo(plcCaseInfoBatchUpdateList);
        medBatchService.batchUpdateCaseInfoRecord(plcCaseInfoRecordBatchUpdateList);
        medBatchService.batchUpdateLoanInfo(plcLoanInfoBatchUpdateList);
        medBatchService.batchUpdatePersonalContact(plcPersonalContactBatchUpdateList);


    }


    public void checkMkdir(String path){
        File folder = new File(path);
        if (!folder.exists()) {
            try {
                folder.mkdirs();
            } catch (Exception e) {
                throw new CjjServerException(e);
            }
        }
    }
}
