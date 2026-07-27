package cn.fintecher.fplms.service.service;

import cn.caijiajia.collectionbase.algorithm.model.UserInfoModel;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.InjectionType;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.model.request.CaseMarkParams;
import cn.fintecher.fplms.service.model.response.CaseInfoNoteBookResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: jian.li
 * @Description: 内催案件案件操作
 * @Date 2018/10/10
 */
@Service("caseInfoRecordService")
public class CaseInfoRecordService {

    private final Logger logger = LoggerFactory.getLogger(CaseInfoRecordService.class);

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private JPAQueryFactory jpaQueryFactory;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 案件标色
     * caseMarkParams
     */
    public void markCaseColor(CaseMarkParams caseMarkParams) {
        List<Long> ids = caseMarkParams.getCaseIds();
        for (Long id : ids) {
            CaseInfoRecord caseInfoRecord = caseInfoRecordRepository.findById(id).
                    orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "账户不存在"));
            caseInfoRecordRepository.save(caseInfoRecord);
        }
    }

    /**
     * 增加记事本
     *
     * @param caseInfoRecordId
     * @param notebook
     */
    public void addNoteBook(Long caseInfoRecordId, String notebook) {
        Optional<CaseInfoRecord> one = caseInfoRecordRepository.findOne(QCaseInfoRecord.caseInfoRecord.id.eq(caseInfoRecordId));
        if (!one.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "未找到该申请");
        }
        CaseInfoRecord caseInfoRecord = one.get();
        caseInfoRecordRepository.save(caseInfoRecord);
    }

    /**
     * 根据ID查询分案信息
     *
     * @param caseInfoRecordId
     * @return
     */
    public CaseInfoNoteBookResponse getCaseInfoRecordById(Long caseInfoRecordId) {
        CaseInfoNoteBookResponse response = new CaseInfoNoteBookResponse();
        Optional<CaseInfoRecord> one = caseInfoRecordRepository.findOne(QCaseInfoRecord.caseInfoRecord.id.eq(caseInfoRecordId));
        if (!one.isPresent()) {
            return response;
        }
        return response;
    }

    public void addHandWork(String caseNumber, String handWorkCode) {
        Optional<CaseInfoRecord> one = caseInfoRecordRepository.findOne(QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(caseNumber));
        if (!one.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "客户信息不存在");
        }
        CaseInfoRecord caseInfoRecord = one.get();
        caseInfoRecord.setHandworkCode(handWorkCode);
        caseInfoRecordRepository.save(caseInfoRecord);
    }

    public CaseInfo getMaxDueDaysCaseInfosByRuleCode(String ruleCode, String batchNo) {
        QCaseResultInfo resultInfo = QCaseResultInfo.caseResultInfo;
        QCaseInfo caseInfo = QCaseInfo.caseInfo;
        List<CaseInfo> caseInfos = jpaQueryFactory.select(
                        Projections.bean(
                                CaseInfo.class,
                                caseInfo.id,
                                caseInfo.caseNumber,
                                caseInfo.overdueDays
                        )
                )
                .from(resultInfo).innerJoin(caseInfo).on(caseInfo.caseNumber.eq(resultInfo.customerNo))
                .where(resultInfo.ruleCode.eq(ruleCode)
                        .and(resultInfo.batchNo.eq(batchNo)))
                .orderBy(caseInfo.overdueDays.desc()).limit(1l)
                .fetchResults().getResults();
        return CollectionUtils.isEmpty(caseInfos) ? null : caseInfos.get(0);
    }

    public List<CaseInfo> caseInfosByRuleCode(String ruleCode, String batchNo) {
        QCaseResultInfo resultInfo = QCaseResultInfo.caseResultInfo;
        QCaseInfo caseInfo = QCaseInfo.caseInfo;
        return jpaQueryFactory.select(
                        Projections.bean(
                                CaseInfo.class,
                                caseInfo.id,
                                caseInfo.caseNumber,
                                caseInfo.totalOverdueAmount,
                                caseInfo.overdueDays,
                                caseInfo.uid,
                                caseInfo.totalUnpaidAmount,
                                caseInfo.totalUnpaidPrincipal,
                                caseInfo.tenantCode
                        )
                )
                .from(resultInfo).innerJoin(caseInfo).on(caseInfo.caseNumber.eq(resultInfo.customerNo))
                .where(resultInfo.ruleCode.eq(ruleCode)
                        .and(resultInfo.batchNo.eq(batchNo)))
                .fetchResults().getResults();
    }

    public List<CaseInfo> caseInfosByRuleCode(String ruleCode, String batchNo, List<String> caseNumberList) {
        QCaseResultInfo resultInfo = QCaseResultInfo.caseResultInfo;
        QCaseInfo caseInfo = QCaseInfo.caseInfo;
//        String queryDate = DateUtil.format(new Date(), "yyyy-MM-dd");
//        StringTemplate dateExpr = Expressions.
//                stringTemplate("DATE_FORMAT({0},'%Y-%m-%d')", resultInfo.createdAt);
        return jpaQueryFactory.select(
                        Projections.bean(
                                CaseInfo.class,
                                caseInfo.id,
                                caseInfo.caseNumber,
                                caseInfo.totalOverdueAmount,
                                caseInfo.totalUnpaidAmount,
                                caseInfo.totalUnpaidPrincipal,
                                caseInfo.overdueDays,
                                caseInfo.uid,
                                caseInfo.tenantCode
                        )
                )
                .from(resultInfo).innerJoin(caseInfo).on(caseInfo.caseNumber.eq(resultInfo.customerNo))
                .where(resultInfo.ruleCode.eq(ruleCode)
                        .and(resultInfo.createdAt.goe(DateUtil.beginOfDay(new Date())))
                        .and(resultInfo.createdAt.loe(DateUtil.endOfDay(new Date())))
                        .and(resultInfo.customerNo.notIn(caseNumberList))
                        .and(resultInfo.batchNo.eq(batchNo)))
                .fetchResults().getResults();
    }

    public void saveCaseInforRecords(List<CaseInfoRecord> caseInfoRecords) {
        if (caseInfoRecords.size() <= 0) {
            //没有数据就跳出
            return;
        }
        int batchSize = 500;
        int start = 0;
        int size = batchSize;
        do {
            if (caseInfoRecords.size() - start < size) {
                //不足500数量，重新计算size
                size = caseInfoRecords.size() - start;
            }
            try {
                batchInsert(caseInfoRecords, start, size, INSERT_SQL);
            } catch (Exception e) {
                logger.error("批量保存失败，开始单个保存:saveCaseInforRecords",e);
                //insertOne(size, start, INSERT_SQL, caseInfoRecords);
                throw new CjjServerException(ErrorResponseConstant.BATCH_SAVE_EXCEPTION_CODE, ErrorResponseConstant.BATCH_SAVE_EXCEPTION_MSG);

            }
            start += size;
        } while (start < caseInfoRecords.size());
    }

    private static final String INSERT_SQL = "INSERT INTO plc_case_info_record (case_number, current_collector_id," +
            " current_collector_real_name, current_collector_code, current_dept_id, dept_name,dept_code, case_expire_date,rule_code," +
            "rule_category,operator_id,operator_real_name,distribute_time,created_at,updated_at,tenant_code)" +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?,? ,?,?,now(),now(),now(),?)";

    private void batchInsert(final List<CaseInfoRecord> datas, final int start, final int size, String sql) {
        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                CaseInfoRecord data = datas.get(start + i);
                //设置具体的参数
                ps.setObject(1, data.getCaseInfo().getCaseNumber());
                ps.setObject(2, data.getCurrentCollectorId());
                ps.setObject(3, data.getCurrentCollectorRealName());
                ps.setObject(4, data.getCurrentCollectorCode());
                ps.setObject(5, data.getDeptId());
                ps.setObject(6, data.getDeptName());
                ps.setObject(7, data.getDeptCode());
                ps.setObject(8, data.getCaseExpireDate());
                ps.setObject(9, data.getRuleCode());
                ps.setObject(10, data.getRuleCategory().toString());
                ps.setObject(11, data.getOperatorId());
                ps.setObject(12, data.getOperatorRealName());
                ps.setObject(13, data.getTenantCode());
            }

            @Override
            public int getBatchSize() {
                return size;
            }
        });
    }

    /**
     * 单个保存
     *
     * @param size
     * @param start
     * @param caseInfoRecords
     */
    private void insertOne(int size, int start, String sql, List<CaseInfoRecord> caseInfoRecords) {
        for (int i = 0; i < size; i++) {
            try {
                batchInsert(caseInfoRecords, start + i, 1, sql);
            } catch (Exception e) {
                logger.error("分案-分案信息保存失败,id:{},error信息{}:", caseInfoRecords.get(start + i).getCaseInfo().getCaseNumber(), e.getMessage());
            }
        }
    }


    /**
     * 手动分配，计算经办名下存量案件金额，剔除当前经办下已有的案件金额
     *
     * @param caseInfos
     * @param userId
     * @return
     */
    public BigDecimal handleStockOverdueMoneyForManual(List<CaseInfo> caseInfos, Long userId) {
        BigDecimal stockMoney = new BigDecimal(0);
        List<CaseInfoRecord> caseInfoRecords = IterableUtils.toList(caseInfoRecordRepository.findAll(new BooleanBuilder().and(QCaseInfoRecord.caseInfoRecord.currentCollectorId.eq(userId))));
        Set<String> sets = new HashSet<>();
        if (!caseInfoRecords.isEmpty()) {
            //计算出当初经办下所有的客户号，与当前选择的案件信息计算差集
            Set<String> caseNumbersForUser = caseInfoRecords.stream().map(this::caseNumbers).collect(Collectors.toSet());
            Set<String> caseNumbers = caseInfos.stream().map(CaseInfo::getCaseNumber).collect(Collectors.toSet());
            sets.clear();
            sets.addAll(caseNumbersForUser);
            sets.removeAll(caseNumbers);
        }
        //拿差集进行当前经办名下存量案件金额计算
        //差集为空，直接return 0
        if (!sets.isEmpty()) {
            stockMoney = handleStockMoney(sets);
        }
        return stockMoney;
    }

    public BigDecimal handleStockMoney(Set<String> sets) {
        return caseInfoRepository.totalOverdueAmount(sets);
    }

    private static final String UPDATE_SQL = " UPDATE plc_case_info_record SET current_collector_id =?," +
            "current_collector_real_name =?,current_collector_code =?,current_dept_id =?," +
            "dept_name =?,dept_code =?,case_expire_date =?,rule_code =?,rule_category =?,operator_id =?,operator_real_name=?," +
            "distribute_time = now(),created_at = now(),updated_at = now() ,tenant_code = ?" +
            "WHERE case_number = ?";

    public void updatedCaseInforRecords(List<CaseInfoRecord> caseInfoRecords) {
        if (caseInfoRecords.size() <= 0) {
            //没有数据就跳出
            return;
        }
        int batchSize = 500;
        int start = 0;
        int size = batchSize;
        do {
            if (caseInfoRecords.size() - start < size) {
                //不足500数量，重新计算size
                size = caseInfoRecords.size() - start;
            }
            try {
                batchUpdate(caseInfoRecords, start, size, UPDATE_SQL);
            } catch (Exception e) {
                logger.error("批量更新失败，开始单个更新:updatedCaseInforRecords",e);
                //updateOne(size, start, UPDATE_SQL, caseInfoRecords);
                throw new CjjServerException(ErrorResponseConstant.BATCH_SAVE_EXCEPTION_CODE, ErrorResponseConstant.BATCH_SAVE_EXCEPTION_MSG);
            }
            start += size;
        } while (start < caseInfoRecords.size());
    }

    private void batchUpdate(final List<CaseInfoRecord> datas, final int start, final int size, String sql) {
        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                CaseInfoRecord data = datas.get(start + i);
                //设置具体的参数
                ps.setObject(1, data.getCurrentCollectorId());
                ps.setObject(2, data.getCurrentCollectorRealName());
                ps.setObject(3, data.getCurrentCollectorCode());
                ps.setObject(4, data.getDeptId());
                ps.setObject(5, data.getDeptName());
                ps.setObject(6, data.getDeptCode());
                ps.setObject(7, data.getCaseExpireDate());
                ps.setObject(8, data.getRuleCode());
                ps.setObject(9, data.getRuleCategory().toString());
                ps.setObject(10, data.getOperatorId());
                ps.setObject(11, data.getOperatorRealName());
                ps.setObject(12, data.getCaseInfo().getTenantCode());
                ps.setObject(13, data.getCaseInfo().getCaseNumber());

            }

            @Override
            public int getBatchSize() {
                return size;
            }
        });
    }

    /**
     * 单个更新
     *
     * @param size
     * @param start
     * @param caseInfoRecords
     */
    private void updateOne(int size, int start, String sql, List<CaseInfoRecord> caseInfoRecords) {
        for (int i = 0; i < size; i++) {
            try {
                batchUpdate(caseInfoRecords, start + i, 1, sql);
            } catch (Exception e) {
                logger.error("分案-分案信息更新失败,id:{},error信息{}:", caseInfoRecords.get(start + i).getCaseInfo().getCaseNumber(), e.getMessage());
            }
        }
    }

    private static final String UPDATE_ASSIST_SQL = " UPDATE plc_case_info_record SET assist_collector_id =?," +
            "assist_collector_real_name =?,assist_dept_id =?,assist_dept_code =?,assist_dept_name =?,assist_case_expire_date =?," +
            "updated_at = now() \n" +
            "WHERE case_number = ?";

    public void updatedAssistInfo(List<CaseInfoRecord> caseInfoRecords) {
        if (caseInfoRecords.size() <= 0) {
            //没有数据就跳出
            return;
        }
        int batchSize = 500;
        int start = 0;
        int size = batchSize;
        do {
            if (caseInfoRecords.size() - start < size) {
                //不足500数量，重新计算size
                size = caseInfoRecords.size() - start;
            }
            try {
                batchUpdateAssistInfo(caseInfoRecords, start, size, UPDATE_ASSIST_SQL);
            } catch (Exception e) {
                logger.error("批量更新失败，开始单个更新");
                updateOneForAssist(size, start, UPDATE_ASSIST_SQL, caseInfoRecords);
            }
            start += size;
        } while (start < caseInfoRecords.size());
    }

    private void batchUpdateAssistInfo(final List<CaseInfoRecord> datas, final int start, final int size, String sql) {
        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                CaseInfoRecord data = datas.get(start + i);
                //设置具体的参数
                ps.setObject(1, data.getAssistCollectorId());
                ps.setObject(2, data.getAssistCollectorRealName());
                ps.setObject(3, data.getAssistDeptId());
                ps.setObject(4, data.getAssistDeptCode());
                ps.setObject(5, data.getAssistDeptName());
                ps.setObject(6, data.getAssistCaseExpireDate());
                ps.setObject(7, data.getCaseInfo().getCaseNumber());
            }

            @Override
            public int getBatchSize() {
                return size;
            }
        });
    }

    /**
     * 单个更新 协催信息
     *
     * @param size
     * @param start
     * @param caseInfoRecords
     */
    private void updateOneForAssist(int size, int start, String sql, List<CaseInfoRecord> caseInfoRecords) {
        for (int i = 0; i < size; i++) {
            try {
                batchUpdateAssistInfo(caseInfoRecords, start + i, 1, sql);
            } catch (Exception e) {
                logger.error("协催手动分案-分案信息更新失败,id:{},error信息{}:", caseInfoRecords.get(start + i).getCaseInfo().getCaseNumber(), e.getMessage());
            }
        }
    }

    public String caseNumbers(CaseInfoRecord caseInfoRecord) {
        return caseInfoRecord.getCaseInfo().getCaseNumber();
    }

    /**
     * 案件池
     *
     * @param pageable 分页
     * @return List<Sort.Order>
     */
    public List<Sort.Order> getOrderForCasePool(Pageable pageable) {
        List<Sort.Order> orders = new ArrayList<>();
        if (pageable.getSort().isSorted()) {
            orders.addAll(this.assembleSortOrderCaseInfoPriority(pageable));
        }
        orders.add(new Sort.Order(Sort.Direction.DESC, "caseInfo.id"));
        return orders;
    }

    /**
     * 组装排序字段-同名字段caseInfo优先
     *
     * @param pageable pageable
     * @return List<Sort.Order> orders
     */
    public List<Sort.Order> assembleSortOrderCaseInfoPriority(Pageable pageable) {
        List<Sort.Order> sortOrderList = new ArrayList<>();
        final Set<String> caseInfoFieldNameSet = Arrays.stream(CaseInfo.class.getDeclaredFields())
                .map(Field::getName).collect(Collectors.toSet());
        Iterator<Sort.Order> orderIterator = pageable.getSort().stream().iterator();
        while (orderIterator.hasNext()) {
            Sort.Order order = orderIterator.next();
            if (caseInfoFieldNameSet.contains(order.getProperty())) {
                order = order.withProperty("caseInfo." + order.getProperty());
            }
            sortOrderList.add(order);
        }
        return sortOrderList;
    }

    /**
     * 设置经办库存信息
     * @param ruleCode 规则码
     * @param handlerId 经办ID
     * @param allotRunningModel 经办分配模型
     */
    private void setHandlerStockInfo(RuleCode ruleCode, Long handlerId, UserInfoModel allotRunningModel, List<String> caseNumbers) {
        // 查询经办某个规则码下的存量案件汇总信息
        List<Map<String, Object>> stockCaseList = caseInfoRecordRepository.findStockCaseRecord(handlerId, ruleCode.getRuleCode());
        logger.info("经办的用户ID:{},规则码:{},存量的案件数量{}", handlerId, ruleCode.getRuleCode(), stockCaseList.size());
        if (CollectionUtils.isEmpty(stockCaseList)) {
            return ;
        }
        // 排除存量中已分配的案件
        stockCaseList = stockCaseList.stream().filter(stockCase -> !caseNumbers.contains(stockCase.get("case_number"))).collect(Collectors.toList());
        allotRunningModel.setStockCount(stockCaseList.size());
        // 获取规则码上配置的注水类型
        InjectionType injectionType = ruleCode.getInjectionType() == null ? InjectionType.TOTAL_OVERDUE_AMOUNT : ruleCode.getInjectionType();
        // 汇总查询案件记录中的注水金额
        allotRunningModel.setStockAmount(calculateStockMoney(stockCaseList, injectionType));
        logger.info("经办的用户ID:{},规则码:{},过滤后最终存量的案件的数量{}", handlerId, ruleCode.getRuleCode(), stockCaseList.size());
    }

    /**
     * 计算库存金额。
     * @param stockCaseList 案件列表
     * @param injectionType 注水类型
     * @return 汇总金额
     */
    private BigDecimal calculateStockMoney(List<Map<String, Object>> stockCaseList, InjectionType injectionType) {
        return stockCaseList.stream()
                .map(stockCase -> {
                    Object value = stockCase.get(injectionType.name().toLowerCase());
                    if (value instanceof BigDecimal) {
                        return (BigDecimal) value;
                    } else {
                        // 如果不是BigDecimal类型，则记录错误或返回0
                        BigDecimal valStr;
                        try {
                            valStr = new BigDecimal(String.valueOf(value));
                        } catch (Exception e) {
                            logger.warn("库存金额转换异常,案件数据:{},value:{},error信息:{}", JSON.toJSONString(stockCase), value, e.getMessage());
                            valStr = BigDecimal.ZERO;
                        }
                        return valStr;
                    }
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 根据用户列表和规则代码，转换用户信息为 UserInfoModel 列表。
     * 此函数用于将业务系统中的用户信息转换为运行模型所需的信息格式。
     * 这种转换是必要的，因为运行模型和业务系统可能对用户信息的表示有不同的需求。
     *
     * @param userList 用户列表，包含需要转换的用户信息。
     * @param ruleCode 规则代码，用于确定特定的处理逻辑，例如如何分配案件。
     * @return 返回转换后的 UserInfoModel 列表，每个用户信息在列表中对应一个 UserInfoModel 对象。
     */
    public List<UserInfoModel> getUserInfoModels(List<User> userList, RuleCode ruleCode, List<String> caseNumbers) {
        // 初始化一个空的 UserInfoModel 列表，用于存放转换后的用户信息。
        List<UserInfoModel> allotRunningModels = Lists.newArrayList();

        // 遍历用户列表，对每个用户进行信息转换。
        for (User user : userList) {
            // 创建一个新的 UserInfoModel 对象，用于存放当前用户的转换后信息。
            UserInfoModel allotRunningModel = new UserInfoModel();

            // 设置用户在运行模型中的比例。
            allotRunningModel.setProportion(user.getProportion());
            // 设置用户的唯一标识。
            allotRunningModel.setUserId(user.getId());
            // 设置用户的工号。
            allotRunningModel.setHandCode(user.getEmployeeNumber());
            // 设置用户的姓名。
            allotRunningModel.setRealName(user.getRealName());
            // 设置用户所属部门的标识。
            allotRunningModel.setDeptId(user.getDepartment().getId());
            // 设置用户所属部门的代码。
            allotRunningModel.setDeptCode(user.getDepartment().getDeptCode());
            // 设置用户所属部门的名称。
            allotRunningModel.setDeptName(user.getDepartment().getDeptName());

            // 根据规则代码和用户ID，设置用户的存量案件信息。
            // 查询存量案件
            setHandlerStockInfo(ruleCode, user.getId(), allotRunningModel, caseNumbers);

            // 将转换后的用户信息添加到结果列表中。
            allotRunningModels.add(allotRunningModel);
        }

        // 返回转换后的用户信息列表。
        return allotRunningModels;
    }

    /**
     * 根据规则代码获取案件编号集合
     * 此方法用于查询与特定规则代码关联的所有案件编号
     * 它通过规则代码来过滤相关的案件，返回一个不含重复值的案件编号集合
     *
     * @param ruleCode 规则代码，用于识别特定的规则
     * @return Set<String> 返回一个字符串集合，包含所有与给定规则代码关联的案件编号
     */
    public Set<String> getCaseNumbersByRuleCode(String ruleCode) {
        return caseInfoRecordRepository.getCaseNumbersByRuleCode(ruleCode);
    }
}
