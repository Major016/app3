package cn.caijiajia.collectionmeasure.application.service.perform;

import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.dto.req.MeasureReportAddOrUpdateReq;
import cn.caijiajia.collectionmeasure.infrastructure.dao.MeasureReportDetailDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasureReportDetail;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasureReportDetailExample;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 绩效详单明细
 * @author qiumingli
 */
@Service
@Slf4j
public class MeasureReportDetailService {
    @Resource
    private MeasureReportDetailDAO measureReportDetailDAO;

    /**
     * 构建绩效详单明细
     * @param req MeasureReportDetailReq
     * @param reportId 绩效详单id
     * @return MeasureReportDetail
     */
    public MeasureReportDetail buildMeasureReportDetail(MeasureReportAddOrUpdateReq.MeasureReportDetailReq req, long reportId) {
        Date now = new Date();
        MeasureReportDetail measureReportDetail = new MeasureReportDetail();
        measureReportDetail.setReportId(reportId);
        measureReportDetail.setPlanCode(req.getPlanCode());
        measureReportDetail.setSubjectName(req.getSubjectName());
        measureReportDetail.setCreatedAt(now);
        measureReportDetail.setUpdatedAt(now);
        measureReportDetail.setDetailOrder(req.getDetailOrder());
        return measureReportDetail;
    }

    /**
     * 批量新增绩效明细
     * @param measureReportDetails measureReportDetails
     */
    public void batchAdd(List<MeasureReportDetail> measureReportDetails){
        log.info("MeasureReportDetailService.batchAdd. measureReportDetails:" + JSONObject.toJSONString(measureReportDetails));
        if(CollectionUtils.isEmpty(measureReportDetails)){
            return;
        }
        measureReportDetailDAO.batchInsert(measureReportDetails);
    }

    /**
     * 删除reportId下所有的详单明细
     * @param reportId 详单id
     */
    public void deleteByReportId(Long reportId) {
        log.info("MeasureReportDetailService.deleteByReportId. reportId:" + reportId);
        if(reportId == null){
            return;
        }
        MeasureReportDetail updateData = new MeasureReportDetail();
        updateData.setIsDeleted(Constants.ONE);
        MeasureReportDetailExample updateExample = new MeasureReportDetailExample();
        updateExample.createCriteria().andReportIdEqualTo(reportId);
        measureReportDetailDAO.updateByExampleSelective(updateData, updateExample);
    }

    /**
     * 根据reportId查询
     * @param reportId 绩效详单id
     * @return List<MeasureReportDetail>
     */
    public List<MeasureReportDetail> selectListByReportId(Long reportId) {
        log.info("MeasureReportDetailService.selectListByReportId. reportId:" + reportId);
        if(reportId == null){
            return null;
        }
        MeasureReportDetailExample example = new MeasureReportDetailExample();
        example.createCriteria().andReportIdEqualTo(reportId)
                                .andIsDeletedEqualTo(Constants.ZERO);
        example.setOrderByClause("detail_order");
        return measureReportDetailDAO.selectByExample(example);
    }
}
