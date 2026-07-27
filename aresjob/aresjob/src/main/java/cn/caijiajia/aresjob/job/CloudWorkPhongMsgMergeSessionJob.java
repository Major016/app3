package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import cn.caijiajia.aresjob.ares.domain.PlcSmsRecord;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcSmsRecordMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.collectioncore.common.req.CloudWorkPhoneMsgSessionReq;
import cn.caijiajia.collectioncore.feignclient.WorkPhoneFeignClient;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 贷后云手机短信会话归并job
 */
@Slf4j
@JobInfo(jobName = "cloudWorkPhongMsgMergeSessionJob")
public class CloudWorkPhongMsgMergeSessionJob extends JobExecutor {
    @Resource
    private Configs configs;
    @Resource
    private PlcSmsRecordMapper plcSmsRecordMapper;
    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource
    private WorkPhoneFeignClient workPhoneFeignClient;

    private Map<String, String> caseNumberUidCache;

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        caseNumberUidCache = new HashMap<>();
        //获取昨天0点时间
        Calendar cal = Calendar.getInstance();
        cal.set(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH), 0, 0, 0);
        Date todayZero = cal.getTime();
        cal.set(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH) - 1, 0, 0, 0);
        Date yesterdayZero = cal.getTime();

        Integer totalCount = plcSmsRecordMapper.totalCount(yesterdayZero, todayZero, configs.getMergeSessionConfig().getCloudWorkPhoneChannel(), shardingContext.getShardingTotal(), shardingContext.getShardingItem());
        if (totalCount == null || totalCount == 0) {
            log.info("前一日无云短信记录或当前分片无数据");
            return JobResult.success();
        }
        int pageSize = configs.getMergeSessionConfig().getPageSize() == null ? 1000 : configs.getMergeSessionConfig().getPageSize();
        long pageTotalNum = (totalCount % pageSize) == 0 ? (totalCount / pageSize) : (totalCount / pageSize + 1);
        List<PlcSmsRecord> msgContainers = new ArrayList<>();
        int startIndex = 0;
        for (int i = 0; i < pageTotalNum; i++) {
            List<PlcSmsRecord> tempList = plcSmsRecordMapper.pageDetail(yesterdayZero, todayZero, configs.getMergeSessionConfig().getCloudWorkPhoneChannel(), shardingContext.getShardingTotal(), shardingContext.getShardingItem(), startIndex, pageSize);
            msgContainers.addAll(tempList);
            startIndex += pageSize;
        }
        if (CollectionUtils.isEmpty(msgContainers)) {
            log.info("msgContainers isEmpty");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }

        Map<String, List<PlcSmsRecord>> sessionMap = msgContainers.parallelStream()
                .collect(Collectors.groupingBy(o -> (o.getPhone() + o.getOperatorId() + o.getCaseNumber()), Collectors.toList()));

        log.info("昨日云短信session会话数:{}", sessionMap.size());
        sessionMap.forEach((sessionKey, sessionDetails) -> {
                    try {
                        log.info("sessionKey:{},sessionDetails:{}", sessionKey, JSON.toJSONString(sessionDetails));
                        CloudWorkPhoneMsgSessionReq msgSessionReq = CloudWorkPhoneMsgSessionReq.builder()
                                .uid(this.getUid(sessionDetails.get(0).getCaseNumber()))
                                .mobile(sessionDetails.get(0).getPhone())
                                .staffId(sessionDetails.get(0).getOperatorRealName())
                                .beginTime(sessionDetails.get(0).getCreatedAt())
                                .endTime(sessionDetails.get(sessionDetails.size() - 1).getCreatedAt())
                                .sessionDetails(sessionDetails.stream().map(item -> {
                                    CloudWorkPhoneMsgSessionReq.SessionDetail sessionDetail = new CloudWorkPhoneMsgSessionReq.SessionDetail();
                                    sessionDetail.setContent(item.getSmsContent());
                                    sessionDetail.setContentType("text");
                                    sessionDetail.setExternalId(item.getId().toString());
                                    sessionDetail.setRole("SEND".equals(item.getSmsType()) ? "s" : "c");
                                    sessionDetail.setSendTime(item.getCreatedAt());
                                    return sessionDetail;
                                }).collect(Collectors.toList()))
                                .build();
                        workPhoneFeignClient.pushMsgSession(msgSessionReq);
                    } catch (Exception e) {
                        log.warn("sessionKey,{}会话推送失败", sessionKey, e);
                    }
                }
        );
        //清空JVM缓存
        caseNumberUidCache=null;
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private String getUid(String caseNumber) {
        if (StringUtils.isBlank(caseNumber)) {
            return "";
        }
        if (caseNumberUidCache.containsKey(caseNumber)) {
            return caseNumberUidCache.get(caseNumber);
        }
        PlcCaseInfo caseInfo = plcCaseInfoMapper.findByCaseNumber(caseNumber);
        String uid = Objects.nonNull(caseInfo) ? caseInfo.getUid() : "";
        if (StringUtils.isNotBlank(uid)){
            caseNumberUidCache.put(caseNumber, uid);
        }
        return uid;
    }

}
