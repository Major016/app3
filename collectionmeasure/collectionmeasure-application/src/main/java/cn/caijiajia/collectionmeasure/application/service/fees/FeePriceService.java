package cn.caijiajia.collectionmeasure.application.service.fees;

import cn.caijiajia.collectionmeasure.application.config.Configs;
import cn.caijiajia.collectionmeasure.application.converter.fees.FeePriceConverter;
import cn.caijiajia.collectionmeasure.application.listener.FeePriceUploadListener;
import cn.caijiajia.collectionmeasure.application.listener.model.FeePriceUploadModel;
import cn.caijiajia.collectionmeasure.application.utils.DateUtils;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.BillingModeEnum;
import cn.caijiajia.collectionmeasure.domain.enums.FeePriceStatus;
import cn.caijiajia.collectionmeasure.domain.enums.ResponseCode;
import cn.caijiajia.collectionmeasure.domain.enums.SupplierTypeEnum;
import cn.caijiajia.collectionmeasure.dto.req.FeePriceAddReq;
import cn.caijiajia.collectionmeasure.dto.req.FeePricePageReq;
import cn.caijiajia.collectionmeasure.dto.req.FeePriceUpdateReq;
import cn.caijiajia.collectionmeasure.dto.resp.FeePricePageResp;
import cn.caijiajia.collectionmeasure.dto.resp.PageResponse;
import cn.caijiajia.collectionmeasure.dto.vo.FeePriceVo;
import cn.caijiajia.collectionmeasure.infrastructure.dao.FeePriceDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.FeeTypeInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeePriceInfo;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeePriceInfoExample;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeTypeInfoExample;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.excel.EasyExcel;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author admin
 */
@Service
@Slf4j
public class FeePriceService {

    @Resource
    private FeePriceDAO feePriceDAO;
    @Resource
    private FeePriceConverter feePriceConverter;
    @Resource
    private Configs configs;
    @Resource
    private FeePriceService feePriceService;
    @Resource
    private FeeTypeInfoDAO feeTypeInfoDAO;

    /**
     * 新增
     * @param feePriceAddReq feePriceAddReq
     */
    public void add(FeePriceAddReq feePriceAddReq) {
        checkFeeFeePrice(feePriceAddReq);
        String status = setStatus(feePriceAddReq.getEffectiveTime(), feePriceAddReq.getInvainTime());
        if(StringUtils.isEmpty(status)){
            throw new CjjClientException(ResponseCode.FEE_PRICE_ERROR.getCode(),"状态计算为空请检查生效失效时间！");
        }
        String date = DateUtils.convert2Str(new Date());
        Date nowDate = DateUtils.getExecuteDate(date);
        FeePriceInfoExample example =new FeePriceInfoExample();
        example.createCriteria().andFeeCodeEqualTo(feePriceAddReq.getFeeCode()).andEffectiveTimeLessThanOrEqualTo(nowDate)
                .andInvainTimeGreaterThanOrEqualTo(nowDate);
        int feePriceInfos = feePriceDAO.countByExample(example);
        if(feePriceInfos>0 && status.equals(FeePriceStatus.EFFECTIVE.getCode())){
             throw new CjjClientException(ResponseCode.FEE_PRICE_ERROR.getCode(), "当前费用类型已经有一条“生效中”的单价");
        }
        FeePriceInfo feePriceInfo = feePriceConverter.toFeePriceInfo(feePriceAddReq);
        feePriceInfo.setCreatedBy(ParameterThreadLocal.getName());
        feePriceInfo.setUpdatedBy(ParameterThreadLocal.getName());
        feePriceDAO.insertSelective(feePriceInfo);
    }

    /**
     * 状态计算
     * @param effectiveTime effectiveTime
     * @param invainTime invainTime
     * @return String
     */
    public String setStatus(Date effectiveTime,Date invainTime){
        String date = DateUtils.convert2Str(new Date());
        Date nowDate = DateUtils.getExecuteDate(date);
        if(effectiveTime.getTime()>nowDate.getTime() && invainTime.getTime()>= effectiveTime.getTime()){
            return FeePriceStatus.STAY.getCode();
        }
        if(nowDate.getTime()>=effectiveTime.getTime() && nowDate.getTime()<= invainTime.getTime()){
            return FeePriceStatus.EFFECTIVE.getCode();
        }
        if(nowDate.getTime()>invainTime.getTime()){
            return FeePriceStatus.FAILURE.getCode();
        }
        return "";
    }

