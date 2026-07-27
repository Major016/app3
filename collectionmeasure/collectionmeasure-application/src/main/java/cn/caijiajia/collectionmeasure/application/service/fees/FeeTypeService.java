package cn.caijiajia.collectionmeasure.application.service.fees;

import cn.caijiajia.accountingconfig.common.entity.BussinessFee;
import cn.caijiajia.accountingconfig.common.req.bizfee.BizFeeQryReq;
import cn.caijiajia.accountingconfig.common.req.settlerule.BussinessFeeQueryReq;
import cn.caijiajia.accountingconfig.common.resp.Pagination;
import cn.caijiajia.accountingconfig.common.resp.bizfee.BizFeeResp;
import cn.caijiajia.accountingconfig.common.resp.settlerule.BussinessFeePageResp;
import cn.caijiajia.accountingconfig.feignclient.SettleRuleConfigFeignClient;
import cn.caijiajia.collectionmeasure.application.config.Configs;
import cn.caijiajia.collectionmeasure.application.converter.fees.FeeTypeInfoConverter;
import cn.caijiajia.collectionmeasure.application.utils.DateUtils;
import cn.caijiajia.collectionmeasure.domain.enums.BillingModeEnum;
import cn.caijiajia.collectionmeasure.domain.enums.FrequencyEnum;
import cn.caijiajia.collectionmeasure.domain.enums.ResponseCode;
import cn.caijiajia.collectionmeasure.dto.req.FeeTypeAddReq;
import cn.caijiajia.collectionmeasure.dto.req.FeeTypePageReq;
import cn.caijiajia.collectionmeasure.dto.req.FeeTypeUpdateReq;
import cn.caijiajia.collectionmeasure.dto.resp.*;
import cn.caijiajia.collectionmeasure.infrastructure.dao.FeePriceDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.FeeTypeInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.*;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author admin
 */
@Service
@Slf4j
public class FeeTypeService {

    @Resource
    private FeeTypeInfoDAO feeTypeInfoDAO;
    @Resource
    private FeeTypeInfoConverter feeTypeInfoConverter;
    @Resource
    private SupplierService supplierService;
    @Resource
    private SettleRuleConfigFeignClient settleRuleConfigFeignClient;
    @Resource
    private Configs configs;
    @Resource
    private FeePriceDAO priceDAO;

    /**
     * 添加费用类型
     * @param req req
     */
    public void add(FeeTypeAddReq req){
        this.checkAddFeeType(req);
        FeeTypeInfo feeTypeInfo = feeTypeInfoConverter.toFeeTypeInfo(req);
        feeTypeInfo.setCreatedBy(ParameterThreadLocal.getName());
        feeTypeInfo.setUpdatedBy(ParameterThreadLocal.getName());
        feeTypeInfoDAO.insertSelective(feeTypeInfo);
    }

    /**
     * 校验添加费用类型
     * @param req req
     */
    private void checkAddFeeType(FeeTypeAddReq req) {
        FeeTypeInfo typeInfo = queryFeeTypeByFeeCode(req.getFeeCode());
        if(!Objects.isNull(typeInfo)){
            throw new CjjClientException(ResponseCode.FEE_TYPE_ERROR.getCode(),"费用类型编号不能重复");
        }
        FeeTypeInfoExample example =new FeeTypeInfoExample();
        example.createCriteria().andSupplierCodeEqualTo(req.getSupplierCode()).andFeeNameEqualTo(req.getFeeName());
        if(feeTypeInfoDAO.countByExample(example)>0){
            throw new CjjClientException(ResponseCode.FEE_TYPE_ERROR.getCode(),"同个供应商code下面的费用类型名称不能重复");
        }
    }

    /**
     * 分页查询费用类型
     * @param req req
     * @return PageResponse<FeeTypePageResp>
     */
    public PageResponse<FeeTypePageResp> page(FeeTypePageReq req){
        Page<FeeTypePageResp> page = PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<FeeTypePageResp> res = feeTypeInfoDAO.page(req);
        return PageResponse.of(page.getTotal(), page.getPages(), res);
    }

