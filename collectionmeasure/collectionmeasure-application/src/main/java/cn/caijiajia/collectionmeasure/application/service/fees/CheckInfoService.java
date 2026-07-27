package cn.caijiajia.collectionmeasure.application.service.fees;

import cn.caijiajia.collectionmeasure.application.config.Configs;
import cn.caijiajia.collectionmeasure.application.converter.fees.CheckInfoConverter;
import cn.caijiajia.collectionmeasure.application.converter.fees.FeeCheckInfoConverter;
import cn.caijiajia.collectionmeasure.application.job.fees.FeeCheckInfoCommonService;
import cn.caijiajia.collectionmeasure.application.utils.BatchNoUtil;
import cn.caijiajia.collectionmeasure.application.utils.BigDecimalUtil;
import cn.caijiajia.collectionmeasure.application.utils.DateUtils;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.*;
import cn.caijiajia.collectionmeasure.domain.fee.FeeAmountBO;
import cn.caijiajia.collectionmeasure.dto.req.CheckInfoAddOrUpdateReq;
import cn.caijiajia.collectionmeasure.dto.req.CheckInfoCursorReq;
import cn.caijiajia.collectionmeasure.dto.req.CheckInfoPageReq;
import cn.caijiajia.collectionmeasure.dto.req.CheckInfoSumReq;
import cn.caijiajia.collectionmeasure.dto.resp.CheckInfoPageResp;
import cn.caijiajia.collectionmeasure.dto.resp.CheckInfoSumResp;
import cn.caijiajia.collectionmeasure.dto.resp.FeeTypePageResp;
import cn.caijiajia.collectionmeasure.dto.resp.PageResponse;
import cn.caijiajia.collectionmeasure.dto.vo.CheckInfoSumVo;
import cn.caijiajia.collectionmeasure.infrastructure.dao.CheckInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.FeeTypeInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.FeeCheckInfoMiddleDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeCheckInfo;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeCheckInfoExample;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeCheckInfoMiddle;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeTypeInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.ibatis.cursor.Cursor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.RoundingMode;
import java.util.*;
import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * @author admin
 */
@Service
@Slf4j
public class CheckInfoService {
    @Resource
    private FeeCheckInfoCommonService commonService;
    @Resource
    private CheckInfoDAO checkInfoDAO;
    @Resource
    private FeeTypeInfoDAO feeTypeInfoDAO;
    @Resource
    private FeeCheckInfoMiddleDAO checkInfoMiddleDAO;
    @Resource
    private CheckInfoConverter checkInfoConverter;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private Configs configs;
    @Resource
    private FeeCheckInfoConverter feeCheckInfoConverter;

    /**
     * 新增账单
     * @param req CheckInfoAddOrUpdateReq
     */
    public void add(CheckInfoAddOrUpdateReq req){
       distributedLock.lock(RedisLockKey.FEE_CHECK_INFO_ADD_LOCK.getCode()+req.getFeeCode());
       try {
           checkAmount(req);
           FeeCheckInfo checkInfo = checkInfoConverter.addToFeeCheckInfo(req);
           checkInfo.setCheckCode(BatchNoUtil.getCheckCode());
           checkInfo.setBatchNo(this.checkBatchNo());
           checkInfo.setStatus(Constants.ONE);
           checkInfo.setCreatedBy(ParameterThreadLocal.getName());
           checkInfo.setUpdatedBy(ParameterThreadLocal.getName());
           checkInfo.setCheckUpdatedTime(new Date());
           checkInfoDAO.insertSelective(checkInfo);
       }catch (Exception e){
           log.warn("新增账单异常",e);
           throw new CjjClientException(ResponseCode.FEE_CHECK_INFO_ERROR.getCode(), "新增账单异常");
       }finally {
           distributedLock.unlock(RedisLockKey.FEE_CHECK_INFO_ADD_LOCK.getCode()+req.getFeeCode());
       }
    }

