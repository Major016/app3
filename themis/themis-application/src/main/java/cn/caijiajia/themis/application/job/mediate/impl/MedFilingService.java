package cn.caijiajia.themis.application.job.mediate.impl;

import cn.caijiajia.aresplus.dto.resp.rule.RuleCodeResponse;
import cn.caijiajia.collectionbase.enums.MedCaseStatus;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.sequence.client.SequenceClient;
import cn.caijiajia.themis.application.job.context.MedContext;
import cn.caijiajia.themis.application.job.mediate.MedAbstractService;
import cn.caijiajia.themis.application.manager.general.MedCenterOperatingTenantManager;
import cn.caijiajia.themis.application.service.ruleCode.RuleCodeService;
import cn.caijiajia.themis.application.utils.UniqueNoUtil;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.JobStatus;
import cn.caijiajia.themis.domain.enums.MedAllotStatusEnum;
import cn.caijiajia.themis.infrastructure.collectionchannel.mapper.AdsAppCollectPushMedCustomerInfoDfMapper;
import cn.caijiajia.themis.infrastructure.collectionchannel.pojo.AdsAppCollectPushMedCustomerInfoDf;
import cn.caijiajia.themis.infrastructure.collectionchannel.pojo.AdsAppCollectPushMedCustomerInfoDfExample;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCaseResultInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCustInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.mapper.BatchJobStatusChildMapper;
import cn.caijiajia.themis.infrastructure.themis.mapper.BatchJobStatusMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.concurrent.ExecutionException;

/**
 * 调解立案
 */
@Service
@Slf4j
public class MedFilingService extends MedAbstractService<MedContext, Long> {
    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private BatchJobStatusMapper batchJobStatusMapper;

    @Autowired
    private MedCaseResultInfoDAO medCaseResultInfoDAO;
    @Autowired
    private BatchJobStatusChildMapper batchJobStatusChildMapper;
    @Resource
    private Configs configs;
    @Autowired
    private SequenceClient sequenceClient;
    @Autowired
    private MedCaseInfoDAO medCaseInfoDAO;
    @Autowired
    private AdsAppCollectPushMedCustomerInfoDfMapper adsAppCollectPushMedCustomerInfoDfMapper;
    @Autowired
    private MedCustInfoDAO medCustInfoDAO;
    @Autowired
    private MedBatchService medBatchService;
    @Resource
    private RuleCodeService ruleCodeService;
    @Resource
    private MedCenterOperatingTenantManager medCenterOperatingTenantManager;

    /**
     * 是否可以执行
     * @param medContext medContext
     * @return boolean
     */
    @Override
    public boolean isExecute(MedContext medContext) {
        String key = getRedisKey(medContext);
        try{
            distributedLock.lock(key);
            //判断依赖job是否执行
            int doneNum = getDependenceNumByBatchNoJobChannel(medContext.getBatchNo(),medContext.getDependenceJobs(), medContext.getChannel());
            if(medContext.getDependenceJobs().size()!=doneNum){
                log.debug("未产出数据:{}，跳过", medContext.getDependenceJobs());
                return false;
            }
            //判断当前job的状态
            String status = getStatusByBatchNoJobChannel(medContext.getBatchNo(),medContext.getMedJobTypeEnum().name(),medContext.getChannel());
            if(JobStatus.DONE.name().equals(status)){
                log.debug("任务已完成，跳过");
                return false;
            }

            if(StringUtil.isBlank(status)){
                //初始化父任务
                initParentJob(medContext.getBatchNo(),medContext.getMedJobTypeEnum().name(),medContext.getChannel());
            }

            //判断当前子job是否完成
            String childStatus = getChildStatusByBatchNoJobChannel(medContext.getBatchNo(),medContext.getMedJobTypeEnum().name(),medContext.getChannel(),medContext.getShardingItem()+"");
            if(StringUtil.isBlank(childStatus)){
                //初始化子任务
                initChildJob(medContext.getBatchNo(),medContext.getMedJobTypeEnum().name(),medContext.getShardingItem(),medContext.getChannel());
                log.debug("initChildJob, getShardingItem:{}", medContext.getShardingItem());
                return true;
            }else if(JobStatus.DONE.name().equals(childStatus)){
                log.debug("子任务已完成，跳过");
                return false;
            }else if(JobStatus.RUNNING.name().equals(childStatus)){
                log.debug("子任务运行中，跳过");
                return false;
            }else if(JobStatus.PAUSED.name().equals(childStatus)){
                //恢复子任务
                updateChildJobStatus(medContext.getBatchNo(),medContext.getMedJobTypeEnum().name(),medContext.getShardingItem(),medContext.getChannel(),JobStatus.RUNNING.name());
                log.debug("恢复子任务");
                return true;
            }
            }finally {
                distributedLock.unlock(key);
        }
        return false;
    }

