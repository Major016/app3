package cn.caijiajia.collectionmeasure.application.service.badge;

import cn.caijiajia.collectionmeasure.application.config.Configs;
import cn.caijiajia.collectionmeasure.application.job.perform.config.AuthDataSourceConfigDTO;
import cn.caijiajia.collectionmeasure.application.job.perform.config.TenantInfoConfigDTO;
import cn.caijiajia.collectionmeasure.application.utils.DateUtils;
import cn.caijiajia.collectionmeasure.application.validation.ErrorCollector;
import cn.caijiajia.collectionmeasure.domain.enums.*;
import cn.caijiajia.collectionmeasure.dto.req.*;
import cn.caijiajia.collectionmeasure.dto.resp.*;
import cn.caijiajia.collectionmeasure.dto.vo.TrialResultDownloadVo;
import cn.caijiajia.collectionmeasure.infrastructure.dao.BadgeAchieveTaskDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.BadgeAchieveTaskDetailDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.BadgeBaseInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.BadgeRuleConfigDAO;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.BadgeAchieveTaskMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.*;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.idaas.common.req.authorization.DataAuthorizationCheckReq;
import cn.caijiajia.idaas.common.resp.vo.DataAuthorizationVo;
import cn.caijiajia.idaas.feignclient.api.DataAuthorizationApiFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 徽章配置服务
 *
 * @author wuqihao
 */
@Service
@Slf4j
public class BadgeConfigureService {

    @Resource
    private BadgeBaseInfoDAO badgeBaseInfoDAO;

    @Resource
    private BadgeRuleConfigDAO badgeRuleConfigDAO;

    @Resource
    private BadgeAchieveTaskMapper badgeAchieveTaskMapper;

    @Resource
    private BadgeAchieveTaskDetailDAO badgeAchieveTaskDetailDAO;

    @Resource
    private BadgeAchieveTaskDAO badgeAchieveTaskDAO;

    @Resource
    private Configs configs;

    @Resource
    private DataAuthorizationApiFeignClient dataAuthorizationApiFeignClient;


