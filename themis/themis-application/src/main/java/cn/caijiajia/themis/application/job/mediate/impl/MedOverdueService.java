package cn.caijiajia.themis.application.job.mediate.impl;

import cn.caijiajia.aresplus.dto.req.med.MedCaseUpdateStatusReq;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.collectionbase.enums.MedCaseStatus;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.themis.application.converter.mediate.MedCaseTurnRecordConverter;
import cn.caijiajia.themis.application.job.context.MedContext;
import cn.caijiajia.themis.application.job.mediate.MedAbstractService;
import cn.caijiajia.themis.application.service.mediate.MedStrategyService;
import cn.caijiajia.themis.application.service.mediate.MediateCaseInfoService;
import cn.caijiajia.themis.application.utils.NewDateUtil;
import cn.caijiajia.themis.application.utils.UniqueNoUtil;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCaseTurnRecordDAO;
import cn.caijiajia.themis.infrastructure.themis.mapper.BatchJobStatusChildMapper;
import cn.caijiajia.themis.infrastructure.themis.mapper.BatchJobStatusMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

/**
 * 调解案件过期
 *
 * @author shijianpeng
 */
@Service
@Slf4j
public class MedOverdueService extends MedAbstractService<MedContext, Long> {
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private MedCaseInfoDAO medCaseInfoDAO;
    @Autowired
    private BatchJobStatusChildMapper batchJobStatusChildMapper;
    @Autowired
    private BatchJobStatusMapper batchJobStatusMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private MedCaseTurnRecordConverter medCaseTurnRecordConverter;
    @Autowired
    private MedCaseTurnRecordDAO medCaseTurnRecordDAO;
    @Autowired
    private SystemBasisFeignClient systemBasisFeignClient;
    @Autowired
    private CaseInfoFeignClient caseInfoFeignClient;
    @Resource
    private MedStrategyService medStrategyService;
    @Resource
    private MediateCaseInfoService mediateCaseInfoService;

    /**
     * 是否执行
     * @param jobContext jobContext
     * @return boolean
     */
    @Override
    public boolean isExecute(MedContext jobContext) {
        String key = getRedisKey(jobContext);
        String jobType = jobContext.getMedJobTypeEnum().name();
        try{
            distributedLock.lock(key);
            //判断当前job的状态
            String status = getStatusByBatchNoJobChannel(jobContext.getBatchNo(), jobType, jobContext.getChannel());
            if(StringUtils.isEmpty(status) || JobStatus.DONE.name().equals(status)){
                //初始化父任务
                initParentJob(jobContext.getBatchNo(),jobType, jobContext.getChannel());
                log.info("MedOverdueService.initJob");
            }

            //判断当前子job是否完成
            String childStatus = getChildStatusByBatchNoJobChannel(jobContext.getBatchNo(), jobType, jobContext.getChannel(), jobContext.getShardingItem() + "");
            if(StringUtils.isEmpty(childStatus)){
                //初始化子任务
                initChildJob(jobContext.getBatchNo(),jobType,jobContext.getShardingItem(), jobContext.getChannel());
                log.info("MedOverdueService.initChildJob, getShardingItem:{}",jobContext.getShardingItem());
                return true;
            }else if(JobStatus.RUNNING.name().equals(childStatus)){
                log.info("子任务运行中，手动无法触发，跳过");
                return false;
            }else if(JobStatus.DONE.name().equals(childStatus)){
                //可重复发起
                initChildJob(jobContext.getBatchNo(),jobType,jobContext.getShardingItem(), jobContext.getChannel());
                return true;
            }
        }finally {
            distributedLock.unlock(key);
        }
        return false;
    }

