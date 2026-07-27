package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.dao.PlcFaceRecognizeRecordDAO;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.job.context.JobContext;
import cn.caijiajia.aresjob.util.DateUtils;
import cn.caijiajia.aresplus.domain.bo.config.FaceRecognizeConfig;
import cn.caijiajia.aresplus.dto.req.face.FaceRecognizeResultReq;
import cn.caijiajia.aresplus.dto.resp.face.FaceRecognizeResultResp;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.collectionbase.enums.CommonTaskStatus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;


/**
 * 人脸识别记录补偿Job
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class FaceRecognizeCompensateService {
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;
    @Resource
    private PlcFaceRecognizeRecordDAO plcFaceRecognizeRecordDAO;
    @Resource
    private Configs configs;

    /**
     * 处理数据
     *
     * @param context context
     */
    public void compensateData(JobContext context) {
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        // 人脸配置
        FaceRecognizeConfig faceRecognizeConfig = configs.getFaceRecognizeConfig();
        Integer compensateMinute = faceRecognizeConfig.getCompensateMinute();
        // 开始日期
        Date startDate = DateUtils.addMinute(new Date(), -compensateMinute);
        // 查询
        List<String> requestSerialList = plcFaceRecognizeRecordDAO.selectRequestSerialByStatusAndStartDateSharding(CommonTaskStatus.RUNNING.getCode(),
                startDate, shardingTotal, shardingItem);
        if (CollectionUtils.isEmpty(requestSerialList)) {
            return;
        }
        // 遍历
        requestSerialList.forEach(requestSerial -> {
            // 请求结果
            try {
                FaceRecognizeResultReq req = new FaceRecognizeResultReq();
                req.setOrderNo(requestSerial);
                FaceRecognizeResultResp resp = systemBasisFeignClient.getFaceRecognizeResult(req);
                log.info("get face recognize result,requestSerial:{},resp:{}", requestSerial, resp);
            } catch (Exception e) {
                // 等待下一轮重试
                log.warn("get face recognize fail,requestSerial:{}", requestSerial, e);
            }
        });
    }

}