    /**
     *  新增账单校验
     * @param req CheckInfoAddOrUpdateReq
     */
    private void checkAmount(CheckInfoAddOrUpdateReq req){
        String price = req.getPrice();
        if(StringUtils.isNotEmpty(price) && price.contains(Constants.POINT)) {
            String amountSub = price.substring(price.indexOf(Constants.POINT) + 1);
            if(amountSub.length() > 3){
                throw new CjjClientException(ResponseCode.AMOUNT_IS_NOT_EXISTS.getCode(), "单价不能大于三位小数");
            }
        }
        String checkAmount = req.getCheckAmount();
        if(checkAmount.contains(Constants.POINT)){
            String amountSub = checkAmount.substring(checkAmount.indexOf(Constants.POINT) + 1);
            if(amountSub.length() > 2){
                throw new CjjClientException(ResponseCode.AMOUNT_IS_NOT_EXISTS.getCode(), "单价不能大于两位小数");
            }
        }
    }

    /**
     *  分页查询账单
     * @param req CheckInfoPageReq
     * @return PageResponse<CheckInfoPageResp>
     */
    public PageResponse<CheckInfoPageResp> page(CheckInfoPageReq req){
        //因为查询的时候过慢，此查询改为单表查询，副表的条件提取出来
        if(!StringUtil.isAllEmpty(req.getSupplierCode(), req.getSupplierShortName(), req.getFeeName(), req.getSupplierType())){
            List<String> feeCodes = feeTypeInfoDAO.selectFeedCodesByParam(req.getFeeName(), req.getSupplierCode(), req.getSupplierShortName(),req.getSupplierType());
            //如果副表查不出数据，则返回空
            if(CollectionUtils.isEmpty(feeCodes)){
                CheckInfoSumResp sumResp = CheckInfoSumResp.builder()
                        .checkAmountSum(Constants.LINE)
                        .chargingAmountSum(Constants.LINE)
                        .chargingNumSum(Constants.LINE)
                        .build();
                return PageResponse.of(0L, 0, null, sumResp);
            }
            req.setFeeCodes(feeCodes);
        }
        CompletableFuture<CheckInfoSumResp> future = CompletableFuture.supplyAsync(() -> sum(req));
        Page<CheckInfoPageResp> page = PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<CheckInfoPageResp> res = checkInfoDAO.page(req);
        PageResponse<CheckInfoPageResp> response = PageResponse.of(page.getTotal(), page.getPages(), res, future.join());
        //根据返回结果再换取副表相关数据
        fillingSideTableData(res);
        return response;
    }

    /**
     * 填充副表相关数据
     * @param res List<CheckInfoPageResp>
     */
    private void fillingSideTableData(List<CheckInfoPageResp> res) {
        if(!CollectionUtils.isEmpty(res)){
            HashSet<String> set = new HashSet<>();
            res.forEach(data ->{
                set.add(data.getFeeCode());
            });
            Map<String, FeeTypePageResp> types = feeTypeInfoDAO.selectFeeTypeInfosByFeeCode(new ArrayList<>(set));
            res.forEach(data -> {
                FeeTypePageResp feeTypePageResp = types.get(data.getFeeCode());
                if(feeTypePageResp != null){
                    data.setBillingMode(feeTypePageResp.getBillingMode());
                    data.setFeeName(feeTypePageResp.getFeeName());
                    data.setSupplierCode(feeTypePageResp.getSupplierCode());
                    data.setSupplierShortName(feeTypePageResp.getSupplierShortName());
                    data.setSupplierType(feeTypePageResp.getSupplierType());
                    data.setSupplierTypeName(SupplierTypeEnum.getDesc(data.getSupplierType()).getDesc());
                }
            });
        }
    }

    /**
     * 获取批次号
     * @return String
     */
    public String checkBatchNo(){
        String batchNo = checkInfoDAO.selectBatchNoByLast();
        String today = DateUtils.convert2Str(new Date(), DateUtils.YMD);
        if(StringUtils.isNotEmpty(batchNo)){
            String substring = batchNo.substring(batchNo.length() - 3);
            int newNo = Integer.parseInt(substring)+1;
            return String.format(today+"%03d", newNo);
        }
        return today+"001";
    }