    /**
     * 获取批次号
     * @param context 上线文
     * @return String
     */
    @Override
    public String getBatchNo(MedContext context) {
        String batchNo = UniqueNoUtil.getTodayBatchNo();
        context.setBatchNo(batchNo);
        return batchNo;
    }

    /**
     * 获取数据
     * @param batchNo batchNo
     * @param context context
     * @return List<Long>
     */
    @Override
    public List<Long> getData(String batchNo, MedContext context) {
        List<Long> idList;
        if (Objects.equals(context.getShardingTotal(), 1) || Objects.equals(context.getShardingTotal(), 0)) {
            idList=medCaseResultInfoDAO.querySuccessId(batchNo,context.getChannel());
        }else{
            idList=medCaseResultInfoDAO.querySuccessIdBySharding(batchNo,context.getChannel(),context.getShardingTotal(),context.getShardingItem());
        }
        return idList;
    }

    /**
     * 处理数据
     * @param context context
     * @param list list
     */
    @Override
    public void dealData(MedContext context, List<Long> list) {
        log.debug("立案数据dealData-{}", list.size());
        Map<String, RuleCodeResponse> ruleCodeResponseMap = ruleCodeService.getEnableMediationRuleCode();

        //medCaseInfo批量更新
        List<MedCaseInfo> caseBatchUpdate = new ArrayList<>();
        //medCaseInfo批量插入
        List<MedCaseInfo> caseBatchInsert = new ArrayList<>();
        //medCustInfo批量更新
        List<MedCustInfo> custBatchUpdate = new ArrayList<>();
        //medCustInfo批量插入
        List<MedCustInfo> custBatchInsert = new ArrayList<>();

        int filingSuccess = 0;
        for (Long id : list){
            filingSuccess = 0;
            try{
                MedCaseResultInfo medCaseResultInfo = medCaseResultInfoDAO.selectByPrimaryKey(id);
                MedCaseInfo medCaseInfo = medCaseInfoDAO.getMedCaseInfoByChannelAndCaseNo(medCaseResultInfo.getChannel(),medCaseResultInfo.getChannelCustNo());
                AdsAppCollectPushMedCustomerInfoDfExample example = new AdsAppCollectPushMedCustomerInfoDfExample();
                example.createCriteria().andBatchNoEqualTo(medCaseResultInfo.getBatchNo())
                        .andChannelEqualTo(medCaseResultInfo.getChannel())
                        .andChannelCustNoEqualTo(medCaseResultInfo.getChannelCustNo());

                List<AdsAppCollectPushMedCustomerInfoDf> adsCusList = adsAppCollectPushMedCustomerInfoDfMapper.selectByExample(example);
                AdsAppCollectPushMedCustomerInfoDf adsCus = adsCusList.get(0);
                //判断是否立案
                if(medCaseInfo!=null&& MedCaseStatus.FILING.getCode().equals(medCaseInfo.getCaseStatus())){
                    //更新
                    if(!medCaseResultInfo.getBatchNo().equals(medCaseInfo.getBatchNo())){
                        medCaseInfo.setBatchNo(medCaseResultInfo.getBatchNo());
                        medCaseInfo.setRespondentName(adsCus.getRespondentName());
                        medCaseInfo.setRespondentPhone(adsCus.getRespondentPhone());
                        caseBatchUpdate.add(medCaseInfo);
                        log.debug("立案数据dealData-更新");
                        filingSuccess=1;
                    }else{
                        log.debug("立案数据dealData-批次号一致跳过");
                        filingSuccess=2;
                    }
                }else{
                    // 规则码
                    String ruleCode = medCaseResultInfo.getRuleCode();
                    RuleCodeResponse ruleCodeResponse = ruleCodeResponseMap.get(ruleCode);
                    if (ruleCodeResponse == null) {
                        throw new CjjClientException(1000, "规则码未启用或者非调解规则码");
                    }
                    // 租户Code
                    String tenantCode = ruleCodeResponse.getTenantCode();
                    if (StringUtils.isBlank(tenantCode)) {
                        throw new CjjClientException(1000, "规则码所属作业系统租户未知");
                    }
                    // 调解中心
                    String medCenterCode = medCenterOperatingTenantManager.getMedCenterByOperatingTenant(tenantCode);
                    if (StringUtils.isBlank(medCenterCode)) {
                        throw new CjjClientException(1000, "作业系统租户对应调解中心未知");
                    }
                    // 组装数据
                    medCaseInfo = new MedCaseInfo();
                    medCaseInfo.setBatchNo(medCaseResultInfo.getBatchNo());
                    medCaseInfo.setMedMoney(adsCus.getMedMoney());
                    medCaseInfo.setCaseStatus(MedCaseStatus.FILING.getCode());
                    medCaseInfo.setChannel(adsCus.getChannel());
                    medCaseInfo.setChannelCustNo(adsCus.getChannelCustNo());
                    medCaseInfo.setMedSerial(IdUtil.fastSimpleUUID());
                    medCaseInfo.setMedCenterCode(medCenterCode);
                    // 创建调解案件号
                    String medNo = this.createMedNo(medCenterCode);
                    if(StringUtils.isNotBlank(medNo)){
                        medCaseInfo.setMedNo(medNo);
                        medCaseInfo.setApplyName(adsCus.getApplyName());
                        medCaseInfo.setApplyIdCard(adsCus.getApplyIdCard());
                        medCaseInfo.setApplyPhone(adsCus.getApplyPhone());
                        medCaseInfo.setRespondentName(adsCus.getRespondentName());
                        medCaseInfo.setRespondentIdCard(adsCus.getRespondentIdCard());
                        medCaseInfo.setRespondentPhone(adsCus.getRespondentPhone());
                        medCaseInfo.setRuleCode(ruleCode);
                        medCaseInfo.setAllotStatus(MedAllotStatusEnum.UNALLOT.getCode());
                        Date now = new Date();
                        medCaseInfo.setMedFilingDate(DateUtil.beginOfDay(now));
                        medCaseInfo.setMedAcceptDate(DateUtil.beginOfDay(now));
                        medCaseInfo.setMedReason(adsCus.getMedReason());
                        // 计算调解截至日期
                        Date edate = this.getExpireDateByRule(ruleCodeResponse);
                        medCaseInfo.setMedExpiryDate(edate);
                        medCaseInfo.setCreatedAt(now);
                        medCaseInfo.setUpdatedAt(now);
                        caseBatchInsert.add(medCaseInfo);
                        filingSuccess=1;
                        log.debug("立案数据dealData-写入");
                    }else{
                        log.debug("立案数据dealData-创建序列号失败");
                        filingSuccess=0;
                    }

                }
                if(filingSuccess==1){
                    MedCustInfo medCustInfo = medCustInfoDAO.getMedCustInfoByMedSerial(medCaseInfo.getMedSerial());
                    if(medCustInfo!=null){
                        if(!medCustInfo.getBatchNo().equals(adsCus.getBatchNo())){
                            //更新
                            medCustInfo.setBatchNo(adsCus.getBatchNo());
                            medCustInfo.setRespondentName(adsCus.getRespondentName());
                            medCustInfo.setRespondentPhone(adsCus.getRespondentPhone());
                            // 同步被申请人证件地址
                            medCustInfo.setRespondentIdAddress(adsCus.getRespondentIdAddress());
                            medCustInfo.setUpdatedAt(new Date());
                            medCustInfo.setOverdueDays(adsCus.getOverdueDays());
                            medCustInfo.setOverdueStatus(adsCus.getOverdueStatus());
                            medCustInfo.setTotalUnpaidPrincipal(adsCus.getTotalUnpaidPrincipal());
                            medCustInfo.setTotalOverdueAmount(adsCus.getTotalOverdueAmount());
                            medCustInfo.setOrderType(adsCus.getOrderType());

                            custBatchUpdate.add(medCustInfo);
                        }
                    }else{
                        //新增
                        medCustInfo = new MedCustInfo();
                        Date now = new Date();
                        BeanUtils.copyProperties(adsCus,medCustInfo);
                        medCustInfo.setMedSerial(medCaseInfo.getMedSerial());
                        medCustInfo.setCreatedAt(now);
                        medCustInfo.setUpdatedAt(now);
                        medCustInfo.setId(null);
                        custBatchInsert.add(medCustInfo);
                    }
                }

            }catch (Exception e){
                log.warn("立案信息处理异常,id:{}", id, e);
                filingSuccess = 0;
            }
            if(filingSuccess==0){
                context.getErrorCount().incrementAndGet();
            }
        }

        //批量操作
        medBatchService.medFilingBatchOption(caseBatchUpdate,caseBatchInsert,custBatchUpdate,custBatchInsert,context);
        if (context.getErrorCount().intValue() > 0) {
            log.error("立案job有异常案件，分片号={}，失败数量={}", context.getShardingItem(), context.getErrorCount().intValue());
        }
    }