    /**
     * 新增徽章（含基础信息与规则配置）。
     *
     * @param req 新增请求参数
     * @throws CjjClientException 业务校验失败
     * @throws CjjServerException 数据库写入失败
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void add(BadgeConfigAddOrUpdateReq req) {
        ErrorCollector ec = new ErrorCollector();

        String curUser = ParameterThreadLocal.getName(); // 操作人Name

        // 1) 基础校验
        if (req.getBadgeType() == null || (req.getBadgeType() != 1 && req.getBadgeType() != 2)) {
            ec.add(ResponseCode.BADGE_VALID_TYPE_ILLEGAL);
        }
        if (StringUtils.isBlank(req.getTenantCode())) {
            ec.add(ResponseCode.BADGE_ARG_ERROR, "业务线(租户)必填");
        }
        if (StringUtils.isNotBlank(req.getBadgeIconUrl())) {
            String u = req.getBadgeIconUrl().toLowerCase();
            if (!(u.endsWith(".png") || u.endsWith(".svg"))) {
                ec.add(ResponseCode.BADGE_IMAGE_SUFFIX_ILLEGAL);
            }
        }

        // 有效期校验（闭区间）
        Date effectTime = null, expireTime = null;
        if (req.getValidType() == null)
            ec.add(ResponseCode.BADGE_ARG_ERROR, "有效期类型必填");
        else if (req.getValidType() == Integer.parseInt(ValidTypeEnum.SHORT_TERM.getCode())) { // 短期有效
            if (req.getEffectTime() == null || req.getExpireTime() == null) {
                ec.add(ResponseCode.BADGE_VALID_RANGE_REQUIRED);
            } else {
                Date start = DateUtils.getTimeAtStartOfDay(req.getEffectTime());
                Date end = DateUtils.getTimeAtEndOfDay(req.getExpireTime());
                Date todayStart = DateUtils.getTimeAtStartOfDay(new Date());
                if (start.before(todayStart) || start.after(end)) {
                    ec.add(ResponseCode.BADGE_VALID_RANGE_INVALID);
                } else {
                    effectTime = start;
                    expireTime = end;
                }
            }
        } else if (req.getValidType() == Integer.parseInt(ValidTypeEnum.LONG_TERM.getCode())) { // 长期有效
            effectTime = null;
            expireTime = null;
        } else {
            ec.add(ResponseCode.BADGE_VALID_TYPE_ILLEGAL);
        }

        // 3) 达成条件
        if (req.getIssueType() == null || (req.getIssueType() != Integer.parseInt(IssueTypeEnum.AUTO.getCode()) && req.getIssueType() != Integer.parseInt(IssueTypeEnum.MANUAL.getCode()))) {
            ec.add(ResponseCode.BADGE_ISSUE_TYPE_ILLEGAL);
        }
        if (StringUtils.isBlank(req.getPlanCode()))
            ec.add(ResponseCode.BADGE_PLAN_CODE_REQUIRED);

        // 运算符 + 阈值
        BadgeOperatorEnum op = null;
        String normalizedThreshold = null;
        try {
            op = assertValidOp(req.getAchieveSymbol());
            normalizedThreshold = validateOpAndThreshold(op, req.getAchieveResult());
        } catch (CjjClientException e) {
            // 将内部校验抛出的错误并入
            ec.addRaw(e.getCode(), e.getMessage());
        }

        // 4) 唯一性（同租户）
        if (StringUtils.isNotBlank(req.getTenantCode())) {
            BadgeBaseInfoExample keyEx = new BadgeBaseInfoExample();
            keyEx.createCriteria().andTenantCodeEqualTo(req.getTenantCode()).andBadgeKeyEqualTo(req.getBadgeKey());
            if (badgeBaseInfoDAO.countByExample(keyEx) > 0) {
                ec.add(ResponseCode.BADGE_DUP_KEY);
            }
            BadgeBaseInfoExample nameEx = new BadgeBaseInfoExample();
            nameEx.createCriteria().andTenantCodeEqualTo(req.getTenantCode()).andBadgeNameEqualTo(req.getBadgeName());
            if (badgeBaseInfoDAO.countByExample(nameEx) > 0) {
                ec.add(ResponseCode.BADGE_DUP_NAME);
            }
        }

        // —— 统一抛出（如果有）——
        ec.throwCombinedIfAnyWithSaveError();

        Date now = new Date();

        // 5) 插入 badge_base_info（初始状态=1 初始化）
        BadgeBaseInfo base = new BadgeBaseInfo();
        base.setBadgeKey(req.getBadgeKey());
        base.setBadgeName(req.getBadgeName());
        base.setBadgeShowName(req.getBadgeShowName());
        base.setBadgeType(req.getBadgeType());
        base.setBadgeIconUrl(req.getBadgeIconUrl());
        base.setTenantCode(req.getTenantCode());
        base.setStatus(Byte.valueOf(BadgeBaseStatusEnum.INIT.getCode()));
        base.setCreatedBy(curUser);
        base.setCreatedAt(now);
        base.setUpdatedBy(curUser);
        base.setUpdatedAt(now);
        if (badgeBaseInfoDAO.insertSelective(base) != 1)
            throw new CjjServerException(ResponseCode.BADGE_DB_INSERT_FAILED.getCode(), "新增徽章基本信息失败");

        // 6) 插入 badge_rule_config
        BadgeRuleConfig rule = new BadgeRuleConfig();
        rule.setBadgeKey(req.getBadgeKey());
        rule.setValidType(req.getValidType().byteValue());
        rule.setEffectTime(effectTime);
        rule.setExpireTime(expireTime);
        rule.setPlanCode(req.getPlanCode());
        rule.setAchieveSymbol(op.getCode());
        rule.setAchieveResult(normalizedThreshold);
        rule.setAchieveDesc(req.getAchieveDesc());
        rule.setIssueType(req.getIssueType().byteValue());
        rule.setCreatedBy(curUser);
        rule.setCreatedAt(now);
        rule.setUpdatedBy(curUser);
        rule.setUpdatedAt(now);
        rule.setTenantCode(req.getTenantCode());
        if (badgeRuleConfigDAO.insertSelective(rule) != 1)
            throw new CjjServerException(ResponseCode.BADGE_DB_INSERT_FAILED.getCode(), "新增徽章规则配置失败");

        log.info("新增徽章成功: tenant={}, badgeKey={}", req.getTenantCode(), req.getBadgeKey());
    }

    /**
     * 更新徽章配置。
     *
     * @param req 更新请求参数
     * @throws CjjClientException 业务校验失败或状态不允许
     * @throws CjjServerException 数据库更新/插入失败
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void update(BadgeConfigAddOrUpdateReq req) {
        ErrorCollector ec = new ErrorCollector();
        final String curUser = ParameterThreadLocal.getName();
        final Date now = new Date();

        // ---------- 0) 定位记录 ----------
        if (StringUtils.isBlank(req.getTenantCode()) || StringUtils.isBlank(req.getBadgeKey())) {
            throw new CjjClientException(ResponseCode.BADGE_ARG_ERROR.getCode(), "tenantCode与badgeKey必传");
        }
        BadgeBaseInfoExample ex = new BadgeBaseInfoExample();
        ex.createCriteria()
                .andTenantCodeEqualTo(req.getTenantCode())
                .andBadgeKeyEqualTo(req.getBadgeKey());
        List<BadgeBaseInfo> list = badgeBaseInfoDAO.selectByExample(ex);
        if (list == null || list.isEmpty()) {
            throw new CjjClientException(ResponseCode.BADGE_NOT_FOUND.getCode(), ResponseCode.BADGE_NOT_FOUND.getMsg());
        }
        BadgeBaseInfo exists = list.get(0);

        BadgeRuleConfigExample findRule = new BadgeRuleConfigExample();
        findRule.createCriteria()
                .andBadgeKeyEqualTo(req.getBadgeKey())
                .andTenantCodeEqualTo(req.getTenantCode());
        List<BadgeRuleConfig> ruleList = badgeRuleConfigDAO.selectByExample(findRule);
        BadgeRuleConfig existsRule = ruleList.isEmpty() ? null : ruleList.get(0);

        if (!StringUtils.equals(req.getTenantCode(), exists.getTenantCode())
                || !StringUtils.equals(req.getBadgeKey(), exists.getBadgeKey())) {
            throw new CjjClientException(ResponseCode.BADGE_ARG_ERROR.getCode(), ResponseCode.BADGE_ARG_ERROR.getMsg());
        }

        // ---------- 1) 基础校验（仅对传入的字段做校验） ----------
        if (req.getBadgeType() != null) {
            if (req.getBadgeType() != 1 && req.getBadgeType() != 2) {
                ec.add(ResponseCode.BADGE_TYPE_ILLEGAL);
            }
        }
        if (StringUtils.isNotBlank(req.getBadgeIconUrl())) {
            String url = req.getBadgeIconUrl().toLowerCase();
            if (!(url.endsWith(".png") || url.endsWith(".svg"))) {
                ec.add(ResponseCode.BADGE_IMAGE_SUFFIX_ILLEGAL);
            }
        }
        if (StringUtils.isNotBlank(req.getBadgeName())) {
            BadgeBaseInfoExample nameEx = new BadgeBaseInfoExample();
            nameEx.createCriteria()
                    .andTenantCodeEqualTo(req.getTenantCode())
                    .andBadgeNameEqualTo(req.getBadgeName())
                    .andIdNotEqualTo(exists.getId());
            if (badgeBaseInfoDAO.countByExample(nameEx) > 0) {
                ec.add(ResponseCode.BADGE_DUP_NAME);
            }
        }

        // ---------- 2) 有效期（仅在编辑有效期相关字段时校验与更新） ----------
        boolean editingValidPeriod = req.getValidType() != null || req.getEffectTime() != null || req.getExpireTime() != null;
        Integer effectiveValidType = null; // 1-长期, 2-短期
        Date effectTime = null, expireTime = null;

        if (editingValidPeriod) {
            if (req.getValidType() != null) {
                effectiveValidType = req.getValidType();
            } else if (existsRule != null && existsRule.getValidType() != null) {
                effectiveValidType = existsRule.getValidType().intValue();
            } else {
                ec.add(ResponseCode.BADGE_VALID_TYPE_ILLEGAL, "有效期类型必填");
            }

            if (effectiveValidType != null) {
                int SHORT = Integer.parseInt(ValidTypeEnum.SHORT_TERM.getCode());
                int LONG  = Integer.parseInt(ValidTypeEnum.LONG_TERM.getCode());
                if (effectiveValidType == SHORT) {
                    Date start = (req.getEffectTime() != null) ? req.getEffectTime() : (existsRule != null ? existsRule.getEffectTime() : null);
                    Date end = (req.getExpireTime() != null) ? req.getExpireTime() : (existsRule != null ? existsRule.getExpireTime() : null);
                    if (start == null || end == null) {
                        ec.add(ResponseCode.BADGE_VALID_RANGE_REQUIRED);
                    } else {
                        Date startDay = DateUtils.getTimeAtStartOfDay(start);
                        Date endDay = DateUtils.getTimeAtEndOfDay(end);
                        Date today = DateUtils.getTimeAtStartOfDay(new Date());
                        if (startDay.before(today) || startDay.after(endDay)) {
                            ec.add(ResponseCode.BADGE_VALID_RANGE_INVALID);
                        } else {
                            effectTime = startDay;
                            expireTime = endDay;
                        }
                    }
                } else if (effectiveValidType != LONG) {
                    ec.add(ResponseCode.BADGE_VALID_TYPE_ILLEGAL);
                }
            }
        }

        // ---------- 3) 达成条件（仅对传入字段做校验与更新） ----------
        if (req.getIssueType() != null) {
            if (req.getIssueType() != Integer.parseInt(IssueTypeEnum.AUTO.getCode())
                    && req.getIssueType() != Integer.parseInt(IssueTypeEnum.MANUAL.getCode())) {
                ec.add(ResponseCode.BADGE_ISSUE_TYPE_ILLEGAL);
            }
        }
        if (req.getPlanCode() != null && StringUtils.isBlank(req.getPlanCode())) {
            ec.add(ResponseCode.BADGE_PLAN_CODE_REQUIRED);
        }


        // —— 抛出校验错误（不落库）——
        ec.throwCombinedIfAnyWithSaveError();

        // 有效期为长期：清空 DB 中的时间
        if (editingValidPeriod
                && effectiveValidType != null
                && effectiveValidType == Integer.parseInt(ValidTypeEnum.LONG_TERM.getCode())) {
            badgeRuleConfigDAO.clearEffectAndExpireByBadgeKey(
                    req.getBadgeKey(),
                    req.getTenantCode(),
                    curUser, now);
            // keep local variables aligned with DB state
            effectTime = null;
            expireTime = null;
        }

        boolean editingOpOrThreshold = StringUtils.isNotBlank(req.getAchieveSymbol()) || req.getAchieveResult() != null;
        BadgeOperatorEnum effectiveOp = null;
        String effectiveThreshold = null;

        final Set<BadgeOperatorEnum> EMPTY_ONLY = EnumSet.of(
                BadgeOperatorEnum.STRING_EMPTY, BadgeOperatorEnum.STRING_NOT_EMPTY);
        final Set<BadgeOperatorEnum> STRING_CLASS = EnumSet.of(
                BadgeOperatorEnum.STRING_EQUALS, BadgeOperatorEnum.STRING_EMPTY, BadgeOperatorEnum.STRING_NOT_EMPTY);

        boolean classChanged = false;
        if (editingOpOrThreshold) {
            BadgeOperatorEnum reqOp = StringUtils.isNotBlank(req.getAchieveSymbol())
                    ? assertValidOp(req.getAchieveSymbol())
                    : null;
            BadgeOperatorEnum dbOp = (existsRule != null && StringUtils.isNotBlank(existsRule.getAchieveSymbol()))
                    ? assertValidOp(existsRule.getAchieveSymbol())
                    : null;
            boolean opChanged = (reqOp != null && dbOp != null && reqOp != dbOp);
            classChanged = opChanged && (
                    STRING_CLASS.contains(reqOp) != STRING_CLASS.contains(dbOp) ||
                            EMPTY_ONLY.contains(reqOp)  != EMPTY_ONLY.contains(dbOp)
            );
            String opCode = (reqOp != null) ? reqOp.getCode()
                    : (dbOp != null ? dbOp.getCode() : null);
            String rawThreshold = (req.getAchieveResult() != null)
                    ? req.getAchieveResult()
                    : (classChanged ? null : (existsRule != null ? existsRule.getAchieveResult() : null));
            try {
                effectiveOp = assertValidOp(opCode);
                effectiveThreshold = validateOpAndThreshold(effectiveOp, rawThreshold);
            } catch (CjjClientException e) {
                ec.addRaw(e.getCode(), e.getMessage());
            }
        }
        ec.throwCombinedIfAnyWithSaveError();

        applyUpdateAndUpsert(
                req, exists, existsRule,
                editingValidPeriod, effectiveValidType, effectTime, expireTime,
                editingOpOrThreshold, effectiveOp, effectiveThreshold, classChanged,
                curUser, now
        );
    }


    /**
     * 执行更新 badge_base_info 以及更新/插入 badge_rule_config 的落库操作。
     * @param req req
     * @param exists exists
     * @param existsRule existsRule
     * @param editingValidPeriod editingValidPeriod
     * @param effectiveValidType effectiveValidType
     * @param effectTime effectTime
     * @param expireTime expireTime
     * @param editingOpOrThreshold editingOpOrThreshold
     * @param effectiveOp effectiveOp
     * @param effectiveThreshold effectiveThreshold
     * @param classChanged classChanged
     * @param curUser curUser
     * @param now now
     */
    private void applyUpdateAndUpsert(BadgeConfigAddOrUpdateReq req,
                                      BadgeBaseInfo exists,
                                      BadgeRuleConfig existsRule,
                                      boolean editingValidPeriod,
                                      Integer effectiveValidType,
                                      Date effectTime,
                                      Date expireTime,
                                      boolean editingOpOrThreshold,
                                      BadgeOperatorEnum effectiveOp,
                                      String effectiveThreshold,
                                      boolean classChanged,
                                      String curUser,
                                      Date now) {

        final Set<BadgeOperatorEnum> EMPTY_ONLY = EnumSet.of(
                BadgeOperatorEnum.STRING_EMPTY, BadgeOperatorEnum.STRING_NOT_EMPTY);

        // 更新 badge_base_info
        BadgeBaseInfo toUpd = new BadgeBaseInfo();
        toUpd.setId(exists.getId());
        if (StringUtils.isNotBlank(req.getBadgeName())) {
            toUpd.setBadgeName(req.getBadgeName());
        }
        if (StringUtils.isNotBlank(req.getBadgeShowName())) {
            toUpd.setBadgeShowName(req.getBadgeShowName());
        }
        if (req.getBadgeType() != null) {
            toUpd.setBadgeType(req.getBadgeType());
        }
        if (StringUtils.isNotBlank(req.getBadgeIconUrl())) {
            toUpd.setBadgeIconUrl(req.getBadgeIconUrl());
        }
        toUpd.setUpdatedBy(curUser);
        toUpd.setUpdatedAt(now);
        int r1 = badgeBaseInfoDAO.updateByPrimaryKeySelective(toUpd);
        if (r1 != 1) {
            throw new CjjServerException(ResponseCode.BADGE_DB_UPDATE_FAILED.getCode(), "更新徽章基本信息失败");
        }

        // 更新/插入 badge_rule_config
        BadgeRuleConfig toUpdRule = new BadgeRuleConfig();
        if (editingValidPeriod) {
            toUpdRule.setValidType(effectiveValidType.byteValue());
            toUpdRule.setEffectTime(effectTime);
            toUpdRule.setExpireTime(expireTime);
        }
        toUpdRule.setPlanCode(req.getPlanCode());
        if (editingOpOrThreshold) {
            toUpdRule.setAchieveSymbol(effectiveOp.getCode());
            toUpdRule.setAchieveResult(effectiveThreshold);
        }
        toUpdRule.setAchieveDesc(req.getAchieveDesc());
        toUpdRule.setIssueType(req.getIssueType().byteValue());
        toUpdRule.setUpdatedBy(curUser);
        toUpdRule.setUpdatedAt(now);

        BadgeRuleConfigExample ruleEx = new BadgeRuleConfigExample();
        ruleEx.createCriteria().andBadgeKeyEqualTo(req.getBadgeKey())
                .andTenantCodeEqualTo(req.getTenantCode());
        int r2 = badgeRuleConfigDAO.updateByExampleSelective(toUpdRule, ruleEx);

        if (r2 == 0) {
            // INSERT 分支
            if (existsRule == null && !editingOpOrThreshold) {
                throw new CjjClientException(ResponseCode.BADGE_OPERATOR_ILLEGAL.getCode(), "缺少达成条件（运算符/阈值）");
            }
            BadgeRuleConfig insRule = new BadgeRuleConfig();
            insRule.setBadgeKey(req.getBadgeKey());
            insRule.setTenantCode(req.getTenantCode());

            if (editingValidPeriod) {
                insRule.setValidType(effectiveValidType.byteValue());
                insRule.setEffectTime(effectTime);
                insRule.setExpireTime(expireTime);
            } else if (existsRule != null && existsRule.getValidType() != null) {
                insRule.setValidType(existsRule.getValidType());
                insRule.setEffectTime(existsRule.getEffectTime());
                insRule.setExpireTime(existsRule.getExpireTime());
            } else {
                insRule.setValidType(Byte.valueOf(ValidTypeEnum.LONG_TERM.getCode()));
                insRule.setEffectTime(null);
                insRule.setExpireTime(null);
            }

            insRule.setPlanCode(req.getPlanCode());

            if (editingOpOrThreshold) {
                insRule.setAchieveSymbol(effectiveOp.getCode());
                insRule.setAchieveResult(effectiveThreshold);
            } else if (existsRule != null) {
                insRule.setAchieveSymbol(existsRule.getAchieveSymbol());
                insRule.setAchieveResult(existsRule.getAchieveResult());
            }

            insRule.setAchieveDesc(req.getAchieveDesc());
            insRule.setIssueType(req.getIssueType().byteValue());
            insRule.setCreatedBy(curUser);
            insRule.setCreatedAt(now);
            insRule.setUpdatedBy(curUser);
            insRule.setUpdatedAt(now);

            int ins = badgeRuleConfigDAO.insertSelective(insRule);
            if (ins != 1) {
                throw new CjjServerException(ResponseCode.BADGE_DB_INSERT_FAILED.getCode(), "新增徽章规则配置失败");
            }
        } else {
            // UPDATE 场景：必要时清空 achieve_result
            boolean needClearAchieveResult =
                    (editingOpOrThreshold && EMPTY_ONLY.contains(effectiveOp)) ||
                            (editingOpOrThreshold && classChanged && req.getAchieveResult() == null);

            if (needClearAchieveResult) {
                badgeRuleConfigDAO.clearAchieveResultByBadgeKey(
                        req.getBadgeKey(), req.getTenantCode(), curUser, now);
            }
        }

        log.info("更新徽章成功: tenant={}, badgeKey={}", req.getTenantCode(), req.getBadgeKey());
    }