    /**
     * 根据费用类型编号查询费用类型
     * @param feeCode feeCode
     * @return FeeTypeInfo
     */
    public FeeTypePageResp queryFeeTypeInfo(String feeCode){
        if(StringUtils.isEmpty(feeCode)){
            throw new CjjClientException(ResponseCode.FEE_TYPE_ERROR.getCode(),"费用类型编号不能为空");
        }
        FeeTypeInfo feeTypeInfo = queryFeeTypeByFeeCode(feeCode);
        FeeTypePageResp resp =new FeeTypePageResp();
        if(!Objects.isNull(feeTypeInfo)){
            resp=feeTypeInfoConverter.toFeeTypePageResp(feeTypeInfo);
            if(StringUtils.isNotBlank(resp.getBusinessItem())){
                BusinessItemsResp businessItemsResp = businessItemsByFeeCode(resp.getBusinessItem());
                if(CollectionUtils.isNotEmpty(businessItemsResp.getFees())){
                    List<BusinessItemsResp.BussinessFee> businessFees = businessItemsResp.getFees().stream().filter(item -> item.getBusinessItemCode().equals(feeTypeInfo.getBusinessItem())).collect(Collectors.toList());
                    resp.setBusinessItemName(CollectionUtils.isNotEmpty(businessFees)?businessFees.get(0).getBusinessItemName():"");
                }
            }
            FeeSupplierBasicInfo feeSupplierBasicInfo = supplierService.queryBasicInfoBySupplierCode(feeTypeInfo.getSupplierCode());
            if(!Objects.isNull(feeSupplierBasicInfo)){
                resp.setSupplierShortName(feeSupplierBasicInfo.getSupplierShortName());
            }
        }
        return resp;
    }


    /**
     * 根据费用类型编号查询费用类型
     * @param feeCode feeCode
     * @return FeeTypeInfo
     */
    public FeeTypeInfo queryFeeTypeByFeeCode(String feeCode){
        FeeTypeInfoExample example=new FeeTypeInfoExample();
        example.createCriteria().andFeeCodeEqualTo(feeCode);
        List<FeeTypeInfo> feeTypeInfos = feeTypeInfoDAO.selectByExample(example);
        if(CollectionUtils.isNotEmpty(feeTypeInfos)){
            return feeTypeInfos.get(0);
        }
        return null;
    }

    /**
     * 修改费用类型
     * @param req req
     */
    public void update(FeeTypeUpdateReq req){
        FeeTypeInfo typeInfo = queryFeeTypeByFeeCode(req.getFeeCode());
        BeanUtils.copyProperties(req,typeInfo);
        if(!typeInfo.getBillingMode().equals(BillingModeEnum.PRICE.getCode())){
            typeInfo.setPriceMode("");
            typeInfo.setValuationDimension("");
            typeInfo.setPriceOption("");
        }
        typeInfo.setUpdatedBy(ParameterThreadLocal.getName());
        typeInfo.setUpdatedAt(new Date());
        feeTypeInfoDAO.updateByPrimaryKeySelective(typeInfo);
    }

    /**
     * 根据费用类型编号查询费用类型
     * @param feeName feeCode
     * @return FeeTypeInfo
     */
    public List<FeeTypeResp> feeTypes(String feeName,String type){
        PageHelper.startPage(1,configs.getPageSize());
        FeeTypeInfoExample example=new FeeTypeInfoExample();
        FeeTypeInfoExample.Criteria criteria = example.createCriteria();
        criteria.andFeeCodeLike("%"+feeName+"%");
//        if(StringUtils.isEmpty(type)){
//            criteria.andBillingModeEqualTo(BillingModeEnum.PRICE.getCode());
//        }else{
//            criteria.andReconciliationFrequencyEqualTo(FrequencyEnum.MANUAL.getCode());
//        }
        example.setOrderByClause("updated_at desc");
        List<FeeTypeInfo> feeTypeInfos = feeTypeInfoDAO.selectByExample(example);
        if(CollectionUtils.isNotEmpty(feeTypeInfos)){
            return feeTypeInfos.stream().map(typeInfo -> FeeTypeResp.builder().feeCode(typeInfo.getFeeCode()).feeName(typeInfo.getFeeName()).build()
            ).collect(Collectors.toList());
        }
        return Lists.newArrayList();
    }