    /**
     * 根据规则代码和规则实体来获取到期日期
     * <p>
     * 此函数通过分析规则代码和相关的规则实体来计算或检索与该规则代码相关联的到期日期
     * 它用于解释规则代码，并根据规则实体中携带的信息来确定某个实体或事件的到期日期
     *
     * @param ruleCodeResponse 规则实体，包含与规则代码相关的信息和数据的响应实体
     *                         这是一个包含规则代码响应列表的响应实体，可能包含多个与规则代码相关的响应
     * @return Date 返回根据规则代码和规则实体计算或检索到的到期日期
     */
    public Date getExpireDateByRule(RuleCodeResponse ruleCodeResponse) {
        String ruleCode = ruleCodeResponse.getRuleCode();
        try {
            String dateStr = null;
            Date now = new Date();
            switch (ruleCodeResponse.getLockEndDate()) {
                case N_DAY:
                    dateStr = DateUtil.formatDate(DateUtil.offsetDay(now, ruleCodeResponse.getExpireDay() - 1));
                    break;
                case DAY_OF_MONTH:
                    dateStr = DateUtil.formatDate(DateUtil.endOfDay(dayOfMonth(ruleCodeResponse)));
                    break;
                default:
                    break;
            }
            Date resulttDate = DateUtil.parse(dateStr+" 23:59:59",DatePattern.NORM_DATETIME_PATTERN);
            log.debug("now:{},resulttDate:{},now:{}", ruleCode, resulttDate, now);
            if(resulttDate.getTime()<(new Date()).getTime()){
                log.error("规矩规则码生成时间小于当前时间:{}",ruleCode);
                throw new CjjClientException(1000,"按要求规则码生成时间小于当前时间");
            }

            return resulttDate;
        }catch (Exception e){
            log.error("根据规则码生成时间失败:{}",ruleCode,e);
            throw new CjjClientException(1000,"根据规则码生成时间失败");
        }
    }

