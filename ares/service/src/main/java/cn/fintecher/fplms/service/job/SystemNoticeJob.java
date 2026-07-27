package cn.fintecher.fplms.service.job;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.fintecher.fplms.common.enums.PublishStatus;
import cn.fintecher.fplms.entity.domain.QSystemNotice;
import cn.fintecher.fplms.entity.domain.SystemNotice;
import cn.fintecher.fplms.service.repository.SystemNoticeRepository;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Slf4j
@JobInfo
@Component
public class SystemNoticeJob extends JobExecutor{
    private static final Logger logger = LoggerFactory.getLogger(SystemNoticeJob.class);
    @Autowired
    private SystemNoticeRepository systemNoticeRepository;

    @Override
    public JobResult execute(String externalData) {
        logger.info("自动终止到期的系统广播开始......");
        Date date = new Date();
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QSystemNotice.systemNotice.publishStatus.eq(PublishStatus.PUBLISHING))
                .and(QSystemNotice.systemNotice.noticeDueTime.before(new Date()));
        Iterable<SystemNotice> all = systemNoticeRepository.findAll(booleanBuilder);
        List<SystemNotice> systemNotices = IterableUtils.toList(all);
        logger.info("到期的系统广播条数：{}",systemNotices.size());
        if(CollectionUtils.isNotEmpty(systemNotices)){
            for (SystemNotice systemNotice : systemNotices) {
                systemNotice.setPublishStatus(PublishStatus.INVALID);
                systemNotice.setNoticeDueTime(date);
            }
            systemNoticeRepository.saveAll(systemNotices);
        }
        logger.info("自动终止到期的系统广播结束......");
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
