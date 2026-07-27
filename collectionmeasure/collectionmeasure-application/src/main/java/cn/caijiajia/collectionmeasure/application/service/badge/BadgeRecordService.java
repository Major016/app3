package cn.caijiajia.collectionmeasure.application.service.badge;

import cn.caijiajia.collectionmeasure.application.config.Configs;
import cn.caijiajia.collectionmeasure.application.job.perform.config.AuthDataSourceConfigDTO;
import cn.caijiajia.collectionmeasure.application.utils.DateUtils;
import cn.caijiajia.collectionmeasure.domain.enums.BadgeAchieveRecordStatusEnum;
import cn.caijiajia.collectionmeasure.domain.enums.RedisLockKey;
import cn.caijiajia.collectionmeasure.domain.enums.ResponseCode;
import cn.caijiajia.collectionmeasure.dto.req.BadgeListQueryReq;
import cn.caijiajia.collectionmeasure.dto.req.ManualGrantReq;
import cn.caijiajia.collectionmeasure.dto.resp.BadgeListShowResp;
import cn.caijiajia.collectionmeasure.dto.resp.PageResponse;
import cn.caijiajia.collectionmeasure.infrastructure.dao.BadgeAchieveRecordDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.BadgeBaseInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BadgeAchieveRecord;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BadgeAchieveRecordExample;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BadgeBaseInfo;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BadgeBaseInfoExample;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.DistributedLock;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 勋章记录
 *
 * @author caijiajia
 */
@Service
@Slf4j
public class BadgeRecordService {

    @Resource
    private BadgeAchieveRecordDAO badgeAchieveRecordDAO;

    @Resource
    private BadgeBaseInfoDAO badgeBaseInfoDAO;

    @Resource
    private DistributedLock distributedLock;

    @Resource
    private BadgeTransactionalService badgeTransactionalService;

    @Resource
    private BadgeConfigureService badgeConfigureService;

    @Resource
    Configs configs;

    /**
     * 查询徽章记录列表
     *
     * @param req 查询条件
     * @return PageResponse<BadgeListShowResp>
     */
    public PageResponse<BadgeListShowResp> list(BadgeListQueryReq req) {

        if (req.getTenantCodes() != null) {
            req.setTenantCodes(
                    req.getTenantCodes().stream()
                            .filter(StringUtils::isNotBlank)
                            .distinct()
                            .collect(Collectors.toList())
            );
            if (req.getTenantCodes().isEmpty()) req.setTenantCodes(null);
        }

        // 取得当前用户可见业务线
        List<String> permitted = badgeConfigureService.getUserTenantCodeList(); // return null if none
        if (CollectionUtils.isEmpty(permitted)) {
            return PageResponse.empty(); // 无任何权限 -> 直接空
        }

        // 若前端未传 tenantCodes，则默认使用所有有权限的业务线
        if (CollectionUtils.isEmpty(req.getTenantCodes())) {
            req.setTenantCodes(permitted);
        }

        if (req.getStatuses() != null) {
            req.setStatuses(
                    req.getStatuses().stream()
                            .filter(Objects::nonNull)
                            .distinct()
                            .collect(Collectors.toList())
            );
            if (req.getStatuses().isEmpty()) req.setStatuses(null);
        }
        // 1) 规范化时间范围
        if (req.getCreatedAtStart() != null && req.getCreatedAtEnd() != null
                && req.getCreatedAtStart().after(req.getCreatedAtEnd())) {
            Date tmp = req.getCreatedAtStart();
            req.setCreatedAtStart(req.getCreatedAtEnd());
            req.setCreatedAtEnd(tmp);
        }

        if (req.getGrantDateStart() != null && req.getGrantDateEnd() != null
                && req.getGrantDateStart().after(req.getGrantDateEnd())) {
            Date tmp = req.getGrantDateStart();
            req.setGrantDateStart(req.getGrantDateEnd());
            req.setGrantDateEnd(tmp);
        }

        // 2) 分页参数
        int pageNo = Math.max(1, req.getPageNum());
        int pageSize = Math.max(1, req.getPageSize());
        int offset = (pageNo - 1) * pageSize;

        long total = badgeAchieveRecordDAO.countBadgeRecordList(req);
        if (total == 0) {
            return PageResponse.empty();
        }

        List<BadgeListShowResp> rows =
                badgeAchieveRecordDAO.selectBadgeRecordList(req, offset, pageSize);

        // 3) 补充描述字段
        Map<String, AuthDataSourceConfigDTO> authDataSourceMap = configs.getAuthDataSourceMap();
        AuthDataSourceConfigDTO qualityConfig = authDataSourceMap.get("quality");

        for (BadgeListShowResp r : rows) {
            BadgeAchieveRecordStatusEnum badgeAchieveRecordStatusEnum = BadgeAchieveRecordStatusEnum.getByCode(String.valueOf(r.getStatus()));
            r.setBadgeStatusDesc(badgeAchieveRecordStatusEnum != null ? badgeAchieveRecordStatusEnum.getDesc() : "-");

            if (qualityConfig == null) {
                log.warn("缺少配置，无法查询租户信息");
            } else {
                List<AuthDataSourceConfigDTO.DataNode> nodes = qualityConfig.getDataNodes();
                if (nodes != null) {
                    for (AuthDataSourceConfigDTO.DataNode node : nodes) {
                        if (StringUtils.equals(node.getDataResourceCode(), r.getTenantCode())) {
                            r.setTenantCodeDesc(node.getDataResourceName());
                            break;
                        }
                    }
                }
            }
            if (StringUtils.isBlank(r.getTenantCodeDesc())) {
                r.setTenantCodeDesc("-");
            }
        }

        int pages = (int) ((total + pageSize - 1) / pageSize);
        return PageResponse.of(total, pages, rows);
    }