    /**
     * 分页查询徽章列表
     *
     * @param req 查询条件与分页参数
     * @return 分页结果
     */
    public PageResponse<BadgeConfigListShowResp> list(BadgeListConfigQueryReq req) {
        int pageNo = Math.max(1, req.getPageNum());
        int pageSize = Math.max(1, req.getPageSize());
        int offset = (pageNo - 1) * pageSize;

        // 取得当前用户可见业务线
        List<String> permitted = getUserTenantCodeList(); // return null if none
        if (CollectionUtils.isEmpty(permitted)) {
            return PageResponse.empty(); // 无任何权限 -> 直接空
        }

        // 若前端未传 tenantCodes，则默认使用所有有权限的业务线
        if (CollectionUtils.isEmpty(req.getTenantCodes())) {
            req.setTenantCodes(permitted);
        }

        long total = badgeRuleConfigDAO.countBadgeList(req);
        int pages = (int) ((total + pageSize - 1) / pageSize);

        List<BadgeConfigListShowResp> results =
                (total == 0L) ? Collections.emptyList()
                        : badgeRuleConfigDAO.selectBadgeList(req, offset, pageSize);

        // decorate rows
        Map<String, AuthDataSourceConfigDTO> authDataSourceMap = configs.getAuthDataSourceMap();
        AuthDataSourceConfigDTO qualityConfig = authDataSourceMap.get("quality");

        for (BadgeConfigListShowResp vo : results) {
            BadgeTypeEnum typeEnum = BadgeTypeEnum.getByCode(vo.getBadgeType() == null ? null : vo.getBadgeType().toString());
            vo.setBadgeTypeDesc(typeEnum != null ? typeEnum.getDesc() : "-");

            BadgeBaseStatusEnum statusEnum = BadgeBaseStatusEnum.getByCode(vo.getStatus() == null ? null : vo.getStatus().toString());
            vo.setStatusDesc(statusEnum != null ? statusEnum.getDesc() : "-");

            if (qualityConfig == null) {
                log.warn("缺少配置，无法查询租户信息");
            } else {
                List<AuthDataSourceConfigDTO.DataNode> nodes = qualityConfig.getDataNodes();
                if (nodes != null) {
                    for (AuthDataSourceConfigDTO.DataNode node : nodes) {
                        if (StringUtils.equals(node.getDataResourceCode(), vo.getTenantCode())) {
                            vo.setTenantCodeDesc(node.getDataResourceName());
                            break;
                        }
                    }
                }
            }
            if (StringUtils.isBlank(vo.getTenantCodeDesc())) {
                vo.setTenantCodeDesc("-");
            }
        }

        // build manually so pages/total are preserved even when results is empty
        PageResponse<BadgeConfigListShowResp> pr = new PageResponse<>();
        pr.setTotal(total);
        pr.setPages(pages);
        pr.setList(results);
        return pr;
    }

