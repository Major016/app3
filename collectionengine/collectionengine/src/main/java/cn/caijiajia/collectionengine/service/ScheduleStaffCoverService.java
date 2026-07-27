package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.bo.StaffExcelBo;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionScheduleQueue;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionScheduleQueueExample;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionScheduleStaff;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionScheduleStaffExample;
import cn.caijiajia.collectionengine.entity.ImportModel;
import cn.caijiajia.collectionengine.enums.ErrorResponseEnum;
import cn.caijiajia.collectionengine.enums.QueueDistributeType;
import cn.caijiajia.collectionengine.mapper.collectionengine.CollectionScheduleQueueMapper;
import cn.caijiajia.collectionengine.mapper.collectionengine.CollectionScheduleStaffMapper;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ScheduleStaffCoverService implements ImportService{

    private ThreadLocal<Map<String, String>> fileQueueDistributeType = new ThreadLocal<>();
    private ThreadLocal<Map<String, List<String>>> fileQueueUserName = new ThreadLocal<>();
    private ThreadLocal<StringBuilder> localErrorMsg = new ThreadLocal<>();
    private ThreadLocal<List<StaffExcelBo>> staffExcelBoList = new ThreadLocal<>();
    @Autowired
    private CollectionScheduleQueueMapper collectionScheduleQueueMapper;
    @Autowired
    private CollectionScheduleStaffMapper collectionScheduleStaffMapper;
    @Autowired
    private ScheduleStaffService scheduleStaffService;
    @Override
    public void preCheck(Map<String, Object> extendMap) {

    }

    @Override
    public void importCheck(ImportModel data, Integer rowIndex, Map<String, Object> extendMap) {
        rowIndex = rowIndex + 1;
        StaffExcelBo staffExcelBo = (StaffExcelBo) data;
        StringBuilder rowErrorMsg = new StringBuilder();

        String queueName = staffExcelBo.getQueueName();
        if (StringUtils.isEmpty(queueName)) {
            rowErrorMsg.append(ErrorResponseEnum.SCHEDULE_STAFF_IMPORT_QUEUE_IS_EMPTY.getMessage()).append(",");
        }
        String realName = staffExcelBo.getRealName();
        if (StringUtils.isEmpty(realName)) {
            rowErrorMsg.append(ErrorResponseEnum.SCHEDULE_STAFF_IMPORT_REAL_NAME_IS_EMPTY.getMessage()).append(",");
        }
        String fromGroup = staffExcelBo.getFromGroup();
        if (StringUtils.isEmpty(fromGroup)) {
            rowErrorMsg.append(ErrorResponseEnum.SCHEDULE_STAFF_IMPORT_FROM_GROUP_IS_EMPTY.getMessage()).append(",");
        }
        String userName = staffExcelBo.getUserName();
        if (StringUtils.isEmpty(userName)) {
            rowErrorMsg.append(ErrorResponseEnum.SCHEDULE_STAFF_IMPORT_USER_NAME_IS_EMPTY.getMessage()).append(",");
        }
        String queueDistributeType = staffExcelBo.getQueueDistributeType();
        if (StringUtils.isEmpty(queueDistributeType)) {
            rowErrorMsg.append(ErrorResponseEnum.SCHEDULE_STAFF_IMPORT_QUEUE_DISTRIBUTETYPE_IS_EMPTY.getMessage()).append(",");
        }
        if (rowErrorMsg.length() > 0) {
            rowErrorMsg.deleteCharAt(rowErrorMsg.lastIndexOf(","));
            StringBuilder errorMsg = localErrorMsg.get();
            if (Objects.isNull(errorMsg)) {
                errorMsg = new StringBuilder();
            }
            if (errorMsg.length() > 0) {
                errorMsg.append(",").append("【").append(rowIndex).append("】行").append(rowErrorMsg);
            }else {
                errorMsg.append("【").append(rowIndex).append("】行").append(rowErrorMsg);
            }
            localErrorMsg.set(errorMsg);
            return;
        }
        //文件内同队列下用户名是否重复
        Map<String, List<String>> queueUserNameMap = fileQueueUserName.get();
        if (Objects.nonNull(queueUserNameMap)) {
            List<String> userNameList = queueUserNameMap.get(queueName);
            if (Objects.nonNull(userNameList)) {
                if (userNameList.contains(userName)) {
                    //重复
                    rowErrorMsg.append(ErrorResponseEnum.SCHEDULE_STAFF_IMPORT_USER_NAME_IS_REPEAT.getMessage()).append(",");
                }else {
                    //不重复
                    userNameList.add(userName);
                }
            }else {
                queueUserNameMap.put(queueName, Lists.newArrayList(userName));
            }
        }else {
            queueUserNameMap = Maps.newHashMap();
            queueUserNameMap.put(queueName, Lists.newArrayList(userName));
            fileQueueUserName.set(queueUserNameMap);
        }
        //文件内同一队列 出勤分案情况是否一致
        Map<String, String> fileQueueDistributeTypeMap = fileQueueDistributeType.get();
        if (Objects.nonNull(fileQueueDistributeTypeMap)) {
            String fileQueueDistributeType = fileQueueDistributeTypeMap.get(queueName);
            if (StringUtils.isNotBlank(fileQueueDistributeType)) {
                if (!StringUtils.equals(fileQueueDistributeType, queueDistributeType)) {
                    throw new CjjClientException(ErrorResponseEnum.QUEUE_DISTRIBUTE_TYPE_ERROR.getCode(),
                            ErrorResponseEnum.QUEUE_DISTRIBUTE_TYPE_ERROR.getMessage());
                }
            }else {
                fileQueueDistributeTypeMap.put(queueName, queueDistributeType);
            }
        }else {
            fileQueueDistributeTypeMap = Maps.newHashMap();
            fileQueueDistributeTypeMap.put(queueName, queueDistributeType);
            fileQueueDistributeType.set(fileQueueDistributeTypeMap);
        }
        //出勤分案情况是否合法
        QueueDistributeType distributeType = QueueDistributeType.findQueueDistributeType(queueDistributeType);
        if (Objects.isNull(distributeType)) {
            rowErrorMsg.append(ErrorResponseEnum.SCHEDULE_STAFF_IMPORT_QUEUE_DISTRIBUTETYPE_IS_NOT_EXISTS.getMessage()).append(",");
        }else {
            staffExcelBo.setQueueDistributeTypeCode(distributeType.getCode());
        }
        //队列存在数据库，校验出勤分案情况是否一致
        CollectionScheduleQueueExample queueExample = new CollectionScheduleQueueExample();
        queueExample.createCriteria().andQueueNameEqualTo(queueName).andIsDeletedEqualTo(Boolean.FALSE);
        List<CollectionScheduleQueue> queueList = collectionScheduleQueueMapper.selectByExample(queueExample);
        if (!CollectionUtils.isEmpty(queueList) && Objects.nonNull(distributeType)) {
            CollectionScheduleQueue collectionScheduleQueue = queueList.get(0);
            //出勤分案情况是否合法
            if(!(collectionScheduleQueue.getQueueDistributeType() == distributeType.getCode())){
                rowErrorMsg.append(ErrorResponseEnum.SCHEDULE_STAFF_IMPORT_QUEUE_DISTRIBUTETYPE_IS_NOT_LEGITIMATE.getMessage()).append(",");
            }
        }

        if (rowErrorMsg.length() > 0) {
            rowErrorMsg.deleteCharAt(rowErrorMsg.lastIndexOf(","));
            StringBuilder errorMsg = localErrorMsg.get();
            if (Objects.isNull(errorMsg)) {
                errorMsg = new StringBuilder();
            }
            if (errorMsg.length() > 0) {
                errorMsg.append(",").append("【").append(rowIndex).append("】行").append(rowErrorMsg);
            }else {
                errorMsg.append("【").append(rowIndex).append("】行").append(rowErrorMsg);
            }
            localErrorMsg.set(errorMsg);
        }

        List<StaffExcelBo> staffExcelBos = staffExcelBoList.get();
        if (Objects.isNull(staffExcelBos)) {
            staffExcelBos = Lists.newArrayList();
            staffExcelBos.add(staffExcelBo);
            staffExcelBoList.set(staffExcelBos);
        }else {
            staffExcelBos.add(staffExcelBo);
        }
    }

    @Override
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void saveDate() {
        List<StaffExcelBo> staffExcelBos = staffExcelBoList.get();
        if (CollectionUtils.isNotEmpty(staffExcelBos)) {
            //队列不存在，新增队列
            Map<String, List<StaffExcelBo>> queueNameMap = staffExcelBos.stream().collect(Collectors.groupingBy(StaffExcelBo::getQueueName));
            queueNameMap.forEach((k, staffExcelBoList) -> {
                CollectionScheduleQueueExample queueExample = new CollectionScheduleQueueExample();
                queueExample.createCriteria().andQueueNameEqualTo(k).andIsDeletedEqualTo(Boolean.FALSE);
                List<CollectionScheduleQueue> queueList = collectionScheduleQueueMapper.selectByExample(queueExample);
                if (CollectionUtils.isEmpty(queueList)) {
                    CollectionScheduleQueue collectionScheduleQueue = scheduleStaffService.genScheduleQueue(k, staffExcelBoList.get(0).getQueueDistributeTypeCode());
                    collectionScheduleQueueMapper.insertSelective(collectionScheduleQueue);
                    staffExcelBoList.forEach(v -> v.setQueueId(collectionScheduleQueue.getId()));
                }else {
                    staffExcelBoList.forEach(v -> v.setQueueId(queueList.get(0).getId()));
                }
            });
            // 先删除相关队列下人员数据
            Map<Long, List<StaffExcelBo>> staffBoMap = staffExcelBos.stream().collect(Collectors.groupingBy(StaffExcelBo::getQueueId));
            List<Long> queueIdList = staffBoMap.keySet().stream().collect(Collectors.toList());
            CollectionScheduleStaffExample example = new CollectionScheduleStaffExample();
            example.createCriteria().andQueueIdIn(queueIdList);
            CollectionScheduleStaff updateRecord = new CollectionScheduleStaff();
            updateRecord.setIsDeleted(Boolean.TRUE);
            collectionScheduleStaffMapper.updateByExampleSelective(updateRecord, example);
            // 执行批量插入
            Date now = new Date();
            String name = StringUtils.isBlank(ParameterThreadLocal.getName()) ? "未知用户" : ParameterThreadLocal.getName();
            List<CollectionScheduleStaff> recordList = staffExcelBos.stream()
                    .map(staffExcelBo -> scheduleStaffService.genStaffByBo(staffExcelBo, now, name)).collect(Collectors.toList());
            collectionScheduleStaffMapper.batchInsert(recordList);
            // 更新每个队列的人数
            staffBoMap.forEach((k, v) -> {
                CollectionScheduleQueue record = new CollectionScheduleQueue();
                record.setId(k);
                record.setQueueNum(v.size());
                collectionScheduleQueueMapper.updateByPrimaryKeySelective(record);
            });
        }

    }

    @Override
    public void hasErrorMsg() {
        if (Objects.nonNull(localErrorMsg.get()) && localErrorMsg.get().length() > 0) {
            throw new CjjClientException(422, localErrorMsg.get().toString());
        }
    }

    @Override
    public void clear() {
        fileQueueDistributeType.remove();
        fileQueueUserName.remove();
        localErrorMsg.remove();
        staffExcelBoList.remove();
    }
}