    /**
     * 批量更新账单
     * @param req CheckInfoCursorReq
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void batchUpdateCheckInfo(CheckInfoCursorReq req){
        //游标处理
        try (Cursor<FeeCheckInfo> cursorCheckInfo = checkInfoDAO.selectCheckInfoCursor(req)){
            List<FeeCheckInfo> batchUpdateList = new ArrayList<>();
            for (FeeCheckInfo feeCheckInfo : cursorCheckInfo) {
                feeCheckInfo.setCheckUpdatedTime(new Date());
                feeCheckInfo.setUpdatedAt(new Date());
                batchUpdateList.add(feeCheckInfo);
                if (CollectionUtils.isNotEmpty(batchUpdateList) && batchUpdateList.size() == configs.getCursorSize()) {
                    checkInfoDAO.batchUpdateSelective(batchUpdateList);
                    batchUpdateList.clear();
                }
            }
            checkInfoDAO.batchUpdateSelective(batchUpdateList);
         }catch (Exception e) {
            log.error("更新账单信息异常", e);
        }
    }

    /**
     * 批量更新账单
     * @param req CheckInfoCursorReq
     * @param statementAccountCode 账单号
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void batchUpdateCheckInfoByAdd(CheckInfoCursorReq req,String statementAccountCode){
        //游标处理
        try(Cursor<FeeCheckInfo>  cursorCheckInfo=checkInfoDAO.selectCheckInfoCursor(req)){
            List<FeeCheckInfo> batchUpdateList =new ArrayList<>();
            for (FeeCheckInfo feeCheckInfo:cursorCheckInfo){
                feeCheckInfo.setStatus(Constants.TWO);
                feeCheckInfo.setStatementAccountCode(statementAccountCode);
                feeCheckInfo.setUpdatedAt(new Date());
                batchUpdateList.add(feeCheckInfo);
                if(CollectionUtils.isNotEmpty(batchUpdateList)&& batchUpdateList.size()==configs.getCursorSize()){
                    checkInfoDAO.batchUpdateSelective(batchUpdateList);
                    batchUpdateList.clear();
                }
            }
            checkInfoDAO.batchUpdateSelective(batchUpdateList);
        }catch (Exception e){
            log.warn("更新账单信息异常",e);
        }
    }

    /**
     * 批量更新账单
     * @param feeCheckInfos 账单中间表数据
     * @param statementAccountCode 账单号
     */
    public void batchUpdateCheckInfoByStatementAccount(List<FeeCheckInfo> feeCheckInfos, String statementAccountCode){
        //游标处理
        List<FeeCheckInfo> batchUpdateList =new ArrayList<>();
        for (FeeCheckInfo feeCheckInfo:feeCheckInfos){
            feeCheckInfo.setStatus(Constants.TWO);
            feeCheckInfo.setStatementAccountCode(statementAccountCode);
            feeCheckInfo.setUpdatedAt(new Date());
            batchUpdateList.add(feeCheckInfo);
            if(CollectionUtils.isNotEmpty(batchUpdateList)&& batchUpdateList.size()==configs.getCursorSize()){
                checkInfoDAO.batchUpdateSelective(batchUpdateList);
                batchUpdateList.clear();
            }
        }
        checkInfoDAO.batchUpdateSelective(batchUpdateList);
    }

