package cn.caijiajia.collectioncore.job;

import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.AiTimbreJobCacheParamBo;
import cn.caijiajia.collectioncore.infrastructure.repository.aicc.OcSceneNodeConditionsMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.aicc.OcSceneNodesMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiTimbreCacheInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiTimbreInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicc.OcSceneNodeConditions;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicc.OcSceneNodes;
import cn.caijiajia.collectioncore.repository.AiTimbreRepository;
import cn.caijiajia.collectioncore.service.aicall.AiTimbreService;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import com.google.common.util.concurrent.RateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 文件名：AiTimbreCacheJob
 * 创建日期：2025/6/12
 * 作者：wangtianqi
 */
@Slf4j
@JobInfo(jobName = "aiTimbreCacheJob")
public class AiTimbreCacheJob extends JobExecutor {

    private static final int START_PAGE = 1;

    private static final int PAGE_SIZE = 500;

    private static final int PAGE_MAX = 500;

    @Autowired
    private AiTimbreRepository aiTimbreRepository;

    @Resource
    private OcSceneNodesMapper ocSceneNodesMapper;

    @Resource
    private OcSceneNodeConditionsMapper ocSceneNodeConditionsMapper;

    @Autowired
    private AiTimbreService aiTimbreService;

    @Autowired
    private Configs configs;


    // 创建一个每秒允许0.5个请求的限流器（即每2秒一个请求）
    private final RateLimiter rateLimiter = RateLimiter.create(1);

