package cn.caijiajia.collectionmeasure.application.service.badge;

import cn.caijiajia.collectionmeasure.application.converter.BadgeConverter;
import cn.caijiajia.collectionmeasure.domain.enums.BadgeAchieveRecordStatusEnum;
import cn.caijiajia.collectionmeasure.domain.enums.BadgeAdornStatusEnum;
import cn.caijiajia.collectionmeasure.domain.enums.RedisLockKey;
import cn.caijiajia.collectionmeasure.domain.enums.ResponseCode;
import cn.caijiajia.collectionmeasure.dto.req.BadgeOthersHaveReq;
import cn.caijiajia.collectionmeasure.dto.req.BadgeTeamHaveReq;
import cn.caijiajia.collectionmeasure.dto.resp.BadgeShowResp;
import cn.caijiajia.collectionmeasure.dto.resp.MyAdornBadgeResp;
import cn.caijiajia.collectionmeasure.dto.resp.SelfAndTeamBadgeShowResp;
import cn.caijiajia.collectionmeasure.dto.resp.SelfBadgeShowResp;
import cn.caijiajia.collectionmeasure.dto.vo.BadgeShowVo;
import cn.caijiajia.collectionmeasure.infrastructure.dao.*;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.*;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.curator.shaded.com.google.common.collect.Lists;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 徽章佩戴服务
 * @author admin
 */
@Service
@Slf4j
public class BadgeWearService {

    @Resource
    private BadgeWearRecordDAO badgeWearRecordDAO;

    @Resource
    private BadgeAchieveRecordDAO badgeAchieveRecordDAO;

    @Resource
    private BadgeBaseInfoDAO badgeBaseInfoDAO;

    @Resource
    private BadgeAchieveTaskDetailDAO badgeAchieveTaskDetailDAO;

    @Resource
    private BadgeAchieveTaskDAO badgeAchieveTaskDAO;

    @Resource
    private DistributedLock distributedLock;

    @Resource
    private BadgeConverter badgeConverter;

    @Resource
    private BadgeTransactionalService badgeTransactionalService;


    /**
     * 获取用户佩戴的徽章
     *
     * @param userName   用户名
     * @param tenantCode 业务线(租户)
     * @param count      获取数量
     * @param wearTypes  佩戴类型
     * @return List<BadgeShowResp>
     */
    public List<MyAdornBadgeResp> myBadgeAdorn(String userName, String tenantCode, Integer count, List<Integer> wearTypes) {
        log.info("my badge adorn。 userName:{}, tenantCode:{}, count:{}, wearTypes:{}", userName, tenantCode, count, wearTypes);
        //判断参数不能为空
        if (StringUtils.isEmpty(userName) || StringUtils.isEmpty(tenantCode) || count == null || CollectionUtils.isEmpty(wearTypes)) {
            log.info("userName or tenantCode or count or wearTypes is null。 userName:{}, tenantCode:{}, count:{}, wearTypes:{}", userName, tenantCode, count, wearTypes);
            throw new CjjClientException(ResponseCode.MY_BADGE_ADORN_ERROR.getCode(), ResponseCode.MY_BADGE_ADORN_ERROR.getMsg());
        }
        List<MyAdornBadgeResp> myAdornBadgeResps = new java.util.ArrayList<>();
        //查询用户佩戴的所有徽章
        List<String> badgeKeys = badgeWearRecordDAO.getBadgeKeysByName(userName, tenantCode, count, wearTypes);
        //判断是否为空
        if (CollectionUtils.isNotEmpty(badgeKeys)) {
            //根据徽章key获取对应的徽章记录数据
            for (String badgeKey : badgeKeys) {
                //状态必须是3，已领取
                MyAdornBadgeResp record =  badgeAchieveRecordDAO.getBadgeShowNameAndUrl(badgeKey, tenantCode);
                if(Objects.nonNull(record)){
                    myAdornBadgeResps.add(record);
                }
            }
        }
        return myAdornBadgeResps;
    }

