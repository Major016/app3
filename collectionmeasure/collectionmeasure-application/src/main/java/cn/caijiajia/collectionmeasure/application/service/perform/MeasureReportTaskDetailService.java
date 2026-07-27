package cn.caijiajia.collectionmeasure.application.service.perform;

import cn.caijiajia.collectionmeasure.infrastructure.dao.MeasureReportTaskDetailDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasureReportTaskDetail;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasureReportTaskDetailExample;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


/**
 * 测量报告任务详情
 * @author admin
 */
@Service
@Slf4j
public class MeasureReportTaskDetailService {

    @Resource
    private MeasureReportTaskDetailDAO measureReportTaskDetailDAO;

    /**
     * 根据任务id和员工工号查询
     * @param taskId         任务Id
     * @param employeeNumber 员工工号
     * @return List<MeasureReportTaskDetail>
     */
    public List<MeasureReportTaskDetail> selectListByTaskIdAndEmployeeNumber(String taskId, String employeeNumber) {
        if(StringUtils.isAnyEmpty(taskId,employeeNumber)){
            log.info("MeasureReportTaskDetailService.selectListByTaskIdAndEmployeeNumber param is null");
            return null;
        }
        MeasureReportTaskDetailExample example = new MeasureReportTaskDetailExample();
        example.createCriteria().andTaskIdEqualTo(taskId).andEmployeeNumberEqualTo(employeeNumber);
        return measureReportTaskDetailDAO.selectByExample(example);
    }
}
