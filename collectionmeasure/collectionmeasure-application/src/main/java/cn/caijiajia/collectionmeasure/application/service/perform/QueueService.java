package cn.caijiajia.collectionmeasure.application.service.perform;

import cn.caijiajia.collectionmeasure.application.utils.StringConvertUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.CommonFlag;
import cn.caijiajia.collectionmeasure.domain.enums.DeleteStatus;
import cn.caijiajia.collectionmeasure.domain.enums.RecordStatusEnum;
import cn.caijiajia.collectionmeasure.domain.enums.ResponseCode;
import cn.caijiajia.collectionmeasure.dto.req.QueueChooseListReq;
import cn.caijiajia.collectionmeasure.dto.resp.QueueListResp;
import cn.caijiajia.collectionmeasure.dto.resp.QueueObjectListResp;
import cn.caijiajia.collectionmeasure.dto.resp.QueueObjectResp;
import cn.caijiajia.collectionmeasure.infrastructure.dao.MeasureIndexInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.PerformQueueDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasureIndexInfo;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasureIndexInfoExample;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformQueue;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformQueueExample;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 队列
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class QueueService {
    @Resource
    private PerformQueueDAO performQueueDAO;
    @Resource
    private MeasureIndexInfoDAO measureIndexInfoDao;

    /**
     * 获取所有队列
     * @param tenantCode 业务线
     * @return QueueListResp
     */
    public QueueListResp getQueueList(String tenantCode) {
        //tenantCode不能为空
        if (StringUtils.isEmpty(tenantCode)) {
            throw new CjjClientException(ResponseCode.BASE_TENANT_CODE_ERROR.getCode(),
                    ResponseCode.BASE_TENANT_CODE_ERROR.getMsg());
        }

        QueueListResp resp = new QueueListResp();
        List<String> queueNameList = performQueueDAO.selectQueueName(CommonFlag.NO.getCodeIntValue(), tenantCode);
        resp.setQueueNames(queueNameList);
        return resp;
    }

    /**
     * 翻译队列Code
     *
     * @param queueCodes 队列Code
     * @return Set<String>
     */
    public Set<String> transformQueueCode(Set<String> queueCodes) {
        Map<String, String> queueCodeAndQueueNameMap = this.getQueueCodeAndQueueNameMap();
        return queueCodes.stream()
                // 兼容历史指标队列限制数据
                .map(queueCode -> queueCodeAndQueueNameMap.getOrDefault(queueCode, queueCode))
                .collect(Collectors.toSet());
    }


    /**
     * 获取所有队列Code-队列Name的map
     *
     * @return Set<String>
     */
    public Set<String> getQueueCodeByTenantCode(String tenantCode) {
        List<PerformQueue> queueNameList = performQueueDAO.selectSimpleByIsDeletedAndTenantCode(CommonFlag.NO.getCodeIntValue(), tenantCode);
        if (CollectionUtils.isEmpty(queueNameList)) {
            return new HashSet<>();
        }
        return queueNameList.stream().map(PerformQueue::getQueueName).collect(Collectors.toSet());
    }

    /**
     * 获取所有队列Code-队列Name的map
     *
     * @return Map<String, String>
     */
    public Map<String, String> getQueueCodeAndQueueNameMap() {
        List<PerformQueue> queueNameList = performQueueDAO.selectSimpleByIsDeleted(CommonFlag.NO.getCodeIntValue());
        if (CollectionUtils.isEmpty(queueNameList)) {
            return new HashMap<>();
        }
        return queueNameList.stream()
                .collect(Collectors.toMap(PerformQueue::getQueueCode, PerformQueue::getQueueName, (k1, k2) -> k2));
    }


    /**
     * 指标范围队列的列表选择
     * @param req
     * @return
     */
    public QueueListResp indexChooseList(QueueChooseListReq req) {
        MeasureIndexInfoExample example = new MeasureIndexInfoExample();
        example.createCriteria().andIndexCodeEqualTo(req.getIndexCode()).andStatusEqualTo(RecordStatusEnum.ENABLE.name());
        List<MeasureIndexInfo> indexInfos = measureIndexInfoDao.selectByExample(example);
        if (CollectionUtils.isEmpty(indexInfos)) {
            log.warn("下级子指标{}已不存在或禁用，无队列的记录可供选择！", req.getIndexCode());
            return null;
        }
        MeasureIndexInfo indexInfo = indexInfos.get(0);
        QueueListResp resp = new QueueListResp();
        resp.setQueueNames(StringConvertUtil.str2List(indexInfo.getQueueName(), Constants.COMMA_EN));
        return resp;
    }

    /**
     * 获取所有队列对象
     * @param tenantCode 业务线
     * @return QueueObjectListResp
     */
    public QueueObjectListResp getQueueObjectList(String tenantCode) {
        //tenantCode不能为空
        if (StringUtils.isEmpty(tenantCode)) {
            throw new CjjClientException(ResponseCode.BASE_TENANT_CODE_ERROR.getCode(),
                    ResponseCode.BASE_TENANT_CODE_ERROR.getMsg());
        }

        QueueObjectListResp resp = new QueueObjectListResp();
        PerformQueueExample example = new PerformQueueExample();
        example.createCriteria().andIsDeletedEqualTo(DeleteStatus.NOT_DELETE.getCode()).andTenantCodeEqualTo(tenantCode);
        List<PerformQueue> queueNameList = performQueueDAO.selectByExample(example);
        if (CollectionUtils.isEmpty(queueNameList)) {
            return resp;
        }
        queueNameList.stream().forEach(item -> resp.getQueueList().add(new QueueObjectResp(item.getQueueCode(), item.getQueueName())));
        return resp;
    }
}