    /**
     * 查询徽章详情。
     *
     * @param badgeKey   徽章代码
     * @param tenantCode 业务线(租户)代码
     * @return 详情数据
     * @throws CjjClientException 未找到对应徽章
     */
    public BadgeConfigDetailResp detail(String badgeKey, String tenantCode) {
        ErrorCollector ec = new ErrorCollector();
        if (StringUtils.isBlank(badgeKey) || StringUtils.isBlank(tenantCode)) {
            ec.add(ResponseCode.BADGE_ARG_ERROR, "badgeKey/tenantCode不能为空");
        }
        ec.throwCombinedIfAny();
        BadgeConfigDetailResp resp = badgeRuleConfigDAO.selectBadgeDetail(badgeKey, tenantCode);
        if (resp == null) {
            ec.add(ResponseCode.BADGE_NOT_FOUND, "未找到徽章：" + badgeKey + ", 业务线: " + tenantCode);
        }
        ec.throwCombinedIfAny();
        return resp;
    }

    /**
     * 复制徽章配置（返回副本数据，不落库）。
     *
     * @param badgeKey   原始徽章代码
     * @param tenantCode 业务线(租户)代码
     * @return 副本详情（badgeKey/badgeName 已追加标识）
     * @throws CjjClientException 未找到对应徽章
     */
    public BadgeConfigDetailResp copy(String badgeKey, String tenantCode) {
        ErrorCollector ec = new ErrorCollector();
        if (StringUtils.isBlank(badgeKey) || StringUtils.isBlank(tenantCode)) {
            ec.add(ResponseCode.BADGE_ARG_ERROR, "badgeKey/tenantCode不能为空");
        }
        BadgeConfigDetailResp resp = null;
        if (StringUtils.isNotBlank(badgeKey) && StringUtils.isNotBlank(tenantCode)) {
            resp = badgeRuleConfigDAO.selectBadgeDetail(badgeKey, tenantCode);
            if (resp == null) {
                ec.add(ResponseCode.BADGE_NOT_FOUND, "未找到徽章：" + badgeKey + ", 业务线: " + tenantCode);
            }
        }
        ec.throwCombinedIfAny();

        resp.setBadgeKey(badgeKey + "_copy");
        resp.setBadgeName(resp.getBadgeName() + "_复制");

        return resp;
    }