    /**
     * 根据规则代码计算特定日期
     * 此方法旨在使用规则代码中的逻辑来确定某个特定日子的日期
     * 它涉及到对规则的解析和应用，因此注释重点解释了方法的目的和参数的作用
     *
     * @param ruleCode 规则代码对象，包含确定特定日期所需的逻辑
     * @return 特定日期的 {@link Date} 实例
     */
    public Date dayOfMonth(RuleCodeResponse ruleCode) {
        Date retainDate = null;
        Date now = new Date();
        int year = DateUtil.year(now);
        // 累加月份
        DateTime dateTime = null;
        //1本月  2下月 3下下月
        switch (ruleCode.getExpireMonth()) {
            case 1:
                dateTime = new DateTime();
                break;
            case 2:
                dateTime = DateUtil.offsetMonth(DateUtil.date(), 1);
                break;
            case 3:
                dateTime = DateUtil.offsetMonth(DateUtil.date(), 2);
                break;
            default:
                throw new CjjClientException(500,"不支持的到期日配置类型");
        }
        //计算累加后的月为几月
        int monthNew = DateUtil.month(dateTime) + 1;
        //是否闰年
        boolean leapYear = DateUtil.isLeapYear(year);
        //获得指定月份的总天数
        int days = java.time.Month.of(monthNew).length(leapYear);
        if (ruleCode.getExpireDay() > days) {
            retainDate = DateUtil.endOfMonth(dateTime);
        } else {
            Date date = dateTime.toJdkDate();
            retainDate = getSomeMonthSomeDay(date, monthNew, ruleCode.getExpireDay());
        }
        return retainDate;
    }