    /**
     * 获取他人佩戴的徽章
     *
     * @param req req
     * @return List<BadgeShowResp>
     */
    public List<BadgeShowResp> getOthersBadgeHave(BadgeOthersHaveReq req) {
        log.info("get others badge have。 userName:{}, count:{}, tenantCode:{}, wearTypes:{}, underlingNames:{}", req.getUserName(), req.getCount(), req.getTenantCode(), req.getWearTypes(), req.getUnderlingNames());
        String userName = req.getUserName();
        Integer count = req.getCount();
        String tenantCode = req.getTenantCode();
        List<Integer> wearTypes = req.getWearTypes();
        //先判断用户名是否为空
        if (StringUtils.isEmpty(userName)) {
            throw new CjjClientException(ResponseCode.USER_NAME_IS_NULL.getCode(), ResponseCode.USER_NAME_IS_NULL.getMsg());
        }
        List<BadgeShowResp> badgeShowResps = new ArrayList<>();
        //根据用户名查询佩戴徽章信息
        List<BadgeShowVo> vos = badgeWearRecordDAO.getBadgeShowDataByBadgeKeys(userName, tenantCode, count, wearTypes);
        if (CollectionUtils.isNotEmpty(vos)) {
            //获取发放时间 如果是个人就去最新的发放时间  如果是团队就取最旧的发放时间
            //现在可以直接根据badgeSerial获取徽章 把vos中的badgeSerial转换成list
            List<String> badgeSerials = vos.stream().map(BadgeShowVo::getBadgeSerial).collect(Collectors.toList());
            List<BadgeAchieveRecord> badgeAchieveRecords = badgeAchieveRecordDAO.getGrantDateByBadgeSerials(badgeSerials);
            //判断是否为空
            if (CollectionUtils.isNotEmpty(badgeAchieveRecords)) {
                //把badgeAchieveRecords转换成map，key是badgeSerial，value是发放时间
                Map<String, Date> badgeSerialGrantDateMap = badgeAchieveRecords.stream().collect(Collectors.toMap(BadgeAchieveRecord::getAchieveNo, BadgeAchieveRecord::getGrantDate));
                for (BadgeShowVo vo : vos) {
                    Date date = badgeSerialGrantDateMap.get(vo.getBadgeSerial());
                    vo.setGrantDate(date);
                }
            }
            badgeShowResps = badgeConverter.toBadgeShowRespList(vos);
            //判断是否为空
            if (CollectionUtils.isNotEmpty(badgeShowResps)) {
                badgeShowResps.forEach(e -> {
                    e.setBadgeAdornStatus(BadgeAdornStatusEnum.WEAR.getCode());
                    e.setBadgeAdornStatusDesc(BadgeAdornStatusEnum.WEAR.getDesc());
                });
            }
            badgeShowResps = badgeShowResps.stream()
                    .sorted(Comparator
                            .comparing((BadgeShowResp r) -> r.getGrantDate(), Comparator.nullsLast(Comparator.reverseOrder()))
                    )
                    .collect(Collectors.toList());
        }
        return badgeShowResps;
    }

    /**
     * 获取徽章
     * @param badgeSerial       徽章流水号
     * @param userName          用户名
     */
    public void getbadge(String badgeSerial, String userName) {
        log.info("get badge。 badgeSerial:{}, userName:{}", badgeSerial, userName);
        //字段都不能为空
        if (StringUtils.isEmpty(badgeSerial) || StringUtils.isEmpty(userName)) {
            log.info("badgeSerial or userName is null。 badgeSerial:{}, userName:{}", badgeSerial, userName);
            throw new CjjClientException(ResponseCode.BADGE_GET_ERROR.getCode(), ResponseCode.BADGE_GET_ERROR.getMsg());
        }
        //先判断数据的状态对不对
        BadgeAchieveRecordExample badgeAchieveRecordExample = new BadgeAchieveRecordExample();
        badgeAchieveRecordExample.createCriteria().andAchieveNoEqualTo(badgeSerial);
        List<BadgeAchieveRecord> badgeAchieveRecords = badgeAchieveRecordDAO.selectByExample(badgeAchieveRecordExample);
        if(CollectionUtils.isEmpty(badgeAchieveRecords)){
            log.info("badgeSerial is not exist。 badgeSerial:{}", badgeSerial);
            throw new CjjClientException(ResponseCode.BADGE_GET_ERROR.getCode(), ResponseCode.BADGE_GET_ERROR.getMsg());
        }
        BadgeAchieveRecord badgeAchieveRecord = badgeAchieveRecords.get(0);
        String code = BadgeAchieveRecordStatusEnum.ISSUED.getCode();
        Byte oldStatus = Byte.valueOf(code);
        if(!Objects.equals(badgeAchieveRecord.getStatus(), oldStatus)){
            log.info("badgeSerial status is not RECEIVED。 badgeSerial:{}, status:{}", badgeSerial, badgeAchieveRecord.getStatus());
            throw new CjjClientException(ResponseCode.BADGE_GET_ERROR.getCode(), ResponseCode.BADGE_GET_ERROR.getMsg());
        }
        //开始更新数据 先加锁
        String redisKey = RedisLockKey.USER_BADGE_STATUS_UPDATE.getCode() + badgeSerial;
        distributedLock.lock(RedisLockKey.USER_BADGE_STATUS_UPDATE.getCode() + badgeSerial);
        try {
            Byte newStatus = Byte.valueOf(BadgeAchieveRecordStatusEnum.RECEIVED.getCode());
            int res = badgeAchieveRecordDAO.updateStatusByReceived(badgeSerial, newStatus, oldStatus, userName);
            if(res != 1){
                log.info("update badge status fail。 badgeSerial:{}, userName:{}", badgeSerial, userName);
                throw new CjjClientException(ResponseCode.BADGE_GET_ERROR.getCode(), ResponseCode.BADGE_GET_ERROR.getMsg());
            }
        } catch (Exception e) {
            log.warn("update badge status error。 badgeSerial:{}, userName:{}", badgeSerial, userName, e);
        } finally {
            distributedLock.unlock(redisKey);
        }
    }


