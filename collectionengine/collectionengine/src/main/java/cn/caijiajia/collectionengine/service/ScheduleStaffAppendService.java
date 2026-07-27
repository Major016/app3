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
public class ScheduleStaffAppendService implements ImportService{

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
        StaffExcelBo staffExcelBo = (StaffExcelBo) data;
        StringBuilder rowErrorMsg = new StringBuilder();
        rowIndex = rowIndex + 1;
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
                errorMsg.append("【" ).append(rowIndex).append("】行" ).append(rowErrorMsg);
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
        //队列存在数据库，校验出勤分案情况是否一致
        QueueDistributeType distributeType = QueueDistributeType.findQueueDistributeType(queueDistributeType);
        if (Objects.isNull(distributeType)) {
            rowErrorMsg.append(ErrorResponseEnum.SCHEDULE_STAFF_IMPORT_QUEUE_DISTRIBUTETYPE_IS_NOT_EXISTS.getMessage()).append(",");
        }
        //队列名称是否存在于数据库 存在组装queueId
        CollectionScheduleQueueExample queueExample = new CollectionScheduleQueueExample();
        queueExample.createCriteria().andQueueNameEqualTo(queueName).andIsDeletedEqualTo(Boolean.FALSE);
        List<CollectionScheduleQueue> queueList = collectionScheduleQueueMapper.selectByExample(queueExample);
        if (CollectionUtils.isEmpty(queueList)) {
            rowErrorMsg.append(ErrorResponseEnum.SCHEDULE_STAFF_IMPORT_QUEUE_IS_NOT_EXISTS.getMessage()).append(",");
        }else {
            CollectionScheduleQueue collectionScheduleQueue = queueList.get(0);
            staffExcelBo.setQueueId(collectionScheduleQueue.getId());
            if (Objects.nonNull(distributeType) && !(collectionScheduleQueue.getQueueDistributeType() == distributeType.getCode())){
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
                errorMsg.append(",").append("【" ).append(rowIndex).append("】行").append(rowErrorMsg);
            }else {
                errorMsg.append("【" ).append(rowIndex).append("】行").append(rowErrorMsg);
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
            List<CollectionScheduleStaff> insertList = Lists.newArrayList();
            List<CollectionScheduleStaff> updateList = Lists.newArrayList();
            staffExcelBos.forEach(staffExcelBo -> {
                // 查询是否存在
                CollectionScheduleStaffExample staffExample = new CollectionScheduleStaffExample();
                staffExample.createCriteria()
                        .andScheduleUserNameEqualTo(staffExcelBo.getUserName())
                        .andQueueIdEqualTo(staffExcelBo.getQueueId())
                        .andIsDeletedEqualTo(Boolean.FALSE);
                List<CollectionScheduleStaff> scheduleStaffList = collectionScheduleStaffMapper.selectByExample(staffExample);
                Date now = new Date();
                String name = StringUtils.isBlank(ParameterThreadLocal.getName()) ? "未知用户" : ParameterThreadLocal.getName();
                if (org.apache.commons.collections4.CollectionUtils.isEmpty(scheduleStaffList)) {
                    CollectionScheduleStaff record = scheduleStaffService.genStaffByBo(staffExcelBo, now, name);
                    insertList.add(record);
                } else {
                    CollectionScheduleStaff collectionScheduleStaff = scheduleStaffList.get(0);
                    collectionScheduleStaff.setScheduleRealName(staffExcelBo.getRealName());
                    collectionScheduleStaff.setFromGroup(staffExcelBo.getFromGroup());
                    collectionScheduleStaff.setUpdatedAt(now);
                    collectionScheduleStaff.setUpdatedBy(name);
                    updateList.add(collectionScheduleStaff);
                }
            });

            if (CollectionUtils.isNotEmpty(insertList)) {
                collectionScheduleStaffMapper.batchInsert(insertList);
                Map<Long, List<CollectionScheduleStaff>> queueCount = insertList.stream().collect(Collectors.groupingBy(CollectionScheduleStaff::getQueueId));
                // 增加队列人数
                queueCount.forEach((k, v) -> collectionScheduleQueueMapper.addQueueNum(k, v.size()));
            }
            if (CollectionUtils.isNotEmpty(updateList)) {
                collectionScheduleStaffMapper.batchUpdate(updateList);
            }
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
        fileQueueUserName.remove();
        localErrorMsg.remove();
        staffExcelBoList.remove();
    }
}
