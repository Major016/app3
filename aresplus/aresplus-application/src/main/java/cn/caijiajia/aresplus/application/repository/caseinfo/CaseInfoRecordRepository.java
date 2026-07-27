package cn.caijiajia.aresplus.application.repository.caseinfo;

import cn.caijiajia.aresplus.application.converter.caseInfo.CaseInfoConverter;
import cn.caijiajia.aresplus.domain.bo.caseinfo.*;
import cn.caijiajia.aresplus.domain.vo.caseinfo.*;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.SearchType;
import cn.caijiajia.aresplus.dto.req.caseinfo.TelPersonalCasePoolRequestBase;
import cn.caijiajia.aresplus.dto.resp.caseinfo.*;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCaseInfoRecordExtMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCaseInfoRecordMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfoRecord;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcCaseInfoRecordExt;
import cn.caijiajia.collectionbase.enums.TurnProperty;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.hutool.core.collection.CollectionUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

/**
 * CaseInfoRecordRepository
 */
@Slf4j
@Repository
public class CaseInfoRecordRepository {
    @Resource
    private ModelMapper modelMapper;
    @Resource
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Resource
    private PlcCaseInfoRecordExtMapper plcCaseInfoRecordExtMapper;
    @Resource
    private CaseInfoConverter caseInfoConverter;