    /**
     * 佩戴/摘下徽章
     *
     * @param badgeSerial 徽章流水号
     * @param badgeKey    徽章key
     * @param adornStatus 佩戴状态 0是摘下，1是佩戴
     * @param userName    用户名
     * @param wearType    佩戴类型
     * @param tenantCode  业务线(租户)
     * @param maxCount    最多佩戴数量
     */
    public void isAdornbadge(String badgeSerial, String badgeKey, Integer adornStatus, String userName, Integer wearType, String tenantCode, Integer maxCount) {
        log.info("isAdornbadge start。 badgeSerial:{}, badgeKey:{}, adornStatus:{}, userName:{}, wearType:{}, tenantCode:{}", badgeSerial, badgeKey, adornStatus, userName, wearType, tenantCode);
        //字段都不能为空， adornStatus必须为0或者1
        if (StringUtils.isEmpty(badgeKey) || StringUtils.isEmpty(userName) || adornStatus == null || !(adornStatus == 0 || adornStatus == 1) || wearType == null || StringUtils.isEmpty(tenantCode)) {
            log.info("badgeKey or userName is null， adornStatus is fail。 badgeKey:{}, userName:{}, adornStatus:{}, tenantCode:{}, wearType:{}", badgeKey, userName, adornStatus, tenantCode, wearType);
            throw new CjjClientException(ResponseCode.BADGE_WEAR_ERROR.getCode(), ResponseCode.BADGE_WEAR_ERROR.getMsg());
        }
        //badgeSerial为必填
        if(StringUtils.isEmpty(badgeSerial)){
            log.info("wearType is 1, badgeSerial is null。 badgeSerial:{}", badgeSerial);
            throw new CjjClientException(ResponseCode.BADGE_WEAR_ERROR.getCode(), ResponseCode.BADGE_WEAR_ERROR.getMsg());
        }

        String redisKey = RedisLockKey.USER_BADGE_WEAR_UPDATE.getCode() + badgeSerial + userName + wearType;
        distributedLock.lock(redisKey);
        try {
            //先到佩戴表获取对应数据 团队模式查询的时候不用badgeSerial
            BadgeWearRecord record = new BadgeWearRecord();
            if( 1 == wearType){
                record = badgeWearRecordDAO.getWearRecordByKeyAndWearTypeAndUserName(badgeSerial, badgeKey, userName, wearType, tenantCode);
            } else {
                record = badgeWearRecordDAO.getWearRecordByKeyAndWearTypeAndUserName(null, badgeKey, userName, wearType, tenantCode);
            }
            //根据佩戴的状态不同，执行不同的逻辑
            if (adornStatus == 0) {
                //0是摘下，说明record是必须有值的
                if (record == null) {
                    log.info("wearRecord is null。 badgeSerial:{}, badgeKey:{}, userName:{}, wearType:{}, tenantCode:{}", badgeSerial, badgeKey, userName, wearType, tenantCode);
                    throw new CjjClientException(ResponseCode.BADGE_WEAR_ERROR.getCode(), "该徽章已经不是佩戴状态，不能取消佩戴！");
                }
                badgeTransactionalService.cancelWearBadge(record);
            } else {
                //佩戴前判断数量
                BadgeWearRecordExample badgeWearRecordExample = new BadgeWearRecordExample();
                badgeWearRecordExample.createCriteria().andUserNameEqualTo(userName).andTenantCodeEqualTo(tenantCode);
                int count = badgeWearRecordDAO.countByExample(badgeWearRecordExample);
                if (count >= maxCount) {
                    log.info("user badge wear count is max。 badgeSerial:{}, badgeKey:{}, userName:{}, wearType:{}, maxCount:{}, tenantCode:{}", badgeSerial, badgeKey, userName, wearType, maxCount, tenantCode);
                    throw new CjjClientException(ResponseCode.BADGE_WEAR_ERROR.getCode(), "您已达到佩戴上限:"+ maxCount +" ！");
                }

                //1是佩戴，说明record是必须为空的
                if (record != null) {
                    log.info("wearRecord is not null。 badgeSerial:{}, badgeKey:{}, userName:{}, wearType:{}, tenantCode:{}", badgeSerial, badgeKey, userName, wearType, tenantCode);
                    throw new CjjClientException(ResponseCode.BADGE_WEAR_ERROR.getCode(), "该徽章已经是佩戴中，请不要重复佩戴！");
                }
                //不存在，执行添加然后执行添加log表
                Date now = new Date();
                BadgeWearRecord badgeWearRecord = new BadgeWearRecord();
                badgeWearRecord.setAchieveNo(badgeSerial);
                badgeWearRecord.setBadgeKey(badgeKey);
                badgeWearRecord.setUserName(userName);
                badgeWearRecord.setWearTime(now);
                badgeWearRecord.setWearType(wearType.byteValue());
                badgeWearRecord.setTenantCode(tenantCode);
                badgeWearRecord.setCreatedAt(now);
                badgeWearRecord.setUpdatedAt(now);
                badgeWearRecord.setCreatedBy(userName);
                badgeWearRecord.setUpdatedBy(userName);
                badgeTransactionalService.wearBadge(badgeWearRecord);
            }
        } finally {
            distributedLock.unlock(redisKey);
        }

    }