    /**
     * 校验
     * @param feePriceAddReq feePriceAddReq
     */
    public void checkFeeFeePrice(FeePriceAddReq feePriceAddReq){
        String price = feePriceAddReq.getPrice();
        if (price.contains(Constants.POINT)) {
            String amountSub = price.substring(price.indexOf(Constants.POINT) + 1);
            if(amountSub.length() > 3){
            throw new CjjClientException(ResponseCode.AMOUNT_IS_NOT_EXISTS.getCode(), "单价不能大于三位小数");
          }
       }
       FeePriceInfoExample example =new FeePriceInfoExample();
       example.createCriteria().andFeeCodeEqualTo(feePriceAddReq.getFeeCode());
       example.setOrderByClause("updated_at desc");
       List<FeePriceInfo> feePriceInfos = feePriceDAO.selectByExample(example);
       if(CollectionUtils.isNotEmpty(feePriceInfos)){
           for (FeePriceInfo feePriceInfo : feePriceInfos) {
               if(!(feePriceAddReq.getInvainTime().getTime() < feePriceInfo.getEffectiveTime().getTime() || feePriceAddReq.getEffectiveTime().getTime() > feePriceInfo.getInvainTime().getTime())){
                   throw new CjjClientException(ResponseCode.FEE_PRICE_ERROR.getCode(), "已经存在的单价生效时间不能存在交集");
               }
           }
       }
       String date = DateUtils.convert2Str(new Date());
       Date nowDate = DateUtils.getExecuteDate(date);
       if(feePriceAddReq.getEffectiveTime().getTime()> feePriceAddReq.getInvainTime().getTime()){
           throw new CjjClientException(ResponseCode.FEE_PRICE_ERROR.getCode(), "失效日必须大于等于生效日");
       }
       if(nowDate.getTime()>feePriceAddReq.getInvainTime().getTime()){
           throw new CjjClientException(ResponseCode.FEE_PRICE_ERROR.getCode(), "失效日必须大于等于当前日期");
       }
    }

    /**
     * 分页
     * @param req req
     * @return PageResponse
     */
    public PageResponse<FeePricePageResp> page(FeePricePageReq req){
        Page<FeePricePageResp> page = PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<FeePricePageResp> res = feePriceDAO.page(req);
        res.forEach(resp->{
            resp.setStatus(setStatus(resp.getEffectiveTime(),resp.getInvainTime()));
            resp.setSupplierTypeName(SupplierTypeEnum.getDesc(resp.getSupplierType()).getDesc());
        });
        return PageResponse.of(page.getTotal(), page.getPages(), res);
    }

    /**
     * 更新
     * @param req req
     */
    public void update(FeePriceUpdateReq req){
        this.checkUpdateFeeFeePrice(req);
        FeePriceInfoExample example =new FeePriceInfoExample();
        example.createCriteria().andIdEqualTo(req.getId());
        List<FeePriceInfo> priceInfos = feePriceDAO.selectByExample(example);
        FeePriceInfo feePriceInfo = priceInfos.get(0);
        String status = null;
        if(!feePriceInfo.getEffectiveTime().equals(req.getEffectiveTime()) || !feePriceInfo.getInvainTime().equals(req.getInvainTime())){
            status = setStatus(req.getEffectiveTime(), req.getInvainTime());
            if(StringUtils.isEmpty(status)){
                throw new CjjClientException(ResponseCode.FEE_PRICE_ERROR.getCode(),"状态计算为空请检查生效失效时间！");
            }
            example.clear();
            //生效中的去校验
            if(status.equals(FeePriceStatus.EFFECTIVE.getCode())){
                String date = DateUtils.convert2Str(new Date());
                Date nowDate = DateUtils.getExecuteDate(date);
                example.createCriteria().andIdNotEqualTo(req.getId()).andFeeCodeEqualTo(req.getFeeCode()).andEffectiveTimeLessThanOrEqualTo(nowDate).andInvainTimeGreaterThanOrEqualTo(nowDate);
                int feePriceInfos = feePriceDAO.countByExample(example);
                if(feePriceInfos>0){
                    throw new CjjClientException(ResponseCode.FEE_PRICE_ERROR.getCode(), "当前费用类型已经有一条“生效中”的单价");
                }
            }
        }
        BeanUtils.copyProperties(req,feePriceInfo);
        feePriceInfo.setUpdatedBy(ParameterThreadLocal.getName());
        feePriceInfo.setUpdatedAt(new Date());
        feePriceDAO.updateByPrimaryKeySelective(feePriceInfo);
    }