    /**
     * 控制徽章运行状态。
     *
     * @param badgeKey       徽章代码
     * @param tenantCode     业务线(租户)代码
     * @param whetherWorking 1=运行中，0=结束运行
     * @throws CjjClientException 业务状态不允许或规则失效
     * @throws CjjServerException 数据库更新失败
     */
    public void working(String badgeKey, String tenantCode, Integer whetherWorking) {
        if (StringUtils.isBlank(badgeKey) || StringUtils.isBlank(tenantCode)) {
            throw new CjjClientException(ResponseCode.BADGE_ARG_ERROR.getCode(), "badgeKey/tenantCode不能为空");
        }
        if (whetherWorking == null || (whetherWorking != 0 && whetherWorking != 1)) {
            throw new CjjClientException(ResponseCode.BADGE_ARG_ERROR.getCode(), "whetherWorking仅支持0-结束运行/1-运行中");
        }

        // 1) 定位徽章
        BadgeBaseInfoExample ex = new BadgeBaseInfoExample();
        ex.createCriteria().andBadgeKeyEqualTo(badgeKey)
                .andTenantCodeEqualTo(tenantCode);
        List<BadgeBaseInfo> list = badgeBaseInfoDAO.selectByExample(ex);
        if (list == null || list.isEmpty()) {
            throw new CjjServerException(ResponseCode.BADGE_NOT_FOUND.getCode(), ResponseCode.BADGE_NOT_FOUND.getMsg());
        }
        BadgeBaseInfo exists = list.get(0);

        Byte curStatus = exists.getStatus();
        final byte INIT = Byte.parseByte(BadgeBaseStatusEnum.INIT.getCode());
        final byte RUNNING = Byte.parseByte(BadgeBaseStatusEnum.RUNNING.getCode());
        final byte END = Byte.parseByte(BadgeBaseStatusEnum.END.getCode());

        // 2) 计算目标状态 + 业务校验
        byte toStatus;
        if (whetherWorking == 1) {
            // 只能从 初始化 或 运行结束 切到 运行中
            if (!(Objects.equals(curStatus, INIT) || Objects.equals(curStatus, END))) {
                throw new CjjClientException(ResponseCode.BADGE_ARG_ERROR.getCode(), "操作失败！徽章信息错误，请检查！");
            }

            // 校验有效期：短期有效必须 expire_time >= 今日；长期有效不受限
            BadgeRuleConfigExample ruleEx = new BadgeRuleConfigExample();
            ruleEx.createCriteria().andBadgeKeyEqualTo(badgeKey)
                    .andTenantCodeEqualTo(tenantCode);
            List<BadgeRuleConfig> rules = badgeRuleConfigDAO.selectByExample(ruleEx);
            BadgeRuleConfig rule = rules.isEmpty() ? null : rules.get(0);

            if (rule == null) {
                throw new CjjServerException(ResponseCode.BADGE_RULE_NOT_FOUND.getCode(), ResponseCode.BADGE_RULE_NOT_FOUND.getMsg());
            } else {
                Integer validType = rule.getValidType() == null ? null : rule.getValidType().intValue();
                if (validType != null && validType == 2) { // 2-短期有效
                    Date expire = rule.getExpireTime();
                    if (expire == null) {
                        throw new CjjClientException(ResponseCode.BADGE_RULE_EXPIRE_REQUIRED.getCode(), ResponseCode.BADGE_RULE_EXPIRE_REQUIRED.getMsg());
                    } else {
                        Date todayStart = DateUtils.getTimeAtStartOfDay(new Date());
                        Date expireEndOfDay = DateUtils.getTimeAtEndOfDay(expire);
                        if (expireEndOfDay.before(todayStart)) {
                            throw new CjjServerException(ResponseCode.BADGE_RULE_EXPIRED.getCode(), "运行失败！徽章有效期结束日必须大于等于今日！");
                        }
                    }
                }
            }
            toStatus = RUNNING;

        } else {
            // whetherWorking == 0：结束运行 仅允许从 运行中 切到 运行结束
            if (!Objects.equals(curStatus, RUNNING)) {
                throw new CjjClientException(ResponseCode.BADGE_ARG_ERROR.getCode(), "操作失败！徽章信息错误，请检查！");
            }
            toStatus = END;
        }

        // 3) 更新状态
        BadgeBaseInfo badgeBaseInfo = new BadgeBaseInfo();
        badgeBaseInfo.setId(exists.getId());
        badgeBaseInfo.setStatus(toStatus);
        badgeBaseInfo.setUpdatedBy(ParameterThreadLocal.getName());
        badgeBaseInfo.setUpdatedAt(new Date());

        int r = badgeBaseInfoDAO.updateByPrimaryKeySelective(badgeBaseInfo);
        if (r != 1) {
            throw new CjjServerException(ResponseCode.BADGE_DB_UPDATE_FAILED.getCode(), "更新徽章状态失败");
        }

        log.info("更新徽章状态成功: badgeKey={}, from {} to {}", badgeKey, curStatus, toStatus);
    }

