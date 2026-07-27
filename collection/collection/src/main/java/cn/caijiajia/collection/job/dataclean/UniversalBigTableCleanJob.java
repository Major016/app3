package cn.caijiajia.collection.job.dataclean;

import cn.caijiajia.collection.bo.TableCleanParamBo;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.mapper.CollectionTaskBatchMapper;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.google.common.base.Joiner;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.LocalDate;
import org.joda.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@JobInfo(jobName = "universalBigTableCleanJob")
public class UniversalBigTableCleanJob extends JobExecutor {
    @Autowired
    private Configs configs;

    @Autowired
    private CollectionTaskBatchMapper taskMapper;

    public static final String developerMark = "universalBigTableCleanJob";

    @Override
    public JobResult execute(String externalData) {    // externalData 每批次迁移的数量上限
        log.info("{} - 传入参数为 {}", developerMark, externalData);

        Map<String, TableCleanParamBo> paramBoMap = configs.getTableCleanParamMap();
        if (StringUtils.isBlank(externalData) || !paramBoMap.containsKey(externalData)) {
            log.warn("{} - 外部参数为空或者不在相应配置集中，参数 - {}", developerMark, externalData);
            return new JobResult(JobCodeMessages.CANCEL_CODE, JobCodeMessages.CANCEL_MESSAGE);
        }

        boolean isSuccessful = this.cleanOldData(paramBoMap.get(externalData));
        return new JobResult(
                isSuccessful ? JobCodeMessages.SUCCESS_CODE : JobCodeMessages.EXECUTE_JOB_ERROR_CODE,
                isSuccessful ? JobCodeMessages.SUCCESS_MESSAGE : JobCodeMessages.FAIL_MESSAGE
        );
    }


    /**
     * 清理老数据通用方法
     * @param paramBo
     */
    private boolean cleanOldData(TableCleanParamBo paramBo) {
        if (paramBo == null) {
            log.warn("{} - 配置参数有误", developerMark);
            return false;
        }

        // 获取相关配置参数
        String tableName = paramBo.getTableName();
        String timeColumn = paramBo.getTimeColumn();
        Integer batchLimit = paramBo.getBatchLimit();
        boolean migrateFlag = paramBo.isMigrateFlag();
        String targetDate = LocalDate.now().minusDays(paramBo.getBackOffDays()).toString(DateUtils.YMD2);

        // 计数相关
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger round = new AtomicInteger(0);
        String batchNo = LocalDateTime.now().toString("yyyyMMdd-HHmmss");

        // sql脚本模板
        String selectSqlTemplate = "select id from #{table} where #{timeColumn} < #{targetDate} limit #{batchCount}";
        String insertSqlTemplate = migrateFlag
                ? "insert ignore into #{table_bak} select * from #{table} where #{relativeColumn} in (#{targetIdListString})"
                : null;
        String deleteSqlTemplate = "delete from #{table} where #{relativeColumn} in (#{targetIdListString})";

        // 通过关联表查询数据范围
        if (paramBo.isByRelativeTable()) {
            String relativeTableName = paramBo.getRelativeTableName();
            String relativeColumn = paramBo.getRelativeIndexColumn();
            if (StringUtils.isBlank(relativeTableName) || StringUtils.isBlank(relativeColumn)) {
                log.warn("{} - 配置参数有误", developerMark);
                return false;
            }
            selectSqlTemplate = selectSqlTemplate
                    .replace("#{table}", relativeTableName)
                    .replace("where", "where id < #{minId} and ")
                    .replace("limit", "order by id desc limit");
            insertSqlTemplate = migrateFlag ? insertSqlTemplate.replace("#{relativeColumn}", relativeColumn) : null;
            deleteSqlTemplate = deleteSqlTemplate.replace("#{relativeColumn}", relativeColumn);
        } else {
            // 默认id范围为条件
            selectSqlTemplate = selectSqlTemplate.replace("#{table}", tableName);
            insertSqlTemplate = migrateFlag ? insertSqlTemplate.replace("#{relativeColumn}", "id") : null;
            deleteSqlTemplate = deleteSqlTemplate.replace("#{relativeColumn}", "id");
        }

        selectSqlTemplate = selectSqlTemplate
                .replace("#{timeColumn}", timeColumn)
                .replace("#{targetDate}", "'" + targetDate + "'")
                .replace("#{batchCount}", batchLimit.toString());

        String selectSqlTemplateForFirst = selectSqlTemplate.replace("where id < #{minId} and ", "where");
        if (migrateFlag) {
            insertSqlTemplate = insertSqlTemplate
                    .replace("#{table_bak}", Joiner.on("_").join(tableName, "bak", "by", "job"))
                    .replace("#{table}", tableName);
        }
        deleteSqlTemplate = deleteSqlTemplate
                .replace("#{table}", tableName);

        // 轮巡进行数据清理
        try {
            int excCount = 0;

            List<Long> targetIdList = taskMapper.prepareToCleanOldData(selectSqlTemplateForFirst);

            // 一次作业最多执行一千遍循环, 可配
            while (CollectionUtils.isNotEmpty(targetIdList) && excCount <= configs.getDataMigrationExcCount()) {
                int totalCount = targetIdList.size();
                Long minId = Collections.min(targetIdList);
                String targetIdListString = Joiner.on(",").skipNulls().join(targetIdList);

                // 备份数据
                int backupCount = 0;
                String insertSql = "";
                if (migrateFlag) {
                    insertSql = insertSqlTemplate.replace("#{targetIdListString}", targetIdListString);
                    backupCount = taskMapper.beginToCleanOldData(insertSql);
                }

                // 清理数据
                String deleteSql = deleteSqlTemplate.replace("#{targetIdListString}", targetIdListString);
                int cleanupCount = taskMapper.finishToCleanOldData(deleteSql);

                excCount ++;
                log.info("{} - {} - 第{}批 - 第{}次 - 拟删{}条，已备{}条，实删{}条",
                        developerMark, paramBo.getTableName(), batchNo, round.incrementAndGet(),
                        totalCount, backupCount, cleanupCount);

                successCount.addAndGet(cleanupCount);

                String selectSql = paramBo.isByRelativeTable()
                        ? selectSqlTemplate.replace("#{minId}", minId + "")
                        : selectSqlTemplate;

                targetIdList = taskMapper.prepareToCleanOldData(selectSql);

                // 休眠
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                }
            }

            return true;
        } catch (Exception e) {
            log.error("{} - {} - 清理任务中断 - 中断原因 - {}", developerMark, paramBo.getTableName(), e.getMessage(), e);
            return false;

        } finally {
            log.info("{} - {} - 清理早于 {} 之前的记录 {} 条", developerMark, paramBo.getTableName(), targetDate, successCount.get());
        }
    }


}