    /**
     * 单价数据更新校验
     * @param req req
     */
    private void checkUpdateFeeFeePrice(FeePriceUpdateReq req){
        if (req.getPrice().contains(Constants.POINT)) {
            String amountSub = req.getPrice().substring(req.getPrice().indexOf(Constants.POINT) + 1);
            if(amountSub.length() > 3){
                throw new CjjClientException(ResponseCode.AMOUNT_IS_NOT_EXISTS.getCode(), "单价不能大于三位小数");
            }
        }
        FeePriceInfoExample example =new FeePriceInfoExample();
        example.createCriteria().andIdNotEqualTo(req.getId()).andFeeCodeEqualTo(req.getFeeCode());
        List<FeePriceInfo> feePriceInfos = feePriceDAO.selectByExample(example);
        if(CollectionUtils.isNotEmpty(feePriceInfos)){
            for (FeePriceInfo feePriceInfo : feePriceInfos) {
                if(!(req.getInvainTime().getTime() < feePriceInfo.getEffectiveTime().getTime() || req.getEffectiveTime().getTime() > feePriceInfo.getInvainTime().getTime())){
                    throw new CjjClientException(ResponseCode.FEE_PRICE_ERROR.getCode(), "已经存在的单价生效时间不能存在交集");
                }
            }
        }
        String date = DateUtils.convert2Str(new Date());
        Date nowDate = DateUtils.getExecuteDate(date);
        if(req.getEffectiveTime().getTime()> req.getInvainTime().getTime()){
            throw new CjjClientException(ResponseCode.FEE_PRICE_ERROR.getCode(), "失效日必须大于等于生效日");
        }
    }

    /**
     * 导入
     * @param file file
     * @throws IOException io
     */
    public void importPrice(MultipartFile file) throws IOException {
        if (Objects.nonNull(file)) {
            EasyExcel.read(file.getInputStream(), FeePriceUploadModel.class,
                    new FeePriceUploadListener(feePriceService, configs.getFeePriceImportMaxCount())).sheet().doRead();
        }else {
            throw new CjjClientException(ResponseCode.UPLOAD_FILE_IS_NULL.getCode(), ResponseCode.UPLOAD_FILE_IS_NULL.getMsg());
        }
    }

