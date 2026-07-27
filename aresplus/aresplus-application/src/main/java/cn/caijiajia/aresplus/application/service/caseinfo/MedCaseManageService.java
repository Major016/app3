package cn.caijiajia.aresplus.application.service.caseinfo;

import cn.caijiajia.aresplus.application.converter.caseInfo.CaseInfoConverter;
import cn.caijiajia.aresplus.application.repository.caseinfo.CaseInfoRecordRepository;
import cn.caijiajia.aresplus.application.repository.caseinfo.UserTagRepository;
import cn.caijiajia.aresplus.application.repository.constantconfig.ConstantConfigRepository;
import cn.caijiajia.aresplus.application.service.AbstractBaseCaseInfoService;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.application.utils.StringConvertUtils;
import cn.caijiajia.aresplus.domain.bo.caseinfo.SortBo;
import cn.caijiajia.aresplus.domain.vo.caseinfo.BaseCaseInfoQueryVo;
import cn.caijiajia.aresplus.domain.vo.caseinfo.MedAllCaseInfoQueryVo;
import cn.caijiajia.aresplus.domain.vo.caseinfo.MedPersonalCaseInfoQueryVo;
import cn.caijiajia.aresplus.domain.vo.caseinfo.MedTeamCaseInfoQueryVo;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.PoolType;
import cn.caijiajia.aresplus.dto.enums.SearchType;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.caseinfo.*;
import cn.caijiajia.aresplus.dto.resp.MedCasePoolNextResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.MedAllCasePoolResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.MedPersonalCasePoolResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.MedTeamCasePoolResp;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;