    /**
     * 批量写入账单中间数据，账单
     *
     * @param feeCheckInfoMiddleList 账单中间表数据
     * @param feeCheckInfoList       账单表数据
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchSaveCheckInfo(List<FeeCheckInfoMiddle> feeCheckInfoMiddleList, List<FeeCheckInfo> feeCheckInfoList) {
        // 批量更新账单中间表
        int row = checkInfoMiddleDAO.batchUpdate(feeCheckInfoMiddleList);
        log.debug("update middle suc,size:{},row:{}", feeCheckInfoMiddleList.size(), row);
        // 批量插入账单表
        if (CollectionUtils.isEmpty(feeCheckInfoList)) {
            log.debug("no need insert fee check info");
            return;
        }
        List<String> bizIdList = feeCheckInfoList.stream().map(FeeCheckInfo::getBizId).collect(Collectors.toList());
        List<FeeCheckInfo> feeCheckInfoDbList = checkInfoDAO.selectSimpleByBizId(bizIdList);
        // 按照bizId分组
        Map<String, Set<String>> bizIdAndBizSceneSetMap = feeCheckInfoDbList.stream()
                .collect(Collectors.groupingBy(FeeCheckInfo::getBizId, Collectors.mapping(FeeCheckInfo::getBizScene, Collectors.toSet())));
        // 移除已经存在的数据
        feeCheckInfoList.removeIf(feeCheckInfo -> {
            String bizId = feeCheckInfo.getBizId();
            String bizScene = feeCheckInfo.getBizScene();
            Set<String> bizSceneSet = bizIdAndBizSceneSetMap.get(bizId);
            return bizSceneSet != null && bizSceneSet.contains(bizScene);
        });
        if (CollectionUtils.isEmpty(feeCheckInfoList)) {
            log.debug("no need insert fee check info after filter");
            return;
        }
        // 批量插入账单表
        row = checkInfoDAO.batchInsertSelective(feeCheckInfoList);
        log.debug("insert fee check info suc,size:{},row:{}", feeCheckInfoList.size(), row);
    }

    /**
     * 组装账单
     *
     * @param feeCheckInfoMiddle 账单中间表
     * @param feeAmountBO        费用金额
     * @param batchNo            批次号
     * @return FeeCheckInfo
     */
    public FeeCheckInfo buildCheckInfo(FeeCheckInfoMiddle feeCheckInfoMiddle, FeeAmountBO feeAmountBO, String batchNo) {
        // 组装
        FeeCheckInfo feeCheckInfo = checkInfoConverter.toCheckInfo(feeCheckInfoMiddle);
        feeCheckInfo.setBatchNo(batchNo);
        feeCheckInfo.setCheckUpdatedTime(new Date());
        feeCheckInfo.setStatus(StatementAccountStatus.INIT.getCode());
        feeCheckInfo.setCheckAmount(BigDecimalUtil.format(feeAmountBO.getAmount()));
        feeCheckInfo.setPrice(BigDecimalUtil.format(feeAmountBO.getPriceUnit()));
        feeCheckInfo.setCheckCode(BatchNoUtil.getCheckCode());
        feeCheckInfo.setCreatedBy(Constants.SYSTEM);
        feeCheckInfo.setUpdatedBy(Constants.SYSTEM);
        return feeCheckInfo;
    }

    /**
     * 计算价格: 后续此处，在佣金版本进行策略模式
     *
     * @param feeTypeInfo        费用类型
     * @param feeCheckInfoMiddle 账单中间表
     * @return FeeAmountBO 费用
     */
    public FeeAmountBO calculatePrice(FeeTypeInfo feeTypeInfo, FeeCheckInfoMiddle feeCheckInfoMiddle) {
        // 费用类型Code
        String feeCode = feeTypeInfo.getFeeCode();
        // 账单生成频率
        String billingFrequency = feeTypeInfo.getBillingFrequency();
        Date businessTime = feeCheckInfoMiddle.getBusinessTime();
        // 计费方式
        String billingMode = feeTypeInfo.getBillingMode();
        //额外费用
        String extraFee = StringUtils.isEmpty(feeCheckInfoMiddle.getExtraFee()) ? Constants.ZERO_STR : feeCheckInfoMiddle.getExtraFee();
        //新增佣金制
        if (BillingModeEnum.COMMISSION.getCode().equals(billingMode)) {
            String commissionRate = feeCheckInfoMiddle.getCommissionRate();
            String chargingAmount = feeCheckInfoMiddle.getChargingAmount();
            //佣金模式的特殊情况，佣金金额和佣金比例从中间表中取出，两者都存在的时候才能计算
            if(StringUtils.isEmpty(commissionRate) || StringUtils.isEmpty(chargingAmount)){
                log.debug("CommissionRate,ChargingAmount is null,id:{},feeCode:{},businessTime:{}", feeCheckInfoMiddle.getId(), feeCode, businessTime);
                return null;
            }
            BigDecimal amount = new BigDecimal(chargingAmount)
                                    .multiply(new BigDecimal(commissionRate))
                                    .add(new BigDecimal(extraFee))
                                    .setScale(2, RoundingMode.HALF_UP);

            return FeeAmountBO.builder().amount(amount).priceUnit(new BigDecimal(0)).build();
        }

        // 根据费用Code，业务发生时间，获取单价
        String priceUnitStr = commonService.getPrice(feeCode, businessTime);
        if (StringUtils.isBlank(priceUnitStr)) {
            log.debug("priceUnit is null,id:{},feeCode:{},businessTime:{}", feeCheckInfoMiddle.getId(), feeCode, businessTime);
            return null;
        }
        // 按日
        if (FrequencyEnum.BY_DAY.getCode().equals(billingFrequency)) {
            // 单价制
            if (BillingModeEnum.PRICE.getCode().equals(billingMode)) {
                // 单价
                BigDecimal priceUnit = new BigDecimal(priceUnitStr);
                // 计费数
                BigDecimal chargingCount = new BigDecimal(feeCheckInfoMiddle.getChargingCount());
                // 单价制：单价 * 计费数
                BigDecimal amount = priceUnit.multiply(chargingCount)
                                            .add(new BigDecimal(extraFee))
                                            .setScale(2, RoundingMode.HALF_UP);
                return FeeAmountBO.builder()
                        .priceUnit(priceUnit)
                        .amount(amount)
                        .build();
            }
        }
        // 按月:待实现
        // 不支持
        return null;
    }