    /**
     * 校验导入数据
     * @param feePriceUploadModel feePriceUploadModel
     * @return FeePriceVo
     */
    public FeePriceVo checkImportPrice(FeePriceUploadModel feePriceUploadModel){
        if (Objects.isNull(feePriceUploadModel.getFeeCode())) {
            //费用类型code
            throw new CjjClientException(ResponseCode.FEE_PRICE_UPLOAD_MODEL_FEE_CODE_IS_NULL.getCode(),
                    String.format(ResponseCode.FEE_PRICE_UPLOAD_MODEL_FEE_CODE_IS_NULL.getMsg()));
        }
        if (Objects.isNull(feePriceUploadModel.getPrice())) {
            //单价
            throw new CjjClientException(ResponseCode.FEE_PRICE_UPLOAD_MODEL_PRICE_IS_NULL.getCode(),
                    ResponseCode.FEE_PRICE_UPLOAD_MODEL_PRICE_IS_NULL.getMsg());
        }
        if (Objects.isNull(feePriceUploadModel.getEffectiveTime())) {
            //生效日
            throw new CjjClientException(ResponseCode.FEE_PRICE_UPLOAD_MODEL_EFFECTIVETIME_IS_NULL.getCode(),
                    ResponseCode.FEE_PRICE_UPLOAD_MODEL_EFFECTIVETIME_IS_NULL.getMsg());
        }else{
            try {
                stringToDate(feePriceUploadModel.getEffectiveTime());
            }catch (Exception e){
                throw new CjjClientException(ResponseCode.FEE_PRICE_UPLOAD_MODEL_EFFECTIVETIME_IS_NULL.getCode(),
                        "【生效日】字段格式不正确，请确认！");
            }
        }
        if (Objects.isNull(feePriceUploadModel.getInvainTime())) {
            //失效日
            throw new CjjClientException(ResponseCode.FEE_PRICE_UPLOAD_MODEL_INVAINTIME_IS_NULL.getCode(),
                    ResponseCode.FEE_PRICE_UPLOAD_MODEL_INVAINTIME_IS_NULL.getMsg());
        }else{
            try {
                stringToDate(feePriceUploadModel.getInvainTime());
            }catch (Exception e){
                throw new CjjClientException(ResponseCode.FEE_PRICE_UPLOAD_MODEL_INVAINTIME_IS_NULL.getCode(),
                        "【失效日】字段格式不正确，请确认！");
            }
        }
        if(feePriceUploadModel.getPrice().contains(Constants.POINT)) {
            String amountSub = feePriceUploadModel.getPrice().substring(feePriceUploadModel.getPrice().indexOf(Constants.POINT) + 1);
            if(amountSub.length() > 3){
                throw new CjjClientException(ResponseCode.AMOUNT_IS_NOT_EXISTS.getCode(), "【单价】字段格式不正确，请确认！");
            }
        }else {
            if(!StringUtils.isNumeric(feePriceUploadModel.getPrice())){
                throw new CjjClientException(ResponseCode.AMOUNT_IS_NOT_EXISTS.getCode(), "【单价】字段格式不正确，请确认！");
            }
        }
        if(stringToDate(feePriceUploadModel.getEffectiveTime()).getTime()> stringToDate(feePriceUploadModel.getInvainTime()).getTime()){
            throw new CjjClientException(ResponseCode.FEE_PRICE_ERROR.getCode(), "生失效日设置有误，请确认！");
        }
        FeePriceVo feePriceVo = new FeePriceVo();
        feePriceVo.setFeeCode(feePriceUploadModel.getFeeCode());
        feePriceVo.setPrice(feePriceUploadModel.getPrice());
        feePriceVo.setCreatedBy(Constants.SYSTEM);
        feePriceVo.setUpdatedBy(Constants.SYSTEM);
        feePriceVo.setEffectiveTime(stringToDate(feePriceUploadModel.getEffectiveTime()));
        feePriceVo.setInvainTime(stringToDate(feePriceUploadModel.getInvainTime()));
        feePriceVo.setRowId(feePriceUploadModel.getRowId());
        FeeTypeInfoExample example =new FeeTypeInfoExample();
        example.createCriteria().andFeeCodeEqualTo(feePriceUploadModel.getFeeCode()).andBillingModeEqualTo(BillingModeEnum.PRICE.getCode());
        int countByExample = feeTypeInfoDAO.countByExample(example);
        if(countByExample<1){
            //费用类型code
            throw new CjjClientException(ResponseCode.FEE_PRICE_UPLOAD_MODEL_FEE_CODE_IS_NOT_NULL.getCode(),String.format(ResponseCode.FEE_PRICE_UPLOAD_MODEL_FEE_CODE_IS_NOT_NULL.getMsg(),feePriceUploadModel.getFeeCode()));
        }
        return feePriceVo;
    }