    /**
     * 根据费用类型编号查询费用类型
     * @param feeCode feeCode
     * @return FeeTypeInfo
     */
    public SupplierByFeeCodeResp querySupplierByFeeCode(String feeCode){
        FeeTypeInfo feeTypeInfo = queryFeeTypeByFeeCode(feeCode);
        if(!Objects.isNull(feeTypeInfo)){
            SupplierByFeeCodeResp res= new SupplierByFeeCodeResp();
            res.setFeeName(feeTypeInfo.getFeeName());
            res.setPriceMode(feeTypeInfo.getPriceMode());
            res.setValuationDimension(feeTypeInfo.getValuationDimension());
            res.setSupplierCode(feeTypeInfo.getSupplierCode());
            res.setBillingMode(feeTypeInfo.getBillingMode());
            FeeSupplierBasicInfo feeSupplierBasicInfo = supplierService.queryBasicInfoBySupplierCode(feeTypeInfo.getSupplierCode());
            if(!Objects.isNull(feeSupplierBasicInfo)){
                res.setSupplierShortName(feeSupplierBasicInfo.getSupplierShortName());
            }
            //查询单价信息
            res.setPrice(StringUtils.isNotBlank(getPrice(feeCode))?getPrice(feeCode):null);
            return res;
        }
        return new SupplierByFeeCodeResp();
    }

    /**
     * 根据费用类型编号查询费用类型
     * @param feeName feeName
     * @return FeeTypeInfo
     */
    public BusinessItemsResp businessItems(String feeName){

        BizFeeQryReq feeQueryReq =new BizFeeQryReq();
        feeQueryReq.setCurrentPage(1);
        feeQueryReq.setPageSize(configs.getPageSize());
        if(StringUtils.isNotBlank(feeName)){
            feeQueryReq.setFeeName(feeName);
        }
        Pagination<BizFeeResp> bussinessFeePageResp=null;
        BusinessItemsResp businessItemsResp=new BusinessItemsResp();
        try {
            bussinessFeePageResp=settleRuleConfigFeignClient.queryBussinessFeeList(feeQueryReq);
            if(Objects.nonNull(bussinessFeePageResp) && bussinessFeePageResp.getTotal()>0){
                businessItemsResp.setTotal(bussinessFeePageResp.getTotal());
                if(CollectionUtils.isNotEmpty(bussinessFeePageResp.getDataList())){
                    List<BusinessItemsResp.BussinessFee> bussinessFees=bussinessFeePageResp.getDataList().stream().map(item->
                         BusinessItemsResp.BussinessFee.builder().businessItemCode(item.getFeeCode()).businessItemName(item.getFeeName()).build()
                    ).collect(Collectors.toList());
                    businessItemsResp.setFees(bussinessFees);
                }
            }
        }catch (Exception e){
            log.error("查询费用列表异常", e);
            throw new CjjClientException(ResponseCode.FEE_TYPE_ERROR.getCode(), "查询oaplus供应商列表异常");
        }
        return businessItemsResp;
    }

    /**
     * 查询对账频率
     * @return List<ReconciliationFrequencyResp>
     */
    public List<ReconciliationFrequencyResp> reconciliationFrequency(){
        FeeTypeInfoExample example =new FeeTypeInfoExample();
        example.createCriteria().andReconciliationFrequencyEqualTo(FrequencyEnum.MANUAL.getCode());
        List<ReconciliationFrequencyResp> res =new ArrayList<>();
        List<FeeTypeInfo> feeTypeInfos = feeTypeInfoDAO.selectByExample(example);
        if(CollectionUtils.isNotEmpty(feeTypeInfos)){
             res=feeTypeInfos.stream().map(info->
                ReconciliationFrequencyResp.builder().feeCode(info.getFeeCode()).feeName(info.getFeeName()).supplierCode(info.getSupplierCode()).build()).collect(Collectors.toList());
            res.forEach(reconciliationFrequencyResp -> {
                reconciliationFrequencyResp.setSupplierShortName(supplierService.queryBasicInfoBySupplierCode(reconciliationFrequencyResp.getSupplierCode()).getSupplierShortName());
            });
        }
        return res;
    }

