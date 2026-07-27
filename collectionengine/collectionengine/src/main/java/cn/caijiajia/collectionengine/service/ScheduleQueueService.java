package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.domain.collectionengine.CollectionScheduleQueue;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionScheduleQueueExample;
import cn.caijiajia.collectionengine.domain.collectionengine.OutSourceScheduleConfig;
import cn.caijiajia.collectionengine.domain.collectionengine.OutSourceScheduleConfigExample;
import cn.caijiajia.collectionengine.enums.ErrorResponseEnum;
import cn.caijiajia.collectionengine.enums.SchedulingModeEnum;
import cn.caijiajia.collectionengine.enums.TaskStatusEnum;
import cn.caijiajia.collectionengine.form.PageBean;
import cn.caijiajia.collectionengine.form.schedule.*;
import cn.caijiajia.collectionengine.mapper.collectionengine.CollectionScheduleQueueMapper;
import cn.caijiajia.collectionengine.mapper.collectionengine.OutSourceScheduleConfigMapper;
import cn.caijiajia.collectionengine.util.DateUtils;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ScheduleQueueService {

    @Autowired
    private CollectionScheduleQueueMapper queueMapper;

    @Autowired
    private OutSourceScheduleConfigMapper taskMapper;

    /**
     * 分页查询队列信息
     */
    public PageBean<QueueResp> queryQueueByPage(QueryQueueListReq req) {
        CollectionScheduleQueueExample example = new CollectionScheduleQueueExample();
        example.setOrderByClause("id desc");
        CollectionScheduleQueueExample.Criteria criteria = example.createCriteria();
        criteria.andIsDeletedEqualTo(Boolean.FALSE);
        if (StringUtils.isNotBlank(req.getQueueName())) {
            criteria.andQueueNameLike(req.getQueueName() + "%");
        }
        if (StringUtils.isNotBlank(req.getUploadTimeStart())) {
            Date startDate = DateUtils.parseDateTime(req.getUploadTimeStart(), DateUtils.YMD3);
            criteria.andUpdatedAtGreaterThanOrEqualTo(startDate);
        }
        if (StringUtils.isNotBlank(req.getUploadTimeEnd())) {
            Date endDate = DateUtils.parseDateTime(req.getUploadTimeEnd(), DateUtils.YMD3);
            // 因为传的是日期，解析出来是00:00:00,所以要加一天
            Date actualEndDate = DateUtils.getNext(endDate);
            criteria.andUpdatedAtLessThan(actualEndDate);
        }
        // 分页
        PageHelper.startPage((int) req.getPageNum(), (int) req.getPageSize());
        List<CollectionScheduleQueue> result = queueMapper.selectByExample(example);
        PageInfo<CollectionScheduleQueue> pageResult = new PageInfo<>(result);
        // 组装出参
        List<QueueResp> queueList = result.stream().map(domain -> {
            QueueResp queueResp = new QueueResp();
            BeanUtils.copyProperties(domain, queueResp);
            queueResp.setSchedulingModeDesc(SchedulingModeEnum.getDescByCode(queueResp.getSchedulingMode()));
            return queueResp;
        }).collect(Collectors.toList());
        PageBean<QueueResp> pageBean = new PageBean<>();
        pageBean.setData(queueList);
        pageBean.setRecordTotalCount(pageResult.getTotal());
        return pageBean;
    }

    /**
     * 新增队列
     */
    public void addQueue(AddQueueReq req) {
        // 先查询是否重名
        CollectionScheduleQueueExample example = new CollectionScheduleQueueExample();
        example.createCriteria()
                .andQueueNameEqualTo(req.getQueueName())
                .andIsDeletedEqualTo(Boolean.FALSE);
        List<CollectionScheduleQueue> result = queueMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(result)) {
            throw new CjjClientException(ErrorResponseEnum.QUEUE_NAME_EXISTED.getCode(), ErrorResponseEnum.QUEUE_NAME_EXISTED.getMessage());
        }
        CollectionScheduleQueue record = new CollectionScheduleQueue();
        record.setQueueName(req.getQueueName());
        record.setQueueNum(0);
        // 暂时写死,不建枚举值
        record.setQueueStatus("USING");
        record.setQueueDistributeType(req.getQueueDistributeType());
        record.setSchedulingMode(req.getSchedulingMode());
        String name = StringUtils.isBlank(ParameterThreadLocal.getName()) ? "未知用户" : ParameterThreadLocal.getName();
        record.setCreatedBy(name);
        record.setUpdatedBy(name);
        queueMapper.insertSelective(record);
    }
    /**
     * 修改队列
     */
    public void updateQueue(UpdateQueueReq req) {

        // 先查询是否重名
        CollectionScheduleQueueExample example = new CollectionScheduleQueueExample();
        example.createCriteria()
                .andQueueNameEqualTo(req.getQueueName())
                .andIsDeletedEqualTo(Boolean.FALSE)
                .andIdNotEqualTo(req.getId());
        List<CollectionScheduleQueue> result = queueMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(result)) {
            throw new CjjClientException(ErrorResponseEnum.QUEUE_NAME_EXISTED.getCode(), ErrorResponseEnum.QUEUE_NAME_EXISTED.getMessage());
        }

        CollectionScheduleQueue record = new CollectionScheduleQueue();
        record.setId(req.getId());
        record.setQueueName(req.getQueueName());
        record.setQueueDistributeType(req.getQueueDistributeType());
        record.setSchedulingMode(req.getSchedulingMode());
        String name = StringUtils.isBlank(ParameterThreadLocal.getName()) ? "未知用户" : ParameterThreadLocal.getName();
        record.setUpdatedBy(name);
        queueMapper.updateByPrimaryKeySelective(record);
    }

    /**
     * 删除队列
     */
    public DeleteQueueResp deleteQueue(Long queueId, Boolean isPreCheck) {
        DeleteQueueResp response = new DeleteQueueResp();
        // 查队列是否存在
        CollectionScheduleQueue collectionScheduleQueue = queueMapper.selectByPrimaryKey(queueId);
        if (Objects.isNull(collectionScheduleQueue)) {
            throw new CjjClientException(ErrorResponseEnum.DATA_NOT_EXIST.getCode(),
                    ErrorResponseEnum.DATA_NOT_EXIST.getMessage());
        }
        // 查询队列对应的最新任务
        OutSourceScheduleConfigExample taskExample = new OutSourceScheduleConfigExample();
        taskExample.setOrderByClause("id desc");
        taskExample.createCriteria()
                .andDeletedFlagEqualTo(0)
                .andScheduleQueueLike("%" + collectionScheduleQueue.getQueueName() + "%");
        List<OutSourceScheduleConfig> result = taskMapper.selectByExample(taskExample);
        if (CollectionUtils.isEmpty(result)) {
            response.setTaskStatus(TaskStatusEnum.NO_TASK.name());
            if (!isPreCheck) {
                CollectionScheduleQueue queue = new CollectionScheduleQueue();
                queue.setId(queueId);
                queue.setIsDeleted(Boolean.TRUE);
                queueMapper.updateByPrimaryKeySelective(queue);
            }
            return response;
        }
        //OutSourceScheduleConfig outSourceScheduleConfig = result.get(0);
        // 筛出包含队列名的任务
        List<OutSourceScheduleConfig> taskList = result.stream().filter(outSourceScheduleConfig -> {
            List<String> queueNameList = Arrays.asList(outSourceScheduleConfig.getScheduleQueue().split(","));
            return queueNameList.contains(collectionScheduleQueue.getQueueName());
        }).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(taskList)) {
            response.setTaskStatus(TaskStatusEnum.NO_TASK.name());
            if (!isPreCheck) {
                CollectionScheduleQueue queue = new CollectionScheduleQueue();
                queue.setId(queueId);
                queue.setIsDeleted(Boolean.TRUE);
                queueMapper.updateByPrimaryKeySelective(queue);
            }
            return response;
        }

        for (OutSourceScheduleConfig outSourceScheduleConfig : taskList) {
            if ("SAVED".equals(outSourceScheduleConfig.getStatus())) {
                response.setTaskStatus(TaskStatusEnum.SAVED.name());
                return response;
            }
            // 不为保存中状态则校验月份
            boolean monthFlag = false;
            String dateS = outSourceScheduleConfig.getScheduleYear() + outSourceScheduleConfig.getScheduleMonths();
            Date date = DateUtils.parseDateTime(dateS, DateUtils.YM);
            if (Objects.isNull(date)) {
                response.setTaskStatus(TaskStatusEnum.COMMIT_BY_CURRENT_MONTH.name());
                return response;
            }
            String currenDateS = DateUtils.convert2Str(new Date(), DateUtils.YM);
            Date currentMonth = DateUtils.getMonthStart(DateUtils.parseDateTime(currenDateS, DateUtils.YM));
            monthFlag = date.getTime() >= currentMonth.getTime();
            // 设定月份>当前月份   ==》 不能删除
            if (monthFlag) {
                response.setTaskStatus(TaskStatusEnum.COMMIT_BY_CURRENT_MONTH.name());
                return response;
            } else {
                response.setTaskStatus(TaskStatusEnum.COMMIT_BY_PASSED_MONTH.name());
            }
        }
        // 如果循环没有跳出,代表可以删除
        if (!isPreCheck) {
            CollectionScheduleQueue queue = new CollectionScheduleQueue();
            queue.setId(queueId);
            queue.setIsDeleted(Boolean.TRUE);
            queueMapper.updateByPrimaryKeySelective(queue);
        }
        return response;
    }
}
