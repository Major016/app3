package cn.caijiajia.collectioncore.repository;

import cn.caijiajia.collectioncore.infrastructure.repository.mapper.PredictCallPushCaseInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.PredictCallPushCaseInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static cn.caijiajia.collectioncore.domain.enums.PredictCallPushCaseStatusEnum.FILTERED;
import static cn.caijiajia.collectioncore.domain.enums.PredictCallPushCaseStatusEnum.WAIT_PUSH;

@Repository
public class PredictCallPushCaseInfoBoRepository {

    @Resource
    private PredictCallPushCaseInfoMapper predictCallPushCaseInfoMapper;


    /**
     * 定量查询推送案件
     *
     * @param pushTime
     * @param batchNo
     * @param status
     * @param pageSize
     * @return
     */
    public List<PredictCallPushCaseInfo> select(Date pushTime, String batchNo, String status, int pageSize) {
        Condition<PredictCallPushCaseInfo> condition = new Condition<>(PredictCallPushCaseInfo.class);
        condition.and().andLessThanEqual(PredictCallPushCaseInfo::getPushTime, pushTime)
                .andEqual(PredictCallPushCaseInfo::getBatchNo, batchNo)
                .andEqual(PredictCallPushCaseInfo::getStatus, status);
        Hints<Object> hints = new Hints<>();
        hints.addSort("round_number", Direction.ASC);
        hints.addSort("push_time", Direction.ASC);
        hints.limit(pageSize);
        return predictCallPushCaseInfoMapper.findAllByConditionHints(condition, hints);
    }


    /**
     * 根据uids和创建时间大于等于某以日期查询预测外呼推送案件
     * @param uids
     * @param date
     * @return
     */
    public List<PredictCallPushCaseInfo> select(List<String> uids,Date date) {
        Condition<PredictCallPushCaseInfo> condition = new Condition<>(PredictCallPushCaseInfo.class);
        condition.and().andIn(PredictCallPushCaseInfo::getUid, uids)
                .andGreaterThanEqual(PredictCallPushCaseInfo::getCreatedAt,date);
        return predictCallPushCaseInfoMapper.findAllByCondition(condition);
    }


    /**
     * 根据uid,电话，创建时间大于等于查询案件
     * @param uid
     * @param phone
     * @param date
     * @return
     */
    public List<PredictCallPushCaseInfo> select(String uid,String phone,Date date,Long contId) {
        Condition<PredictCallPushCaseInfo> condition = new Condition<>(PredictCallPushCaseInfo.class);
        condition.and().andEqual(PredictCallPushCaseInfo::getUid, uid)
                .andEqual(PredictCallPushCaseInfo::getPhone,phone)
                .andGreaterThanEqual(PredictCallPushCaseInfo::getCreatedAt,date)
                .andEqual(PredictCallPushCaseInfo::getContId,contId);
        return Optional.ofNullable(predictCallPushCaseInfoMapper.findAllByCondition(condition)).orElse(Lists.newArrayList());
    }


    /**
     * 根据批次号，客户号，状态查询案件更新案件状态
     *
     * @param batchNo
     * @param customerNo
     * @param sourceStatus
     * @param targetStatus
     * @param failMsg
     */
    public void update(String batchNo, String customerNo, String sourceStatus, String targetStatus, String failMsg) {
        Condition<PredictCallPushCaseInfo> condition = new Condition<>(PredictCallPushCaseInfo.class);
        condition.and().andEqual(PredictCallPushCaseInfo::getBatchNo, batchNo)
                .andEqual(PredictCallPushCaseInfo::getCustomerNo, customerNo)
                .andEqual(PredictCallPushCaseInfo::getStatus, sourceStatus);
        PredictCallPushCaseInfo pushCaseInfo = new PredictCallPushCaseInfo();
        pushCaseInfo.setStatus(targetStatus);
        pushCaseInfo.setFailMsg(failMsg);
        pushCaseInfo.setUpdatedAt(new Date());
        predictCallPushCaseInfoMapper.update(pushCaseInfo, condition);
    }


    /**
     * 根据id更新案件状态
     *
     * @param id
     * @param status
     * @param failMsg
     */
    public void update(Long id, String status, String failMsg) {
        PredictCallPushCaseInfo pushCaseInfo = new PredictCallPushCaseInfo();
        pushCaseInfo.setId(id);
        pushCaseInfo.setStatus(status);
        pushCaseInfo.setFailMsg(failMsg);
        pushCaseInfo.setUpdatedAt(new Date());
        predictCallPushCaseInfoMapper.updateByPrimaryKey(pushCaseInfo);
    }