    /**
     * 根据费用类型编号查询费用类型
     * @param feeCode feeCode
     * @return FeeTypeInfo
     */
    public BusinessItemsResp businessItemsByFeeCode(String feeCode){
        BizFeeQryReq feeQueryReq =new BizFeeQryReq();
        if(StringUtils.isNotBlank(feeCode)){
            feeQueryReq.setFeeCode(feeCode);
        }
        feeQueryReq.setCurrentPage(1);
        feeQueryReq.setPageSize(configs.getPageSize());
        Pagination<BizFeeResp> bussinessFeePageResp=null;
        BusinessItemsResp businessItemsResp=new BusinessItemsResp();
        try {
            bussinessFeePageResp=settleRuleConfigFeignClient.queryBussinessFeeList(feeQueryReq);
            if(Objects.nonNull(bussinessFeePageResp)){
                businessItemsResp.setTotal(bussinessFeePageResp.getTotal());
                if(CollectionUtils.isNotEmpty(bussinessFeePageResp.getDataList())){
                    List<BusinessItemsResp.BussinessFee> bussinessFees=bussinessFeePageResp.getDataList().stream().map(item->
                         BusinessItemsResp.BussinessFee.builder().businessItemCode(item.getFeeCode()).businessItemName(item.getFeeName()).build()).collect(Collectors.toList());
                    businessItemsResp.setFees(bussinessFees);
                }
            }
        }catch (Exception e){
            log.error("查询费用列表异常", e);
            throw new CjjClientException(ResponseCode.FEE_TYPE_ERROR.getCode(), "查询oaplus供应商列表异常");
        }
        return businessItemsResp;
    }

    /**
     * 根据费用类型编号查询单价
     * @param feeCode feeCode
     * @return String
     */
    public String getPrice(String feeCode){
        FeePriceInfoExample example =new FeePriceInfoExample();
        String date = DateUtils.convert2Str(new Date());
        Date nowDate = DateUtils.getExecuteDate(date);
        example.createCriteria().andFeeCodeEqualTo(feeCode).andEffectiveTimeLessThanOrEqualTo(nowDate).andInvainTimeGreaterThanOrEqualTo(nowDate);
        List<FeePriceInfo> feePriceInfos = priceDAO.selectByExample(example);
        if(CollectionUtils.isNotEmpty(feePriceInfos)){
            return feePriceInfos.get(0).getPrice();
        }
        return null;
    }

    /**
     * 根据业务项编码获取业务项名称
     * @param businessItemCode 业务项编码
     * @return 业务项名称
     */
    public String getBusinessItemNameByBusinessItemCode(String businessItemCode){
        String businessItemName = null;
        if(StringUtils.isEmpty(businessItemCode)){
            return businessItemName;
        }
        BussinessFee bussinessFee = settleRuleConfigFeignClient.getBussinessFee(businessItemCode);
        if(bussinessFee != null){
            businessItemName = bussinessFee.getFeeName();
        }
        return businessItemName;
    }

    /**
     * 根据费用编码获取费用名称
     * @param codes 费用编码列表
     * @return List<String>
     */
    public List<String> getFeeNameByCode(List<String> codes){
        FeeTypeInfoExample example =new FeeTypeInfoExample();
        example.createCriteria().andFeeCodeIn(codes);
        List<FeeTypeInfo> feeTypeInfos = feeTypeInfoDAO.selectByExample(example);
        return feeTypeInfos.stream().map(FeeTypeInfo::getFeeName).collect(Collectors.toList());
    }
}