    /**
     * 批量导入
     * @param cachedDataList cachedDataList
     */
    public void batchImportPrice(List<FeePriceVo> cachedDataList){
        //根据费用类型分组处理
        Map<String, List<FeePriceVo>> listMap = cachedDataList.stream().collect(Collectors.groupingBy(FeePriceVo::getFeeCode,Collectors.toList()));
        for (Map.Entry<String, List<FeePriceVo>> stringListEntry : listMap.entrySet()) {
            //相同费用类型编号下的有效区间不可重叠
            List<FeePriceVo> feePriceInfos = stringListEntry.getValue();
            //先进行排序
            this.feePriceInfosSort(feePriceInfos);
            // 遍历时间段列表，判断相邻时间段是否有交叉
            Date prevEndTime = null;
            Date prevStartTime = null;
            for (FeePriceVo tr : feePriceInfos) {
                if (prevStartTime!=null && prevEndTime!=null) {
                    if(!(tr.getInvainTime().getTime() < prevStartTime.getTime()|| tr.getEffectiveTime().getTime() > prevEndTime.getTime())){
                        throw new CjjClientException(ResponseCode.FEE_PRICE_UPLOAD_MODEL_FEE_CODE_IS_NOT_EXIST.getCode(),String.format(ResponseCode.FEE_PRICE_UPLOAD_MODEL_FEE_CODE_IS_NOT_EXIST.getMsg(),tr.getRowId(),tr.getFeeCode()));
                    }
                }
                prevEndTime = tr.getInvainTime();
                prevStartTime=tr.getEffectiveTime();
            }
            //判断数据库有无交集
            FeePriceInfoExample example =new FeePriceInfoExample();
            example.createCriteria().andFeeCodeEqualTo(stringListEntry.getKey());
            example.setOrderByClause("updated_at desc");
            List<FeePriceInfo> feePriceInfoList = feePriceDAO.selectByExample(example);
            if(CollectionUtils.isNotEmpty(feePriceInfoList)){
                for (FeePriceVo priceInfo : feePriceInfos) {
                    for (FeePriceInfo feePriceInfo : feePriceInfoList) {
                        if (!(priceInfo.getInvainTime().getTime() < feePriceInfo.getEffectiveTime().getTime() || priceInfo.getEffectiveTime().getTime() > feePriceInfo.getInvainTime().getTime())) {
                            throw new CjjClientException(ResponseCode.FEE_PRICE_UPLOAD_MODEL_FEE_CODE_IS_NOT_EXIST.getCode(),String.format(ResponseCode.FEE_PRICE_UPLOAD_MODEL_FEE_CODE_IS_NOT_EXIST.getMsg(),priceInfo.getRowId(),priceInfo.getFeeCode()));
                        }
                    }
                }
            }
            if(CollectionUtils.isNotEmpty(feePriceInfos)){
                List<FeePriceInfo> priceInfoList = feePriceConverter.toFeePriceInfoList(feePriceInfos);
                feePriceDAO.batchInsert(priceInfoList);
            }
        }
    }

    /**
     * 价格区间排序
     * @param feePriceInfos feePriceInfos
     */
    public void feePriceInfosSort(List<FeePriceVo> feePriceInfos){
        feePriceInfos.sort(new Comparator<FeePriceVo>() {
            @Override
            public int compare(FeePriceVo o1, FeePriceVo o2) {
                if(o1.getEffectiveTime().getTime()<o2.getEffectiveTime().getTime()){
                    return -1;
                }else if(o1.getEffectiveTime().getTime()==o2.getEffectiveTime().getTime()){
                    if(o1.getInvainTime().getTime()<o2.getInvainTime().getTime()){
                        return -1;
                    }else{
                        return 1;
                    }
                }
                return 0;
            }
        });
    }

    /**
     * 字符串转日期
     * @param dateStr dateStr
     * @return Date
     */
    public Date stringToDate(String dateStr){
        if(dateStr.contains(Constants.SEPARATOR)){
            String dateReplace = dateStr.replaceAll(Constants.SEPARATOR, Constants.LINE);
            return DateUtils.getExecuteDate(dateReplace);
        }
        return DateUtils.getExecuteDate(dateStr);
    }
}