    @Override
    public JobResult execute(String externalData) {
        log.info("开始执行定时任务：aiTimbreCacheJob");
        Date startTime = getYesterday23h();
        Date endTime = getToday23h();
        List<AiTimbreInfo> onlineList = aiTimbreRepository.queryAiTimbreTaskOnline();
        List<String> onlineTimbreKeyList = onlineList.stream().map(AiTimbreInfo::getTimbreKey).collect(Collectors.toList());
        long jobStartTime = System.currentTimeMillis();
        if(CollectionUtils.isEmpty(onlineList)) {
            log.info("没有上线的数禾音色");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        if (StringUtils.isNotBlank(externalData)) {
            log.info("开始执行定时任务：aiTimbreCacheJob externalData:{}", externalData);
            AiTimbreJobCacheParamBo jobParam = JSONObject.parseObject(externalData, AiTimbreJobCacheParamBo.class);
            if(jobParam.getProgressTable() == 0) {
                cacheAllData(jobParam.getTimbreKeys(), jobParam.isForceRefresh(), 1, jobStartTime);
                cacheAllExtraData(jobParam.getTimbreKeys(), jobParam.isForceRefresh(), 1, jobStartTime);
            }
            if(jobParam.getProgressTable() == 1) {
                cacheAllData(jobParam.getTimbreKeys(), jobParam.isForceRefresh(), jobParam.getPage(), jobStartTime);
                cacheAllExtraData(jobParam.getTimbreKeys(), jobParam.isForceRefresh(), 1, jobStartTime);
            }
            if(jobParam.getProgressTable() == 2) {
                cacheAllExtraData(jobParam.getTimbreKeys(), jobParam.isForceRefresh(), jobParam.getPage(), jobStartTime);
            }
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }

        // 获取今日新增的音色: 上线状态且更新时间为今天
        List<AiTimbreInfo> pageInfo = aiTimbreRepository.queryAiTimbreTaskOnlineByUpdatedAt(startTime, endTime);
        if(CollectionUtils.isNotEmpty(pageInfo)) {
            List<String> timbreKeyList = pageInfo.stream().map(AiTimbreInfo::getTimbreKey).collect(Collectors.toList());
            // 说明有新增 新增的全量刷
            cacheAllData(timbreKeyList, false, 1, jobStartTime);
            cacheAllExtraData(timbreKeyList, false, 1, jobStartTime);
            onlineTimbreKeyList.removeAll(timbreKeyList);
        }
        if(CollectionUtils.isEmpty(onlineTimbreKeyList)) {
            log.info("没有需要缓存的数禾音色");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        // 文本缓存
        List<String> nodeTextList = new ArrayList<>();
        // 剩余的音色增量刷
        Condition<OcSceneNodes> condition = new Condition<>(OcSceneNodes.class);
        condition.and().andEqual(OcSceneNodes::getDeleted, 0);
        condition.and().andBetween(OcSceneNodes::getUpdatedAt, startTime, endTime);
        List<OcSceneNodes> nodes = ocSceneNodesMapper.findAllByConditionHints(condition, new Hints<>().limit(0, PAGE_SIZE).addSort("id", Direction.ASC));
        handleNodeText(nodeTextList, nodes, onlineTimbreKeyList, false);
        // 需要分页查询
        if(nodes.size() == START_PAGE) {
            for (int i = START_PAGE; i <= PAGE_MAX; i++) {
                Condition<OcSceneNodes> batchCondition = new Condition<>(OcSceneNodes.class);
                batchCondition.and().andBetween(OcSceneNodes::getUpdatedAt, startTime, endTime);
                batchCondition.and().andEqual(OcSceneNodes::getDeleted, 0);
                List<OcSceneNodes> queryPage = ocSceneNodesMapper.findAllByConditionHints(batchCondition, new Hints<>().limit(i * PAGE_SIZE, PAGE_SIZE).addSort("id", Direction.ASC));
                if(CollectionUtils.isEmpty(queryPage)) {
                    break;
                }
                handleNodeText(nodeTextList, queryPage, onlineTimbreKeyList, false);
            }
        }
        // 剩余的音色增量刷
        Condition<OcSceneNodeConditions> extCondition = new Condition<>(OcSceneNodeConditions.class);
        extCondition.and().andBetween(OcSceneNodeConditions::getUpdatedAt, startTime, endTime);
        List<OcSceneNodeConditions> extNodes = ocSceneNodeConditionsMapper.findAllByConditionHints(extCondition, new Hints<>().limit(0, PAGE_SIZE).addSort("id", Direction.ASC));
        handleExtraText(nodeTextList, extNodes, onlineTimbreKeyList, false);
        // 需要分页查询
        if(nodes.size() == START_PAGE) {
            for (int i = START_PAGE; i <= PAGE_MAX; i++) {
                Condition<OcSceneNodeConditions> extBatchCondition = new Condition<>(OcSceneNodeConditions.class);
                extBatchCondition.and().andBetween(OcSceneNodeConditions::getUpdatedAt, startTime, endTime);
                List<OcSceneNodeConditions> queryPage = ocSceneNodeConditionsMapper.findAllByConditionHints(extBatchCondition, new Hints<>().limit(i * PAGE_SIZE, PAGE_SIZE).addSort("id", Direction.ASC));
                if(CollectionUtils.isEmpty(queryPage)) {
                    break;
                }
                handleExtraText(nodeTextList, queryPage, onlineTimbreKeyList, false);
            }
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


    private void cacheAllData(List<String> timbreKeyList, boolean forceRefresh, int progressPage, long jobStartTime) {
        Condition<OcSceneNodes> condition = new Condition<>(OcSceneNodes.class);
        condition.and().andEqual(OcSceneNodes::getDeleted, 0);
        PageHelper.clearPage();
        PageHelper.startPage(progressPage, PAGE_SIZE);
        List<String> nodeTextList = new ArrayList<>();
        Page<OcSceneNodes> pageData = (Page<OcSceneNodes>)ocSceneNodesMapper.findAllByConditionHints(condition, new Hints<>().addSort("id", Direction.ASC));
        log.info("开始查询第[{}]页数据, 一共{} 页", progressPage, pageData.getPages());
        handleNodeText(nodeTextList, pageData, timbreKeyList, forceRefresh);
        Long max = pageData.stream().mapToLong(OcSceneNodes::getId).max().orElse(0L);
        int pageNum = progressPage + 1;
        do {
            log.info("开始查询第[{}]页数据, 已有：{} 条文本", pageNum, nodeTextList.size());
            Condition<OcSceneNodes> batchCondition = new Condition<>(OcSceneNodes.class);
            batchCondition.and().andEqual(OcSceneNodes::getDeleted, 0);
            batchCondition.and().andGreaterThan(OcSceneNodes::getId, max);
            log.info("查询条件：{}", batchCondition);
            List<OcSceneNodes> queryPage = ocSceneNodesMapper.findAllByConditionHints(batchCondition, new Hints<>().limit(PAGE_SIZE).addSort("id", Direction.ASC));
            handleNodeText(nodeTextList, queryPage, timbreKeyList, forceRefresh);
            max = queryPage.stream().mapToLong(OcSceneNodes::getId).max().orElse(0L);
            pageNum++;
            log.info("已处理第[{}]页，当前页{}条，累计{}条",
                    pageNum, pageData.size(), nodeTextList.size());
            // 判断执行时间是否超过 8小时
            if (System.currentTimeMillis() - jobStartTime > configs.getTtsCacheJobRunLimit() * 60 * 60 * 1000) {
                log.info("缓存任务执行时间超过限制，取消缓存, 当前表:oc_scene_nodes 下次执行page页码 page:{}", pageNum);
                throw new RuntimeException("缓存任务执行时间超过8小时，取消缓存");
            }
        } while (pageNum < pageData.getPages());

        log.info("缓存完成 共：{} 条文本", nodeTextList.size());
    }




    private void handleNodeText(List<String> nodeTextList, List<OcSceneNodes> pageData, List<String> timbreKeyList, boolean forceRefresh) {
        if (CollectionUtils.isEmpty(pageData)) {
            return;
        }
        for (OcSceneNodes ocSceneNodes : pageData) {
            String nodeText = ocSceneNodes.getDefSpeech();
            if (!checkNodeText(nodeText)) {
                continue;
            }
            if (nodeTextList.contains(nodeText)) {
                continue;
            }
            nodeTextList.add(nodeText);
            for (String timbreKey : timbreKeyList) {
                cache(timbreKey, nodeText, forceRefresh);
            }
        }
    }

    private void cache(String timbreKey, String nodeText, boolean forceRefresh) {
        // 发送ws模型侧缓存请求
        String cacheResp = aiTimbreService.refreshJobCache(timbreKey, nodeText, forceRefresh);
        if (StringUtils.isNotEmpty(cacheResp) && cacheResp.contains("Audio exists in cache")) {
            log.info("缓存结果：{}", cacheResp);
            return;
        }
        // 正则表达式: \[ 匹配左中括号，.*? 匹配任意字符(非贪婪模式)，\] 匹配右中括号
        String cacheLength = nodeText.replaceAll("\\[.*?\\]", "");
        int limit = (cacheLength.length() / configs.getTtsCacheLimit()) + 1;
        // 执行限流操作
        rateLimiter.acquire(limit);
        log.info("触发限流， 缓存结果：{}", cacheResp);
    }



    private boolean checkNodeText(String nodeText) {
        if (StringUtils.isBlank(nodeText)) {
            return false;
        }
        return true;
    }






    // 获取前一天晚上11点的Date对象
    private static Date getYesterday23h() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -1); // 减一天
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    // 获取今天晚上11点的Date对象
    private static Date getToday23h() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 22);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999); // 设置为最大毫秒值
        return calendar.getTime();
    }