    /**
     * 获取batchNo
     * @param context context
     * @return String
     */
    @Override
    public String getBatchNo(MedContext context) {
        String redisKey = getRedisKey(context) + Constants.COLON_EN + Constants.BATCH_NO;
        try {
            distributedLock.lock(redisKey);
            String today = NewDateUtil.UUUUMMDD_FORMATTER_STRICT.format(LocalDate.now());
            String batchLike = today + Constants.LIKE;
            //判断是否有已经当天完成的任务
            BatchJobStatus dataByBatchNoJob = getDataByBatchNoJob(batchLike, context.getMedJobTypeEnum().name());

            if(Objects.nonNull(dataByBatchNoJob)){
                //写成可以重复跑的job
                if(JobStatus.DONE.name().equals(dataByBatchNoJob.getStatus())){
                    context.setBatchNo(UniqueNoUtil.getTodayNextBatchNo(dataByBatchNoJob.getBatchNo()));
                } else {
                    //对于过期job就DONE和RUNNING状态，RUNNING的时候就用原来的batchNo
                    context.setBatchNo(dataByBatchNoJob.getBatchNo());
                }
            } else {
                context.setBatchNo(UniqueNoUtil.getTodayBatchNo());
            }
            return context.getBatchNo();
        } finally {
            distributedLock.unlock(redisKey);
        }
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
        // 获取次日0点的时间
        Date today = NewDateUtil.getNextDayStart();
        if (Objects.equals(context.getShardingTotal(), 1) || Objects.equals(context.getShardingTotal(), 0)) {
            idList=medCaseInfoDAO.getMedOverrdueId(today);
        }else{
            idList=medCaseInfoDAO.getMedOverrdueIdBySharding(today, context.getShardingTotal(), context.getShardingItem());
            log.info("idList:{}",idList.size());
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
        log.info("MedOverdueService.dealData list.size;{}", list.size());
        //因为需要新增流水表数据所以先根据limit拆分
        List<List<Long>> partition = Lists.partition(list, configs.getBatchSaveDataLimit());
        //根据id查询数据
        ConcurrentMap<Long, String> deptNameMap = new ConcurrentHashMap<>();
        for(List<Long> ids : partition){
            // 1、执行策略结案
            ids = this.tryExecuteResolvedStrategy(context, ids);
            if (CollectionUtils.isEmpty(ids)) {
                continue;
            }
            // 2、其他案件，按照过期结案
            //先更新ares的数据
            MedCaseUpdateStatusReq req = new MedCaseUpdateStatusReq();
            req.setMedStatus(MediateStatus.FAIL.getCode());
            req.setOperatorId(0L);
            req.setOperatorRealName(Constants.SYSTEM);
            req.setCaseStatus(MedCaseStatus.EXPIRED.getCode());
            req.setMedNos(medCaseInfoDAO.selectMedNoByIdList(ids));
            req.setApplyResult("");
            try{
                Boolean b = caseInfoFeignClient.medCaseUpDateStatus(req);
                if (!b) {
                    log.error("MedOverdueService.dealData updateAresData fail. param:{}", JSONObject.toJSONString(req));
                    continue;
                }
            }catch (Exception e){
                log.error("MedOverdueService.dealData updateAresData error。req:{}", JSONObject.toJSONString(req),e);
                continue;
            }

            log.info("MedOverdueService.dealData partition:{}",ids);

            //防止有已修改的数据，导致后续流水重复新增，在修改之前，对ids数据再根据状态过滤一遍
            List<Long> newIds =  medCaseInfoDAO.selectNewIdsByStatus(ids, Lists.newArrayList(MedCaseStatus.FILING.name()));

            if(CollectionUtils.isEmpty(newIds)){
                log.info("MedOverdueService.dealData:all datas is updated. param:{}", JSONObject.toJSONString(ids));
                return;
            }
            List<Long> unExecutableIds = ids.stream().filter(id -> !newIds.contains(id)).collect(Collectors.toList());
            if(!CollectionUtils.isNotEmpty(unExecutableIds)){
                log.info("MedOverdueService.dealData: part datas is updated. param:{}", JSONObject.toJSONString(unExecutableIds));
            }

            //更新数据
            MedCaseInfo updateData = new MedCaseInfo();
            updateData.setCaseStatus(MedCaseStatus.EXPIRED.name());
            updateData.setMedStatus(MediateStatus.FAIL.getCode());
            MedCaseInfoExample medCaseInfoExample = new MedCaseInfoExample();
            MedCaseInfoExample.Criteria criteria = medCaseInfoExample.createCriteria();
            criteria.andIdIn(newIds).andCaseStatusEqualTo(MedCaseStatus.FILING.name());
            int count = medCaseInfoDAO.updateByExampleSelective(updateData, medCaseInfoExample);
            log.info("MedOverdueService.dealData updateCount:{}, context:{}", count, context);
            context.getCompleteCount().addAndGet(count);
            // 调解流水号
            List<String> medSerialList = new ArrayList<>(newIds.size());
            List<MedCaseTurnRecord> medCaseTurnRecordList = new ArrayList<>();
            for(Long id : newIds){
                MedCaseInfo medCaseInfo = medCaseInfoDAO.selectByPrimaryKey(id);
                if(Objects.isNull(medCaseInfo)){
                    log.info("MedOverdueService.dealData.getMedCaseInfo is null id:{}",id);
                    continue;
                }
                medSerialList.add(medCaseInfo.getMedSerial());
                String deptName = null;
                try {
                    Long medOperatorId = medCaseInfo.getMedOperatorId();
                    if(Objects.nonNull(medOperatorId)){
                        deptName = deptNameMap.get(medCaseInfo.getMedOperatorId());
                        if(StringUtils.isEmpty(deptName)){
                        String res = systemBasisFeignClient.selectDeptNameByUserId(medCaseInfo.getMedOperatorId()).getBody();
                        deptNameMap.put(medOperatorId, res);
                        deptName = res;
                        }
                    }
                } catch (Exception e) {
                    //不影响审批结果执行
                    log.error("MediateCaseInfoService.extracted: systemBasisFeignClient.selectDeptNameByUserId fail. id:{}", medCaseInfo.getMedOperatorId(), e);
                }
                medCaseTurnRecordList.add(buildMedCaseTurnRecord(medCaseInfo, deptName));
            }
            medCaseTurnRecordDAO.batchInsertSelective(medCaseTurnRecordList);
            // 案件过期结案后，拒绝审批中的留案申请
            mediateCaseInfoService.rejectCaseLeaveApprovalByMedSerial(medSerialList);
        }
    }

    /**
     * 后执行
     * @param jobContext 上下文对象
     */
    @Override
    public void postExecute(MedContext jobContext) {
        // 更新子job状态
        BatchJobStatusChildExample childExample = new BatchJobStatusChildExample();
        childExample.createCriteria().andBatchNoEqualTo(jobContext.getBatchNo())
                .andJobTypeEqualTo(jobContext.getMedJobTypeEnum().name())
                .andShardingItemEqualTo(jobContext.getShardingItem() + "");
        List<BatchJobStatusChild> batchJobStatusChildrens = batchJobStatusChildMapper.selectByExample(childExample);
        BatchJobStatusChild childJob = batchJobStatusChildrens.get(0);
        childJob.setStatus(JobStatus.DONE.name());
        Date now = new Date();
        int succTotal= jobContext.getCompleteCount().intValue();
        childJob.setSuccTotal(succTotal);
        childJob.setFailedTotal(jobContext.getErrorCount().intValue());
        childJob.setUpdatedAt(now);
        batchJobStatusChildMapper.updateByPrimaryKeySelective(childJob);

        // 更新父job状态
        // 分布式lock
        String key = getRedisKey(jobContext);

        distributedLock.lock(key);
        try {
            // 查询子job状态为DONE的数量是否和shardingTotal相等
            childExample.clear();
            childExample.createCriteria().andBatchNoEqualTo(jobContext.getBatchNo())
                    .andJobTypeEqualTo(jobContext.getMedJobTypeEnum().name())
                    .andStatusEqualTo(JobStatus.DONE.name());
            List<BatchJobStatusChild> childList = batchJobStatusChildMapper.selectByExample(childExample);

            if (childList.size() == jobContext.getShardingTotal()) {
                BatchJobStatusExample parentExample = new BatchJobStatusExample();
                parentExample.createCriteria().andBatchNoEqualTo(jobContext.getBatchNo())
                        .andJobTypeEqualTo(jobContext.getMedJobTypeEnum().name());
                List<BatchJobStatus> parentJobs = batchJobStatusMapper.selectByExample(parentExample);
                BatchJobStatus parentJobStatus = parentJobs.get(0);
                if(!Objects.equals(parentJobStatus.getStatus(), JobStatus.DONE.name())){
                    int successNum = childList.stream().mapToInt(BatchJobStatusChild::getSuccTotal).sum();
                    int failNum = childList.stream().mapToInt(BatchJobStatusChild::getFailedTotal).sum();
                    // 更新父job
                    parentJobStatus.setStatus(JobStatus.DONE.name());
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
     * 获取数据拆分数量
     * @return int
     */
    @Override
    public int dataSplitQuantity() {
        return configs.getJobConfig().getSpiltSize();
    }

    /**
     * 获取redis key
     * @param medContext medContext
     * @return String
     */
    public String getRedisKey(MedContext medContext){
        return Constants.THEMIS+Constants.COLON_EN + medContext.getMedJobTypeEnum().name();
    }

    /**
     * 构建MedCaseTurnRecord
     * @param medCaseInfo medCaseInfo
     * @param deptName deptName
     * @return MedCaseTurnRecord
     */
    private MedCaseTurnRecord buildMedCaseTurnRecord(MedCaseInfo medCaseInfo, String deptName){
        Date date = new Date();
        MedCaseTurnRecord medCaseTurnRecord = medCaseTurnRecordConverter.MedCaseInfo2MedCaseTurnRecord(medCaseInfo);
        medCaseTurnRecord.setOperatorName(Constants.SYSTEM);
        medCaseTurnRecord.setTurnType(MedCaseTurnRecordTurnTypeE.TURN_OUT.getCode());
        medCaseTurnRecord.setAction(MedCaseTurnRecordActionE.OVERDUE.getCode());
        medCaseTurnRecord.setId(null);
        medCaseTurnRecord.setCreatedAt(date);
        medCaseTurnRecord.setUpdatedAt(date);
        medCaseTurnRecord.setDeptName(deptName);
        return medCaseTurnRecord;
    }

    /**
     * 执行策略结案
     *
     * @param context 上下文
     * @param idList  调解案件Id
     * @return List<Long> 需要走系统过期的调解案件Id
     */
    private List<Long> tryExecuteResolvedStrategy(MedContext context, List<Long> idList) {
        String batchNo = context.getBatchNo();
        MedJobTypeEnum medJobTypeEnum = context.getMedJobTypeEnum();
        String jobType = medJobTypeEnum.name();
        try {
            // 优先过策略，按照策略规则结案
            List<MedCaseInfo> medCaseInfoDbList = medCaseInfoDAO.selectSimpleById(idList);
            // 初始化任务数据
            List<MedCaseStrategyResolvedResult> medCaseStrategyResolvedResultList = medStrategyService.initResolvedStrategyTask(medCaseInfoDbList, batchNo);
            log.info("init need deal data suc,batchNo:{},jobType:{},size:{}", batchNo, jobType, medCaseInfoDbList.size());
            // 执行结案策略
            List<MedCaseStrategyResolvedResult> strategyResultUpdateList = medStrategyService.tryExecuteResolvedStrategy(context, medCaseStrategyResolvedResultList);
            // 是否空跑
            if (context.isEmptyRun()) {
                medStrategyService.batchUpdateResolvedResult(strategyResultUpdateList);
                log.info("empty run strategy,batchNo:{},jobType:{},suc size:{}", batchNo, jobType, strategyResultUpdateList.size());
                return null;
            }
            // 根据策略结果，按需对案件结案
            mediateCaseInfoService.resolveCaseByStrategyResult(strategyResultUpdateList);
            // 更新策略结案结果
            medStrategyService.batchUpdateResolvedResult(strategyResultUpdateList);
            // 获取需要走系统过期的调解案件Id
            return this.getStrategyNotResolvedCaseId(idList, strategyResultUpdateList, medCaseInfoDbList);
        } catch (Exception e) {
            log.error("execute resolved strategy fail,batchNo:{},jobType:{},size:{}", batchNo, jobType, idList.size(), e);
            return null;
        }
    }

    /**
     * 获取需要走系统过期的调解案件Id
     *
     * @param idList                            案件Id
     * @param medCaseStrategyResolvedResultList 策略输出结果
     * @param medCaseInfoDbList                 案件db数据
     * @return List<Long>
     */
    private List<Long> getStrategyNotResolvedCaseId(List<Long> idList, List<MedCaseStrategyResolvedResult> medCaseStrategyResolvedResultList, List<MedCaseInfo> medCaseInfoDbList) {
        // 策略输出不需要结案的案件流水号
        Set<String> notNeedResolvedMedSerialSet = medCaseStrategyResolvedResultList.stream()
                .filter(medCaseStrategyResolvedResult -> ResolvedResult.NO_RESOLVED.getCode().equals(medCaseStrategyResolvedResult.getResolvedResult()))
                .map(MedCaseStrategyResolvedResult::getMedSerial)
                .collect(Collectors.toSet());
        if (CollectionUtils.isEmpty(notNeedResolvedMedSerialSet)) {
            log.info("no data need to expire case,idList:{}", idList);
            return null;
        }
        // db 案件id和流水号的映射
        Map<Long, String> idAndMedSerialMap = medCaseInfoDbList.stream().collect(Collectors.toMap(MedCaseInfo::getId, MedCaseInfo::getMedSerial, (k1, k2) -> k2));
        // 需要走系统过期的调解案件Id
        return idList.stream().filter(id -> {
            // 换取调解案件流水号
            String medSerial = idAndMedSerialMap.get(id);
            // 校验
            if (StringUtils.isBlank(medSerial)) {
                log.error("get medSerial fail,id:{}", id);
                return false;
            }
            return notNeedResolvedMedSerialSet.contains(medSerial);
        }).collect(Collectors.toList());
    }

}