    /**
     * 获取我的未完成的徽章
     * @param userName  userName
     * @param tenantCode  tenantCode
     * @return List<BadgeShowResp>
     */
    public List<BadgeShowResp> mybadgeNotHave(String userName, String tenantCode) {
        log.info("mybadgeNotHave start. userName:{}, tenantCode:{}", userName, tenantCode);
        //参数不能为空
        if (StringUtils.isEmpty(userName) || StringUtils.isEmpty(tenantCode)) {
            log.info("mybadgeNotHave param is empty. userName:{}, tenantCode:{}", userName, tenantCode);
            throw new CjjClientException(ResponseCode.GET_NOT_HAVE_BADGE_ERROR.getCode(), ResponseCode.GET_NOT_HAVE_BADGE_ERROR.getMsg());
        }
        List<BadgeShowResp> resList = new ArrayList<>();
        //先获取所有运行中且运行有效时间之内的徽章配置
        List<BadgeShowVo> vos = badgeBaseInfoDAO.getBadgeShowDataByEffectiveTime(new Date(), tenantCode);
        if (CollectionUtils.isEmpty(vos)) {
            log.info("mybadgeNotHave getBadgeShowDataByEffectiveTime is null. userName:{}, tenantCode:{}", userName, tenantCode);
            return resList;
        }
        List<BadgeShowVo> notHaveVo = new ArrayList<>();
        //然后获取用户已经拥有的徽章（已发放，已领取）
        List<String> haveBadgeKeys = getHaveBadgeKeys(userName, tenantCode);
        //判断哪些没有，如果haveBadgeKeys为空说明都没有
        if (CollectionUtils.isEmpty(haveBadgeKeys)) {
            notHaveVo = vos;
        } else {
            for (BadgeShowVo vo : vos) {
                if (!haveBadgeKeys.contains(vo.getBadgeKey())) {
                    notHaveVo.add(vo);
                }
            }
        }
        //过滤后判断是否为空
        if (CollectionUtils.isEmpty(notHaveVo)) {
            log.info("mybadgeNotHave no badge. userName:{}, tenantCode:{}", userName, tenantCode);
            return resList;
        }
        resList = badgeConverter.toBadgeShowRespList(notHaveVo);
        List<String> keys = notHaveVo.stream().map(BadgeShowVo::getBadgeKey).collect(Collectors.toList());
        List<String> taskIds = new ArrayList<>();
        //说明有未获取的徽章 需要用户达成值
        for (String key : keys) {
            String taskId = badgeAchieveTaskDAO.getFirstTaskIdByBadgeKey(key);
            //不为空，添加到list中
            if (StringUtils.isNotEmpty(taskId)) {
                taskIds.add(taskId);
            }
        }

        //如果为空，说明没有实跑成功，那么用户达成值都是空
        if (CollectionUtils.isEmpty(taskIds)) {
            log.info("mybadgeNotHave no badge achieve task. userName:{}, tenantCode:{}, keys:{}", userName, tenantCode, keys);
            return resList;
        }
        //然后根据taskId和username回去对应的用户达成值
        List<BadgeAchieveTaskDetail> realRunPlanResultByTaskIds = badgeAchieveTaskDetailDAO.getRealRunPlanResultByTaskIds(taskIds, userName);
        //如果为空直接返回
        if (CollectionUtils.isEmpty(realRunPlanResultByTaskIds)) {
            log.info("mybadgeNotHave no badge achieve task result. userName:{}, tenantCode:{}, taskIds:{}", userName, tenantCode, taskIds);
            return resList;
        }
        //如果不为空，说明有达成值 进行拼装
        Map<String, String> keysMap = realRunPlanResultByTaskIds.stream().collect(Collectors.toMap(BadgeAchieveTaskDetail::getBadgeKey, BadgeAchieveTaskDetail::getPlanResult));
        resList.forEach(badgeShowResp -> {
            badgeShowResp.setUserAchievement(keysMap.get(badgeShowResp.getBadgeKey()));
        });
        //然后再根据badgeKey升序
        resList.sort(Comparator.comparing(BadgeShowResp::getBadgeKey));
        return resList;
    }

    /**
     * 获取用户已经拥有的徽章
     * @param userName  userName
     * @param tenantCode  tenantCode
     * @return List<String>
     */
    private List<String> getHaveBadgeKeys(String userName, String tenantCode) {
        //然后获取用户已经拥有的徽章（已发放，已领取）
        String issuedCode = BadgeAchieveRecordStatusEnum.ISSUED.getCode();
        String receivedCode = BadgeAchieveRecordStatusEnum.RECEIVED.getCode();
        ArrayList<Byte> statusList = Lists.newArrayList(Byte.valueOf(issuedCode), Byte.valueOf(receivedCode));

        BadgeAchieveRecordExample example = new BadgeAchieveRecordExample();
        example.createCriteria().andUserNameEqualTo(userName)
                .andTenantCodeEqualTo(tenantCode)
                        .andStatusIn(statusList);
        List<BadgeAchieveRecord> badgeAchieveRecords = badgeAchieveRecordDAO.selectByExample(example);
        if (CollectionUtils.isEmpty(badgeAchieveRecords)){
            return Lists.newArrayList();
        }
        return badgeAchieveRecords.stream().map(BadgeAchieveRecord::getBadgeKey).collect(Collectors.toList());
    }

