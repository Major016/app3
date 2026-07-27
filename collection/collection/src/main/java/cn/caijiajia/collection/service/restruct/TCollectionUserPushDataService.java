package cn.caijiajia.collection.service.restruct;

import cn.caijiajia.collection.common.constant.restruct.BussActionEnum;
import cn.caijiajia.collection.common.constant.restruct.PushStatusEnum;
import cn.caijiajia.collection.domain.TCollectionPushData;
import cn.caijiajia.collection.domain.TCollectionPushDataExample;
import cn.caijiajia.collection.domain.TCollectionUserPushData;
import cn.caijiajia.collection.domain.TCollectionUserPushDataExample;
import cn.caijiajia.collection.mapper.TCollectionUserPushDataMapper;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Slf4j
@Component
public class TCollectionUserPushDataService {

    @Resource
    private TCollectionUserPushDataMapper tCollectionUserPushDataMapper;

    public void batchInsert(List<TCollectionUserPushData> tCollectionUserPushDataList) {
        if (CollectionUtil.isNotEmpty(tCollectionUserPushDataList)) {
            tCollectionUserPushDataMapper.batchInsert(tCollectionUserPushDataList);
        }
    }

    public List<TCollectionUserPushData> queryByUidBussAction(String uid, String bussAction, String batNo) {
        if (StringUtils.isBlank(uid) || StringUtils.isBlank(bussAction)) {
            return null;
        }
        TCollectionUserPushDataExample tCollectionUserPushDataExample = new TCollectionUserPushDataExample();
        tCollectionUserPushDataExample.createCriteria().andUidEqualTo(uid).andBussActionEqualTo(bussAction).andBatNoEqualTo(batNo);
        List<TCollectionUserPushData> tCollectionUserPushDataList = tCollectionUserPushDataMapper.selectByExample(tCollectionUserPushDataExample);
        if (CollectionUtil.isNotEmpty(tCollectionUserPushDataList)) {
            return tCollectionUserPushDataList;
        }
        return null;
    }

    public void insertOrUpdate(TCollectionUserPushData tCollectionUserPushData) {
        if (tCollectionUserPushData != null) {
            TCollectionUserPushDataExample tCollectionUserPushDataExample = new TCollectionUserPushDataExample();
            tCollectionUserPushDataExample.createCriteria().andBatNoEqualTo(tCollectionUserPushData.getBatNo())
                    .andCustNoEqualTo(tCollectionUserPushData.getCustNo()).andSupplierCodeEqualTo(tCollectionUserPushData.getSupplierCode())
                    .andBussActionEqualTo(tCollectionUserPushData.getBussAction());
            List<TCollectionUserPushData> tCollectionUserPushDataList = tCollectionUserPushDataMapper.selectByExample(tCollectionUserPushDataExample);
            if (CollectionUtil.isNotEmpty(tCollectionUserPushDataList)) {
                //停催
                if (tCollectionUserPushData.getBussAction().equals(BussActionEnum.GETOUT.getCode())) {
                    log.info("updateOrStopUserPushData 已停催无需处理，tCollectionUserPushData={}", tCollectionUserPushData);
                    return;
                }
                TCollectionUserPushData oldTCollectionUserPushData = tCollectionUserPushDataList.get(0);
                oldTCollectionUserPushData.setTotalPenalty(tCollectionUserPushData.getTotalPenalty());
                oldTCollectionUserPushData.setOverdueAmount(tCollectionUserPushData.getOverdueAmount());
                oldTCollectionUserPushData.setPushStatus(PushStatusEnum.INIT.getCode());
                oldTCollectionUserPushData.setUpdatedAt(new Date());
                tCollectionUserPushDataMapper.updateByPrimaryKey(oldTCollectionUserPushData);
            } else {
                tCollectionUserPushData.setId(null);
                tCollectionUserPushDataMapper.insertSelective(tCollectionUserPushData);
            }
        }
    }

    public List<TCollectionUserPushData> queryByQueueId(Long queueId, String bussAction, String pushStatus, String batNo, int limit) {
        if (queueId == null) {
            return null;
        }
        TCollectionUserPushDataExample tCollectionUserPushDataExample = new TCollectionUserPushDataExample();
        tCollectionUserPushDataExample.createCriteria().andQueueIdEqualTo(queueId).andBatNoEqualTo(batNo).andBussActionEqualTo(bussAction).andPushStatusEqualTo(pushStatus);
        PageHelper.startPage(1, limit, false);
        return tCollectionUserPushDataMapper.selectByExampleWithBLOBs(tCollectionUserPushDataExample);
    }

    public List<TCollectionUserPushData> queryToBePushData(String batNo, String bussAction, String supplierCode, Integer limit) {
        if (StringUtils.isBlank(batNo) || StringUtils.isBlank(bussAction) || StringUtils.isBlank(supplierCode) || limit <= 0) {
            return new ArrayList<>();
        }
        List<String> pushStatus = new ArrayList<>();
        pushStatus.add(PushStatusEnum.INIT.getCode());
        TCollectionUserPushDataExample tCollectionUserPushDataExample = new TCollectionUserPushDataExample();
        tCollectionUserPushDataExample.createCriteria().andBatNoEqualTo(batNo).andBussActionEqualTo(bussAction).andSupplierCodeLike(supplierCode + "%")
                .andPushStatusIn(pushStatus);
        PageHelper.startPage(0, limit);
        return tCollectionUserPushDataMapper.selectByExample(tCollectionUserPushDataExample);
    }
}