    /**
     * 回收
     *
     * @param achieveNo achieveNo
     */
    public void recycle(String achieveNo) {
        Byte receivedStatus = Byte.valueOf(BadgeAchieveRecordStatusEnum.RECEIVED.getCode());
        Byte issuedStatus = Byte.valueOf(BadgeAchieveRecordStatusEnum.ISSUED.getCode());
        ArrayList<Byte> statusList = Lists.newArrayList(receivedStatus, issuedStatus);
        //先检查数据是否存在
        BadgeAchieveRecordExample example = new BadgeAchieveRecordExample();
        example.createCriteria().andAchieveNoEqualTo(achieveNo).andStatusIn(statusList);
        List<BadgeAchieveRecord> badgeAchieveRecords = badgeAchieveRecordDAO.selectByExample(example);
        if (CollectionUtils.isEmpty(badgeAchieveRecords)) {
            log.info("achieveNo is not exist。 achieveNo:{}", achieveNo);
            throw new CjjClientException(ResponseCode.BADGE_RECYCLE_ERROR.getCode(), ResponseCode.BADGE_RECYCLE_ERROR.getMsg());
        }
        //redis 锁
        String redisKey = RedisLockKey.USER_BADGE_RECYCLE_UPDATE.getCode() + achieveNo;
        distributedLock.lock(redisKey);
        //修改数据状态
        BadgeAchieveRecord badgeAchieveRecord = badgeAchieveRecords.get(0);
        String userName = ParameterThreadLocal.getName();
        Date now = new Date();
        badgeAchieveRecord.setRecycleDate(now);
        badgeAchieveRecord.setUpdatedAt(now);
        badgeAchieveRecord.setUpdatedBy(userName);
        badgeAchieveRecord.setStatus(Byte.valueOf(BadgeAchieveRecordStatusEnum.RECYCLED.getCode()));
        try {
            badgeTransactionalService.recycleBadge(badgeAchieveRecord);
        } catch (Exception e) {
            log.warn("回收失败。 achieveNo:{}", achieveNo, e);
            throw e;
        } finally {
            distributedLock.unlock(redisKey);
        }

    }