    /**
     * 获取我的徽章展示
     * @param userName  userName
     * @param tenantCode  tenantCode
     * @param count  count
     * @return SelfBadgeShowResp
     */
    public SelfBadgeShowResp myBadgeShow(String userName, String tenantCode, Integer count) {
        log.info("myBadgeShow start. userName:{}, tenantCode:{}, count:{}", userName, tenantCode, count);
        //参数不能为空
        if (StringUtils.isEmpty(userName) || StringUtils.isEmpty(tenantCode)) {
            log.info("myBadgeShow param is empty. userName:{}, tenantCode:{}", userName, tenantCode);
            throw new CjjClientException(ResponseCode.MY_BADGE_SHOW_ERROR.getCode(), ResponseCode.MY_BADGE_SHOW_ERROR.getMsg());
        }
        SelfBadgeShowResp selfBadgeShowResp = new SelfBadgeShowResp();
        List<BadgeShowResp> resList = new ArrayList<>();
        //获取该用户所有已经获得的徽章
        List<BadgeShowVo> vos = badgeAchieveRecordDAO.getBadgeShowDataByUserName(userName, tenantCode);
        //如果没有获得任何徽章，则返回空
        if (CollectionUtils.isEmpty(vos)) {
            log.info("myBadgeShow no badge. userName:{}, tenantCode:{}", userName, tenantCode);
            selfBadgeShowResp.setSelfShowResp(resList);
            return selfBadgeShowResp;
        }
        //如果有徽章，把徽章分为几种状态，已佩戴，未佩戴，未领取
        Byte issued = Byte.valueOf(BadgeAchieveRecordStatusEnum.ISSUED.getCode());
        Byte received = Byte.valueOf(BadgeAchieveRecordStatusEnum.RECEIVED.getCode());
        //1.未领取
        List<BadgeShowVo> issuedVos = vos.stream().filter(badgeShowVo -> issued.equals(badgeShowVo.getStatus())).collect(Collectors.toList());
        log.info("myBadgeShow yet issuedVos. userName:{}, issuedVos:{}", userName, JSON.toJSONString(issuedVos));
        if (CollectionUtils.isNotEmpty(issuedVos)){
            //根据发放时间降序
            issuedVos.sort(Comparator.comparing(BadgeShowVo::getGrantDate).reversed());
            List<BadgeShowResp> issuedRespList = badgeConverter.toBadgeShowRespList(issuedVos);
            issuedRespList.forEach(badgeShowResp -> {
                badgeShowResp.setBadgeAdornStatus(BadgeAdornStatusEnum.NOT_RECEIVED.getCode());
                badgeShowResp.setBadgeAdornStatusDesc(BadgeAdornStatusEnum.NOT_RECEIVED.getDesc());
            });
            resList.addAll(issuedRespList);
        }
        List<BadgeShowVo> receivedVos = vos.stream().filter(badgeShowVo -> received.equals(badgeShowVo.getStatus())).collect(Collectors.toList());
        log.info("myBadgeShow yet receivedVos. userName:{}, receivedVos:{}", userName, JSON.toJSONString(receivedVos));

        //还需要获取用户已佩戴的徽章
        List<String> wearKeys = badgeWearRecordDAO.getBadgeKeysByName(userName, tenantCode, 100, Lists.newArrayList(1));
        log.info("myBadgeShow yet wearKeys. userName:{}, wearKeys:{}", userName, wearKeys);
        //判断用户已佩戴徽章是否等于配置的最大值
        boolean isMaxEqualWear = wearKeys.size() >= count;
        selfBadgeShowResp.setIsMaxEqualWear(isMaxEqualWear);
        if (CollectionUtils.isNotEmpty(wearKeys)){
            //不为空对receivedVos进行分组
            List<BadgeShowVo> wearVos = receivedVos.stream().filter(badgeShowVo -> wearKeys.contains(badgeShowVo.getBadgeKey())).collect(Collectors.toList());
            wearVos.sort(Comparator.comparing(BadgeShowVo::getGrantDate).reversed());
            receivedVos = receivedVos.stream().filter(badgeShowVo -> !wearKeys.contains(badgeShowVo.getBadgeKey())).collect(Collectors.toList());
            receivedVos.sort(Comparator.comparing(BadgeShowVo::getGrantDate).reversed());
            List<BadgeShowResp> wearRespList = badgeConverter.toBadgeShowRespList(wearVos);
            wearRespList.forEach(badgeShowResp -> {
                badgeShowResp.setBadgeAdornStatus(BadgeAdornStatusEnum.WEAR.getCode());
                badgeShowResp.setBadgeAdornStatusDesc(BadgeAdornStatusEnum.WEAR.getDesc());
            });
            resList.addAll(wearRespList);
            List<BadgeShowResp> receivedRespList = badgeConverter.toBadgeShowRespList(receivedVos);
            //判断佩戴数量是否等于count
            receivedRespList.forEach(badgeShowResp -> {
                badgeShowResp.setBadgeAdornStatus(BadgeAdornStatusEnum.NOT_WEAR.getCode());
                badgeShowResp.setBadgeAdornStatusDesc(BadgeAdornStatusEnum.NOT_WEAR.getDesc());
            });
            resList.addAll(receivedRespList);
        } else {
            //为空对receivedVos进行排序
            receivedVos.sort(Comparator.comparing(BadgeShowVo::getGrantDate).reversed());
            List<BadgeShowResp> receivedRespList = badgeConverter.toBadgeShowRespList(receivedVos);
            receivedRespList.forEach(badgeShowResp -> {
                badgeShowResp.setBadgeAdornStatus(BadgeAdornStatusEnum.NOT_WEAR.getCode());
                badgeShowResp.setBadgeAdornStatusDesc(BadgeAdornStatusEnum.NOT_WEAR.getDesc());
            });
            resList.addAll(receivedRespList);
        }
        // 设置返回值
        selfBadgeShowResp.setSelfShowResp(resList);
        log.info("myBadgeShow wearKeys. userName:{}, selfBadgeShowResp:{}", userName, JSON.toJSONString(selfBadgeShowResp));
        return selfBadgeShowResp;
    }

