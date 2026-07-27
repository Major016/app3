package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.bo.StaffExcelBo;
import cn.caijiajia.collectionengine.common.constant.Constants;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionScheduleQueue;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionScheduleQueueExample;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionScheduleStaff;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionScheduleStaffExample;
import cn.caijiajia.collectionengine.entity.ScheduleTemplateModel;
import cn.caijiajia.collectionengine.enums.ErrorResponseEnum;
import cn.caijiajia.collectionengine.enums.QueueDistributeType;
import cn.caijiajia.collectionengine.form.PageBean;
import cn.caijiajia.collectionengine.form.schedule.BatchSaveStaffReq;
import cn.caijiajia.collectionengine.form.schedule.DeleteStaffListReq;
import cn.caijiajia.collectionengine.form.schedule.QueryStaffListReq;
import cn.caijiajia.collectionengine.form.schedule.StaffInfoResp;
import cn.caijiajia.collectionengine.listener.ImportListener;
import cn.caijiajia.collectionengine.mapper.collectionengine.CollectionScheduleQueueMapper;
import cn.caijiajia.collectionengine.mapper.collectionengine.CollectionScheduleStaffMapper;
import cn.caijiajia.collectionengine.solve.ExcelBaseListener;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.excel.EasyExcel;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ScheduleStaffService {

    @Autowired
    private CollectionScheduleStaffMapper staffMapper;

    @Autowired
    private CollectionScheduleQueueMapper queueMapper;

    @Autowired
    private ScheduleStaffAppendService scheduleStaffAppendService;

    @Autowired
    private ScheduleStaffCoverService scheduleStaffCoverService;


    /**
     * 校验excel内容
     * 主要逻辑是
     * 1.校验队列下是否有用户重名
     * 2.队列名称是否都存在于数据库
     */
    private void checkExcel(List<StaffExcelBo> staffExcelBoList) {
        // 校验各元素
        staffExcelBoList.forEach(bo -> {
            if (StringUtils.isEmpty(bo.getUserName()) || StringUtils.isEmpty(bo.getQueueName())
                    || StringUtils.isEmpty(bo.getRealName()) || StringUtils.isEmpty(bo.getFromGroup())) {
                throw new CjjClientException(ErrorResponseEnum.FILE_CONTENT_ERROR.getCode(),
                        ErrorResponseEnum.FILE_CONTENT_ERROR.getMessage());
            }
        });
        // 同队列下用户名是否重复
        Map<String, List<StaffExcelBo>> queueMap = staffExcelBoList.stream().collect(Collectors.groupingBy(StaffExcelBo::getQueueName));
        queueMap.forEach((k, v) -> {
            HashMap<String, Object> map = new HashMap<>(16);
            v.forEach(bo -> {
                Object o = map.get(bo.getUserName());
                if (Objects.nonNull(o)) {
                    throw new CjjClientException(ErrorResponseEnum.STAFF_NAME_REPEAT.getCode(),
                            bo.getUserName() + "-" + ErrorResponseEnum.STAFF_NAME_REPEAT.getMessage());
                }
                map.put(bo.getUserName(), new Object());
            });
        });
        // 队列名称是否都存在于数据库
        List<String> queueNameList = staffExcelBoList.stream().map(StaffExcelBo::getQueueName).collect(Collectors.toList());
        CollectionScheduleQueueExample queueExample = new CollectionScheduleQueueExample();
        queueExample.createCriteria().andQueueNameIn(queueNameList).andIsDeletedEqualTo(Boolean.FALSE);
        List<CollectionScheduleQueue> queueList = queueMapper.selectByExample(queueExample);
        if (CollectionUtils.isEmpty(queueList)) {
            throw new CjjClientException(ErrorResponseEnum.QUEUE_NOT_EXIST.getCode(),
                    Arrays.toString(queueNameList.toArray()) + ErrorResponseEnum.QUEUE_NOT_EXIST.getMessage());
        }
        // 校验队列名称是否存在,并且组装queueId
        Map<String, List<CollectionScheduleQueue>> queueNameMap = queueList.stream().collect(Collectors.groupingBy(CollectionScheduleQueue::getQueueName));
        staffExcelBoList.forEach(bo -> {
            List<CollectionScheduleQueue> queues = queueNameMap.get(bo.getQueueName());
            if (CollectionUtils.isEmpty(queues)) {
                throw new CjjClientException(ErrorResponseEnum.QUEUE_NOT_EXIST.getCode(),
                        bo.getQueueName() + ErrorResponseEnum.QUEUE_NOT_EXIST.getMessage());
            }
            CollectionScheduleQueue collectionScheduleQueue = queues.get(0);
            bo.setQueueId(collectionScheduleQueue.getId());
        });

    }

    /**
     * 队列下的人员追加
     */
    private void addQueueStaff(List<StaffExcelBo> staffExcelBoList) {
        staffExcelBoList.forEach(staffExcelBo -> {
            // 查询是否存在
            CollectionScheduleStaffExample staffExample = new CollectionScheduleStaffExample();
            staffExample.createCriteria()
                    .andScheduleUserNameEqualTo(staffExcelBo.getUserName())
                    .andQueueIdEqualTo(staffExcelBo.getQueueId())
                    .andIsDeletedEqualTo(Boolean.FALSE);
            List<CollectionScheduleStaff> scheduleStaffList = staffMapper.selectByExample(staffExample);
            Date now = new Date();
            String name = StringUtils.isBlank(ParameterThreadLocal.getName()) ? "未知用户" : ParameterThreadLocal.getName();
            if (CollectionUtils.isEmpty(scheduleStaffList)) {
                CollectionScheduleStaff record = this.genStaffByBo(staffExcelBo, now, name);
                staffMapper.insertSelective(record);
                // 增加队列人数
                queueMapper.addQueueNum(record.getQueueId(), 1);
            } else {
                CollectionScheduleStaff collectionScheduleStaff = scheduleStaffList.get(0);
                collectionScheduleStaff.setScheduleRealName(staffExcelBo.getRealName());
                collectionScheduleStaff.setFromGroup(staffExcelBo.getFromGroup());
                collectionScheduleStaff.setUpdatedAt(now);
                collectionScheduleStaff.setUpdatedBy(name);
                staffMapper.updateByPrimaryKeySelective(collectionScheduleStaff);
            }

        });
    }

    /**
     * 组装数据库对象
     *
     * @param staffExcelBo bo
     * @param now          当前date时间
     * @param name         操作人名
     */
    public CollectionScheduleStaff genStaffByBo(StaffExcelBo staffExcelBo, Date now, String name) {
        CollectionScheduleStaff record = new CollectionScheduleStaff();
        record.setQueueId(staffExcelBo.getQueueId());
        record.setScheduleUserName(staffExcelBo.getUserName());
        record.setScheduleRealName(staffExcelBo.getRealName());
        record.setFromGroup(staffExcelBo.getFromGroup());
        record.setCreatedBy(name);
        record.setUpdatedBy(name);
        record.setIsDeleted(Boolean.FALSE);
        record.setUpdatedAt(now);
        record.setCreatedAt(now);
        return record;
    }

    public CollectionScheduleQueue genScheduleQueue(String queueName, Integer queueDistributeType) {
        CollectionScheduleQueue record = new CollectionScheduleQueue();
        record.setQueueName(queueName);
        record.setQueueNum(0);
        // 暂时写死,不建枚举值
        record.setQueueStatus("USING");
        record.setQueueDistributeType(queueDistributeType);
        String name = StringUtils.isBlank(ParameterThreadLocal.getName()) ? "未知用户" : ParameterThreadLocal.getName();
        record.setCreatedBy(name);
        record.setUpdatedBy(name);
        return record;
    }

    /**
     * 队列下的人员覆盖
     */
    private void refreshQueueStaff(List<StaffExcelBo> staffExcelBoList) {
        // 先删除相关队列下人员数据
        Map<Long, List<StaffExcelBo>> staffBoMap = staffExcelBoList.stream().collect(Collectors.groupingBy(StaffExcelBo::getQueueId));
        List<Long> queueIdList = staffBoMap.keySet().stream().map(Long::longValue).collect(Collectors.toList());
        CollectionScheduleStaffExample example = new CollectionScheduleStaffExample();
        example.createCriteria().andQueueIdIn(queueIdList);
        CollectionScheduleStaff updateRecord = new CollectionScheduleStaff();
        updateRecord.setIsDeleted(Boolean.TRUE);
        staffMapper.updateByExampleSelective(updateRecord, example);
        // 执行批量插入
        Date now = new Date();
        String name = StringUtils.isBlank(ParameterThreadLocal.getName()) ? "未知用户" : ParameterThreadLocal.getName();
        List<CollectionScheduleStaff> recordList = staffExcelBoList.stream()
                .map(staffExcelBo -> this.genStaffByBo(staffExcelBo, now, name)).collect(Collectors.toList());
        staffMapper.batchInsert(recordList);
        // 更新每个队列的人数
        staffBoMap.forEach((k, v) -> {
            CollectionScheduleQueue record = new CollectionScheduleQueue();
            record.setId(k);
            record.setQueueNum(v.size());
            queueMapper.updateByPrimaryKeySelective(record);
        });
    }

    /**
     * 查询排班人员列表
     */
    public PageBean<StaffInfoResp> queryList(QueryStaffListReq req) {
        CollectionScheduleStaffExample staffExample = new CollectionScheduleStaffExample();
        staffExample.setOrderByClause("id desc");
        CollectionScheduleStaffExample.Criteria criteria = staffExample.createCriteria()
                .andQueueIdEqualTo(req.getQueueId())
                .andIsDeletedEqualTo(Boolean.FALSE);
        if (StringUtils.isNotBlank(req.getScheduleUserName())) {
            criteria.andScheduleUserNameLike(req.getScheduleUserName() + "%");
        }
        if (StringUtils.isNotBlank(req.getScheduleRealName())) {
            criteria.andScheduleRealNameLike(req.getScheduleRealName() + "%");
        }
        if (StringUtils.isNotBlank(req.getFromGroup())) {
            criteria.andFromGroupLike(req.getFromGroup() + "%");
        }
        PageHelper.startPage((int) req.getPageNum(), (int) req.getPageSize());
        List<CollectionScheduleStaff> result = staffMapper.selectByExample(staffExample);
        if (CollectionUtils.isEmpty(result)) {
            return new PageBean<>();
        }
        // 查询队列名称
        CollectionScheduleStaff collectionScheduleStaff = result.get(0);
        CollectionScheduleQueue queue = queueMapper.selectByPrimaryKey(collectionScheduleStaff.getQueueId());
        PageInfo<CollectionScheduleStaff> pageResult = new PageInfo<>(result);
        List<StaffInfoResp> respList = pageResult.getList().stream().map(record -> {
            StaffInfoResp staffInfoResp = new StaffInfoResp();
            BeanUtils.copyProperties(record, staffInfoResp);
            staffInfoResp.setQueueName(queue.getQueueName());
            return staffInfoResp;
        }).collect(Collectors.toList());
        PageBean<StaffInfoResp> pageBean = new PageBean<>();
        pageBean.setData(respList);
        pageBean.setRecordTotalCount(pageResult.getTotal());
        return pageBean;
    }

    /**
     * 批量删除排班人员
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void deleteStaffList(DeleteStaffListReq req) {
        // 查出存在的排班人员
        CollectionScheduleStaffExample example = new CollectionScheduleStaffExample();
        CollectionScheduleStaffExample.Criteria criteria = example.createCriteria()
                .andQueueIdEqualTo(req.getQueueId())
                .andIsDeletedEqualTo(Boolean.FALSE)
                .andIdIn(req.getStaffIdList());
        List<CollectionScheduleStaff> staffList = staffMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(staffList)) {
            return;
        }
        List<Long> staffIdList = staffList.stream().map(CollectionScheduleStaff::getId).collect(Collectors.toList());
        // 逻辑删除对应id的排班人员
        criteria.andIdIn(staffIdList);
        CollectionScheduleStaff record = new CollectionScheduleStaff();
        record.setIsDeleted(Boolean.TRUE);
        String name = StringUtils.isBlank(ParameterThreadLocal.getName()) ? "未知用户" : ParameterThreadLocal.getName();
        record.setUpdatedBy(name);
        staffMapper.updateByExampleSelective(record, example);

        // 更新队列人数
        queueMapper.reduceQueueNum(req.getQueueId(), staffIdList.size());
    }

    public void batchSave(MultipartFile file, Integer type) {
        try {
            // 根据type执行不同操作 1=追加 2=覆盖
            Map<String, Object> extendMap = Maps.newHashMap();
            List<String> heads = Lists.newArrayList("用户名", "队列名称", "出勤分案情况", "姓名", "所属行政组");
            extendMap.put(Constants.HEADS, heads);
            if (1 == type) {
                //追加
                EasyExcel.read(file.getInputStream(), StaffExcelBo.class,
                        new ImportListener(scheduleStaffAppendService, extendMap)).sheet().doRead();
            } else if (2 == type) {
                //覆盖
                EasyExcel.read(file.getInputStream(), StaffExcelBo.class,
                        new ImportListener(scheduleStaffCoverService, extendMap)).sheet().doRead();
            } else {
                log.warn("传入错误参数");
            }
        }catch (IOException e){
            log.error("排班人员文件解析异常：", e);
            throw new CjjServerException(ErrorResponseEnum.SCHEDULE_STAFF_FILE_IMPORT_ERROR.getCode(),
                    ErrorResponseEnum.SCHEDULE_STAFF_FILE_IMPORT_ERROR.getMessage());
        }catch (Exception e) {
            log.error("排班人员导入异常: ", e);
            //easyexcel抛出的异常带前缀，页面展示截取异常信息
            throw new CjjClientException(ErrorResponseEnum.READ_SCHEDULE_FILE_ERROR.getCode(),
                    e.getMessage().replace(Constants.CLIENT_PREFIX, Constants.SPACE)
                            .replace(Constants.SERVER_PREFIX, Constants.SPACE));
        }
    }

}