    /**
     * 根据指定的日期、月份和天数获取对应的日期
     * 此方法用于计算从某个日期开始，经过指定的月份和天数之后的日期
     * 例如，可以用来计算从某一日期起，下个月的同一天是哪一天
     *
     * @param date  开始日期，不晚于当前日期
     * @param month 要添加的月份数，可以是正数、负数或零
     * @param days  要添加的天数，可以是正数、负数或零
     * @return 计算后的日期
     */
    public static Date getSomeMonthSomeDay(Date date, int month, int days) {
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDate originalLocalDate = date.toInstant().atZone(zoneId).toLocalDate();
        originalLocalDate = originalLocalDate.with(TemporalAdjusters.firstDayOfYear());
        originalLocalDate = originalLocalDate.plusMonths(month - 1L);
        originalLocalDate = originalLocalDate.plusDays(days - 1L);
        Instant instant = originalLocalDate.atStartOfDay().atZone(zoneId).toInstant();
        return Date.from(instant);
    }

    /**
     * 后缀处理
     * @param medContext 上下文对象
     */
    @Override
    public void postExecute(MedContext medContext) {
        // 更新子job状态
        BatchJobStatusChildExample childExample = new BatchJobStatusChildExample();
        childExample.createCriteria().andBatchNoEqualTo(medContext.getBatchNo())
                .andJobTypeEqualTo(medContext.getMedJobTypeEnum().name())
                .andChannelEqualTo(medContext.getChannel())
                .andShardingItemEqualTo(medContext.getShardingItem() + "");
        List<BatchJobStatusChild> batchJobStatusChildrens = batchJobStatusChildMapper.selectByExample(childExample);
        BatchJobStatusChild childJob = batchJobStatusChildrens.get(0);
        if (medContext.getErrorCount().intValue() >= configs.getMedFilingErrorNum()) {
            childJob.setStatus(JobStatus.PAUSED.name());
        }else{
            childJob.setStatus(JobStatus.DONE.name());
        }
        Date now = new Date();
        int succTotal=childJob.getSuccTotal()+medContext.getCompleteCount().intValue();
        childJob.setSuccTotal(succTotal);
        childJob.setFailedTotal(medContext.getErrorCount().intValue());
        childJob.setUpdatedAt(now);
        batchJobStatusChildMapper.updateByPrimaryKeySelective(childJob);

        // 更新父job状态
        // 分布式lock
        String key = getRedisKey(medContext);

        distributedLock.lock(key);
        try {
            // 查询子job状态为DONE的数量是否和shardingTotal相等
            childExample.clear();
            childExample.createCriteria().andBatchNoEqualTo(medContext.getBatchNo())
                    .andJobTypeEqualTo(medContext.getMedJobTypeEnum().name())
                    .andChannelEqualTo(medContext.getChannel())
                    .andStatusEqualTo(JobStatus.DONE.name());
            List<BatchJobStatusChild> childList = batchJobStatusChildMapper.selectByExample(childExample);

            if (childList.size() == medContext.getShardingTotal()) {
                BatchJobStatusExample parentExample = new BatchJobStatusExample();
                parentExample.createCriteria().andBatchNoEqualTo(medContext.getBatchNo())
                        .andChannelEqualTo(medContext.getChannel())
                        .andJobTypeEqualTo(medContext.getMedJobTypeEnum().name());
                List<BatchJobStatus> parentJobs = batchJobStatusMapper.selectByExample(parentExample);
                BatchJobStatus parentJobStatus = parentJobs.get(0);
                if(!Objects.equals(parentJobStatus.getStatus(), JobStatus.DONE.name())){
                    int successNum = childList.stream().mapToInt(BatchJobStatusChild::getSuccTotal).sum();
                    int failNum = childList.stream().mapToInt(BatchJobStatusChild::getFailedTotal).sum();
                    // 更新父job
                    parentJobStatus.setStatus(JobStatus.DONE.name());
                    parentJobStatus.setTotal(successNum + failNum);
                    parentJobStatus.setSuccTotal(successNum);
                    parentJobStatus.setFailedTotal(failNum);
                    parentJobStatus.setUpdatedAt(new Date());
                    parentJobStatus.setCompleteTime(now);
                    batchJobStatusMapper.updateByPrimaryKeySelective(parentJobStatus);
                }
            }
        } finally {
            distributedLock.unlock(key);
        }
    }

