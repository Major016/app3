package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.OperateType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.entity.domain.DateStrategy;
import cn.fintecher.fplms.entity.domain.DateStrategyLog;
import cn.fintecher.fplms.entity.domain.QDateStrategy;
import cn.fintecher.fplms.entity.domain.QDateStrategyLog;
import cn.fintecher.fplms.service.model.request.CaseApplyRecordCommonRequest;
import cn.fintecher.fplms.service.model.request.DateStrategyRequest;
import cn.fintecher.fplms.service.repository.CaseApplyRecordHistoryRepository;
import cn.fintecher.fplms.service.repository.DateStrategyLogRepository;
import cn.fintecher.fplms.service.repository.DateStrategyRepository;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.IterableUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * @ClassName: DateStrategyService
 * @Author: xixi.wang
 * @Date: 2020/11/20 14:12
 * @Version: 1.0
 * @Description:
 */
@Slf4j
@Service
public class DateStrategyService {

    @Resource
    DateStrategyRepository dateStrategyRepository;

    @Autowired
    CaseApplyRecordService caseApplyRecordService;

    @Resource
    DateStrategyLogRepository dateStrategyLogRepository;

    @Autowired
    CaseApplyRecordHistoryRepository caseApplyRecordHistoryRepository;

    /**
     * 查询日期策略列表
     * @param pageable
     * @param request
     * @return
     */
    public Page<DateStrategy> queryDateStrategyPage(Pageable pageable, DateStrategyRequest request) {
        return dateStrategyRepository.findAll(request.getBuilder(), pageable);
    }

    /**
     * 查询日期策略日志列表
     * @param parentId
     * @return
     */
    public List<DateStrategyLog> queryDateStrategyLogList(Long parentId){
        Iterable<DateStrategyLog> all = dateStrategyLogRepository.findAll(QDateStrategyLog.dateStrategyLog.parentId.eq(parentId), new Sort(Sort.Direction.DESC, "timeCreated"));
        return IterableUtils.toList(all);
    }

    /**
     * 查询日期策略审批通过的日志列表
     * @param parentId
     * @return
     */
    public List<DateStrategyLog> queryResponseEntityPassLogList(Long parentId){
        Iterable<DateStrategyLog> all = dateStrategyLogRepository.findAll(QDateStrategyLog.dateStrategyLog.parentId.eq(parentId).and(QDateStrategyLog.dateStrategyLog.applyStatus.eq(ApplyStatus.PASS)), new Sort(Sort.Direction.DESC, "timeCreated"));
        return IterableUtils.toList(all);
    }

    /**
     * 查询策略日志详情
     * @param id
     * @return
     */
    public DateStrategyLog queryDateStrategyLogInfo(Long id){
        Optional<DateStrategyLog> dateStrategyLog = dateStrategyLogRepository.findById(id);
        if(Objects.nonNull(dateStrategyLog)){
            return dateStrategyLog.get();
        }
        return null;
    }

    /**
     * 保存日期策略
     * @param dateStrategy
     * @param userModel
     * @return
     */
    public DateStrategy saveDateStrategy(DateStrategy dateStrategy, UserModel userModel){
        Optional<DateStrategy> one = dateStrategyRepository.findOne(QDateStrategy.dateStrategy.strategyName.eq(dateStrategy.getStrategyName()));
        Optional<DateStrategy> one1 = dateStrategyRepository.findOne(QDateStrategy.dateStrategy.strategyNo.eq(dateStrategy.getStrategyNo()));
        DateStrategyLog dateStrategyLog = new DateStrategyLog();
        MyBeanUtils.copyPropertiesIgnoreNull(dateStrategy, dateStrategyLog);
        Date nowDate = ZwDateUtil.getNowDateTime();
        //新增日期策略
        if(Objects.isNull(dateStrategy.getId())){
            if(one.isPresent()){
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"日期策略名字存在");
            }
            if(one1.isPresent()){
               throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"日期策略代码存在");
            }
            dateStrategyLog.setChangeType(OperateType.CREATE);
            dateStrategyLog.setApplyStatus(ApplyStatus.PASS);
            dateStrategy.setApplyStatus(ApplyStatus.PASS);
            dateStrategy.setCreateTime(nowDate);
            dateStrategy.setTimeCreated(nowDate);
            dateStrategy.setOperatorCode(userModel.getUserCode());
            dateStrategy.setOperatorId(userModel.getUserId());
            dateStrategy.setState(dateStrategy.getState());
            dateStrategy.setOperatorRealName(userModel.getRealName());
        }else{
            dateStrategyLog.setChangeType(OperateType.UPDATE);
            dateStrategyLog.setApplyStatus(ApplyStatus.PENDING);
            Optional<DateStrategy> byId = dateStrategyRepository.findById(dateStrategy.getId());
            String strategyName = byId.get().getStrategyName();
            String strategyNo = byId.get().getStrategyNo();
            if(!strategyName.equals(dateStrategy.getStrategyName()) && (one.isPresent())) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"日期策略名字存在");
            }
            if((!strategyNo.equals(dateStrategy.getStrategyNo())) && (one1.isPresent())){
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"日期策略代码存在");
            }
            dateStrategy = byId.get();
            dateStrategy.setApplyStatus(ApplyStatus.PENDING);
        }
        dateStrategyRepository.saveAndFlush(dateStrategy);
        //生成日期策略提交日志
        dateStrategyLog.setCreateTime(nowDate);
        dateStrategyLog.setTimeCreated(nowDate);
        dateStrategyLog.setParentId(dateStrategy.getId());
        dateStrategyLog.setOperatorCode(userModel.getUserCode());
        dateStrategyLog.setOperatorId(userModel.getUserId());
        dateStrategyLog.setOperatorRealName(userModel.getRealName());
        DateStrategyLog strategyLog = dateStrategyLogRepository.save(dateStrategyLog);

        if(OperateType.CREATE.equals(strategyLog.getChangeType())){
            return dateStrategy;
        }
        //生成新建标签申请审批流
        CaseApplyRecordCommonRequest caseApplyRecordCommonRequest = new CaseApplyRecordCommonRequest();
        caseApplyRecordCommonRequest.setApplyCategoryType("4");
        caseApplyRecordCommonRequest.setCaseIds(Collections.singletonList(strategyLog.getId()));
        caseApplyRecordCommonRequest.setApplyDescription(dateStrategyLog.getRemark());
        caseApplyRecordCommonRequest.setRelationId(dateStrategy.getStrategyNo());
        caseApplyRecordService.createApproval(caseApplyRecordCommonRequest, userModel);
        return dateStrategy;
    }

    /**
     * 停/启用日期策略
     * @param id
     * @param userModel
     */
    public void stopOrStartDateStrategy(Long id, UserModel userModel){
        Optional<DateStrategy> strategy = dateStrategyRepository.findById(id);
        if(!strategy.isPresent()){
            log.error("日期策略停用异常，id:["+id+"]不存在");
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该策略不存在");
        }
        DateStrategy dateStrategy = strategy.get();
        dateStrategy.setState(dateStrategy.getState().equals(CommonState.DISABLED)?CommonState.ENABLED:CommonState.DISABLED);
        dateStrategy.setUpdateId(userModel.getUserId());
        dateStrategy.setUpdateName(userModel.getRealName());
        dateStrategy.setUpdateTime(new Date());
        dateStrategy.setTimeCreated(new Date());
        dateStrategyRepository.save(dateStrategy);
    }

}
