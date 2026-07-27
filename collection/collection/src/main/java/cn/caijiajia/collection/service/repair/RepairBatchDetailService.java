package cn.caijiajia.collection.service.repair;

import cn.caijiajia.collection.common.req.repair.AxbBindingReq;
import cn.caijiajia.collection.common.req.repair.AxbUnBindingReq;
import cn.caijiajia.collection.common.resp.repair.AxbBindingResp;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.RepairBatchConf;
import cn.caijiajia.collection.delegator.EgressgatewayFeignClient;
import cn.caijiajia.collection.domain.RepairBatchDetail;
import cn.caijiajia.collection.domain.RepairVirtualNumber;
import cn.caijiajia.collection.domain.RepairVirtualRelation;
import cn.caijiajia.collection.form.CommonResp;
import cn.caijiajia.collection.form.req.BatchDetailBindReq;
import cn.caijiajia.collection.form.req.BatchDetailListReq;
import cn.caijiajia.collection.form.req.VirtualListReq;
import cn.caijiajia.collection.form.resp.BatchDetailListResp;
import cn.caijiajia.collection.mapper.RepairBatchDetailMapper;
import cn.caijiajia.collection.mapper.RepairVirtualNumberMapper;
import cn.caijiajia.collection.mapper.RepairVirtualRelationMapper;
import cn.caijiajia.collection.util.SHA256Util;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
@Service
public class RepairBatchDetailService {

    @Resource
    private RepairBatchDetailMapper repairBatchDetailMapper;
    @Resource
    private RepairVirtualNumberMapper repairVirtualNumberMapper;
    @Resource
    private RepairVirtualRelationMapper repairVirtualRelationMapper;
    @Resource
    private EgressgatewayFeignClient egressgatewayFeignClient;
    @Autowired
//    @Qualifier("innerssoFeignV1")
//    private InnerssoFeignClient innerssoFeignClient;
    @Resource
    private Configs configs;
    public List<RepairBatchDetail> list(String batchNo){
        return repairBatchDetailMapper.selectByBatchId(batchNo);
    }

    public PageInfo<BatchDetailListResp> list( BatchDetailListReq listReq){
        PageHelper.startPage(listReq.getPageNum(),listReq.getPageSize());
        List<BatchDetailListResp> list=repairBatchDetailMapper.list(listReq);
        return new PageInfo<BatchDetailListResp>(list);
    }

    public CommonResp virtualList(String token,VirtualListReq req){
//        long id=Long.valueOf(req.getId());
//
//        ImmutableMap header=ImmutableMap.of("X-Token",token);
//        JSONObject userInfo=innerssoFeignClient.userInfo(header);
//        if(MapUtils.isEmpty(userInfo)||MapUtils.isEmpty(userInfo.getJSONObject("user"))){
//            return CommonResp.failure("请先登录");
//        }
//        JSONObject user=userInfo.getJSONObject("user");
//        String username=user.getString("username");
//
//        RepairBatchDetail batchDetail =repairBatchDetailMapper.selectByPrimaryKey(id);
//        if(null ==batchDetail){
//            return CommonResp.failure("id参数错误");
//        }
//        RepairVirtualNumber vn =repairVirtualNumberMapper.selectByUserName(username);
//        if(null==vn){
//            return CommonResp.success(ImmutableMap.of("list",Lists.newArrayList()));
//        }
//
//        List<String> customerIds=null;
//        String unicomCustomerIds=batchDetail.getUnicomCustomerIds();
//        if(StringUtils.isBlank(unicomCustomerIds)){
//            //本地没有修复号码，则查询联通
//            CommonResp<JSONArray>  resp=queryPhoneNum(batchDetail.getBatchNo(),SHA256Util.getSHA256S(batchDetail.getIdno()));
//            if(!CommonResp.isSuccess(resp)){
//                return CommonResp.failure("查询修复结果异常");
//            }
//            if(null==resp.getData()){
//                return CommonResp.success(ImmutableMap.of("list",Lists.newArrayList()));
//            }
//            customerIds=resp.getData().toJavaList(String.class);
//            RepairBatchDetail update=new RepairBatchDetail();
//            update.setId(id);
//            update.setUnicomCustomerIds(resp.getData().toJSONString());
//            repairBatchDetailMapper.updateByPrimaryKeySelective(update);
//        }else{
//            customerIds=JSONArray.parseArray(unicomCustomerIds,String.class);
//        }
//
//        RepairVirtualRelation relation =repairVirtualRelationMapper.selectByBatchId(id+"");
//        List<BatchDetailVirtualResp> list=customerIds.stream().map(item->{
//            BatchDetailVirtualResp vr=new BatchDetailVirtualResp();
//            vr.setRepairNo(item);
//            vr.setShowNo(vn.getShowNo());
//            vr.setVirtualId(vn.getId());
//            vr.setVirtualNo(vn.getVirtualNo());
//            if(null!=relation && StringUtils.equals(item,relation.getUnicomCustomId())){
//                vr.setStatus(1);
//            }
//            return vr;
//        }).collect(Collectors.toList());

        return CommonResp.success(ImmutableMap.of("list",Lists.newArrayList()));
    }

