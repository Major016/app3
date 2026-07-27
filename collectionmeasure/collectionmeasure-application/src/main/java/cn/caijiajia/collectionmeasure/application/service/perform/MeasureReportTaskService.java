package cn.caijiajia.collectionmeasure.application.service.perform;

import cn.caijiajia.collectionmeasure.infrastructure.dao.MeasureReportTaskDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasureReportTask;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasureReportTaskExample;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;

/**
 * 绩效详单任务服务
 * @author qiumingli
 */
@Service
public class MeasureReportTaskService {

    @Resource
    private MeasureReportTaskDAO measureReportTaskDAO;

    /**
     * 根据id查询任务状态
     * @param taskId 任务id
     * @return MeasureReportTask
     */
    public MeasureReportTask getTaskById(String taskId) {
        MeasureReportTaskExample example = new MeasureReportTaskExample();
        example.createCriteria().andTaskIdEqualTo(taskId);
        List<MeasureReportTask> measureReportTasks = measureReportTaskDAO.selectByExample(example);
        if(CollectionUtils.isEmpty(measureReportTasks)){
            return null;
        }
        return measureReportTasks.get(0);
    }

    /**
     * 根据详单id查询任务
     * @param id 详单id
     * @return List<MeasureReportTask>
     */
    public List<MeasureReportTask> getTaskByReportId(Long id, Integer limit) {
        return measureReportTaskDAO.getTaskByReportId(id, limit);
    }
}
