package cn.caijiajia.themis.application.service.mediate;

import cn.caijiajia.aresplus.dto.enums.ApplyStatus;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalCreateReq;
import cn.caijiajia.aresplus.dto.req.med.MedCaseUpdateStatusReq;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.collectionbase.enums.MedCaseStatus;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.themis.application.converter.mediate.MedCaseTurnRecordConverter;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCaseTurnRecordDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCaseTurnRecord;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 调解事务类
 */
@Slf4j
@Service
public class TransactionalMedService {

    @Resource
    private DistributedLock distributedLock;
    @Resource
    private Configs configs;
    @Resource
    private MedCaseInfoDAO medCaseInfoDAO;
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;
    @Resource
    private MedCaseTurnRecordConverter medCaseTurnRecordConverter;
    @Resource
    private MedCaseTurnRecordDAO medCaseTurnRecordDAO;
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;

    @Resource
    private CaseInfoFeignClient caseInfoFeignClient;

    /**
     * 提交审批
     * @param andAutoApproval       ApprovalResultResp
     * @param idList                List<Long>
     * @param medStatus             String
     * @param user                  pair
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void extracted(ApprovalResultResp andAutoApproval, List<Long> idList, String medStatus, Pair<String, Long> user) {
        extracted(andAutoApproval, idList, medStatus, user, null);
    }

    /**
     * 提交审批
     * @param andAutoApproval       ApprovalResultResp
     * @param idList                List<Long>
     * @param medStatus             String
     * @param user                  pair
     * @param resolvedMsg           resolvedMsg
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void extracted(ApprovalResultResp andAutoApproval, List<Long> idList, String medStatus, Pair<String, Long> user, String resolvedMsg) {
        //因为MQ也会触发这段逻辑，所以要加redis锁
        String key = RedisLockKey.MED_CASE_INFO_CLOSE.getCode() + andAutoApproval.getApplyNo();
        boolean isLock = distributedLock.tryLock(key);
        if(!isLock){
            log.info("MediateCaseInfoService.extracted lock fail. param:{}", andAutoApproval);
            return;
        }
        try {
            String name = user.getLeft();
            Long userId = user.getRight();
            MedCaseUpdateStatusReq req = new MedCaseUpdateStatusReq();
            req.setMedStatus(medStatus);
            req.setOperatorId(userId);
            req.setOperatorRealName(name);
            //根据审批结果，审批通过时，修改案件状态为已结案，审批中时，修改案件状态为结案审批中，审批失败时，案件状态不变。
            if(ApplyStatus.PASS.name().equals(andAutoApproval.getApplyStatus())){
                List<List<Long>> partition = Lists.partition(idList, configs.getBatchSaveDataLimit());
                AtomicInteger count = new AtomicInteger();
                ConcurrentMap<Long, String> deptNameMap = new ConcurrentHashMap<>();
                partition.forEach(pList -> {
                    req.setCaseStatus(MedCaseStatus.RESOLVED.getCode());
                    req.setMedNos(medCaseInfoDAO.selectMedNoByIdList(pList));
                    MedCaseInfo med = medCaseInfoDAO.selectByPrimaryKey(pList.get(0));
                    req.setApplyResult(med.getResolvedMsg());
                    try {
                        Boolean b = caseInfoFeignClient.medCaseUpDateStatus(req);
                        if(!b){
                            log.error("MediateCaseInfoService.extracted: update case status fail,return false。 param:{}", JSONObject.toJSONString(req));
                            return;
                        }
                    } catch (Exception e) {
                        log.error("MediateCaseInfoService.extracted: update case status error。 param:{}", JSONObject.toJSONString(req), e);
                        return;
                    }

                    MedCaseInfo update = new MedCaseInfo();
                    update.setCaseStatus(MedCaseStatus.RESOLVED.getCode());
                    update.setResolvedDate(new Date());
                    update.setResolvedOperatorId(userId);
                    update.setResolvedOperatorName(name);
                    update.setResolvedDate(new Date());
                    update.setResolvedWay(ResolvedWayEnum.MANUAL_CLOSING.getCode());
                    update.setMedStatus(medStatus);
                    update.setResolvedMsg(resolvedMsg);

                    List<String> oldStatus = Lists.newArrayList(MedCaseStatus.FILING.getCode(), MedCaseStatus.RESOLVED_APPLYING.getCode());
                    //防止有已修改的数据，导致后续流水重复新增，在修改之前，对ids数据再根据状态过滤一遍
                    List<Long> newIds =  medCaseInfoDAO.selectNewIdsByStatus(pList, oldStatus);

                    if(CollectionUtils.isEmpty(newIds)){
                        log.info("MediateCaseInfoService.extracted: datas is updated. param:{}", JSONObject.toJSONString(pList));
                        return;
                    }
                    List<Long> unExecutableIds = pList.stream().filter(id -> !newIds.contains(id)).collect(Collectors.toList());
                    if(!CollectionUtils.isNotEmpty(unExecutableIds)){
                        log.info("MediateCaseInfoService.extracted: datas is updated. param:{}", JSONObject.toJSONString(unExecutableIds));
                    }

                    count.addAndGet(medCaseInfoDAO.updateStatusByIds(newIds, oldStatus, update));
                    List<MedCaseTurnRecord> records = new ArrayList<>(pList.size());
                    for(Long id : newIds){
                        MedCaseInfo medCaseInfo = medCaseInfoDAO.selectByPrimaryKey(id);
                        if(Objects.isNull(medCaseInfo)){
                            log.error("MediateCaseInfoService.extracted: medCaseInfo is null. id:{}", id);
                            continue;
                        }
                        Date date = new Date();
                        MedCaseTurnRecord medCaseTurnRecord = medCaseTurnRecordConverter.MedCaseInfo2MedCaseTurnRecord(medCaseInfo);
                        medCaseTurnRecord.setOperatorName(name);
                        medCaseTurnRecord.setTurnType(MedCaseTurnRecordTurnTypeE.TURN_OUT.getCode());
                        medCaseTurnRecord.setAction(MedCaseTurnRecordActionE.MEDIATION_CLOSE.getCode());
                        medCaseTurnRecord.setId(null);
                        medCaseTurnRecord.setCreatedAt(date);
                        medCaseTurnRecord.setUpdatedAt(date);
                        try {
                            Long medOperatorId = medCaseInfo.getMedOperatorId();
                            if(Objects.nonNull(medOperatorId)){
                                String deptName = deptNameMap.get(medCaseInfo.getMedOperatorId());
                                if(StringUtils.isNotEmpty(deptName)){
                                    medCaseTurnRecord.setDeptName(deptName);
                                } else {
                                    String res = systemBasisFeignClient.selectDeptNameByUserId(medCaseInfo.getMedOperatorId()).getBody();
                                    medCaseTurnRecord.setDeptName(res);
                                    deptNameMap.put(medOperatorId, res);
                                }
                            }
                        } catch (Exception e) {
                            //不影响审批结果执行
                            log.error("MediateCaseInfoService.extracted: systemBasisFeignClient.selectDeptNameByUserId fail. id:{}", medCaseInfo.getMedOperatorId(), e);
                        }
                        records.add(medCaseTurnRecord);
                    }
                    medCaseTurnRecordDAO.batchInsertSelective(records);
                });
                log.info("MediateCaseInfoService.close updateStatusByIds.ApplyStatus:PASS. list.size:{}, count:{}", idList.size(), count.get());
                //审批成功状态修改后，新增调解案件流转表

            } else if(ApplyStatus.REJECT.name().equals(andAutoApproval.getApplyStatus()) || ApplyStatus.OVERDUE.name().equals(andAutoApproval.getApplyStatus())){
                AtomicInteger count = new AtomicInteger();
                List<List<Long>> partition = Lists.partition(idList, configs.getBatchSaveDataLimit());
                partition.forEach(pList -> {
                    req.setCaseStatus(MedCaseStatus.FILING.getCode());
                    req.setMedNos(medCaseInfoDAO.selectMedNoByIdList(pList));
                    req.setApplyResult("");
                    req.setMedStatus("");
                    try {
                        Boolean b = caseInfoFeignClient.medCaseUpDateStatus(req);
                        if(!b){
                            log.error("MediateCaseInfoService.extracted: update case status fail. param:{}", JSONObject.toJSONString(req));
                            return;
                        }
                    } catch (Exception e) {
                        log.error("MediateCaseInfoService.extracted: update case status error。 param:{}", JSONObject.toJSONString(req), e);
                        return;
                    }

                    MedCaseInfo update = new MedCaseInfo();
                    update.setCaseStatus(MedCaseStatus.FILING.getCode());
                    update.setResolvedMsg("");
                    update.setResolvedWay("");
                    update.setResolvedOperatorId(-1L);
                    update.setResolvedOperatorName("");
                    List<String> oldStatus = Lists.newArrayList(MedCaseStatus.FILING.getCode(), MedCaseStatus.RESOLVED_APPLYING.getCode());
                    count.addAndGet(medCaseInfoDAO.updateStatusByIds(pList, oldStatus, update));
                });
                log.info("MediateCaseInfoService.close updateStatusByIds.ApplyStatus:REJECT or OVERDUE. list.size:{}, count:{}", idList.size(), count.get());
            }
        } catch (Exception e) {
            log.warn("MediateCaseInfoService.close updateStatusByIds fail. param:{}", andAutoApproval, e);
            throw new CjjClientException(ResponseCode.MED_CASE_INFO_APPROVAL_FAIL.getCode(), ResponseCode.MED_CASE_INFO_APPROVAL_FAIL.getMsg());
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 获取审批结果
     * @param idList                List<Long>
     * @param approvalCreateReq     ApprovalCreateReq
     * @return                      ApprovalResultResp
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public ApprovalResultResp getApprovalResultResp(List<Long> idList, ApprovalCreateReq approvalCreateReq) {
        ApprovalResultResp andAutoApproval;
        AtomicInteger count = new AtomicInteger();
        List<List<Long>> partition = Lists.partition(idList, configs.getBatchSaveDataLimit());
        MedCaseInfo medCaseInfo = new MedCaseInfo();
        medCaseInfo.setCaseStatus(MedCaseStatus.RESOLVED_APPLYING.getCode());
        medCaseInfo.setResolvedMsg(approvalCreateReq.getApplyDescription());
        medCaseInfo.setResolvedOperatorId(UserContext.get().getUserId());
        medCaseInfo.setResolvedOperatorName(UserContext.get().getUserName());
        medCaseInfo.setResolvedWay(ResolvedWayEnum.MANUAL_CLOSING.getCode());
        partition.forEach(pList -> {
            List<String> oldStatus = Collections.singletonList(MedCaseStatus.FILING.getCode());
            count.addAndGet(medCaseInfoDAO.updateStatusByIds(pList, oldStatus, medCaseInfo));
        });
        log.info("MediateCaseInfoService.close updateStatusByIds.ApplyStatus:PENDING. list.size:{}, count:{}", idList.size(), count.get());
        try {
            andAutoApproval = aresPlusFeignClient.createAndAutoApproval(approvalCreateReq);
            log.info("MediateCaseInfoService.close createAndAutoApproval success. req:{}, resp:{}", approvalCreateReq, andAutoApproval);
            //判断审批结果
            if (andAutoApproval == null || StringUtils.isEmpty(andAutoApproval.getApplyNo())) {
                throw new CjjClientException(ResponseCode.MED_CASE_INFO_APPROVAL_FAIL.getCode(), ResponseCode.MED_CASE_INFO_APPROVAL_FAIL.getMsg());
            }
        } catch (Exception e) {
            log.warn("MediateCaseInfoService.close createAndAutoApproval fail. param:{}", approvalCreateReq, e);
            throw new CjjClientException(ResponseCode.MED_CASE_INFO_APPROVAL_FAIL.getCode(), ResponseCode.MED_CASE_INFO_APPROVAL_FAIL.getMsg());
        }
        return andAutoApproval;
    }
}
