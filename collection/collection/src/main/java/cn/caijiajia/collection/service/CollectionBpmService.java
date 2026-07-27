package cn.caijiajia.collection.service;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.collection.aifinfo.domain.PlcAifBlackProduction;
import cn.caijiajia.collection.aifinfo.domain.PlcAifBlackProductionExample;
import cn.caijiajia.collection.aifinfo.mapper.PlcAifBlackProductionMapper;
import cn.caijiajia.collection.ares.domain.PlcCommonJobStatus;
import cn.caijiajia.collection.ares.domain.PlcCommonJobStatusExample;
import cn.caijiajia.collection.ares.domain.PlcFetchCollectBpmInfo;
import cn.caijiajia.collection.ares.domain.PlcFetchCollectBpmUidInfo;
import cn.caijiajia.collection.ares.mapper.PlcCommonJobStatusMapper;
import cn.caijiajia.collection.ares.mapper.PlcFetchCollectBpmInfoMapper;
import cn.caijiajia.collection.ares.mapper.PlcFetchCollectBpmUidInfoMapper;
import cn.caijiajia.collection.bo.CollectionBpmMsgBo;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.common.constant.JobStatus;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.converter.CollectionBpmConverter;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.rsa.SplitIndexUtil;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Holder;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Component
@Slf4j
public class CollectionBpmService {

    @Resource
    private PlcFetchCollectBpmInfoMapper plcFetchCollectBpmInfoMapper;
    @Resource
    private PlcFetchCollectBpmUidInfoMapper plcFetchCollectBpmUidInfoMapper;

    @Resource
    private CollectionBpmConverter collectionBpmConverter;

    /**
     * 获取bpm信息
     * @param collectionBpmMsgBo collectionBpmMsgBo
     */
    public void fetchBpmInfo(CollectionBpmMsgBo collectionBpmMsgBo) {
        //判空
        CollectionBpmMsgBo.UidsBo applyContent = collectionBpmMsgBo.getApplyContent();
        String queryType = collectionBpmMsgBo.getQueryType();
        String processInstId = collectionBpmMsgBo.getProcessInstId();
        String taskInstId = collectionBpmMsgBo.getTaskInstId();
        String bpmNo = collectionBpmMsgBo.getBpmNo();

        if(StringUtils.isAnyEmpty(queryType, processInstId, taskInstId, bpmNo) || Objects.isNull(applyContent)){
            log.warn("fetchBpmInfo param have null。param：{}", collectionBpmMsgBo);
            return;
        }

        //先判断bpm号是否已经落库
        String oldBpmNo =  plcFetchCollectBpmInfoMapper.selectBpmNoByBpmNo(collectionBpmMsgBo.getBpmNo());
        if (StringUtils.isNotEmpty(oldBpmNo)){
            log.warn("fetchBpmInfo bpmNo already exist。bpmNo：{}", oldBpmNo);
            return;
        }
        //插入数据
        PlcFetchCollectBpmInfo plcFetchCollectBpmInfo = collectionBpmConverter.toPlcFetchCollectBpmInfo(collectionBpmMsgBo);
        plcFetchCollectBpmInfo.setApplyContext(JSONObject.toJSONString(applyContent));
        int saveRes = plcFetchCollectBpmInfoMapper.insertSelective(plcFetchCollectBpmInfo);
        if (saveRes != 1){
            log.warn("fetchBpmInfo save bpmInfo fail。param：{}", collectionBpmMsgBo);
            return;
        }
        //插入uid数据
        List<String> uids = applyContent.getUid();
        for (String uid : uids) {
            PlcFetchCollectBpmUidInfo plcFetchCollectBpmUidInfo = new PlcFetchCollectBpmUidInfo();
            plcFetchCollectBpmUidInfo.setBpmNo(bpmNo);
            plcFetchCollectBpmUidInfo.setUid(uid);
            plcFetchCollectBpmUidInfoMapper.insertSelective(plcFetchCollectBpmUidInfo);
        }
    }
}