    /**
     * 人工授予
     * @param req 参数
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void manualGrant(ManualGrantReq req) {
        final String operator = ParameterThreadLocal.getName();
        final Date now = new Date();

        // ---------- 0) 基础校验 ----------
        if (req == null || StringUtils.isBlank(req.getBadgeKey()) || StringUtils.isBlank(req.getTenantCode())) {
            throw new CjjClientException(ResponseCode.BADGE_ARG_ERROR.getCode(), "徽章代码/tenantCode必填");
        }
        String tenantCode = req.getTenantCode();
        if (req.getUserNames() == null || req.getUserNames().isEmpty()) {
            throw new CjjClientException(ResponseCode.BADGE_ARG_ERROR.getCode(), "员工名称列表必填");
        }

        // 清理用户名：去空白/去重
        List<String> userNames = req.getUserNames().stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        if (userNames.isEmpty()) {
            throw new CjjClientException(ResponseCode.BADGE_ARG_ERROR.getCode(), "员工名称列表为空");
        }

        // ---------- 1) 取徽章并确定租户 ----------
        BadgeBaseInfoExample ex = new BadgeBaseInfoExample();
        ex.createCriteria().andBadgeKeyEqualTo(req.getBadgeKey())
                .andTenantCodeEqualTo(tenantCode);
        List<BadgeBaseInfo> bases = badgeBaseInfoDAO.selectByExample(ex);
        if (bases == null || bases.isEmpty()) {
            throw new CjjClientException(ResponseCode.BADGE_NOT_FOUND.getCode(), "未找到徽章：" + "(" + tenantCode + ")" + req.getBadgeKey());
        }

        // ---------- 2) 分布式锁（避免并发重复发放） ----------
        String lockKey = "manualGrant:" + tenantCode + ":" + req.getBadgeKey();
        boolean locked = false;

        try {
            // wait up to 5s, lease 15s
            locked = distributedLock.tryLock(lockKey, 5, 15);
            if (!locked) {
                throw new CjjClientException(ResponseCode.BADGE_BUSY.getCode(), ResponseCode.BADGE_BUSY.getMsg());
            }

            // ---------- 3) 冲突校验 ----------
            // 状态：1-待审核, 2-已发放, 3-已领取
            List<Byte> conflictStatuses = Arrays.asList(
                    Byte.valueOf(BadgeAchieveRecordStatusEnum.TO_BE_REVIEWED.getCode()),
                    Byte.valueOf(BadgeAchieveRecordStatusEnum.ISSUED.getCode()),
                    Byte.valueOf(BadgeAchieveRecordStatusEnum.RECEIVED.getCode())
            );

            List<String> conflictedUsers = badgeAchieveRecordDAO.findConflictedUserNames(
                    tenantCode, req.getBadgeKey(), userNames, conflictStatuses);

            if (conflictedUsers != null && !conflictedUsers.isEmpty()) {
                String msg = "操作失败！以下用户已存在待审核/已发放/已领取记录：" + String.join(",", conflictedUsers);
                throw new CjjClientException(ResponseCode.BADGE_ARG_ERROR.getCode(), msg);
            }

            // ---------- 4) 批量生成记录 ----------
            for (String user : userNames) {
                BadgeAchieveRecord rec = new BadgeAchieveRecord();
                rec.setAchieveNo(UUID.randomUUID().toString().replace("-", ""));
                rec.setUserName(user);
                rec.setBadgeKey(req.getBadgeKey());
                rec.setTenantCode(tenantCode);

                // 人工发放新建为“待审核”
                rec.setStatus(Byte.valueOf(BadgeAchieveRecordStatusEnum.TO_BE_REVIEWED.getCode()));

                // 2-1：创建时间=now，发放时间=null
                rec.setCreatedAt(now);
                rec.setGrantDate(null);

                rec.setGrantAuditor(null);
                rec.setReceiveDate(null);
                rec.setRecycleDate(null);

                rec.setCreatedBy(operator);
                rec.setUpdatedBy(operator);
                rec.setUpdatedAt(now);

                int ins = badgeAchieveRecordDAO.insertSelective(rec);
                if (ins != 1) {
                    throw new CjjServerException(ResponseCode.BADGE_DB_INSERT_FAILED.getCode(), "人工发放生成记录失败：" + user);
                }
            }

        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new CjjServerException(ResponseCode.BADGE_SERVER_ERROR.getCode(), ResponseCode.BADGE_SERVER_ERROR.getMsg());
        } finally {
            if (locked) {
                distributedLock.unlock(lockKey);
            }
        }
    }

    /**
     * 人工发放审批
     * @param achieveNo         achieveNo
     * @param approveStatus     approveStatus
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void manualGrantApprove(String achieveNo, Integer approveStatus) {
        final String auditor = ParameterThreadLocal.getName();

        // 0) 参数校验
        if (StringUtils.isBlank(achieveNo)) {
            throw new CjjClientException(ResponseCode.BADGE_ARG_ERROR.getCode(), "achieveNo必填");
        }
        if (approveStatus == null || (approveStatus != 0 && approveStatus != 1)) {
            throw new CjjClientException(ResponseCode.BADGE_ARG_ERROR.getCode(), "approveStatus仅支持0-拒绝/1-通过");
        }

        // 1) 查记录（按achieveNo）
        BadgeAchieveRecord record = badgeAchieveRecordDAO.selectByAchieveNo(achieveNo);
        if (record == null) {
            throw new CjjClientException(ResponseCode.BADGE_NOT_FOUND.getCode(), "未找到徽章记录：" + achieveNo);
        }
        // 仅允许在待审核(1)状态审批
        byte pending = Byte.parseByte(BadgeAchieveRecordStatusEnum.TO_BE_REVIEWED.getCode());
        if (record.getStatus() == null || record.getStatus() != pending) {
            throw new CjjClientException(ResponseCode.BADGE_ARG_ERROR.getCode(), "操作失败！徽章信息错误，请检查！");
        }

        // 2) 计算目标状态
        byte newStatus = (approveStatus == 1)
                ? Byte.valueOf(BadgeAchieveRecordStatusEnum.ISSUED.getCode())                 // 通过 -> 已发放(2)
                : Byte.valueOf(BadgeAchieveRecordStatusEnum.TERMINATE_THE_ISSUANCE.getCode()); // 拒绝 -> 终止发放(4)

        // 3) 分布式锁（按记录维度）
        String lockKey = "manualGrantApprove:" + achieveNo;
        boolean locked = false;
        try {
            locked = distributedLock.tryLock(lockKey, 5, 15);
            if (!locked) {
                throw new CjjClientException(ResponseCode.BADGE_BUSY.getCode(), ResponseCode.BADGE_BUSY.getMsg());
            }

            // 4) 乐观更新（WHERE status = 待审核）
            int r = badgeAchieveRecordDAO.updateStatusByApprove(achieveNo, newStatus, pending, auditor);
            if (r != 1) {
                // 并发场景下可能被他人修改
                throw new CjjServerException(ResponseCode.BADGE_DB_UPDATE_FAILED.getCode(), "审批失败，请重试");
            }

        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new CjjServerException(ResponseCode.BADGE_SERVER_ERROR.getCode(), ResponseCode.BADGE_SERVER_ERROR.getMsg());
        } finally {
            if (locked) {
                distributedLock.unlock(lockKey);
            }
        }
    }
}