    private void cacheAllExtraData(List<String> timbreKeyList, boolean forceRefresh, int progressPage, long jobStartTime) {
        PageHelper.clearPage();
        PageHelper.startPage(progressPage, PAGE_SIZE);
        List<String> nodeTextList = new ArrayList<>();
        Page<OcSceneNodeConditions> pageData = (Page<OcSceneNodeConditions>)ocSceneNodeConditionsMapper.findAllHints(new Hints<>().addSort("id", Direction.ASC));
        log.info("开始查询第[{}]页数据, 一共{} 页", progressPage, pageData.getPages());
        handleExtraText(nodeTextList, pageData, timbreKeyList, forceRefresh);
        Long max = pageData.stream().mapToLong(OcSceneNodeConditions::getId).max().orElse(0L);
        int pageNum = progressPage + 1;
        do {
            log.info("开始查询第[{}]页数据, 已有：{} 条文本", pageNum, nodeTextList.size());
            Condition<OcSceneNodeConditions> batchCondition = new Condition<>(OcSceneNodeConditions.class);
            batchCondition.and().andGreaterThan(OcSceneNodeConditions::getId, max);
            log.info("查询条件：{}", batchCondition);
            List<OcSceneNodeConditions> queryPage = ocSceneNodeConditionsMapper.findAllByConditionHints(batchCondition, new Hints<>().limit(PAGE_SIZE).addSort("id", Direction.ASC));
            handleExtraText(nodeTextList, queryPage, timbreKeyList, forceRefresh);
            max = queryPage.stream().mapToLong(OcSceneNodeConditions::getId).max().orElse(0L);
            pageNum++;
            log.info("已处理第[{}]页，当前页{}条，累计{}条",
                    pageNum, pageData.size(), nodeTextList.size());
            // 判断执行时间是否超过 8小时
            if (System.currentTimeMillis() - jobStartTime > configs.getTtsCacheJobRunLimit() * 60 * 60 * 1000) {
                log.info("缓存任务执行时间超过限制，取消缓存, 当前表:oc_scene_node_condition 下次执行page页码 page:{}", pageNum);
                throw new RuntimeException("缓存任务执行时间超过8小时，取消缓存");
            }
        } while (pageNum < pageData.getPages());

        log.info("缓存完成 共：{} 条文本", nodeTextList.size());
    }



    private void handleExtraText(List<String> nodeTextList, List<OcSceneNodeConditions> pageData, List<String> timbreKeyList, boolean forceRefresh) {
        if (CollectionUtils.isEmpty(pageData)) {
            return;
        }
        for (OcSceneNodeConditions ocSceneNodes : pageData) {
            String nodeText = ocSceneNodes.getBroadText();
            if (!checkNodeText(nodeText)) {
                continue;
            }
            if (nodeTextList.contains(nodeText)) {
                continue;
            }
            nodeTextList.add(nodeText);
            for (String timbreKey : timbreKeyList) {
                cache(timbreKey, nodeText, forceRefresh);
            }
        }
    }

}