   /**
     * 分片数量
     * @return int
     */
    @Override
    public int dataSplitQuantity() {
        return 2000;
    }
    /**
     * 根据上下文对象生成Redis缓存键
     *
     * @param medContext 医疗上下文对象，包含用于生成Redis键的属性
     * @return 返回生成的Redis缓存键
     */
    public String getRedisKey(MedContext medContext){

        return Constants.THEMIS+Constants.COLON_EN + medContext.getMedJobTypeEnum().name() + "_" + medContext.getChannel();
    }

    /**
     * 创建调解序列号
     * <p>
     * 本函数旨在生成一个独特的序列号，用于标识调解
     * 序列号的生成逻辑考虑了唯一性和实用性，确保在调解管理中的有效应用
     *
     * @param medCenterCode 调解中心编码
     * @return String 返回生成的调解列号
     */
    public String createMedNo(String medCenterCode){
        String year = DateUtil.format(new Date(), "yyyy");

        Retryer<String> retryer = RetryerBuilder.<String>newBuilder()
                .retryIfExceptionOfType(ExecutionException.class)
                .retryIfResult(num -> StringUtils.isBlank(num))
                .withStopStrategy(StopStrategies.stopAfterAttempt(5))
                .build();
        String seqNo=null;
        try{
            seqNo = retryer.call(()->{
                try{
                    // 调解案号序列key配置
                    Map<String, String> medSerialCodeMap = configs.getMedSerialCode();
                    // 调解案号序列key
                    String medSerialCode = medSerialCodeMap.get(medCenterCode);
                    // 生成调解序列号
                    Long num = (Long) sequenceClient.getBatchSeqNum(medSerialCode).get(Constants.VALUE);
                    log.debug("调解序列号-{}", num);
                    if(num==null||num==0l){
                        return null;
                    }
                    return String.valueOf(num);
                }catch (Exception e){
                    log.error("获取调解序列号异常",e);
                    return null;
                }
            });
        }catch (Exception e){
            log.error("获取调解序列号异常", e);
            return null;
        }
        String formatSeqNo = StrUtil.padPre(String.valueOf(seqNo), 6, '0');
        // 调解案号模板
        Map<String, String> medSerialTempl = configs.getMedSerialTempl();
        return StrUtil.format(medSerialTempl.get(medCenterCode), year, formatSeqNo);
    }
}