/**
 * 调解案件池
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class MedCaseManageService extends AbstractBaseCaseInfoService {
    @Resource
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Resource
    private UserTagRepository userTagRepository;
    @Resource
    private ConstantConfigRepository constantConfigRepository;
    @Resource
    private CaseInfoConverter caseInfoConverter;
    /**
     * 历史案件排序字段
     */
    private final Set<String> HISTORY_CASE_SORT_FIELD = new HashSet<>(Arrays.asList("uid",
            "case_number",
            "channel_cust_no",
            "customer_name",
            "apply_name",
            "case_status",
            "rule_name",
            "med_filing_date",
            "med_expiry_date",
            "med_money",
            "overdue_days",
            "today_money",
            "total_overdue_amount",
            "total_unpaid_principal",
            "phone_code",
            "lately_followup_time"));
    /**
     * 非历史案件排序字段
     */
    private final Set<String> NOT_HISTORY_CASE_SORT_FIELD = new HashSet<>(Arrays.asList("uid",
            "case_number",
            "channel_cust_no",
            "customer_name",
            "apply_name",
            "case_status",
            "rule_name",
            "current_collector_real_name",
            "assist_collector_real_name",
            "med_filing_date",
            "med_expiry_date",
            "assist_case_expire_date",
            "med_money",
            "overdue_days",
            "today_money",
            "total_overdue_amount",
            "total_unpaid_principal",
            "phone_code",
            "lately_followup_time",
            "distribute_time"
    ));

    /**
     * 查询个人案件池详情
     *
     * @param req       req
     * @param userModel userModel
     * @return PageResponse<MedPersonalCasePoolResp>
     */
    public PageResponse<MedPersonalCasePoolResp> queryMedPersonalCasePool(MedPersonalCasePoolReq req, UserModel userModel) {
        // 构造查询条件
        MedPersonalCaseInfoQueryVo queryVo = caseInfoConverter.toMedPersonalCaseInfoQueryVo(req);
        // 模糊查询处理
        StringConvertUtils.medAntiInjection(queryVo);
        // 构造请求体
        boolean result = this.prepareCaseRequest(req, queryVo, userModel);
        if (!result) {
            return PageResponse.empty();
        }
        return caseInfoRecordRepository.queryMedPersonalCaseByCondition(queryVo);
    }

    /**
     * 查询团队案件信息
     *
     * @param req       req
     * @param userModel userModel
     * @return PageResponse<MedTeamCasePoolResp>
     */
    public PageResponse<MedTeamCasePoolResp> queryMedTeamCasePool(MedTeamCasePoolReq req, UserModel userModel) {
        // 构造查询条件
        MedTeamCaseInfoQueryVo queryVo = caseInfoConverter.toMedTeamCaseInfoQueryVo(req);
        // 模糊查询处理
        StringConvertUtils.medMutiAntiInjection(queryVo);

        // 构造请求体
        boolean result = this.prepareCaseRequest(req, queryVo, userModel);
        if (!result) {
            return PageResponse.empty();
        }

        // 数据权限配置
        this.setDataAuthDeptIds(userModel, queryVo);
        // 数据权限不可看任何人
        if (CollectionUtils.isEmpty(queryVo.getDeptIds())
                || CollectionUtils.isEmpty(queryVo.getUserIds())) {
            return PageResponse.empty();
        }
        return caseInfoRecordRepository.queryMedTeamCaseByCondition(queryVo);
    }

    /**
     * 查询所有案件信息
     *
     * @param req       req
     * @param userModel userModel
     * @return PageResponse<MedAllCasePoolResp>
     */
    public PageResponse<MedAllCasePoolResp> queryMedAllCaseInfo(MedAllCasePoolReq req, UserModel userModel) {
        // 构造查询条件
        MedAllCaseInfoQueryVo queryVo = caseInfoConverter.toMedAllCaseInfoQueryVo(req);
        // 模糊查询处理
        StringConvertUtils.medMutiAntiInjection(queryVo);
        // 构造请求体
        boolean result = this.prepareCaseRequest(req, queryVo, userModel);
        if (!result) {
            return PageResponse.empty();
        }

        // 调解员｜主任搜索逻辑
        result = this.setCollectionTypeSearch(queryVo);
        if (!result) {
            return PageResponse.empty();
        }
        return caseInfoRecordRepository.queryMedAllCaseByCondition(queryVo);
    }

    /**
     * 查询调解案件池上一个/下一个客户号
     *
     * @param nextReq   nextReq
     * @param userModel userModel
     * @return MedCasePoolNextResp
     */
    public MedCasePoolNextResp queryMedCasePoolNext(MedNextCasePoolReq nextReq, UserModel userModel) {
        // 响应体
        MedCasePoolNextResp nextResp = new MedCasePoolNextResp();
        Integer type = nextReq.getType();
        // 个人案件池
        if (PoolType.PERSONAL.getCode().equals(type)) {
            // 转化
            MedPersonalCasePoolReq casePoolReq = caseInfoConverter.toMedPersonalCasePoolReq(nextReq);
            // 设置分页
            casePoolReq.setSize(1);
            // 查询
            PageResponse<MedPersonalCasePoolResp> casePoolResp = this.queryMedPersonalCasePool(casePoolReq, userModel);
            // 列表
            List<MedPersonalCasePoolResp> caseRespList = casePoolResp.getContent();
            if (CollectionUtils.isEmpty(caseRespList)) {
                nextResp.setResult("201");
                nextResp.setDescription("已经是最后一个案件！");
                return nextResp;
            }
            // 组装返回
            MedPersonalCasePoolResp caseResp = caseRespList.get(0);
            nextResp.setResult("200");
            nextResp.setDescription("查询成功！");
            nextResp.setCaseNumber(caseResp.getCaseNumber());
            nextResp.setUid(caseResp.getUid());
            return nextResp;
        }
        // 团队案件池
        if (PoolType.TEAM.getCode().equals(type)) {
            // 转化
            MedTeamCasePoolReq casePoolReq = caseInfoConverter.toMedTeamCasePoolReq(nextReq);
            // 设置分页
            casePoolReq.setSize(1);
            // 查询
            PageResponse<MedTeamCasePoolResp> casePoolResp = this.queryMedTeamCasePool(casePoolReq, userModel);
            // 列表
            List<MedTeamCasePoolResp> caseRespList = casePoolResp.getContent();
            if (CollectionUtils.isEmpty(caseRespList)) {
                nextResp.setResult("201");
                nextResp.setDescription("已经是最后一个案件！");
                return nextResp;
            }
            // 组装返回
            MedTeamCasePoolResp caseResp = caseRespList.get(0);
            nextResp.setResult("200");
            nextResp.setDescription("查询成功！");
            nextResp.setCaseNumber(caseResp.getCaseNumber());
            nextResp.setUid(caseResp.getUid());
            return nextResp;
        }
        // 抛出异常
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "非法的案件池类型！");
    }

    /**
     * 查询案件的准备动作
     *
     * @param req       req
     * @param queryVo   queryVo
     * @param userModel userModel
     * @return boolean true 成功 false 失败
     */
    private boolean prepareCaseRequest(BaseCommonCaseBaseSearchRequest req,
                                       BaseCaseInfoQueryVo queryVo,
                                       UserModel userModel) {
        // 分页前端从0开始
        queryVo.setPage(req.getPage() + 1);

        // 呼入案：最近进线时间
        if (Objects.nonNull(req.getInboundTag()) && Objects.equals(req.getInboundTag().intValue(), CommonFlag.YES.getCodeIntValue())) {
            // 查询常量
            String inboundTagDay = constantConfigRepository.queryConstantByParamCache(Constants.inboundTagDay);
            if (StringUtils.isNotEmpty(inboundTagDay)) {
                // 计算时间
                int days = Integer.parseInt(inboundTagDay);
                Date lastInboundDate = DateUtils.subtractDays(new Date(), days);
                // 设置时间
                queryVo.setLastInboundTime(lastInboundDate);
            }
        }

        // 用户标签的查询
        if (StringUtils.isNotEmpty(queryVo.getCustTag())
                || !CollectionUtils.isEmpty(queryVo.getCustTags())) {
            List<String> caseNumbersFromTag = userTagRepository.queryCaseInfoFromUserTag(queryVo);
            // 标签查询无命中案件
            boolean isUserTagMiss = CollectionUtils.isEmpty(caseNumbersFromTag);
            if (isUserTagMiss) {
                return false;
            }
            queryVo.setUserTagCaseNumbers(caseNumbersFromTag);
        }

        // 历史案件查询
        Integer searchType = req.getSearchType();
        boolean isHistoryCase = SearchType.HISTORY_CASE.getCode().equals(searchType);
        if (isHistoryCase) {
            // 通过搜索条件，判断历史案件是否支持查询
            boolean isHistoryCaseNotExists = this.isHistoryCaseNotSupport(req);
            if (isHistoryCaseNotExists) {
                return false;
            }
        }

        // 排序
        List<String> sorts = req.getSorts();
        if (!CollectionUtils.isEmpty(sorts)) {
            List<SortBo> sortList = new ArrayList<>();
            for (String item : sorts) {
                // 转驼峰
                item = item.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
                // 校验
                String[] itemArr = item.split(Constants.COMMA_EN);
                if (itemArr.length != 2) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.PARAM_ERROR_MSG);
                }
                String field = itemArr[0];
                // 排序字段白名单
                Set<String> sortFieldWhiteSet = isHistoryCase ? HISTORY_CASE_SORT_FIELD : NOT_HISTORY_CASE_SORT_FIELD;
                if (!sortFieldWhiteSet.contains(field)) {
                    continue;
                }
                // 转对象
                SortBo sortBo = new SortBo();
                sortBo.setField(field);
                sortBo.setOrder(Direction.DESC.name().equalsIgnoreCase(itemArr[1]) ? Direction.DESC.name() : Direction.ASC.name());
                sortList.add(sortBo);
            }
            queryVo.setSortsV2(sortList);
        }

        // 是否使用案件分案信息扩展表
        queryVo.setUseCaseInfoRecordExt(StringUtils.isNotBlank(queryVo.getCaseRemark()));

        // 设置用户数据
        this.setUserModelData(userModel, queryVo);
        return true;
    }

    /**
     * 是否历史案件不支持查询
     *
     * @param req req
     * @return boolean
     */
    private boolean isHistoryCaseNotSupport(BaseCommonCaseBaseSearchRequest req) {
        // 公共
        return StringUtils.isNotBlank(req.getHandworkCode())
                || !CollectionUtils.isEmpty(req.getHandworkCodes())
                || req.getDistributeTimeStart() != null
                || req.getDistributeTimeEnd() != null
                || req.getAssistCaseExpireDateStart() != null
                || req.getAssistCaseExpireDateEnd() != null
                || StringUtils.isNotBlank(req.getCaseRemark())
                || SearchType.NEW_CASE.getCode().equals(req.getSearchType())
                || SearchType.OLD_CASE.getCode().equals(req.getSearchType())
                // 团队
                || req.getInboundTag() != null
                // 全部&团队
                || StringUtils.isNotBlank(req.getCollectorRealName())
                || StringUtils.isNotBlank(req.getDirectorRealName())
                ;
    }

}