    public void updateByQueryIdAndStatus(Long id, String sourceStatus,String status, String failMsg) {
        Condition<PredictCallPushCaseInfo> condition = new Condition<>(PredictCallPushCaseInfo.class);
        condition.and().andEqual(PredictCallPushCaseInfo::getId, id)
                .andEqual(PredictCallPushCaseInfo::getStatus, sourceStatus);
        PredictCallPushCaseInfo pushCaseInfo = new PredictCallPushCaseInfo();
        pushCaseInfo.setStatus(status);
        pushCaseInfo.setFailMsg(failMsg);
        pushCaseInfo.setUpdatedAt(new Date());
        predictCallPushCaseInfoMapper.update(pushCaseInfo, condition);
    }


    /**
     * 根据ids更新案件状态
     *
     * @param ids
     * @param status
     * @param failMsg
     */
    public void update(List<Long> ids, String status, String failMsg) {
        Condition<PredictCallPushCaseInfo> condition = new Condition<>(PredictCallPushCaseInfo.class);
        condition.and().andIn(PredictCallPushCaseInfo::getId, ids);
        PredictCallPushCaseInfo pushCaseInfo = new PredictCallPushCaseInfo();
        pushCaseInfo.setStatus(status);
        pushCaseInfo.setFailMsg(failMsg);
        pushCaseInfo.setUpdatedAt(new Date());
        predictCallPushCaseInfoMapper.update(pushCaseInfo, condition);
    }


    public void updateCity(Long id,String status,String city) {
        Condition<PredictCallPushCaseInfo> condition = new Condition<>(PredictCallPushCaseInfo.class);
        condition.and().andEqual(PredictCallPushCaseInfo::getId, id)
                .andEqual(PredictCallPushCaseInfo::getStatus, status);
        PredictCallPushCaseInfo pushCaseInfo = new PredictCallPushCaseInfo();
        pushCaseInfo.setCity(city);
        pushCaseInfo.setUpdatedAt(new Date());
        predictCallPushCaseInfoMapper.update(pushCaseInfo, condition);
    }
    public void updateCityAndStatus(Long id,String city,String status) {
        Condition<PredictCallPushCaseInfo> condition = new Condition<>(PredictCallPushCaseInfo.class);
        condition.and().andEqual(PredictCallPushCaseInfo::getId, id)
                .andEqual(PredictCallPushCaseInfo::getStatus, status);
        PredictCallPushCaseInfo pushCaseInfo = new PredictCallPushCaseInfo();
        pushCaseInfo.setStatus(FILTERED.name());
        pushCaseInfo.setFailMsg("城市活动过滤");
        pushCaseInfo.setCity(city);
        pushCaseInfo.setUpdatedAt(new Date());
        predictCallPushCaseInfoMapper.update(pushCaseInfo, condition);
    }

    /**
     * 操作大于日期的案件更新案件状态
     * @param date
     * @param status
     * @param batchNo
     */
    public void update(Date date,String status,String batchNo){
        Condition<PredictCallPushCaseInfo> condition = new Condition<>(PredictCallPushCaseInfo.class);
        condition.and().andGreaterThanEqual(PredictCallPushCaseInfo::getCreatedAt,date)
                .andEqual(PredictCallPushCaseInfo::getBatchNo,batchNo);
        PredictCallPushCaseInfo pushCaseInfo = new PredictCallPushCaseInfo();
        pushCaseInfo.setStatus(status);
        pushCaseInfo.setUpdatedAt(new Date());
        predictCallPushCaseInfoMapper.update(pushCaseInfo, condition);
    }


    /**
     * 批量插入忽略相同主键的数据
     * @param pushCaseInfos
     * @return
     */
    public int saveAllIgnore(List<PredictCallPushCaseInfo> pushCaseInfos) {
        return predictCallPushCaseInfoMapper.saveAllIgnore(pushCaseInfos);
    }


    /**
     * 根据批次号和状态统计数量
     * @param batchNo
     * @param status
     * @return
     */
    public long count(String batchNo,String status) {
        Condition<PredictCallPushCaseInfo> condition = new Condition<>(PredictCallPushCaseInfo.class);
        condition.and().andEqual(PredictCallPushCaseInfo::getBatchNo,batchNo)
                .andEqual(PredictCallPushCaseInfo::getStatus,status);
        return predictCallPushCaseInfoMapper.countByCondition(condition);
    }


    /**
     * 根据批次号去重uid统计三件
     * @param batchNo
     * @return
     */
    public long countCase(String batchNo) {
        return predictCallPushCaseInfoMapper.countCase(batchNo);
    }


    /**
     * 查询最大推送时间
     * @return
     */
    public Date selectCurrentDateMaxPushTime(String batchNo,String status){
        return predictCallPushCaseInfoMapper.selectCurrentDateMaxPushTime(batchNo,status);
    }

    public List<PredictCallPushCaseInfo> findIds(List<Long> ids) {
        Condition<PredictCallPushCaseInfo> condition = new Condition<>(PredictCallPushCaseInfo.class);
        condition.and().andIn(PredictCallPushCaseInfo::getId, ids)
                .andEqual(PredictCallPushCaseInfo::getStatus, WAIT_PUSH.name());
        return predictCallPushCaseInfoMapper.findAllByCondition(condition);
    }
}
