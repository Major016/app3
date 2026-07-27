package cn.caijiajia.collectionmeasure.application.service.perform;

import cn.caijiajia.collectionmeasure.infrastructure.dao.MeasureReportTaskResultDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasureReportTaskResult;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasureReportTaskResultExample;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 绩效详单任务结果服务
 * @author qiumingli
 */
@Service
public class MeasureReportTaskResultService {

    @Resource
    private MeasureReportTaskResultDAO measureReportTaskResultDAO;

    public List<MeasureReportTaskResult> selectDataByTaskId(String taskId){
        MeasureReportTaskResultExample example = new MeasureReportTaskResultExample();
        example.createCriteria().andTaskIdEqualTo(taskId);
        return measureReportTaskResultDAO.selectByExample(example);
    }
}