    private BadgeOperatorEnum assertValidOp(String opCode) {
        BadgeOperatorEnum op = BadgeOperatorEnum.fromCode(StringUtils.trimToEmpty(opCode));
        if (op == null) {
            throw new CjjClientException(ResponseCode.BADGE_OPERATOR_ILLEGAL.getCode(),
                    ResponseCode.BADGE_OPERATOR_ILLEGAL.getMsg());
        }
        return op;
    }

    private boolean isNumeric(String s) {
        try {
            new java.math.BigDecimal(s);
            return true;
        } catch (Exception ignore) {
            return false;
        }
    }

    /**
     * 依据“阈值是否数字/是否为空”与“运算符”进行整体验证，并返回规范化后的 (op, threshold)
     * - 可能返回 threshold = null（字符串为空/不为空 时）
     */
    private String validateOpAndThreshold(BadgeOperatorEnum op, String rawThreshold) {
        // 1) 空值类运算符：阈值必须为空；忽略任何传入/历史值
        if (op == BadgeOperatorEnum.STRING_EMPTY || op == BadgeOperatorEnum.STRING_NOT_EMPTY) {
            return null; // OK
        }

        // 2) 其他运算符需要阈值
        String t = StringUtils.trimToNull(rawThreshold);
        if (t == null) {
            throw new CjjClientException(ResponseCode.BADGE_THRESHOLD_REQUIRED.getCode(),
                    ResponseCode.BADGE_THRESHOLD_REQUIRED.getMsg());
        }
        if (t.length() > 100) {
            throw new CjjClientException(ResponseCode.BADGE_THRESHOLD_TOO_LONG.getCode(),
                    ResponseCode.BADGE_THRESHOLD_TOO_LONG.getMsg());
        }

        // 3) 按“运算符类型”校验
        EnumSet<BadgeOperatorEnum> numericOps = EnumSet.of(
                BadgeOperatorEnum.EQUALS, BadgeOperatorEnum.NOT_EQUALS,
                BadgeOperatorEnum.GREATER_THAN, BadgeOperatorEnum.GREATER_THAN_OR_EQUAL,
                BadgeOperatorEnum.LESS_THAN, BadgeOperatorEnum.LESS_THAN_OR_EQUAL
        );

        if (numericOps.contains(op)) {
            if (!isNumeric(t)) {
                throw new CjjClientException(ResponseCode.BADGE_OPERATOR_MISMATCH.getCode(),
                        "数值运算符仅支持数值阈值: =, !=, >, >=, <, <=");
            }
            return t; // 数值阈值原样返回（字符串形式存库）
        }

        if (op == BadgeOperatorEnum.STRING_EQUALS) {
            // 无论 t 看起来是否是数字，都按“字符串等于”处理
            return t;
        }

        // 兜底（当前只剩字符串类）
        throw new CjjClientException(ResponseCode.BADGE_OPERATOR_ILLEGAL.getCode(),
                ResponseCode.BADGE_OPERATOR_ILLEGAL.getMsg());
    }


