package cn.caijiajia.collection.service.repair;

import cn.caijiajia.collection.common.req.repair.GetRepairResultReq;
import cn.caijiajia.collection.common.req.repair.VerifyPhoneRepairReq;
import cn.caijiajia.collection.common.resp.repair.GetRepairResultResp;
import cn.caijiajia.collection.common.resp.repair.VerifyPhoneRepairResp;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.RepairBatchConf;
import cn.caijiajia.collection.constant.repair.DetailRepairStatusEnum;
import cn.caijiajia.collection.constant.repair.RepairStatusEnum;
import cn.caijiajia.collection.constant.repair.UploadTypeEnum;
import cn.caijiajia.collection.delegator.EgressgatewayFeignClient;
import cn.caijiajia.collection.domain.RepairBatch;
import cn.caijiajia.collection.domain.RepairBatchDetail;
import cn.caijiajia.collection.form.CommonResp;
import cn.caijiajia.collection.form.req.RepairBatchListReq;
import cn.caijiajia.collection.form.resp.RepairBatchListResp;
import cn.caijiajia.collection.mapper.RepairBatchDetailMapper;
import cn.caijiajia.collection.mapper.RepairBatchMapper;
import cn.caijiajia.collection.service.PersonService;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.SHA256Util;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.lang.reflect.Type;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author xun.wang
 * @description RepairBatchService
 * @date 2021/3/10 上午10:59
 */
@Slf4j
@Service
public class RepairBatchService {

    static final Splitter splitter=Splitter.on(",");
    @Resource
    private RepairBatchMapper repairBatchMapper;
    @Resource
    private RepairBatchDetailMapper repairBatchDetailMapper;
    @Resource
    private PersonService personService;
    @Resource
    private EgressgatewayFeignClient egressgatewayFeignClient;

    @Resource
    private Configs configs;

    public PageInfo<RepairBatchListResp> list(RepairBatchListReq batchListReq){
        PageHelper.startPage(batchListReq.getPageNum(),batchListReq.getPageSize());
        List<RepairBatchListResp> list=repairBatchMapper.list(batchListReq);
        return new PageInfo<RepairBatchListResp>(list);
    }

    @Transactional(transactionManager = "transactionManager0",rollbackFor = Exception.class)
    public CommonResp save(List<String> records){
        List<Integer> errorRows=Lists.newArrayList();
        List<RepairBatchDetail> details= Lists.newArrayList();
        for (int i = 1; i < records.size(); i++) {
            String item=records.get(i);
            if(StringUtils.isBlank(item)){
                continue;
            }
            List<String> list=splitter.splitToList(item);
            if(list.size()!=2 || StringUtils.isBlank(list.get(0))||StringUtils.isBlank(list.get(1))){
                //参数不够
                errorRows.add(i+1);
            }else{
                RepairBatchDetail detail=new RepairBatchDetail();
                detail.setUid(list.get(1));
                detail.setCustomNo(list.get(0));
                details.add(detail);
            }
        }
        //错误行
        if(CollectionUtils.isNotEmpty(errorRows)){
            String errRow=JSONObject.toJSONString(errorRows);
            return CommonResp.failure(errRow+"行参数错误");
        }
        //已经存在的uid
        List<String> uids=repairBatchDetailMapper.selectCountByUids(details);
        if(CollectionUtils.isNotEmpty(uids)){
            String errRow=JSONObject.toJSONString(Lists.partition(uids,5).get(0));
            return CommonResp.failure(errRow+"已经存在其他修复名单");
        }
        Date cur=new Date();
        String operator = ParameterThreadLocal.getName();

        List<VerifyPhoneRepairReq.VerifyPhoneRepairDetail> repairReqs=Lists.newArrayList();

        for (RepairBatchDetail detail : details) {
            String uid=detail.getUid();
            UserApplyInfoReq infoReq=new UserApplyInfoReq();
            infoReq.setUid(uid);
            //查询身份证号、手机号、姓名
            List<UserApplyInfoResp> infoResps= personService.getUserApplyInfo(infoReq);
            if(CollectionUtils.isEmpty(infoResps)){
                return CommonResp.failure("UID："+uid+"不存在用户信息");
            }
            UserApplyInfoResp userApplyInfoResp= infoResps.get(0);
            String mobile=userApplyInfoResp.getMobile();
            String identificationNo=userApplyInfoResp.getIdentificationNo();
            if(StringUtils.isBlank(mobile)||StringUtils.isBlank(identificationNo)){
                return CommonResp.failure("UID："+uid+"缺少手机号或者身份证号");
            }
            detail.setCustomName(userApplyInfoResp.getName());
            detail.setIdno(identificationNo);
            detail.setIdnoMd5(SHA256Util.getSHA256S(identificationNo));
            detail.setMobile(mobile);
            detail.setPhoneNum(0);
            detail.setRepairStatus(DetailRepairStatusEnum.PENDING.name());
            detail.setCreatedAt(cur);
            detail.setUpdatedAt(cur);
            detail.setCreatedBy(operator);

            VerifyPhoneRepairReq.VerifyPhoneRepairDetail rd=new VerifyPhoneRepairReq.VerifyPhoneRepairDetail();
            rd.setIdCard(SHA256Util.getSHA256S(detail.getIdno()));
            rd.setPhone(SHA256Util.getSHA256S(detail.getMobile()));
            rd.setUserName(detail.getCustomName());
            repairReqs.add(rd);
        }
        log.debug("repairReqs:{}", JSONObject.toJSONString(repairReqs));
        CommonResp<VerifyPhoneRepairResp> repairCommonResp=verifyPhoneRepair(repairReqs);
        if(!CommonResp.isSuccess(repairCommonResp)){
            return CommonResp.failure(null!=repairCommonResp?repairCommonResp.getMessage():"调用联通金服异常");
        }

        RepairBatch rb=new RepairBatch();
        String batchNo=repairCommonResp.getData().getBatchId();
        rb.setBatchNo(batchNo);
        rb.setUploadNum(details.size());
        rb.setRepairNum(0);
        rb.setUploadType(UploadTypeEnum.MANUAL.name());
        rb.setRepairStatus(RepairStatusEnum.PENDING.name());
        rb.setCreatedAt(cur);
        rb.setCreatedBy(operator);
        rb.setUpdatedAt(cur);
        rb.setRespContent(JSONObject.toJSONString(repairCommonResp));
        repairBatchMapper.insert(rb);
        repairBatchDetailMapper.insertBatch(batchNo,details);
        return CommonResp.success();
    }