    /**
     * 更新账单
     * @param req CheckInfoUpdateReq
     */
    public void update(CheckInfoAddOrUpdateReq req) {
        distributedLock.lock(RedisLockKey.FEE_CHECK_INFO_UPDATE_LOCK.getCode()+req.getFeeCode());
        try {
            checkUpdate(req);
            checkStatus(req.getId());
            checkAmount(req);
            FeeCheckInfo checkInfo = checkInfoConverter.addToFeeCheckInfo(req);
            checkInfo.setUpdatedBy(ParameterThreadLocal.getName());
            checkInfo.setCheckUpdatedTime(new Date());
            checkInfo.setUpdatedAt(new Date());
            checkInfoDAO.updateByPrimaryKeySelective(checkInfo);
        }catch (CjjClientException e){
            log.warn("修改账单异常",e);
            throw e;
        } catch (Exception e){
            log.warn("修改账单异常",e);
            throw new CjjClientException(ResponseCode.FEE_CHECK_INFO_ERROR.getCode(), "修改账单异常");
        }finally {
            distributedLock.unlock(RedisLockKey.FEE_CHECK_INFO_UPDATE_LOCK.getCode()+req.getFeeCode());
        }
    }

    /**
     * 作废账单
     * @param id 账单id
     */
    public void cancel(Long id) {
        distributedLock.lock(RedisLockKey.FEE_CHECK_INFO_UPDATE_LOCK.getCode() + id);
        try {
            checkStatus(id);
            FeeCheckInfo checkInfo = new FeeCheckInfo();
            checkInfo.setStatus(FeeCheckInfoStatus.CANCEL.getCode());
            checkInfo.setId(id);
            checkInfo.setUpdatedBy(ParameterThreadLocal.getName());
            checkInfo.setUpdatedAt(new Date());
            checkInfo.setCheckUpdatedTime(new Date());
            checkInfoDAO.updateByPrimaryKeySelective(checkInfo);
        }catch (CjjClientException e){
            log.warn("作废账单异常",e);
            throw e;
        } catch (Exception e) {
            log.warn("作废账单异常", e);
            throw new CjjClientException(ResponseCode.FEE_CHECK_INFO_ERROR.getCode(), "作废账单异常");
        }finally{
            distributedLock.unlock(RedisLockKey.FEE_CHECK_INFO_UPDATE_LOCK.getCode() + id);
        }
    }

