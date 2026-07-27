package cn.caijiajia.aresplus.application.repository.notary;

import cn.caijiajia.aresplus.dto.enums.CollectionLockStatusEnum;
import cn.caijiajia.aresplus.dto.enums.NotaryStatusEnum;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;

/**
 * @author liuyafei
 */
@Repository
public class NotaryRepository {
    @Autowired
    private PlcNotaryFileInfoMapper plcNotaryFileInfoMapper;
    @Autowired
    private PlcCollectionLockMapper plcCollectionLockMapper;

    @Autowired
    private PlcNotaryStopCallMapper plcNotaryStopCallMapper;
    @Autowired
    private PlcNotaryOrderInfoMapper plcNotaryOrderInfoMapper;
    @Autowired
    private PlcNotaryRepayPlantMapper plcNotaryRepayPlantMapper;
    @Autowired
    private PlcNotaryTimelineMapper plcNotaryTimelineMapper;
    @Autowired
    private PlcNotaryInfoMapper plcNotaryInfoMapper;

    @Autowired
    private PlcNotaryEsignInfoMapper plcNotaryEsignInfoMapper;
    /**
     * 赋强公证非限制订单：失败、结案、撤销
     */
    private final List<String> NOTARY_NOT_LIMIT_STATUS = Arrays.asList(NotaryStatusEnum.FAIL.getCode(),
            NotaryStatusEnum.CASE_CLOSED.getCode(), NotaryStatusEnum.CANCEL.getCode());

    public void saveNotaryFileInfo(PlcNotaryFileInfo plcNotaryFileInfo){
        plcNotaryFileInfoMapper.insertSelective(plcNotaryFileInfo);
    }

    public void saveNotaryCollectionLock(PlcCollectionLock plcCollectionLock){

        plcCollectionLockMapper.insertSelective(plcCollectionLock);
    }

    public void saveNotaryStopCall(PlcNotaryStopCall plcNotaryStopCall){

        plcNotaryStopCallMapper.insertSelective(plcNotaryStopCall);
    }

    public void saveNotaryOrderInfo(PlcNotaryOrderInfo plcNotaryOrderInfo){

        plcNotaryOrderInfoMapper.insertSelective(plcNotaryOrderInfo);
    }
    public void saveNotaryRepayPlant(List<PlcNotaryRepayPlant> plcNotaryRepayPlants){
        plcNotaryRepayPlants.stream().forEach(repayPlant->{
            plcNotaryRepayPlantMapper.insertSelective(repayPlant);
        });

    }

    public void saveNotaryTimeline(PlcNotaryTimeline plcNotaryTimeline){

        plcNotaryTimelineMapper.insertSelective(plcNotaryTimeline);
    }

    public void saveNotaryInfo(PlcNotaryInfo plcNotaryInfo){

        plcNotaryInfoMapper.insertSelective(plcNotaryInfo);
    }