    private CommonResp<VerifyPhoneRepairResp> verifyPhoneRepair(List<VerifyPhoneRepairReq.VerifyPhoneRepairDetail> repairReqs){
        //联通修复接口请求参数
        VerifyPhoneRepairReq repairReq=new VerifyPhoneRepairReq();
        repairReq.setData(repairReqs);

        RepairBatchConf conf =configs.getRepairBatchConf();

        Map<String,String> header= Maps.newHashMap();
        header.put("Authorization","Bearer "+conf.getTokenId());

        String resp= egressgatewayFeignClient.verifyPhoneRepair(conf.getEgressCode(),header,repairReq);
        Type type = new TypeReference<CommonResp<VerifyPhoneRepairResp>>() {}.getType();

        CommonResp<VerifyPhoneRepairResp> commonResp= JSONObject.parseObject(resp,type);
        return commonResp;
    }
    public int repairBatchBack(long id){
        RepairBatch rb=new RepairBatch();
        rb.setId(id);
        rb.setRepairStatus(RepairStatusEnum.RECYCLING.name());
        rb.setUpdatedAt(new Date());
        String operator = ParameterThreadLocal.getName();
        rb.setUpdatedBy(operator);
        return repairBatchMapper.updateByPrimaryKeySelective(rb);
    }
    @Transactional(transactionManager = "transactionManager0",rollbackFor = Exception.class)
    public CommonResp repairBatchSync(long id){
        //更新状态到数据库
        RepairBatch rb=repairBatchMapper.selectByPrimaryKey(id);
        if(null==rb){
            return CommonResp.failure("id参数错误");
        }
        repairStatusSync(rb);
        return CommonResp.success();
    }

    public int repairBatchBack(){
        RepairBatchConf conf=configs.getRepairBatchConf();
        return repairBatchMapper.repairBatchBack(conf.getRepairBatchBackDay());
    }

    public List<RepairBatch> findPendingBatch(){
        RepairBatchConf conf=configs.getRepairBatchConf();
        return repairBatchMapper.selectPendingBatch(conf.getRepairBatchBackDay());
    };

    @Transactional(transactionManager = "transactionManager0",rollbackFor = Exception.class)
    public void repairStatusSync(RepairBatch rb){
        String batchNo=rb.getBatchNo();
        CommonResp<GetRepairResultResp> commonResp=getRepairResult(batchNo);
        if(!CommonResp.isSuccess(commonResp)){
            log.warn("修复批次号：{} 获取修复结果失败..",batchNo);
            return;
        }
        GetRepairResultResp resultResp=commonResp.getData();
        RepairStatusEnum statusEnum=RepairStatusEnum.statusMapping.get(resultResp.getRepairBatchStatus());
        RepairBatch update=new RepairBatch();
        update.setId(rb.getId());
        update.setRepairStatus(statusEnum.name());
        String repairTime=resultResp.getRepairTime();
        if(StringUtils.isNotBlank(repairTime)){
            update.setRepairTime(DateUtils.parseDateTime(repairTime,DateUtils.YMDHMS2));
        }
        if(RepairStatusEnum.FAIL==statusEnum){
            update.setRespContent(JSONObject.toJSONString(commonResp));
        }
        List<GetRepairResultResp.RepairDetailData> repairDatas=resultResp.getRepairDatas();
        long repairNum=0;
        if(CollectionUtils.isNotEmpty(repairDatas)){
            repairNum=repairDatas.stream().filter(item->StringUtils.equals("RPS002",item.getRepairStatus())).count();
        }
        update.setRepairNum((int)repairNum);
        //更新状态到数据库
        repairBatchMapper.updateByPrimaryKeySelective(update);

        if(CollectionUtils.isEmpty(repairDatas)){
            return;
        }
        repairDatas.forEach(item->{
            String idnoMd5=StringUtils.upperCase(item.getIdCard());
            repairBatchDetailMapper.updateByIdnoMd5(batchNo,idnoMd5,DetailRepairStatusEnum.repairStatusMapping.get(item.getRepairStatus()),item.getCaseNo(),item.getResultListNumber());
        });
    }
    private CommonResp<GetRepairResultResp> getRepairResult(String batchNo){
        GetRepairResultReq req=new GetRepairResultReq();
        req.setBatchId(batchNo);

        RepairBatchConf conf=configs.getRepairBatchConf();
        Map<String,String> header= Maps.newHashMap();
        String token=RepairBatchConf.getToken(conf.getTokenId());
        header.put("Authorization",token);

        String respStr= egressgatewayFeignClient.getRepairResult(conf.getEgressCode(),header,req);
        Type type = new TypeReference<CommonResp<GetRepairResultResp>>() {}.getType();

        CommonResp<GetRepairResultResp> commonResp=JSONObject.parseObject(respStr,type);

        return commonResp;
    }

}