    /**
     * 校验账单状态
     * @param id 账单id
     */
    private void checkStatus(Long id) {
        FeeCheckInfo feeCheckInfo = checkInfoDAO.selectByPrimaryKey(id);
        if(feeCheckInfo == null){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "修改账单异常,无法根据id获取到对应数据。id:" + id);
        }
        if(FeeCheckInfoStatus.WAIT_CHECK.getCode().compareTo(feeCheckInfo.getStatus()) != 0){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "只有未入账状态的账单才能修改或者作废");
        }
    }

    /**
     * 校验修改账单
     * @param req CheckInfoAddOrUpdateReq
     */
    private void checkUpdate(CheckInfoAddOrUpdateReq req) {
        if(req.getId() ==null){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "修改账单时，id不能为空");
        }
    }

    /**
     * 账单明细金额和计数汇总
     * @param req CheckInfoPageReq
     * @return CheckInfoSumResp
     */
    public CheckInfoSumResp sum(CheckInfoPageReq req) {
        //因为查询的时候过慢，此查询改为单表查询，副表的条件提取出来
        if(!StringUtil.isAllEmpty(req.getSupplierCode(), req.getSupplierShortName(), req.getFeeName(), req.getSupplierType())){
            List<String> feeCodes = feeTypeInfoDAO.selectFeedCodesByParam(req.getFeeName(), req.getSupplierCode(), req.getSupplierShortName(), req.getSupplierType());
            //如果副表查不出数据，则返回空
            if(CollectionUtils.isEmpty(feeCodes)){
                return CheckInfoSumResp.builder()
                                        .checkAmountSum(Constants.LINE)
                                        .chargingAmountSum(Constants.LINE)
                                        .chargingNumSum(Constants.LINE)
                                        .build();
            }
            req.setFeeCodes(feeCodes);
        }
        CheckInfoSumReq sumReq = feeCheckInfoConverter.toSumReq(req);
        CheckInfoSumVo checkInfoSumVo = checkInfoDAO.checkInfoSumByParam(sumReq);
        //数据格式化，保留两位小数
        if(checkInfoSumVo == null){
            return CheckInfoSumResp.builder()
                    .checkAmountSum(Constants.LINE)
                    .chargingAmountSum(Constants.LINE)
                    .chargingNumSum(Constants.LINE)
                    .build();
        }
        CheckInfoSumResp resp = new CheckInfoSumResp();
        BigDecimal checkAmountSum = BigDecimalUtil.formatAmount(checkInfoSumVo.getCheckAmountSum(), 2, RoundingMode.HALF_UP);
        BigDecimal chargingAmountSum = BigDecimalUtil.formatAmount(checkInfoSumVo.getChargingAmountSum(), 2, RoundingMode.HALF_UP);
        BigDecimal chargingNumSum = BigDecimalUtil.formatAmount(checkInfoSumVo.getChargingNumSum(), 3, RoundingMode.HALF_UP);
        resp.setCheckAmountSum(BigDecimal.ZERO.compareTo(checkAmountSum) == 0 ? Constants.LINE : BigDecimalUtil.formatMillennials(checkAmountSum, BigDecimalUtil.MILLENNIALS_TWO_DECIMAL));
        resp.setChargingAmountSum(BigDecimal.ZERO.compareTo(chargingAmountSum) == 0 ? Constants.LINE : BigDecimalUtil.formatMillennials(chargingAmountSum, BigDecimalUtil.MILLENNIALS_TWO_DECIMAL));
        resp.setChargingNumSum(BigDecimal.ZERO.compareTo(chargingNumSum) == 0 ? Constants.LINE : chargingNumSum.stripTrailingZeros().toPlainString());
        return resp;
    }

    /**
     * 根据对账单单号重置账单明细：状态改为未入账，清空对账单单号
     * @param statementAccountCode 对账单
     */
    public void resetCheckInfo(String statementAccountCode) {
        //先查询statementAccountCode对应的账单明细个数
        FeeCheckInfoExample example = new FeeCheckInfoExample();
        example.createCriteria().andStatementAccountCodeEqualTo(statementAccountCode)
                                     .andStatusEqualTo(FeeCheckInfoStatus.CHECK_IN.getCode());
        int selectCount = checkInfoDAO.countByExample(example);
        //更新
        FeeCheckInfo checkInfo = new FeeCheckInfo();
        checkInfo.setStatementAccountCode("");
        checkInfo.setStatus(FeeCheckInfoStatus.WAIT_CHECK.getCode());
        int updateCount = checkInfoDAO.updateByExampleSelective(checkInfo, example);
        if(selectCount != updateCount){
            String format = String.format("重置账单明细状态异常, 对账单单号：%s, 旗下账单个数：%s, 更新账单个数：%s", statementAccountCode, selectCount, updateCount);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), format);
        }
    }

    /**
     * 根据对账单code和日期查询账单明细
     * @param code 对账单code
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param id id
     * @param size 查询条数
     * @return List<FeeCheckInfo>
     */
    public List<FeeCheckInfo> selectInfoByCodeAndTime(String code, Date startTime, Date endTime, Long id, int size){
       return checkInfoDAO.selectInfoByCodeAndTime(code, id, startTime, endTime, size);
    }
}