    /**
     * 发起徽章试跑任务（按测算日期），返回 taskId。
     *
     * @param req 试跑请求（含 badgeKey 与 measureDate）
     * @return 任务编号 taskId
     * @throws CjjClientException 参数/业务校验失败
     * @throws CjjServerException 数据库写入失败
     */
    public String trial(BadgeConfigTrialReq req) {
        ErrorCollector ec = new ErrorCollector();
        final String curUser = ParameterThreadLocal.getName();
        final Date now = new Date();

        // 1) 参数校验
        if (StringUtils.isBlank(req.getBadgeKey()) || StringUtils.isBlank(req.getTenantCode())) {
            ec.add(ResponseCode.BADGE_ARG_ERROR, "badgeKey/tenantCode不能为空");
        }
        String tenantCode = req.getTenantCode();
        Date dayStart = DateUtils.getTimeAtStartOfDay(req.getMeasureDate());
        Date todayStart = DateUtils.getTimeAtStartOfDay(now);
        if (dayStart.after(todayStart)) {
            ec.add(ResponseCode.BADGE_TRIAL_DATE_FUTURE_FORBIDDEN);
        }
        Date dayEnd = DateUtils.getNext(dayStart);

        // 2) 徽章存在 & 取出租户
        BadgeBaseInfoExample ex = new BadgeBaseInfoExample();
        ex.createCriteria().andBadgeKeyEqualTo(req.getBadgeKey())
                .andTenantCodeEqualTo(tenantCode);
        List<BadgeBaseInfo> bases = badgeBaseInfoDAO.selectByExample(ex);
        if (bases == null || bases.isEmpty()) {
            ec.add(ResponseCode.BADGE_TRIAL_BADGE_NOT_FOUND);
        }
        ec.throwCombinedIfAny();

        // 2A) 最近一条试跑是否 RUNNING
        BadgeAchieveTask latestTrial = badgeAchieveTaskDetailDAO
                .selectLatestTrial(tenantCode, req.getBadgeKey());
        if (latestTrial != null) {
            byte running = Byte.parseByte(BadgeTaskStatusEnum.PROCESSING.getCode());
            if (Objects.equals(latestTrial.getTaskStatus(), running)) {
                ec.add(ResponseCode.BADGE_TRIAL_DUP_IN_PROGRESS);
            }
        }

        // 2B) 取最近成功试跑
        BadgeAchieveTask latestSuccessTrial = badgeAchieveTaskDetailDAO
                .selectLatestSuccessfulTrial(tenantCode, req.getBadgeKey());
        String refTaskId = latestSuccessTrial == null ? null : latestSuccessTrial.getTaskId();

        // 3) 业务约束
        // 3.1 同 badgeKey+measureDate 只能有一条非终态(1,2)

        int dup = badgeAchieveTaskDAO.countNonTerminalByBadgeAndDate(req.getBadgeKey(), tenantCode, dayStart, dayEnd);
        if (dup > 0) {
            ec.add(ResponseCode.BADGE_TRIAL_DUP_IN_PROGRESS);
        }
        // 3.2 同 badgeKey 的非终态任务最多 7 条
        int inProgress = badgeAchieveTaskDAO.countNonTerminalByBadge(req.getBadgeKey(), tenantCode);
        if (inProgress >= 7) {
            ec.add(ResponseCode.BADGE_TRIAL_TOO_MANY_IN_PROGRESS);
        }

        // 4) 生成任务
        String taskId = java.util.UUID.randomUUID().toString().replace("-", "");

        BadgeAchieveTask task = new BadgeAchieveTask();
        task.setTaskId(taskId);
        task.setTaskType((byte) 1); // 1-试跑
        task.setTaskStatus(Byte.valueOf(BadgeTaskStatusEnum.INIT.getCode())); // "1" -> 1
        task.setFailMsg(null);
        task.setOperatorName(curUser);
        task.setTenantCode(tenantCode);
        task.setMeasureDate(dayStart);
        task.setBadgeKey(req.getBadgeKey());
        task.setCreatedAt(now);
        task.setUpdatedAt(now);

        ec.throwCombinedIfAny();

        int ins = badgeAchieveTaskMapper.insertSelective(task);
        if (ins != 1) {
            throw new CjjServerException(ResponseCode.BADGE_TRIAL_DB_INSERT_FAILED.getCode(),
                    ResponseCode.BADGE_TRIAL_DB_INSERT_FAILED.getMsg());
        }

        // 返回 taskId 给前端 toast
        return taskId;
    }

    /**
     * 分页查询试跑任务列表。
     *
     * @param req 查询条件与分页参数
     * @return 分页结果
     */
    public PageResponse<BadgeTrialTaskShowResp> trialList(BadgeTrialQueryReq req) {
        if (req.getCreatedAtStart() != null && req.getCreatedAtEnd() != null
                && req.getCreatedAtStart().after(req.getCreatedAtEnd())) {
            Date tmp = req.getCreatedAtStart();
            req.setCreatedAtStart(req.getCreatedAtEnd());
            req.setCreatedAtEnd(tmp);
        }
        if (req.getCreatedAtEnd() != null) {
            Date todayEnd = DateUtils.getTimeAtEndOfDay(new Date());
            if (req.getCreatedAtEnd().after(todayEnd)) {
                req.setCreatedAtEnd(todayEnd);
            }
        }

        if (StringUtils.isBlank(req.getTenantCode()) || StringUtils.isBlank(req.getBadgeKey())) {
            throw new CjjClientException(ResponseCode.BADGE_ARG_ERROR.getCode(), "badgeKey/tenantCode不能为空");
        }

        int pageNo = Math.max(1, req.getPageNum());
        int pageSize = Math.max(1, req.getPageSize());
        int offset = (pageNo - 1) * pageSize;

        int total = badgeAchieveTaskDetailDAO.countTrialTasks(req);

        if (total == 0) {
            return PageResponse.empty();
        }

        List<BadgeTrialTaskShowResp> rows =
                badgeAchieveTaskDetailDAO.selectTrialTasks(req, offset, pageSize);

        // Map status desc
        for (BadgeTrialTaskShowResp vo : rows) {
            String code = vo.getTaskStatus() == null ? null : vo.getTaskStatus().toString();
            BadgeTaskStatusEnum en = BadgeTaskStatusEnum.getByCode(code);
            vo.setTaskStatusDesc(en != null ? en.getDesc() : "-");
        }

        int pages = (total + pageSize - 1) / pageSize;
        return PageResponse.of((long) total, pages, rows);
    }