    /**
     * 获取团队徽章展示
     *
     * @param req  req
     * @return List<BadgeShowResp>
     */
    public SelfAndTeamBadgeShowResp teamBadgeShow(BadgeTeamHaveReq req) {
        log.info("teamBadgeShow start. req:{}", JSON.toJSONString(req));
        String userName = req.getUserName();
        String tenantCode = req.getTenantCode();
        List<String> underlingNames = req.getUnderlingNames();
        Integer count = req.getCount();
        //参数不能为空
        if (StringUtils.isEmpty(userName) || StringUtils.isEmpty(tenantCode)) {
            log.info("teamBadgeShow param is empty. userName:{}, tenantCode:{}, underlingNames:{}", userName, tenantCode, underlingNames);
            throw new CjjClientException(ResponseCode.TEAM_BADGE_SHOW_ERROR.getCode(), ResponseCode.TEAM_BADGE_SHOW_ERROR.getMsg());
        }
        SelfAndTeamBadgeShowResp res = new SelfAndTeamBadgeShowResp();
        //先获取本人的徽章墙数据
        SelfBadgeShowResp selfBadgeShowResp = myBadgeShow(userName, tenantCode, count);
        List<BadgeShowResp> selfShowResp = selfBadgeShowResp.getSelfShowResp();
        res.setSelfShowResp(selfShowResp);
        if (CollectionUtils.isEmpty(underlingNames)) {
            res.setTeamShowResp(new ArrayList<>());
            if (CollectionUtils.isEmpty(selfShowResp)) {
                boolean isMaxEqualWear = 0 >= count;
                res.setIsMaxEqualWear(isMaxEqualWear);
            } else {
                boolean isMaxEqualWear = selfShowResp.size() >= count;
                res.setIsMaxEqualWear(isMaxEqualWear);
            }
            return res;
        }

        List<BadgeShowResp> teamList = new ArrayList<>();
        //获取underlingNames 下属所有已领取的徽章，by 徽章key去重，排序：重复的取发放时间较新的，逆序排；
        List<BadgeShowVo> yetAchieves = badgeAchieveRecordDAO.getBadgeKeyAndIdByUnderlingNames(underlingNames, tenantCode);
        log.info("teamBadgeShow 已发放的达成记录查询结果yetAchieves. userName:{}, vos:{}", userName, JSON.toJSONString(yetAchieves));
        //获取badgeKey和id的集合
        List<Long> badgeIds = new ArrayList<>();
        List<String> badgeKeys = new ArrayList<>();
        for (BadgeShowVo vo : yetAchieves) {
            badgeIds.add(vo.getId());
            badgeKeys.add(vo.getBadgeKey());
        }
        // 若获取的徽章达成记录为空，则直接返回空列表
        if (CollectionUtils.isEmpty(badgeIds)) {
            res.setTeamShowResp(new ArrayList<>());
            return res;
        }
        // 根据id查询已发放的达成记录
        List<BadgeAchieveRecord> dataByIds = badgeAchieveRecordDAO.getDataByIds(badgeIds);
        if (CollectionUtils.isEmpty(dataByIds)) {
            log.info("teamBadgeShow dataByIds is empty. userName:{}, badgeIds:{}", userName, JSON.toJSONString(badgeIds));
            return res;
        }
        log.info("teamBadgeShow dataByIds. userName:{}, dataByIds:{}", userName, JSON.toJSONString(dataByIds));
        List<BadgeShowVo> badgeBaseData = badgeBaseInfoDAO.getBadgeBaseDataByKeyAndTenantCode(badgeKeys, tenantCode);
        if (CollectionUtils.isEmpty(badgeBaseData)) {
            log.info("teamBadgeShow getBadgeBaseData is empty. userName:{}, badgeKeys:{}", userName, JSON.toJSONString(badgeKeys));
            return res;
        }
        //把上面两个list变成map key分别是id和badgeKey，values是对象本身
        Map<Long, BadgeAchieveRecord> badgeAchieveRecordMap = dataByIds.stream().collect(Collectors.toMap(BadgeAchieveRecord::getId, badgeAchieveRecord -> badgeAchieveRecord));
        Map<String, BadgeShowVo> badgeShowVoMapByBadgeKey = badgeBaseData.stream().collect(Collectors.toMap(BadgeShowVo::getBadgeKey, badgeShowVo -> badgeShowVo));
        //只是取出了下属中已领取的徽章的最小时间的集合，需要再填充数据
        for (BadgeShowVo vo : yetAchieves) {
            String badgeKey = vo.getBadgeKey();
            Long id = vo.getId();
            //开始拼接数据
            BadgeAchieveRecord badgeAchieveRecord = badgeAchieveRecordMap.get(id);
            vo.setBadgeSerial(badgeAchieveRecord.getAchieveNo());
            vo.setGrantDate(badgeAchieveRecord.getGrantDate());
            BadgeShowVo badgeShowVo = badgeShowVoMapByBadgeKey.get(badgeKey);
            if (Objects.nonNull(badgeShowVo)) {
                vo.setBadgeName(badgeShowVo.getBadgeName());
                vo.setBadgeIconUrl(badgeShowVo.getBadgeIconUrl());
                vo.setBadgeShowName(badgeShowVo.getBadgeShowName());
                vo.setAchievementDescription(badgeShowVo.getAchievementDescription());
            }
        }
        //判断是否为空，为空则返回空
        if (CollectionUtils.isEmpty(yetAchieves)) {
            log.info("teamBadgeShow no badge. userName:{}, tenantCode:{}, underlingNames:{}", userName, tenantCode, underlingNames);
            return res;
        }
        //因为团队徽章的特殊性。只有已佩戴，和未佩戴
        List<BadgeWearRecord> wearRecords = badgeWearRecordDAO.getBadgeKeyAndWearTypeByName(userName, tenantCode, count, Lists.newArrayList(1,2));
        log.info("teamBadgeShow 已佩戴的达成记录查询结果wearRecords. userName:{}, vos:{}", userName, JSON.toJSONString(wearRecords));
        //判断多少本人徽章是佩戴中的
        int wearSize = wearRecords.size();
        //判断佩戴数量是否等于配置
        boolean isMaxEqualWear = wearRecords.size() >= count;
        res.setIsMaxEqualWear(isMaxEqualWear);
        yetAchieves.sort(Comparator.comparing(BadgeShowVo::getGrantDate).reversed());
        //如果为空，或者只有wearType=1的数据，说明是没有佩戴团队徽章的
        if (CollectionUtils.isEmpty(wearRecords)) {
            log.info("teamBadgeShow no wear badge. userName:{}, tenantCode:{}, underlingNames:{}", userName, tenantCode, underlingNames);
            //所有徽章置为未佩戴
            List<BadgeShowResp> badgeShowRespList = badgeConverter.toBadgeShowRespList(yetAchieves);
            badgeShowRespList.forEach(badgeShowResp -> {
                badgeShowResp.setBadgeAdornStatus(BadgeAdornStatusEnum.NOT_WEAR.getCode());
                badgeShowResp.setBadgeAdornStatusDesc(BadgeAdornStatusEnum.NOT_WEAR.getDesc());
            });
            teamList.addAll(badgeShowRespList);
            res.setTeamShowResp(teamList);
            return res;
        }
        List<String> selfWear = wearRecords.stream().filter(badgeWearRecord -> badgeWearRecord.getWearType() == 1).map(badgeWearRecord -> badgeWearRecord.getBadgeKey()).collect(Collectors.toList());
        if(wearSize == selfWear.size()){
            //不能佩戴的
            List<String> forbidWearList = yetAchieves.stream().filter(badgeShowVo -> selfWear.contains(badgeShowVo.getBadgeKey())).map(badgeWearRecord -> badgeWearRecord.getBadgeKey()).collect(Collectors.toList());

            List<BadgeShowResp> badgeShowRespList = badgeConverter.toBadgeShowRespList(yetAchieves);
            badgeShowRespList.forEach(resp -> {
                if(forbidWearList.contains(resp.getBadgeKey())){
                    resp.setBadgeAdornStatus(BadgeAdornStatusEnum.REPEAT.getCode());
                    resp.setBadgeAdornStatusDesc(BadgeAdornStatusEnum.REPEAT.getDesc());
                } else {
                    resp.setBadgeAdornStatus(BadgeAdornStatusEnum.NOT_WEAR.getCode());
                    resp.setBadgeAdornStatusDesc(BadgeAdornStatusEnum.NOT_WEAR.getDesc());
                }
            });
            teamList.addAll(badgeShowRespList);
            res.setTeamShowResp(teamList);
            return res;
        }
        //第三种情况是佩戴中的既有本人也有团队，需要把团队的置为已佩戴
        List<String> teamWear = wearRecords.stream().filter(badgeWearRecord -> badgeWearRecord.getWearType() == 2).map(badgeWearRecord -> badgeWearRecord.getBadgeKey()).collect(Collectors.toList());
        //获取团队的，生成map，key是badgeKey，value是badgeWearRecord
        Map<String, BadgeWearRecord> badgeWearRecordMap = wearRecords.stream().filter(badgeWearRecord -> badgeWearRecord.getWearType() == 2).collect(Collectors.toMap(BadgeWearRecord::getBadgeKey, badgeWearRecord -> badgeWearRecord));
        //判断团队是否已经佩戴的，本人还未佩戴的，这样本人的需要置为不能佩戴
        selfShowResp.forEach(badgeShowResp -> {
            if (teamWear.contains(badgeShowResp.getBadgeKey()) && badgeShowResp.getBadgeAdornStatus().equals(BadgeAdornStatusEnum.NOT_WEAR.getCode())) {
                badgeShowResp.setBadgeAdornStatus(BadgeAdornStatusEnum.REPEAT.getCode());
                badgeShowResp.setBadgeAdornStatusDesc(BadgeAdornStatusEnum.REPEAT.getDesc());
            }
        });

        //状态的排序规则，已佩戴-未佩戴-不能佩戴的
        //1.已佩戴
        List<BadgeShowVo> wearList = yetAchieves.stream().filter(badgeShowVo -> teamWear.contains(badgeShowVo.getBadgeKey())).collect(Collectors.toList());
        //佩戴的有一种情况，就是徽章是唯一的被回收，但是团队长还需要展示佩戴信息
        //获取wearList的key的集合
        List<String> wearListKeys = wearList.stream().map(BadgeShowVo::getBadgeKey).collect(Collectors.toList());
        //对teamWear和wearListKeys进行差集
        List<String> diffList = teamWear.stream().filter(key -> !wearListKeys.contains(key)).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(diffList)) {
            List<BadgeShowVo> diffVos = badgeBaseInfoDAO.getBadgeBaseDataByKeyAndTenantCode(diffList, tenantCode);
            //转换成map
            Map<String, BadgeShowVo> badgeShowVoMap = diffVos.stream().collect(Collectors.toMap(BadgeShowVo::getBadgeKey, badgeShowVo -> badgeShowVo));
            for (String key : diffList) {
                BadgeWearRecord badgeWearRecord = badgeWearRecordMap.get(key);
                BadgeShowVo badgeShowVo = badgeShowVoMap.get(key);
                badgeShowVo.setBadgeSerial(badgeWearRecord.getAchieveNo());
                BadgeAchieveRecord badgeAchieveRecord = badgeAchieveRecordDAO.selectByAchieveNo(badgeWearRecord.getAchieveNo());
                if(Objects.nonNull(badgeAchieveRecord)){
                    badgeShowVo.setGrantDate(badgeAchieveRecord.getGrantDate());
                }
                wearList.add(badgeShowVo);
            }
        }
        wearList.sort(Comparator.comparing(BadgeShowVo::getGrantDate).reversed());
        List<BadgeShowResp> wearbadgeShowRespList = badgeConverter.toBadgeShowRespList(wearList);
        wearbadgeShowRespList.forEach(resp -> {
            //已佩戴的需要用wear表的唯一号
            resp.setBadgeSerial(badgeWearRecordMap.get(resp.getBadgeKey()).getAchieveNo());
            resp.setBadgeAdornStatus(BadgeAdornStatusEnum.WEAR.getCode());
            resp.setBadgeAdornStatusDesc(BadgeAdornStatusEnum.WEAR.getDesc());
        });
        teamList.addAll(wearbadgeShowRespList);
        //2.未佩戴
        List<BadgeShowVo> noWearList = yetAchieves.stream().filter(badgeShowVo -> !teamWear.contains(badgeShowVo.getBadgeKey())).collect(Collectors.toList());
        //3.不能佩戴的
        List<String> forbidWearList = yetAchieves.stream().filter(badgeShowVo -> selfWear.contains(badgeShowVo.getBadgeKey())).map(badgeWearRecord -> badgeWearRecord.getBadgeKey()).collect(Collectors.toList());
        noWearList.sort(Comparator.comparing(BadgeShowVo::getGrantDate).reversed());
        List<BadgeShowResp> noWearbadgeShowRespList = badgeConverter.toBadgeShowRespList(noWearList);

        noWearbadgeShowRespList.forEach(resp -> {
            if(forbidWearList.contains(resp.getBadgeKey())){
                resp.setBadgeAdornStatus(BadgeAdornStatusEnum.REPEAT.getCode());
                resp.setBadgeAdornStatusDesc(BadgeAdornStatusEnum.REPEAT.getDesc());
            } else {
                resp.setBadgeAdornStatus(BadgeAdornStatusEnum.NOT_WEAR.getCode());
                resp.setBadgeAdornStatusDesc(BadgeAdornStatusEnum.NOT_WEAR.getDesc());
            }
        });
        teamList.addAll(noWearbadgeShowRespList);
        res.setTeamShowResp(teamList);
        return res;
    }
}
