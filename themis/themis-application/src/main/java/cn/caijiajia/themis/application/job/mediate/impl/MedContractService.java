package cn.caijiajia.themis.application.job.mediate.impl;

import cn.caijiajia.contract.common.constant.MediationCenterEnum;
import cn.caijiajia.contract.common.req.create.CommonContractCreatedV2Req;
import cn.caijiajia.contract.common.resp.ContractCreatedRespV2;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.themis.application.job.context.MedContext;
import cn.caijiajia.themis.application.job.mediate.MedAbstractService;
import cn.caijiajia.themis.application.utils.INameConvertEnumUtils;
import cn.caijiajia.themis.application.utils.UniqueNoUtil;
import cn.caijiajia.themis.domain.enums.ContractStatus;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.MedContractInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedContractInfo;
import cn.hutool.core.util.IdUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * The type Med contract service.
 */
@Service
@Slf4j
public class MedContractService extends MedAbstractService<MedContext, Long> {
    @Autowired
    private MedContractInfoDAO medContractInfoDAO;
    @Resource
    private ContractFeignClient contractFeignClient;

    @Autowired
    private MedCaseInfoDAO medCaseInfoDAO;
    @Autowired
    private Configs configs;

    /**
     * 是否执行
     *
     * @param medContext the t
     * @return the boolean
     */
    @Override
    public boolean isExecute(MedContext medContext) {
        return true;
    }

    /**
     * 获取批次号
     *
     * @param context the t
     * @return the batch no
     */
    @Override
    public String getBatchNo(MedContext context) {
        String batchNo = UniqueNoUtil.getTodayBatchNo();
        context.setBatchNo(batchNo);
        return batchNo;
    }

    /**
     * 获取数据
     *
     * @param batchNo the batch no
     * @param context the t
     * @return the data
     */
    @Override
    public List<Long> getData(String batchNo, MedContext context) {
        List<Long> idList;
        if (Objects.equals(context.getShardingTotal(), 1) || Objects.equals(context.getShardingTotal(), 0)) {
            idList=medContractInfoDAO.queryAllId(context.getChannel());
        }else{
            idList=medContractInfoDAO.queryAllIdBySharding(context.getChannel(),context.getShardingTotal(),context.getShardingItem());
        }
        return idList;
    }

    /**
     * 处理数据
     *
     * @param context the t
     * @param list    the list
     */
    @Override
    public void dealData(MedContext context, List<Long> list) {
        list.forEach(id->{
            // 查询
            MedContractInfo medContractInfo = medContractInfoDAO.selectByPrimaryKey(id);
            try{
                // 查询案件
                MedCaseInfo medCaseInfo = medCaseInfoDAO.getMedCaseInfoByMedSerial(medContractInfo.getMedSerial());
                // 组装请求参数
                CommonContractCreatedV2Req v2Req = new CommonContractCreatedV2Req();
                String serialId = IdUtil.fastSimpleUUID();
                v2Req.setReqSerial(serialId);
                v2Req.setContractSerial(serialId);
                v2Req.setBizSerial(serialId);
                v2Req.setSceneType("COLLECT_STEP");
                v2Req.setScenePeriod("MEDIATE");
                v2Req.setContractNoNew(medCaseInfo.getMedNo());
                v2Req.setAcceptDate(medCaseInfo.getMedAcceptDate());
                v2Req.setLimitDay(configs.getMedExpiryDayNum().toString());
                v2Req.setApplyName(medCaseInfo.getApplyName());
                v2Req.setUid(medCaseInfo.getChannelCustNo());
                v2Req.setSignDate(medCaseInfo.getMedFilingDate());
                v2Req.setMediationCenter(this.getMediationCenter(medCaseInfo.getMedCenterCode()));
                // 调用协议生成接口
                ContractCreatedRespV2 respV2 = contractFeignClient.commonContractV2(v2Req);
                // 更新协议
                MedContractInfo updateMedContractInfo = new MedContractInfo();
                updateMedContractInfo.setId(medContractInfo.getId());
                if(respV2==null){
                    // 协议生成失败
                    updateMedContractInfo.setContractStatus(ContractStatus.FAIL.getCode());
                }else{
                    // 协议生成成功
                    updateMedContractInfo.setContractStatus(ContractStatus.GENERATED.getCode());
                    updateMedContractInfo.setContractSerial(serialId);
                }
                medContractInfoDAO.updateByPrimaryKeySelective(updateMedContractInfo);
            }catch (Exception e){
                // 协议生成失败
                MedContractInfo updateMedContractInfo = new MedContractInfo();
                updateMedContractInfo.setId(medContractInfo.getId());
                updateMedContractInfo.setContractStatus(ContractStatus.FAIL.getCode());
                medContractInfoDAO.updateByPrimaryKeySelective(updateMedContractInfo);
                log.warn("协议生成失败,medSerial:{}", medContractInfo.getMedSerial(), e);
            }

        });

    }

    /**
     * 获取协议调解中心
     *
     * @param medCenterCode 调解中心编码
     * @return String
     */
    private String getMediationCenter(String medCenterCode) {
        // 统一大写
        medCenterCode = medCenterCode.toUpperCase();
        // 协议平台枚举校验
        MediationCenterEnum mediationCenterEnum = INameConvertEnumUtils.convertToEnum(MediationCenterEnum.class, medCenterCode);
        if (mediationCenterEnum == null) {
            log.warn("mediationCenterEnum is null,medCenterCode:{}", medCenterCode);
            return medCenterCode;
        }
        return mediationCenterEnum.name();
    }

    /**
     * 后置处理
     *
     * @param medContext the t
     */
    @Override
    public void postExecute(MedContext medContext) {
    }

    /**
     * 数据分片数量
     *
     * @return the int
     */
    @Override
    public int dataSplitQuantity() {
        return 2000;
    }
}