    /**
     * 分页查询试跑结果明细。
     *
     * @param req 查询条件（含 badgeKey / taskId 等）
     * @return 分页结果
     * @throws CjjClientException 查无数据或参数非法
     */
    public PageResponse<BadgeTrialTaskResultShowResp> trialDetailResult(BadgeTrialResultQueryReq req) {
        if (StringUtils.isBlank(req.getBadgeKey()) || StringUtils.isBlank(req.getTaskId())) {
            throw new CjjClientException(ResponseCode.BADGE_ARG_ERROR.getCode(), "badgeKey/taskId不能为空");
        }

        int pageNum = Math.max(1, req.getPageNum());
        final int pageSize = 10; // 固定每页 10 条
        int offset = (pageNum - 1) * pageSize;

        long total = badgeAchieveTaskDetailDAO.countTrialResults(req);
        if (total == 0) {
            return PageResponse.empty();
        }

        List<BadgeTrialTaskResultShowResp> rows =
                badgeAchieveTaskDetailDAO.selectTrialResults(req, offset, pageSize);

        // 序号（跨页 1-based）
        int start = offset + 1;
        for (int i = 0; i < rows.size(); i++) {
            rows.get(i).setIndex(String.valueOf(start + i));
        }

        int pages = (int) ((total + pageSize - 1) / pageSize);
        return PageResponse.of(total, pages, rows);
    }

    /**
     * 构建试跑结果导出数据（用于生成 Excel）。
     *
     * @param req 查询条件（badgeKey + taskId 必填）
     * @return 导出响应（文件名、表头与表体数据）
     * @throws CjjClientException 参数非法
     */
    public List<TrialResultDownloadVo> buildTrialDetailData(BadgeTrialResultQueryReq req) {
        ErrorCollector ec = new ErrorCollector();
        if (StringUtils.isBlank(req.getBadgeKey())) {
            ec.add(ResponseCode.BADGE_ARG_ERROR, "勋章code不能为空");
        }
        if (StringUtils.isBlank(req.getTaskId())) {
            ec.add(ResponseCode.BADGE_ARG_ERROR, "试跑任务编号(taskId)不能为空");
        }
        ec.throwCombinedIfAny();

        // 全量拉取（DAO 内部已做达成/排序过滤：按达成时间倒序）
        List<BadgeTrialTaskResultShowResp> rows =
                badgeAchieveTaskDetailDAO.selectTrialResultsAllSuccess(req);

        if (rows == null || rows.isEmpty()) {
            return Collections.emptyList();
        }

        return IntStream.range(0, rows.size())
                .mapToObj(idx -> {
                    BadgeTrialTaskResultShowResp r = rows.get(idx);
                    String createdStr = r.getCreatedAt() == null ? "" :
                            DateUtils.convert2Str(r.getCreatedAt(), DateUtils.YMDHMS2);
                    return TrialResultDownloadVo.builder()
                            .id(idx + 1)
                            .userName(Optional.ofNullable(r.getUserName()).orElse(""))
                            .badgeKey(Optional.ofNullable(r.getBadgeKey()).orElse(""))
                            .badgeName(Optional.ofNullable(r.getBadgeName()).orElse(""))
                            .planResult(Optional.ofNullable(r.getPlanResult()).orElse(""))
                            .achievedAt(createdStr)
                            .build();
                })
                .collect(Collectors.toList());
    }

    /**
     * 获取勋章下拉框数据
     *
     * @param tenantCode 租户代码，可选
     * @return CommonResult<List < SelectElementResp>> SelectElementResp中value为勋章code，name为勋章名称
     */
    public List<SelectElementResp> getBadgeOptions(String tenantCode) {
        return badgeRuleConfigDAO.selectAllBadgeOptions(tenantCode);
    }

    /**
     * 获取当前用户租户信息
     *
     * @return List<SelectElementResp>
     */
    public List<SelectElementResp> getUserTenantCode() {
        List<SelectElementResp> result = new ArrayList<>();
        Map<String, AuthDataSourceConfigDTO> authDataSourceMap = configs.getAuthDataSourceMap();
        AuthDataSourceConfigDTO qualityConfig = authDataSourceMap.get("quality");
        if (Objects.isNull(qualityConfig)) {
            log.warn("缺少配置，无法查询租户信息");
            return result;
        }
        ParameterThreadLocal.setTenantCode("shuhe");
        String uid = ParameterThreadLocal.getUid();
        DataAuthorizationCheckReq dataAuthorizationCheckReq = DataAuthorizationCheckReq.builder()
                .applicationCode("collectionmeasure")
                .dataResourceTypeCode(qualityConfig.getDataResourceTypeCode())
                .userId(uid)
                .build();
        List<DataAuthorizationVo> effectiveDataAuth = new ArrayList<>();
        try {
            effectiveDataAuth.addAll(dataAuthorizationApiFeignClient.findEffectiveDataAuth(dataAuthorizationCheckReq));
        } catch (Exception e) {
            log.error("dataAuthorizationApiFeignClient findEffectiveDataAuth error", e);
        }
        if (CollectionUtils.isNotEmpty(effectiveDataAuth)) {
            Map<String, TenantInfoConfigDTO> tenantInfoConfigMap = configs.getTenantInfoConfigMap();
            effectiveDataAuth.forEach(item -> {
                TenantInfoConfigDTO tenantInfoConfig = tenantInfoConfigMap.get(item.getResourceOuterCode());
                if (Objects.nonNull(tenantInfoConfig)) {
                    SelectElementResp selectElementResp = new SelectElementResp();
                    selectElementResp.setName(tenantInfoConfig.getTenantName());
                    selectElementResp.setValue(tenantInfoConfig.getTenantCode());
                    result.add(selectElementResp);
                }
            });
        }
        return result;
    }

    /**
     * 获取当前用户租户信息
     *
     * @return List<String>
     */
    public List<String> getUserTenantCodeList() {
        List<SelectElementResp> userTenantCode = getUserTenantCode();
        if (CollectionUtils.isEmpty(userTenantCode)) {
            return null;
        }
        return userTenantCode.stream().map(SelectElementResp::getValue).collect(Collectors.toList());
    }

    /**
     * 校验用户租户信息
     *
     * @param tenantCode 租户信息
     * @return boolean
     */
    public boolean checkUserTenantCode(String tenantCode) {
        List<String> userTenantCodeList = getUserTenantCodeList();
        if (CollectionUtils.isEmpty(userTenantCodeList)) {
            return false;
        }
        return userTenantCodeList.contains(tenantCode);
    }


}