    public CommonResp unBind(String  batchId){
        RepairVirtualRelation relation=repairVirtualRelationMapper.selectByBatchId(batchId);
        if(null==relation){
            return CommonResp.failure("该名单未绑定虚拟号");
        }
        CommonResp<AxbUnBindingReq> commonResp=unbinding(relation.getBindId());
        if(!CommonResp.isSuccess(commonResp)){
            return CommonResp.failure(null!=commonResp?commonResp.getMessage():"调用联通金服异常");
        }
        repairVirtualRelationMapper.deleteByPrimaryKey(relation.getId());
        return CommonResp.success();
    }

    private CommonResp<AxbUnBindingReq> unbinding(String bindId){
        RepairBatchConf conf =configs.getRepairBatchConf();
        Map<String,String> header= Maps.newHashMap();
        String token=RepairBatchConf.getToken(conf.getTokenId());
        header.put("Authorization",token);
        AxbUnBindingReq req=AxbUnBindingReq.builder()
                .bindId(bindId).build();

        String respStr= egressgatewayFeignClient.unbinding(conf.getEgressCode(),header,req);
        Type type = new TypeReference<CommonResp<AxbUnBindingReq>>() {}.getType();

        CommonResp<AxbUnBindingReq> commonResp=JSONObject.parseObject(respStr,type);
        return commonResp;
    }
    public CommonResp bind( BatchDetailBindReq bindReq){
        long batchId=bindReq.getBatchId();
        RepairBatchDetail detail=repairBatchDetailMapper.selectByPrimaryKey(batchId);
        RepairVirtualNumber vn=repairVirtualNumberMapper.selectByPrimaryKey(bindReq.getVirtualId());

        RepairVirtualRelation relation=repairVirtualRelationMapper.selectByVirtualId(bindReq.getVirtualId().toString());
        if(null!=relation){
            String msg=String.format("虚拟号%s已绑定至修复号码%s，是否要进行解绑？",vn.getVirtualNo(),relation.getUnicomCustomId());
            return CommonResp.build("400",msg);
        }
        int exist=repairVirtualRelationMapper.selectByDetailId(detail.getId());
        if(exist>0){
            return CommonResp.failure("该名单已经绑定虚拟号");
        }
        //绑定
        CommonResp<AxbBindingResp> bindingResp=binding(detail.getBatchNo(), SHA256Util.getSHA256S(detail.getIdno()),bindReq.getRepairNo(),vn.getShowNo(),vn.getVirtualNo());
        if(!CommonResp.isSuccess(bindingResp)){
            return CommonResp.failure(null!=bindingResp?bindingResp.getMessage():"调用联通金服异常");
        }
        RepairVirtualRelation vr=new RepairVirtualRelation();
        vr.setBatchDetailId(detail.getId());
        vr.setVirtualId(vn.getId());
        vr.setUnicomCustomId(bindReq.getRepairNo());
        vr.setBindId(bindingResp.getData().getBindId());

        Date cur=new Date();
        String operator = ParameterThreadLocal.getName();

        vr.setBindTime(cur);
        vr.setCreatedAt(cur);
        vr.setCreatedBy(operator);
        vr.setUpdatedAt(cur);
        repairVirtualRelationMapper.insert(vr);
        return  CommonResp.success();
    }
//    private CommonResp<JSONArray> queryPhoneNum(String batchId,String idCard){
//        RepairBatchConf conf =configs.getRepairBatchConf();
//        Map<String,String> header= Maps.newHashMap();
//        String token=RepairBatchConf.getToken(conf.getTokenId());
//        header.put("Authorization",token);
//        QueryPhoneNumReq req=new QueryPhoneNumReq();
//        req.setBatchId(batchId);
//        req.setIdCard(idCard);
//        String respStr= egressgatewayFeignClient.queryPhoneNum(conf.getEgressCode(),header,req);
//        Type type = new TypeReference<CommonResp<JSONArray>>() {}.getType();
//
//        CommonResp<JSONArray> commonResp= JSONObject.parseObject(respStr,type);
//        return commonResp;
//    }

    private CommonResp<AxbBindingResp> binding(String batchId,String idCard,String unicomCustomerId,String showNo,String telX){
        RepairBatchConf conf =configs.getRepairBatchConf();
        Map<String,String> header= Maps.newHashMap();
        String token=RepairBatchConf.getToken(conf.getTokenId());
        header.put("Authorization",token);
        AxbBindingReq req=AxbBindingReq.builder()
                .batchId(batchId)
                .idCard(idCard)
                .unicomCustomerId(unicomCustomerId)
                .seatNumber(showNo)
                .showNumber(showNo)
                .telX(telX).build();

        String respStr= egressgatewayFeignClient.binding(conf.getEgressCode(),header,req);
        Type type = new TypeReference<CommonResp<AxbBindingResp>>() {}.getType();

        CommonResp<AxbBindingResp> commonResp=JSONObject.parseObject(respStr,type);
        return commonResp;
    }

    public int batchDetailUnbind(){
        RepairBatchConf conf=configs.getRepairBatchConf();
        return repairVirtualRelationMapper.deleteFromHour(conf.getRepairDetailUnbindHour());
    }

}
