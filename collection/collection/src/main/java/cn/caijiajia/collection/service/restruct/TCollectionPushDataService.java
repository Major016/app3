package cn.caijiajia.collection.service.restruct;

import cn.caijiajia.collection.common.constant.restruct.BussActionEnum;
import cn.caijiajia.collection.common.constant.restruct.PushStatusEnum;
import cn.caijiajia.collection.domain.TCollectionPushData;
import cn.caijiajia.collection.domain.TCollectionPushDataExample;
import cn.caijiajia.collection.domain.TCollectionUserPushDataExample;
import cn.caijiajia.collection.mapper.TCollectionPushDataMapper;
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
public class TCollectionPushDataService {

    @Resource
    private TCollectionPushDataMapper tCollectionPushDataMapper;

    public void batchInsert(List tCollectionPushDataList) {
        if (CollectionUtil.isNotEmpty(tCollectionPushDataList)) {
            //批量新增数据
            tCollectionPushDataMapper.batchInsert(tCollectionPushDataList);
        }
    }

    public List<TCollectionPushData> queryByUidBussAction(String uid, String bussAction, String batNo) {
        if (StringUtils.isBlank(uid) || StringUtils.isBlank(bussAction)) {
            return new ArrayList<>();
        }
        TCollectionPushDataExample tCollectionPushDataExample = new TCollectionPushDataExample();
        tCollectionPushDataExample.createCriteria().andUidEqualTo(uid).andBatNoEqualTo(batNo).andBussActionEqualTo(bussAction);
        return tCollectionPushDataMapper.selectByExample(tCollectionPushDataExample);
    }

    public TCollectionPushData insertOrUpdate(TCollectionPushData tCollectionPushData) {
        if (tCollectionPushData != null) {
            TCollectionPushDataExample tCollectionPushDataExample = new TCollectionPushDataExample();
            tCollectionPushDataExample.createCriteria().andBatNoEqualTo(tCollectionPushData.getBatNo()).andUidEqualTo(tCollectionPushData.getUid())
                    .andBussActionEqualTo(tCollectionPushData.getBussAction()).andCaseIdEqualTo(tCollectionPushData.getCaseId())
                    .andSupplierCodeEqualTo(tCollectionPushData.getSupplierCode());
            List<TCollectionPushData> tCollectionPushDataList = tCollectionPushDataMapper.selectByExample(tCollectionPushDataExample);
            log.info("tCollectionPushDataList size={}", tCollectionPushDataList.size());
            if (CollectionUtil.isNotEmpty(tCollectionPushDataList)) {
                //停催
                if (tCollectionPushData.getBussAction().equals(BussActionEnum.GETOUT.getCode())) {
                    log.info("已停催无需处理，tCollectionUserPushData={}", tCollectionPushData);
                    return null;
                }
                TCollectionPushData oldTCollectionPushData = tCollectionPushDataList.get(0);
                oldTCollectionPushData.setTotalPenalty(tCollectionPushData.getTotalPenalty());
                oldTCollectionPushData.setOverdueAmount(tCollectionPushData.getOverdueAmount());
                oldTCollectionPushData.setPushStatus(PushStatusEnum.INIT.getCode());
                oldTCollectionPushData.setUpdatedAt(new Date());
                tCollectionPushDataMapper.updateByPrimaryKey(oldTCollectionPushData);
                return oldTCollectionPushData;
            } else {
                tCollectionPushData.setId(null);
                tCollectionPushDataMapper.insertSelective(tCollectionPushData);
                TCollectionPushDataExample tCollectionPushDataExample1 = new TCollectionPushDataExample();
                tCollectionPushDataExample1.createCriteria().andBatNoEqualTo(tCollectionPushData.getBatNo()).andUidEqualTo(tCollectionPushData.getUid())
                        .andBussActionEqualTo(tCollectionPushData.getBussAction()).andCaseIdEqualTo(tCollectionPushData.getCaseId())
                        .andSupplierCodeEqualTo(tCollectionPushData.getSupplierCode());
                List<TCollectionPushData> tempList = tCollectionPushDataMapper.selectByExample(tCollectionPushDataExample);
                if (CollectionUtil.isEmpty(tempList)) {
                    return null;
                } else {
                    return tempList.get(0);
                }
            }
        }
        return null;
    }

    public void updateStatus() {

    }

    public TCollectionPushData getLastestData(String uid) {
        if (StringUtils.isBlank(uid)) {
            return null;
        }
        TCollectionPushDataExample tCollectionPushDataExample = new TCollectionPushDataExample();
        tCollectionPushDataExample.createCriteria().andUidEqualTo(uid);
        tCollectionPushDataExample.setOrderByClause("created_at desc");
        List<TCollectionPushData> tCollectionPushDataList = tCollectionPushDataMapper.selectByExample(tCollectionPushDataExample);
        if (CollectionUtil.isNotEmpty(tCollectionPushDataList)) {
            return tCollectionPushDataList.get(0);
        } else {
            return null;
        }
    }

    public List<String> queryAllSupplier(String batNo) {
        if (StringUtils.isBlank(batNo)) {
            return null;
        }
        return tCollectionPushDataMapper.queryAllSupplier(batNo);
    }

    public List<TCollectionPushData> queryToBePushData(String batNo, String bussAction, String supplierCode, Integer limit) {
        if (StringUtils.isBlank(batNo) || StringUtils.isBlank(bussAction) || StringUtils.isBlank(supplierCode) || limit <= 0) {
            return new ArrayList<>();
        }
        TCollectionPushDataExample tCollectionPushDataExample = new TCollectionPushDataExample();
        tCollectionPushDataExample.createCriteria().andBatNoEqualTo(batNo).andBussActionEqualTo(bussAction).andSupplierCodeLike(supplierCode + "%")
                .andPushStatusEqualTo(PushStatusEnum.INIT.getCode());
        PageHelper.startPage(0, limit);
        return tCollectionPushDataMapper.selectByExample(tCollectionPushDataExample);
    }

    public List<TCollectionPushData> queryOrderByQueueId(Long queueId, String bussAction, String pushStatus, String batNo, int limit) {
        if (queueId == null) {
            return null;
        }
        TCollectionPushDataExample tCollectionPushDataExample = new TCollectionPushDataExample();
        tCollectionPushDataExample.createCriteria().andQueueIdEqualTo(queueId).andBatNoEqualTo(batNo).andBussActionEqualTo(bussAction).andPushStatusEqualTo(pushStatus);
        PageHelper.startPage(1, limit, false);
        return tCollectionPushDataMapper.selectByExample(tCollectionPushDataExample);
    }
}