    public PlcNotaryInfo getPlcNotaryInfoByBusinessNo(String businessNo){
        PlcNotaryInfoExample example = new PlcNotaryInfoExample();
        example.createCriteria().andBusinessNoEqualTo(businessNo);
        List<PlcNotaryInfo> list = plcNotaryInfoMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(list)){
            return null;
        }
        return list.get(0);
    }

    public PlcNotaryOrderInfo getPlcNotaryOrderInfoByBusinessNo(String businessNo){

        PlcNotaryOrderInfoExample example = new PlcNotaryOrderInfoExample();
        example.createCriteria().andBusinessNoEqualTo(businessNo);
        List<PlcNotaryOrderInfo> list = plcNotaryOrderInfoMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(list)){
            return null;
        }
        return list.get(0);
    }

    public void updatePlcNotaryOrderInfoByPrimaryKey(PlcNotaryOrderInfo plcNotaryOrderInfo){
        plcNotaryOrderInfoMapper.updateByPrimaryKeySelective(plcNotaryOrderInfo);

    }

    public void savePlcNotaryEsign(PlcNotaryEsignInfo plcNotaryEsignInfo){
        plcNotaryEsignInfoMapper.insertSelective(plcNotaryEsignInfo);
    }
    public PlcNotaryEsignInfo getPlcNotaryEsignByType(String businessNo,String type){
        PlcNotaryEsignInfoExample example = new PlcNotaryEsignInfoExample();
        example.createCriteria().andBusinessNoEqualTo(businessNo).andEsignTypeEqualTo(type);
        List<PlcNotaryEsignInfo> list = plcNotaryEsignInfoMapper.selectByExample(example);
        return CollectionUtils.isEmpty(list)?null:list.get(0);
    }


    public void updateNotaryInfoByBusinessNo(PlcNotaryInfo plcNotaryInfo,String businessNo){
        PlcNotaryInfoExample example = new PlcNotaryInfoExample();
        example.createCriteria().andBusinessNoEqualTo(businessNo);
        plcNotaryInfoMapper.updateByExampleSelective(plcNotaryInfo,example);
    }

    public PlcNotaryStopCall getPlcNotaryStopCallByBusinessNo(String businessNo){

        PlcNotaryStopCallExample example = new PlcNotaryStopCallExample();
        example.createCriteria().andBusinessNoEqualTo(businessNo);
        List<PlcNotaryStopCall> list = plcNotaryStopCallMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(list)){
            return null;
        }
        return list.get(0);
    }

    public List<PlcNotaryRepayPlant> getPlcNotaryRepayPlantByBusinessNo(String businessNo){

        PlcNotaryRepayPlantExample example = new PlcNotaryRepayPlantExample();
        example.createCriteria().andBusinessNoEqualTo(businessNo);
        List<PlcNotaryRepayPlant> list = plcNotaryRepayPlantMapper.selectByExample(example);
        return list;
    }


    public PlcNotaryInfo getPlcNotaryInfoByApplyId(String busId){
        PlcNotaryInfoExample example = new PlcNotaryInfoExample();
        example.createCriteria().andApplyBusIdEqualTo(busId);
        List<PlcNotaryInfo> list = plcNotaryInfoMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(list)){
            return null;
        }
        return list.get(0);
    }

    public PlcNotaryInfo getPlcNotaryInfoByExecuteId(String busId){
        PlcNotaryInfoExample example = new PlcNotaryInfoExample();
        example.createCriteria().andExecuteBusIdEqualTo(busId);
        List<PlcNotaryInfo> list = plcNotaryInfoMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(list)){
            return null;
        }
        return list.get(0);
    }


    public void updateNotaryInfoByPrimaryKey(PlcNotaryInfo plcNotaryInfo){

        plcNotaryInfoMapper.updateByPrimaryKeySelective(plcNotaryInfo);
    }

    public void unlockNotaryCollection(String businessNo){
        PlcCollectionLockExample example = new PlcCollectionLockExample();
        example.createCriteria().andBusinessNoEqualTo(businessNo).andStatusEqualTo(CollectionLockStatusEnum.LOCK.getCode());
        PlcCollectionLock plcCollectionLock = new PlcCollectionLock();
        plcCollectionLock.setStatus(CollectionLockStatusEnum.UNLOCK.getCode());
        plcCollectionLockMapper.updateByExampleSelective(plcCollectionLock,example);
    }


    public PlcNotaryInfo getPlcNotaryInfoByOrderNOAndStatus(String orderNo,List<String> status){

        PlcNotaryInfoExample example = new PlcNotaryInfoExample();
        example.createCriteria().andOrderNoEqualTo(orderNo).andStatusNotIn(status);
        List<PlcNotaryInfo> list = plcNotaryInfoMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(list)){
            return null;
        }
        return list.get(0);
    }

    public List<String> getBusinessNoByStopCall(){
        return plcNotaryInfoMapper.getBusinessNoByStopCall();
    }

    /**
     * 查询赋强公证中的订单
     *
     * @param orderNoList orderNoList
     * @return List<String>
     */
    public List<String> selectInNotaryOrderNoList(List<String> orderNoList) {
        return plcNotaryInfoMapper.selectOrderNoByOrderNoAndStatus(orderNoList, NOTARY_NOT_LIMIT_STATUS);
    }

}