    /**
     * 根据条件查询个人案例信息
     *
     * @param telPersonalCasePoolRequest 包含查询条件的基础请求对象
     * @param personalCaseInfoQueryVo 包含更详细查询条件的查询视图对象
     * @return PageInfo<TelPersonalCasePoolResponse> 返回查询结果的分页信息，包含当前页的案例信息列表
     */
    public PageInfo<TelPersonalCasePoolResponse> queryPersonalCaseByCondition(TelPersonalCasePoolRequestBase telPersonalCasePoolRequest, PersonalCaseInfoQueryVo personalCaseInfoQueryVo) {
        PageInfo<TelPersonalCasePoolResponse> pageInfo = new PageInfo<>();
        List<TelPersonalCasePoolResultBo> telPersonalCasePoolResultBos;
        try (Page<Object> page = PageHelper.startPage(telPersonalCasePoolRequest.getPage() + 1, telPersonalCasePoolRequest.getSize())) {
            telPersonalCasePoolResultBos = plcCaseInfoRecordMapper.queryPersonalCasesByCondition(personalCaseInfoQueryVo);
            pageInfo.setTotal(page.getTotal());
            pageInfo.setPageSize(page.getPageSize());
            pageInfo.setPages(page.getPages());
            pageInfo.setPageNum(page.getPageNum());
        }
        if (CollectionUtils.isEmpty(telPersonalCasePoolResultBos)) {
            pageInfo.setList(Collections.emptyList());
            return pageInfo;
        }
        List<TelPersonalCasePoolResponse> personalCasePoolResponses;
        if (!Optional.ofNullable(personalCaseInfoQueryVo.getUseCaseInfoRecordExt()).orElse(Boolean.FALSE)) {
            // 补充字段
            List<Long> infoRecordIdList = telPersonalCasePoolResultBos.stream().
                    map(CaseInfoResultBo::getInfoRecordId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            Map<Long, String> caseInfoRecordIdCaseRemarkMap = this.getCaseInfoRecordIdCaseRemarkMap(infoRecordIdList);
            // 组装
            personalCasePoolResponses = telPersonalCasePoolResultBos.stream()
                    .map(telPersonalCasePoolResultBo -> {
                        TelPersonalCasePoolResponse telPersonalCasePoolResponse = caseInfoConverter.toTelPersonalCasePoolResponse(telPersonalCasePoolResultBo);
                        telPersonalCasePoolResponse.setCaseRemark(caseInfoRecordIdCaseRemarkMap.get(telPersonalCasePoolResultBo.getInfoRecordId()));
                        return telPersonalCasePoolResponse;
                    }).collect(Collectors.toList());
            pageInfo.setList(personalCasePoolResponses);
            return pageInfo;
        }
        personalCasePoolResponses = caseInfoConverter.toTelPersonalCasePoolResponse(telPersonalCasePoolResultBos);
        pageInfo.setList(personalCasePoolResponses);
        return pageInfo;
    }

    /**
     * 调解个人案件池查询
     *
     * @param queryVo 包含更详细查询条件的查询视图对象
     * @return PageInfo<MedPersonalCasePoolResp> 返回查询结果的分页信息，包含当前页的案例信息列表
     */
    public PageResponse<MedPersonalCasePoolResp> queryMedPersonalCaseByCondition(MedPersonalCaseInfoQueryVo queryVo) {
        // 分页查询
        PageResponse<MedPersonalCasePoolResp> pageResp;
        List<MedPersonalCasePoolResultBo> list;
        try (Page<Object> page = PageHelper.startPage(queryVo.getPage(), queryVo.getSize())) {
            // 查询案件池
            Integer searchType = queryVo.getSearchType();
            // 支持历史案件查询
            list = SearchType.HISTORY_CASE.getCode().equals(searchType) ? plcCaseInfoRecordMapper.queryMedPersonalHistoryCasesByCondition(queryVo)
                    : plcCaseInfoRecordMapper.queryMedPersonalCasesByCondition(queryVo);
            // 分页信息
            pageResp = PageResponse.ofPageSize(page.getTotal(), queryVo.getSize());
        }
        if (CollectionUtils.isEmpty(list)) {
            return PageResponse.empty();
        }
        List<MedPersonalCasePoolResp> respList;
        // 补充字段
        Map<Long, String> caseInfoRecordIdCaseRemarkMap = this.getCaseInfoRecordIdCaseRemarkMap(queryVo, list);
        // 组装
        respList = list.stream()
                .map(item -> {
                    // 转化
                    MedPersonalCasePoolResp resp = caseInfoConverter.toMedPersonalCasePoolResp(item);
                    // 补充字段
                    if (caseInfoRecordIdCaseRemarkMap != null) {
                        resp.setCaseRemark(caseInfoRecordIdCaseRemarkMap.get(item.getInfoRecordId()));
                    }
                    return resp;
                }).collect(Collectors.toList());
        pageResp.setContent(respList);
        return pageResp;
    }

    /**
     * 查询是否存在特定条件的案例信息。
     *
     * @param nextCaseInfoQueryVo 查询条件对象，包含案件的各种查询条件。
     * @return 返回布尔值，如果存在满足条件的案例则返回true，否则返回false。
     */
    public boolean queryIfCaseExists(NextCaseInfoQueryVo nextCaseInfoQueryVo){
         int num = plcCaseInfoRecordMapper.queryCaseIfExists(nextCaseInfoQueryVo);
         return num > 0;
     }
    /**
     * 根据条件查询下一个案件编号池的结果信息。
     *
     * @param nextCaseInfoQueryVo 查询条件对象，包含案件相关的查询条件。
     * @return 返回一个案件编号池结果的列表，每个结果包含具体的案件编号信息。
     */
     public List<NextCasePoolResultBo> queryNextCaseNumberByCondition(NextCaseInfoQueryVo nextCaseInfoQueryVo){
         List<NextCasePoolResultBo> nextCasePoolResultBos = plcCaseInfoRecordMapper.queryNextCaseNumber(nextCaseInfoQueryVo);
         return nextCasePoolResultBos;
     }

    /**
     * 根据条件查询所有案例信息。
     *
     * @param allCaseInfoQueryVo 包含查询条件的Vo对象，用于指定查询的细节条件。
     * @return 返回一个案例信息列表，每个案例信息包含在TelAllCasePoolResponse对象中。
     */
    public List<TelAllCasePoolResponse> queryAllCaseByCondition(AllCaseInfoQueryVo allCaseInfoQueryVo) {
        List<TelAllCasePoolResultBo> telAllCasePoolResultBos = plcCaseInfoRecordMapper.queryAllCasesByCondition(allCaseInfoQueryVo);
        Type type = new TypeToken<List<TelAllCasePoolResponse>>() {
        }.getType();
        List<TelAllCasePoolResponse> casePoolResponses = modelMapper.map(telAllCasePoolResultBos, type);
        return casePoolResponses;
    }
    /**
     * 查询所有案例的信息总数。
     *
     * @param allCaseInfoQueryVo 包含查询条件的Vo对象，用于筛选案例信息。
     * @return 返回满足查询条件的案例总数。
     */
    public Long queryAllCaseCount(AllCaseInfoQueryVo allCaseInfoQueryVo){
        return plcCaseInfoRecordMapper.queryAllCaseCountByCondition(allCaseInfoQueryVo);
    }
    /**
     * 根据条件查询团队案例信息
     *
     * @param teamCaseInfoQueryVo 查询条件对象，包含团队案例的详细查询条件
     * @return 返回团队案例信息的列表，列表中每个元素都是TelTeamCasePoolResponse类型
     */
    public List<TelTeamCasePoolResponse> queryTeamCaseByCondition(TeamCaseInfoQueryVo teamCaseInfoQueryVo) {
        List<TelTeamCasePoolResultBo> telTeamCasePoolResultBos = plcCaseInfoRecordMapper.queryTeamCasesByCondition(teamCaseInfoQueryVo);
        if (CollectionUtils.isEmpty(telTeamCasePoolResultBos)) {
            return Collections.emptyList();
        }
        List<TelTeamCasePoolResponse> telTeamCasePoolResponseList;
        if (!Optional.ofNullable(teamCaseInfoQueryVo.getUseCaseInfoRecordExt()).orElse(Boolean.FALSE)) {
            // 补充字段
            List<Long> infoRecordIdList = telTeamCasePoolResultBos.stream().
                    map(CaseInfoResultBo::getInfoRecordId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            Map<Long, String> caseInfoRecordIdCaseRemarkMap = this.getCaseInfoRecordIdCaseRemarkMap(infoRecordIdList);
            // 组装
            telTeamCasePoolResponseList = telTeamCasePoolResultBos.stream()
                    .map(telTeamCasePoolResultBo -> {
                        TelTeamCasePoolResponse telTeamCasePoolResponse = caseInfoConverter.toTelTeamCasePoolResultBo(telTeamCasePoolResultBo);
                        telTeamCasePoolResponse.setCaseRemark(caseInfoRecordIdCaseRemarkMap.get(telTeamCasePoolResultBo.getInfoRecordId()));
                        return telTeamCasePoolResponse;
                    }).collect(Collectors.toList());
            return telTeamCasePoolResponseList;
        }
        return caseInfoConverter.toTelTeamCasePoolResultBo(telTeamCasePoolResultBos);
    }

    /**
     * 调解团队案件池查询
     *
     * @param queryVo 包含更详细查询条件的查询视图对象
     * @return PageInfo<MedTeamCasePoolResp> 返回查询结果的分页信息，包含当前页的案例信息列表
     */
    public PageResponse<MedTeamCasePoolResp> queryMedTeamCaseByCondition(MedTeamCaseInfoQueryVo queryVo) {
        // 分页查询
        PageResponse<MedTeamCasePoolResp> pageResp;
        List<MedTeamCasePoolResultBo> list;
        try (Page<Object> page = PageHelper.startPage(queryVo.getPage(), queryVo.getSize())) {
            // 查询案件池
            Integer searchType = queryVo.getSearchType();
            // 支持历史案件查询
            list = SearchType.HISTORY_CASE.getCode().equals(searchType) ? plcCaseInfoRecordMapper.queryMedTeamHistoryCasesByCondition(queryVo)
                    : plcCaseInfoRecordMapper.queryMedTeamCasesByCondition(queryVo);
            // 分页信息
            pageResp = PageResponse.ofPageSize(page.getTotal(), queryVo.getSize());
        }
        if (CollectionUtils.isEmpty(list)) {
            return PageResponse.empty();
        }
        List<MedTeamCasePoolResp> respList;
        // 补充字段
        Map<Long, String> caseInfoRecordIdCaseRemarkMap = this.getCaseInfoRecordIdCaseRemarkMap(queryVo, list);
        // 组装
        respList = list.stream()
                .map(item -> {
                    // 转化
                    MedTeamCasePoolResp resp = caseInfoConverter.toMedTeamCasePoolResp(item);
                    // 补充字段
                    if (caseInfoRecordIdCaseRemarkMap != null) {
                        resp.setCaseRemark(caseInfoRecordIdCaseRemarkMap.get(item.getInfoRecordId()));
                    }
                    return resp;
                }).collect(Collectors.toList());
        pageResp.setContent(respList);
        return pageResp;
    }

    /**
     * 调解全部案件池查询
     *
     * @param queryVo 包含更详细查询条件的查询视图对象
     * @return PageInfo<MedAllCasePoolResp> 返回查询结果的分页信息，包含当前页的案例信息列表
     */
    public PageResponse<MedAllCasePoolResp> queryMedAllCaseByCondition(MedAllCaseInfoQueryVo queryVo) {
        // 分页查询
        PageResponse<MedAllCasePoolResp> pageResp;
        List<MedAllCasePoolResultBo> list;
        try (Page<Object> page = PageHelper.startPage(queryVo.getPage(), queryVo.getSize())) {
            // 查询案件池
            Integer searchType = queryVo.getSearchType();
            // 支持历史案件查询
            list = SearchType.HISTORY_CASE.getCode().equals(searchType) ? plcCaseInfoRecordMapper.queryMedAllHistoryCasesByCondition(queryVo)
                    : plcCaseInfoRecordMapper.queryMedAllCasesByCondition(queryVo);
            // 分页信息
            pageResp = PageResponse.ofPageSize(page.getTotal(), queryVo.getSize());
        }
        if (CollectionUtils.isEmpty(list)) {
            return PageResponse.empty();
        }
        List<MedAllCasePoolResp> respList;
        // 补充字段
        Map<Long, String> caseInfoRecordIdCaseRemarkMap = this.getCaseInfoRecordIdCaseRemarkMap(queryVo, list);
        // 组装
        respList = list.stream()
                .map(item -> {
                    // 转化
                    MedAllCasePoolResp resp = caseInfoConverter.toMedAllCasePoolResp(item);
                    // 补充字段
                    if (caseInfoRecordIdCaseRemarkMap != null) {
                        resp.setCaseRemark(caseInfoRecordIdCaseRemarkMap.get(item.getInfoRecordId()));
                    }
                    return resp;
                }).collect(Collectors.toList());
        pageResp.setContent(respList);
        return pageResp;
    }

    /**
     * 查询团队案例的数量
     *
     * @param teamCaseInfoQueryVo 查询条件对象，包含团队案例的过滤条件
     * @return 返回符合条件的团队案例总数
     */
    public Long queryTeamCaseCount(TeamCaseInfoQueryVo teamCaseInfoQueryVo){
        return plcCaseInfoRecordMapper.queryTeamCaseCountByCondition(teamCaseInfoQueryVo);
    }

    /**
     * 查询经办名下批扣案件，包括主催协催
     *
     * @param userId     用户id
     * @param tenantCode 租户Code
     * @return List<String>
     */
    public List<String> selectCaseNumberByUserId(Long userId, String tenantCode) {
        return plcCaseInfoRecordMapper.selectCaseNumberByUserId(userId, tenantCode);
    }

    /**
     * 查询经办名下批扣案件量，包括主催协催
     *
     * @param userId     用户id
     * @param tenantCode 租户Code
     * @return Long
     */
    public Long countCaseNumberByUserId(Long userId, String tenantCode) {
        return plcCaseInfoRecordMapper.countCaseNumberByUserId(userId, tenantCode);
    }

    /**
     * 根据用户id，查询分配案件Uid总数
     *
     * @param userId     用户id
     * @param tenantCode 租户Code
     * @return List<String>
     */
    public List<String> selectUidByUserId(Long userId, String tenantCode) {
        return plcCaseInfoRecordMapper.selectUidByUserId(userId, tenantCode);
    }

    /**
     * 获取案件分案Id、案件备注Map
     *
     * @param infoRecordIdList infoRecordIdList
     * @return Map<Long, String> 案件分案Id、案件备注Map
     */
    private Map<Long, String> getCaseInfoRecordIdCaseRemarkMap(List<Long> infoRecordIdList) {
        if (CollectionUtils.isEmpty(infoRecordIdList)) {
            return new HashMap<>();
        }
        List<PlcCaseInfoRecordExt> plcCaseInfoRecordExtList = plcCaseInfoRecordExtMapper.selectCaseRemark(infoRecordIdList);
        return plcCaseInfoRecordExtList.stream()
                .filter(plcCaseInfoRecordExt -> plcCaseInfoRecordExt.getCaseInfoRecordId() != null
                        && StringUtils.isNotBlank(plcCaseInfoRecordExt.getCaseRemark()))
                .collect(Collectors.toMap(PlcCaseInfoRecordExt::getCaseInfoRecordId, PlcCaseInfoRecordExt::getCaseRemark, (k1, k2) -> k2));
    }

    /**
     * 检查提供的案件编号列表中是否存在可选的案件编号。
     *
     * @param caseNumberList 一个包含案件编号的字符串列表。
     * @return 返回一个映射，其中包含在案件编号列表中找到的每个案件编号及其对应的案件信息记录。
     */
    public Map<String, CaseInfoRecord> optionalCaseNumberPresent(List<String> caseNumberList) {
        // plc_case_info 有当前案件号就放入更新队列，无就放新增队列
        Condition<CaseInfoRecord> condition = new Condition<>(CaseInfoRecord.class);
        condition.and().andIn(CaseInfoRecord::getCaseNumber, caseNumberList);
        List<CaseInfoRecord> caseInfoRecords = plcCaseInfoRecordMapper.findAllByCondition(condition);

        if (CollectionUtil.isEmpty(caseInfoRecords)) {
            return new HashMap<>();
        }
        Map<String, CaseInfoRecord> caseInfoRecordMap = new HashMap<>(caseNumberList.size());
        caseInfoRecords.forEach(caseInfoRecord -> caseInfoRecordMap.put(caseInfoRecord.getCaseNumber(), caseInfoRecord));
        return caseInfoRecordMap;
    }

    /**
     * 根据案件编号获取案件信息记录。
     *
     * @param caseNumber 案件的唯一编号。
     * @return 返回匹配到的案件信息记录，如果没有找到则返回null。
     */
    public CaseInfoRecord getByCaseNumber(String caseNumber) {
        return plcCaseInfoRecordMapper.findByCaseNumber(caseNumber);
    }

    /**
     * 批量保存或更新案例信息记录列表,进用于分案结果
     *
     * @param turnProp 分案属性
     * @param insertUpdateList 包含待保存或更新的案例信息记录的列表。列表中的每个记录要么有ID（表示更新），要么没有ID（表示插入）。
     *                         该函数将根据ID的存在与否，将记录分成两组，一组用于更新，另一组用于插入。
     *                         对于有ID的记录，视为更新操作；对于无ID的记录，视为插入操作。
     *
     * 注意：该方法不返回任何值，它只是负责将提供的案例信息记录列表批量保存或更新到数据库中。
     */
    public void batchSaveOrUpdateForAllot(String turnProp, List<CaseInfoRecord> insertUpdateList) {
        if (CollectionUtil.isEmpty(insertUpdateList)) {
            return;
        }
        // 初始化用于保存更新操作的案例信息记录列表和插入操作的案例信息记录列表
        List<CaseInfoRecord> updatedCaseInfoRecords = new ArrayList<>(insertUpdateList.size());
        List<CaseInfoRecord> insertCaseInfoRecords = new ArrayList<>(insertUpdateList.size());

        // 遍历传入的列表，将有ID的记录归入更新列表，无ID的记录归入插入列表
        insertUpdateList.forEach(caseInfoRecord -> {
            if (caseInfoRecord.getId() != null) {
                updatedCaseInfoRecords.add(caseInfoRecord);
            } else {
                insertCaseInfoRecords.add(caseInfoRecord);
            }
        });

        // 如果存在需要更新的记录，则执行批量更新操作
        if (CollectionUtil.isNotEmpty(updatedCaseInfoRecords)) {
            // 根据分案属性执行批量更新操作
            if (TurnProperty.ASSIST.name().equals(turnProp)) {
                plcCaseInfoRecordMapper.batchUpdate(updatedCaseInfoRecords);
            }else {
                plcCaseInfoRecordMapper.batchUpdateMajor(updatedCaseInfoRecords);
            }
        }

        // 如果存在需要插入的记录，则执行批量插入操作
        if (CollectionUtil.isNotEmpty(insertCaseInfoRecords)) {
            plcCaseInfoRecordMapper.saveAll(insertCaseInfoRecords);
        }
        log.info("批量更新或插入案件分配记录成功，分案属性：{}，更新记录数：{}，插入记录数：{}", turnProp, updatedCaseInfoRecords.size(), insertCaseInfoRecords.size());
    }

    /**
     * 获取案件备注
     *
     * @param queryVo 查询
     * @param list    list
     * @return Map<Long, String> 分案记录Id，案件备注
     */
    private Map<Long, String> getCaseInfoRecordIdCaseRemarkMap(BaseCaseInfoQueryVo queryVo, List<? extends CaseInfoResultBo> list) {
        // 是否使用PlcCaseInfoRecordExt表
        Boolean useCaseInfoRecordExt = queryVo.getUseCaseInfoRecordExt();
        // 案件备注
        Map<Long, String> caseInfoRecordIdCaseRemarkMap = null;
        if (useCaseInfoRecordExt == null || !useCaseInfoRecordExt) {
            // 如果没用，则单独查询当前页，案件备注字段
            List<Long> infoRecordIdList = list.stream().
                    map(CaseInfoResultBo::getInfoRecordId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            // 获取案件分案Id、案件备注Map
            caseInfoRecordIdCaseRemarkMap = this.getCaseInfoRecordIdCaseRemarkMap(infoRecordIdList);
        }
        return caseInfoRecordIdCaseRemarkMap;
    }

}
