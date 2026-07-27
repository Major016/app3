package cn.caijiajia.themis.application.service.asset;

import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.collectionchannel.dto.req.loan.BillInfoByConditionReq;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.repayengine.common.msg.PlanRepayEnhanceDetail;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import cn.caijiajia.themis.application.converter.asset.AssetCaseInfoConverter;
import cn.caijiajia.themis.application.converter.asset.AssetCaseTurnRecordConverter;
import cn.caijiajia.themis.application.converter.asset.AssetEvidenceInfoConverter;
import cn.caijiajia.themis.application.converter.asset.AssetRepayInfoConverter;
import cn.caijiajia.themis.application.converter.sms.SmsRecordConverter;
import cn.caijiajia.themis.application.manager.asset.AssetCaseAuthManager;
import cn.caijiajia.themis.application.manager.asset.AssetCaseInfoManager;
import cn.caijiajia.themis.application.manager.asset.AssetCaseTurnManager;
import cn.caijiajia.themis.application.manager.sms.SmsManger;
import cn.caijiajia.themis.application.manager.system.OperationLogManger;
import cn.caijiajia.themis.application.manager.system.SysRoleDataAuthManger;
import cn.caijiajia.themis.application.service.general.TransferSubjectService;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.service.tag.TagService;
import cn.caijiajia.themis.application.utils.EasyExcelUtil;
import cn.caijiajia.themis.application.utils.INameConvertEnumUtils;
import cn.caijiajia.themis.application.utils.OldDateUtil;
import cn.caijiajia.themis.domain.asset.AssetBatchCountBO;
import cn.caijiajia.themis.domain.asset.AssetCaseCountBo;
import cn.caijiajia.themis.domain.asset.MyAssetCaseExportBo;
import cn.caijiajia.themis.domain.config.SmsTemplateConfig;
import cn.caijiajia.themis.domain.config.ThemisCaseConfig;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.req.asset.AssetCaseEliminateReq;
import cn.caijiajia.themis.dto.req.asset.AssetCaseInfoQueryReq;
import cn.caijiajia.themis.dto.req.asset.AssetCasePacketReq;
import cn.caijiajia.themis.dto.req.asset.AssetCaseTagReq;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.asset.*;
import cn.caijiajia.themis.dto.vo.law.SmsTemplateVO;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.*;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 资处案例
 */
@Slf4j
@Service
public class AssetCaseInfoService {

    /**
     *
     */
    @Resource
    private AssetCaseInfoDAO assetCaseInfoDAO;
    /**
     *
     */
    @Resource
    private SysRoleDataAuthManger userRoleDataAuthManger;
    /**
     *
     */
    @Resource
    private TransferSubjectService transferSubjectService;
    /**
     *
     */
    @Resource
    private AssetCaseInfoConverter assetCaseInfoConverter;
    /**
     *
     */
    @Resource
    private OperationLogManger operationLogManger;
    /**
     * The Configs.
     */
    @Resource
    private Configs configs;
    /**
     *
     */
    @Resource
    private AssetBatchInfoDAO assetBatchInfoDAO;
    /**
     *
     */
    @Resource
    private TagService tagService;
    /**
     *
     */
    @Resource
    private SmsManger smsManger;
    /**
     *
     */
    @Resource
    private SmsRecordConverter smsRecordConverter;
    /**
     *
     */
    @Resource
    private AssetCaseTurnManager assetCaseTurnManager;
    /**
     *
     */
    @Resource
    private AssetCaseInfoManager assetCaseInfoManager;

    @Resource
    private AssetCaseMergeInfoDAO assetCaseMergeInfoDAO;

    @Resource
    private AssetCaseAuthManager assetCaseAuthManager;
    @Resource
    private AssetCaseTurnRecordDAO assetCaseTurnRecordDAO;
    @Resource
    private AssetCaseTurnRecordConverter assetCaseTurnRecordConverter;
    @Resource
    private AssetRepayInfoDAO assetRepayInfoDAO;
    @Resource
    private AssetRepayInfoConverter assetRepayInfoConverter;
    @Resource
    private AssetEvidenceInfoDAO assetEvidenceInfoDAO;
    @Resource
    private AssetEvidenceInfoConverter assetEvidenceInfoConverter;
    @Resource
    private AssetFetchEvidenceFileService assetFetchEvidenceFileService;
    @Resource
    private AssetCaseExtraInfoDAO assetCaseExtraInfoDAO;

    @Resource
    private DistributedLock distributedLock;
    @Resource
    private CollectionChannelFeignClient collectionChannelFeignClient;

    /**
     * 资产案件分页查询
     *
     * @param req This field corresponds to the database column tag_request_log.req
     * @param caseListType 资产案件类型
     * @return PageResp<AssetCaseInfoResp>
     */
    public PageResp<AssetCaseInfoResp> queryCaseInfoPage(AssetCaseInfoQueryReq req, CaseListType caseListType) {
        // 数据权限
        if (userRoleDataAuthManger.isDataAuthSelf()) {
            return PageResp.empty();
        }
        // 用户
        SysUserBO userBO = UserContext.get();
        AssetCaseInfoExample assetCaseInfoExample = new AssetCaseInfoExample();
        AssetCaseInfoExample.Criteria criteria = assetCaseInfoExample.createCriteria();
        // 部门
        if (userRoleDataAuthManger.isDataAuthDepartment()) {
            List<String> dataAuthCompanyCode = userBO.getDataAuthCompanyCode();
            //如果为空直接返回
            if (CollectionUtils.isEmpty(dataAuthCompanyCode)) {
                return PageResp.empty();
            }
            criteria.andCompanyCodeIn(dataAuthCompanyCode);
        }
        // 状态
        List<String> statusList = AssetCaseAuthManager.ALL_ASSET_CASE_STATUS.get(caseListType.name());
        //
        if (CollectionUtils.isEmpty(statusList)) {
            log.debug("无法获取AssetCastStatusList。caseListType：" + caseListType.name());
            return PageResp.empty();
        }
        // 状态
        String caseStatus = req.getCaseStatus();
        if(caseStatus != null && !statusList.contains(caseStatus)){
            log.debug("caseStatus：{}不属于caseListType：{}范围", caseStatus, caseListType.name());
            return PageResp.empty();
        } else {
            criteria.andCaseStatusIn(statusList);
        }
        // 查询条件
        buildAssetCaseInfoCriteria(req, criteria);
        try (Page<AssetCaseInfo> page = PageHelper.startPage(req.getPageNum(), req.getPageSize())) {
            assetCaseInfoExample.setOrderByClause("id desc");
            // 查询
            List<AssetCaseInfo> assetCaseInfos = assetCaseInfoDAO.selectByExample(assetCaseInfoExample);
            if (CollectionUtils.isEmpty(assetCaseInfos)) {
                return PageResp.empty();
            }
            // 转换
            List<AssetCaseInfoResp> assetCaseRespList = assetCaseInfos.stream()
                    .map(assetCaseInfo -> {
                        AssetCaseInfoResp resp = assetCaseInfoConverter.assetCaseInfo2AssetCaseInfoResp(assetCaseInfo);
                        String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(assetCaseInfo.getSubMai());
                        resp.setSubMai(transferSubjectDesc);
                        return resp;
                    })
                    .collect(Collectors.toList());
            return PageResp.of(page.getTotal(), page.getPages(), assetCaseRespList);
        }
    }

    /**
     * 导出
     * @param caseListType 资产案件类型
     * @param logOperation 操作日志
     * @param response response
     * @param req req
     */
    public void exportCsv(HttpServletResponse response, AssetCaseInfoQueryReq req, CaseListType caseListType, LogOperation logOperation){
        //添加导出操作日志
        operationLogManger.addOperationLog(logOperation);

        //设置导出上限
        ThemisCaseConfig themisCaseConfig = configs.getThemisCaseConfig();
        req.setPageSize(themisCaseConfig.getExportLimit());
        req.setPageNum(1);
        // 查询
        PageResp<AssetCaseInfoResp> assetCaseInfoRespPageResp = queryCaseInfoPage(req, caseListType);
        List<AssetCaseInfoResp> list = assetCaseInfoRespPageResp.getList();
        // 批量回填 userTag
        if (!CollectionUtils.isEmpty(list)) {
            List<String> orderNos = list.stream().map(AssetCaseInfoResp::getOrderNo).collect(Collectors.toList());
            AssetCaseExtraInfoExample extraInfoExample = new AssetCaseExtraInfoExample();
            extraInfoExample.createCriteria().andOrderNoIn(orderNos);
            List<AssetCaseExtraInfo> extraInfos = assetCaseExtraInfoDAO.selectByExample(extraInfoExample);
            Map<String, String> orderNoUserTagMap = extraInfos.stream()
                    .filter(e -> StringUtils.isNotBlank(e.getUserTag()))
                    .collect(Collectors.toMap(AssetCaseExtraInfo::getOrderNo, AssetCaseExtraInfo::getUserTag, (a, b) -> a));
            list.forEach(resp -> resp.setUserTag(orderNoUserTagMap.get(resp.getOrderNo())));
        }

        if(CaseListType.MY.name().equals(caseListType.name())){
            //转换
            List<MyAssetCaseExportBo> myAssetCaseExportBos = assetCaseInfoConverter.assetCaseInfoList2MyAssetCaseExportBoList(list);
            //文件名构建
            StringBuilder fileNameStringBuilder = new StringBuilder();
            fileNameStringBuilder.append("我的资处案件池导出-")
                    .append(OldDateUtil.format(new Date(), OldDateUtil.YMDHMS))
                    .append("-")
                    .append(RandomStringUtils.randomNumeric(4))
                    .append(ExcelTypeEnum.CSV.getValue());
            // 导出
            EasyExcelUtil.exportCsv(response, fileNameStringBuilder.toString(), MyAssetCaseExportBo.class, myAssetCaseExportBos);
        } else {
            //文件名构建
            StringBuilder fileNameStringBuilder = new StringBuilder();
            fileNameStringBuilder.append("全部资处案件池导出-")
                    .append(OldDateUtil.format(new Date(), OldDateUtil.YMDHMS))
                    .append("-")
                    .append(RandomStringUtils.randomNumeric(4))
                    .append(ExcelTypeEnum.CSV.getValue());
            // 导出
            EasyExcelUtil.exportCsv(response, fileNameStringBuilder.toString(), AssetCaseInfoResp.class, list);
        }

    }

    /**
     * 构建查询条件
     * @param criteria 查询条件
     * @param req req
     */
    private void buildAssetCaseInfoCriteria(AssetCaseInfoQueryReq req, AssetCaseInfoExample.Criteria criteria){
        // 批次号
        if (StringUtils.isNotBlank(req.getBatchNo())) {
            criteria.andBatchNoEqualTo(req.getBatchNo());
        }
        // 案件号
        if (CollectionUtils.isNotEmpty(req.getOrderNos())) {
            criteria.andOrderNoIn(req.getOrderNos());
        }
        // 用户id
        if (CollectionUtils.isNotEmpty(req.getUid())) {
            criteria.andUidIn(req.getUid());
        }
        // 客户姓名
        if (StringUtils.isNotBlank(req.getCustomerName())) {
            criteria.andCusNamEqualTo(req.getCustomerName());
        }
        // 案件状态
        if (StringUtils.isNotBlank(req.getCaseStatus())) {
            criteria.andCaseStatusEqualTo(req.getCaseStatus());
        }
        // 公司名称
        if (StringUtils.isNotBlank(req.getCompanyShortName())) {
            criteria.andCompanyShortNameEqualTo(req.getCompanyShortName());
        }
        // 债权主体
        if (StringUtils.isNotBlank(req.getTransferSubject())) {
            criteria.andSubMaiEqualTo(req.getTransferSubject());
        }
        // 打标状态
        if(StringUtils.isNotEmpty(req.getTagStatus())){
            criteria.andTagStatusEqualTo(req.getTagStatus());
        }
        // 打标时间
        if(Objects.nonNull(req.getPacketStartTime())){
            criteria.andPacketTimeGreaterThanOrEqualTo(req.getPacketStartTime());
        }
        // 打标时间
        if (Objects.nonNull(req.getPacketEndTime())){
            criteria.andPacketTimeLessThanOrEqualTo(req.getPacketEndTime());
        }
        // 出让时间
        if(Objects.nonNull(req.getSoldStartTime())){
            criteria.andSoldTimeGreaterThanOrEqualTo(req.getSoldStartTime());
        }
        //出让时间
        if (Objects.nonNull(req.getSoldEndTime())){
            criteria.andSoldTimeLessThanOrEqualTo(req.getSoldEndTime());
        }
    }

    /**
     * 资产案件打款成功
     *
     * @param orderNoList    orderNoList
     * @param enhanceDetails enhanceDetails
     * @param repayDetailList repayDetailList
     */
    public void payOffCase(List<String> orderNoList, List<PlanRepayEnhanceDetail> enhanceDetails, List<PlanRepayDetail> repayDetailList) {

        //获取资产案件
        ArrayList<String> caseStatusList = Lists.newArrayList(AssetCaseStatus.INIT.getCode(), AssetCaseStatus.WAIT_PACKET.getCode());

        //查询条件
        AssetCaseInfoExample assetCaseInfoExample = new AssetCaseInfoExample();
        AssetCaseInfoExample.Criteria criteria = assetCaseInfoExample.createCriteria();
        criteria.andOrderNoIn(orderNoList).andCaseStatusIn(caseStatusList);
        List<AssetCaseInfo> assetCaseInfos = assetCaseInfoDAO.selectByExample(assetCaseInfoExample);
        //再判断一次，以防案件的状态已经被修改
        if(CollectionUtils.isEmpty(assetCaseInfos)){
            log.debug("payOffCase:assetCaseInfos is empty,orderNoList:{}", orderNoList);
            return;
        }
        //根据batchNo进行分组
        Map<String, List<AssetCaseInfo>> batchNoMap = assetCaseInfos.stream()
                .collect(Collectors.groupingBy(
                        item -> {
                            String batchNo = item.getBatchNo();
                            if (batchNo == null || batchNo.trim().isEmpty()) {
                                return "空批次号";
                            }
                            return batchNo;
                        },
                        Collectors.toList()
                ));
        batchNoMap.forEach((batchNo, assetCaseInfoList)->{
            try {
                assetCaseInfoManager.updateByPayOffCase(batchNo, assetCaseInfoList, caseStatusList, enhanceDetails, repayDetailList);
            } catch (Exception e) {
                log.warn("payOffCase:updateByPayOffCase error,batchNo:{},assetCaseInfoList:{}", batchNo, assetCaseInfoList, e);
            }
        });
    }

    /**
     * 全部案件池-打标资产案件统计
     * @return AssetCaseCountResp
     * @param req req
     */
    public AssetCaseCountResp caseTagCount(AssetCaseInfoQueryReq req) {
        AssetCaseCountResp assetCaseCountResp = new AssetCaseCountResp();
        // 数据权限
        if (userRoleDataAuthManger.isDataAuthSelf()) {
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_IS_NULL.getCode(), ResponseCode.ASSET_CASE_INFO_IS_NULL.getMsg());
        }
        // 获取当前用户
        SysUserBO userBO = UserContext.get();
        AssetCaseInfoExample assetCaseInfoExample = new AssetCaseInfoExample();
        AssetCaseInfoExample.Criteria criteria = assetCaseInfoExample.createCriteria();
        // 部门
        if (userRoleDataAuthManger.isDataAuthDepartment()) {
            List<String> dataAuthCompanyCode = userBO.getDataAuthCompanyCode();
            if (CollectionUtils.isEmpty(dataAuthCompanyCode)) {
                throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_IS_NULL.getCode(), ResponseCode.ASSET_CASE_INFO_IS_NULL.getMsg());
            }
            criteria.andCompanyCodeIn(dataAuthCompanyCode);
        }
        // 状态
        List<String> statusList = AssetCaseAuthManager.ALL_ASSET_CASE_STATUS.get(CaseListType.ALL.name());

        // 状态校验
        String caseStatus = req.getCaseStatus();
        if(caseStatus != null && !statusList.contains(caseStatus)){
            log.debug("caseTagCount:caseStatus：{}不属于caseListType：{}范围", caseStatus, CaseListType.ALL.name());
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_IS_NULL.getCode(), ResponseCode.ASSET_CASE_INFO_IS_NULL.getMsg());
        }
        // 查询条件
        buildAssetCaseInfoCriteria(req, criteria);
        List<AssetCaseCountBo> assetCaseCountBos = assetCaseInfoDAO.selectCaseTagCountByExample(assetCaseInfoExample);
        if (CollectionUtils.isEmpty(assetCaseCountBos)) {
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_IS_NULL.getCode(), ResponseCode.ASSET_CASE_INFO_IS_NULL.getMsg());
        }
        //判断bos是否同一批打标状态
        Set<String> tagStatusSet = assetCaseCountBos.stream().map(AssetCaseCountBo::getTagStatus).collect(Collectors.toSet());
        if(tagStatusSet.size() > 1 || !tagStatusSet.contains(TagStatus.FAIL.getCode())){
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_TAG_STATUS_NOT_FAIL.getCode(), ResponseCode.ASSET_CASE_INFO_TAG_STATUS_NOT_FAIL.getMsg());
        }
        //判断bos是否同一批batchNo，
        Set<String> batchNoSet = assetCaseCountBos.stream().map(AssetCaseCountBo::getBatchNo).collect(Collectors.toSet());
        if(batchNoSet.size() > 1){
            log.debug("caseTagCount:batchNoSet.size() > 1,batchNoSet:{}", batchNoSet);
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_BATCH_NO_NOT_ONE.getCode(), ResponseCode.ASSET_CASE_INFO_BATCH_NO_NOT_ONE.getMsg());
        }
        AssetCaseCountBo assetCaseCountBo = assetCaseCountBos.get(0);
        //再查询该批次下资产包上的总额
        //batchNo可能为空，这种是因为状态是初始化和已剔除的，所以需要判断
        String batchNo = assetCaseCountBo.getBatchNo();
        String assignedSubject = null;
        if(StringUtils.isNotEmpty(batchNo)){
            AssetBatchInfo assetBatchInfo = assetBatchInfoDAO.selectByBatchNo(batchNo);
            assignedSubject = Objects.isNull(assetBatchInfo) ? null : assetBatchInfo.getAssignedSubject();
        }

        //构建
        assetCaseCountResp.setTotalUnpaidAmt(assetCaseCountBo.getTotalUnpaidAmt());
        // 案件数量
        assetCaseCountResp.setCaseCount(assetCaseCountBo.getCaseCount());
        // 客户数量
        assetCaseCountResp.setCustomerCount(assetCaseCountBo.getCustomerCount());
        // 债转本金总额
        assetCaseCountResp.setTotalUnpaidPrincipal(assetCaseCountBo.getTotalUnpaidPrincipal());
        // 批次号
        assetCaseCountResp.setBatchNo(batchNo);
        // 受让主体
        assetCaseCountResp.setAssignedSubject(assignedSubject);
        return assetCaseCountResp;
    }

    /**
     * 打标
     * @param req req
     */
    public void caseTag(AssetCaseTagReq req) {
        //防止数据在操作前被修改，所以再校验一次
        AssetCaseCountResp checkResp = caseTagCount(req);
        //对比assetCaseCountResp和前端传的是否一致
        if(checkResp.getTotalUnpaidPrincipal().compareTo(req.getTotalUnpaidPrincipal()) != 0
                || !checkResp.getCaseCount().equals(req.getCaseCount())
                || checkResp.getCustomerCount().compareTo(req.getCustomerCount()) != 0
                || checkResp.getTotalUnpaidAmt().compareTo(req.getTotalUnpaidAmt()) != 0
        ){
            log.debug("caseTag:checkResp and req is not equal,checkResp:{},req:{}", checkResp, req);
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_DOUBLE_CHECK_ERROR.getCode(), ResponseCode.ASSET_CASE_INFO_DOUBLE_CHECK_ERROR.getMsg());
        }
        if(StringUtils.isNotEmpty(req.getBatchNo()) && !checkResp.getBatchNo().equals(req.getBatchNo())){
            log.debug("caseTag:checkResp and req is not equal,checkResp:{},req:{}", checkResp, req);
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_DOUBLE_CHECK_ERROR.getCode(), ResponseCode.ASSET_CASE_INFO_DOUBLE_CHECK_ERROR.getMsg());
        }
        //出让标的时候受让主体必须存在
        String tagTypeStr = req.getTagType();
        TagTypeEnum tagType = INameConvertEnumUtils.convertToEnum(TagTypeEnum.class, tagTypeStr);
        if (tagType == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "打标类型错误，请填写正确后，重试！");
        }
        if(TagTypeEnum.SOLD.name().equals(tagTypeStr)){
            if(StringUtils.isEmpty(req.getAssignedSubject())){
                log.debug("caseTag:tagType is sold,assignedSubject must exist,checkResp:{},req:{}", checkResp, req);
                throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_NO_HAVE_ASSIGNED_SUBJECT.getCode(), ResponseCode.ASSET_CASE_INFO_NO_HAVE_ASSIGNED_SUBJECT.getMsg());
            }
        }
        //获取对应的orderNos
        List<String> orderNos = this.getOrderNoBySelectParam(req);
        if(CollectionUtils.isEmpty(orderNos)){
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_DOUBLE_CHECK_ERROR.getCode(), ResponseCode.ASSET_CASE_INFO_DOUBLE_CHECK_ERROR.getMsg());
        }
        log.debug("caseTag:orderNos:{}, req:{}", orderNos, req);

        //对比通过后进行打标操作
        SysUserBO userBO = UserContext.get();
        String userName = userBO.getRealName();
        // 案件打标
        tagService.tagAssetCase(req.getBatchNo(), orderNos, tagTypeStr, userName);
    }

    /**
     * 剔除
     *
     * @return AssetCaseCountResp
     * @param req req
     */
    public AssetCaseCountResp caseEliminateCount(AssetCaseInfoQueryReq req) {
        // 数据权限
        if (userRoleDataAuthManger.isDataAuthSelf()) {
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_IS_NULL.getCode(), ResponseCode.ASSET_CASE_INFO_IS_NULL.getMsg());
        }
        // 用户信息
        SysUserBO userBO = UserContext.get();
        // 条件
        AssetCaseInfoExample assetCaseInfoExample = new AssetCaseInfoExample();
        AssetCaseInfoExample.Criteria criteria = assetCaseInfoExample.createCriteria();
        // 部门
        if (userRoleDataAuthManger.isDataAuthDepartment()) {
            List<String> dataAuthCompanyCode = userBO.getDataAuthCompanyCode();
            if (CollectionUtils.isEmpty(dataAuthCompanyCode)) {
                throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_IS_NULL.getCode(), ResponseCode.ASSET_CASE_INFO_IS_NULL.getMsg());
            }
            criteria.andCompanyCodeIn(dataAuthCompanyCode);
        }
        //剔除动作中，案件状态只能是【初始化】、【待封包】或【已封包】
        List<String> statusList = Arrays.asList(AssetCaseStatus.INIT.getCode(), AssetCaseStatus.WAIT_PACKET.getCode(), AssetCaseStatus.PACKET.getCode());
        if(!statusList.contains(req.getCaseStatus())){
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_ELIMINATE_STATUS_ERROR.getCode(), ResponseCode.ASSET_CASE_INFO_ELIMINATE_STATUS_ERROR.getMsg());
        }
        // 查询条件
        buildAssetCaseInfoCriteria(req, criteria);
        //获取对应的案件
        List<AssetCaseCountBo> assetCaseCountBos = assetCaseInfoDAO.selectCaseEliminateCountByExample(assetCaseInfoExample);
        //因为前端是必须选择案件状态的，按道理来说就一条数据，但是以防万一
        if(CollectionUtils.isEmpty(assetCaseCountBos)){
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_IS_NULL.getCode(), ResponseCode.ASSET_CASE_INFO_IS_NULL.getMsg());
        }
        // 判断是否只有一个数据
        if(assetCaseCountBos.size() != 1){
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_ELIMINATE_STATUS_ERROR.getCode(), ResponseCode.ASSET_CASE_INFO_ELIMINATE_STATUS_ERROR.getMsg());
        }
        AssetCaseCountBo assetCaseCountBo = assetCaseCountBos.get(0);
        if(assetCaseCountBo.getCaseCount() == 0){
            log.debug("caseEliminateCount:caseCount is 0,req:{}", req);
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_IS_NULL.getCode(), ResponseCode.ASSET_CASE_INFO_IS_NULL.getMsg());
        }
        //构建返回结果
        AssetCaseCountResp assetCaseCountResp = new AssetCaseCountResp();
        // 案件数量
        assetCaseCountResp.setCaseCount(assetCaseCountBo.getCaseCount());
        // 客户数量
        assetCaseCountResp.setCustomerCount(assetCaseCountBo.getCustomerCount());
        // 资产总额
        assetCaseCountResp.setTotalUnpaidAmt(assetCaseCountBo.getTotalUnpaidAmt());
        // 债转本金总额
        assetCaseCountResp.setTotalUnpaidPrincipal(assetCaseCountBo.getTotalUnpaidPrincipal());
        // 案件状态
        assetCaseCountResp.setCaseStatus(assetCaseCountBo.getCaseStatus());
        // 案件状态枚举
        AssetCaseStatus caseStatus = AssetCaseStatus.getByCode(assetCaseCountBo.getCaseStatus());
        // 状态中文
        if(Objects.nonNull(caseStatus)){
            assetCaseCountResp.setCaseStatusDesc(caseStatus.getDesc());
        }
        return assetCaseCountResp;
    }

    /**
     * 剔除案件
     * @param req req
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void caseEliminate(AssetCaseEliminateReq req) {
        //再次校验数据
        AssetCaseCountResp checkResp = this.caseEliminateCount(req);
        String caseStatus = req.getCaseStatus();
        if(!checkResp.getCaseCount().equals(req.getCaseCount())
                || !checkResp.getCaseStatus().equals(caseStatus)
                || !checkResp.getCustomerCount().equals(req.getCustomerCount())
                || checkResp.getTotalUnpaidAmt().compareTo(req.getTotalUnpaidAmt()) !=0
                || checkResp.getTotalUnpaidPrincipal().compareTo(req.getTotalUnpaidPrincipal())!= 0
        ){
            log.debug("caseEliminate:checkResp and req is not equal,checkResp:{},req:{}", checkResp, req);
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_DOUBLE_CHECK_ERROR.getCode(), ResponseCode.ASSET_CASE_INFO_DOUBLE_CHECK_ERROR.getMsg());
        }
        //获取对应的orderNos
        List<AssetCaseInfo> caseInfos = this.getOrderNoAndBatchNoBySelectParam(req);
        if(CollectionUtils.isEmpty(caseInfos)){
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_DOUBLE_CHECK_ERROR.getCode(), ResponseCode.ASSET_CASE_INFO_DOUBLE_CHECK_ERROR.getMsg());
        }
        List<String> orderNos = caseInfos.stream().map(AssetCaseInfo::getOrderNo).collect(Collectors.toList());
        log.debug("caseEliminate:req:{}, orderNos:{}", req, orderNos);
        //修改人信息
        SysUserBO userBO = UserContext.get();
        String realName = userBO.getRealName();
        //添加流水
        assetCaseTurnManager.batchInsertEliminateTagTurnRecord(orderNos, realName);
        //剔除的时候，只允许有一种案件状态
        //初始化状态直接更新案件状态为已剔除，不用更新批次汇总数据
        AssetCaseInfo assetCaseInfo = new AssetCaseInfo();
        assetCaseInfo.setCaseStatus(AssetCaseStatus.ELIMINATE.getCode());
        assetCaseInfo.setUpdatedBy(realName);
        //批量剔除后，将batchNo和公司信息置空
        assetCaseInfo.setBatchNo("");
        assetCaseInfo.setCompanyCode("");
        assetCaseInfo.setCompanyShortName("");
        assetCaseInfo.setPacketTime(null);
        // 条件
        int updateCount = assetCaseInfoDAO.updateAssetCaseForSquareOrEliminate(assetCaseInfo, orderNos, Collections.singletonList(caseStatus));
        log.info("caseEliminate:updateCount:{}, orderNos:{}", updateCount, orderNos);
        if(orderNos.size() != updateCount){
            log.debug("caseEliminate:updateCount is not equal orderNos size,updateCount:{}, orderNos:{}", updateCount, orderNos);
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_ELIMINATE_FAIL.getCode(), ResponseCode.ASSET_CASE_INFO_ELIMINATE_FAIL.getMsg());
        }

        if(AssetCaseStatus.WAIT_PACKET.getCode().equals(caseStatus) || AssetCaseStatus.PACKET.getCode().equals(caseStatus)){
            //封包和待封包状态，需要更新案件状态为已剔除，并更新批次汇总数据
            Map<String, List<AssetCaseInfo>> listMap = caseInfos.stream().collect(Collectors.groupingBy(AssetCaseInfo::getBatchNo));
            listMap.forEach((batchNo, assetCaseInfos) -> {
                if(StringUtils.isEmpty(batchNo)){
                    log.debug("caseEliminate:batchNo is null");
                    return;
                }
                //获取案件状态
                ArrayList<String> caseStatusList = Lists.newArrayList(caseStatus);
                AssetBatchCountBO assetBatchCountBO = assetCaseInfoDAO.countBatchByBatchNoAndCaseStatus(caseStatusList, batchNo);
                // 更新批次
                AssetBatchInfo assetBatchInfo = new AssetBatchInfo();
                if(Objects.isNull(assetBatchCountBO) || assetBatchCountBO.getCaseCount() < 1){
                    assetBatchInfo.setTotalUnpaidPrincipal(BigDecimal.ZERO);
                    assetBatchInfo.setTotalUnpaidAmt(BigDecimal.ZERO);
                    assetBatchInfo.setCustomerCount(0L);
                    assetBatchInfo.setCaseCount(0L);
                } else {
                    assetBatchInfo.setTotalUnpaidPrincipal(assetBatchCountBO.getLftRepPrcSum());
                    assetBatchInfo.setTotalUnpaidAmt(assetBatchCountBO.getTotalUnpaidAmt());
                    assetBatchInfo.setCustomerCount(assetBatchCountBO.getUidCount());
                    assetBatchInfo.setCaseCount(assetBatchCountBO.getCaseCount());
                }
                assetBatchInfo.setUpdatedBy(realName);

                // 条件
                AssetBatchInfoExample assetBatchInfoExample = new AssetBatchInfoExample();
                AssetBatchInfoExample.Criteria criteria = assetBatchInfoExample.createCriteria();
                criteria.andBatchNoEqualTo(batchNo);

                int updated = assetBatchInfoDAO.updateByExampleSelective(assetBatchInfo, assetBatchInfoExample);
                if(updated != 1){
                    log.debug("caseEliminate is fail:updateBatchCount:{}, batchNo:{}", updated, batchNo);
                    throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_ELIMINATE_FAIL.getCode(), ResponseCode.ASSET_CASE_INFO_ELIMINATE_FAIL.getMsg());
                }

                //已封包的修改后，要提交AO
                if(AssetCaseStatus.PACKET.getCode().equals(caseStatus)){
                    List<String> batchOrderNos = assetCaseInfos.stream().map(AssetCaseInfo::getOrderNo).collect(Collectors.toList());
                    log.debug("caseEliminate:batchNo:{}, batchOrderNos:{}", batchNo, batchOrderNos);
                    tagService.tagAssetCase(batchNo, batchOrderNos, TagTypeEnum.PRE_SOLD_REVERT.name(), realName);
                }
            });
        }
    }

    /**
     * 获取案件号和批次号
     * @return list
     * @param req req
     */
    private List<AssetCaseInfo> getOrderNoAndBatchNoBySelectParam(AssetCaseInfoQueryReq req){
        // 数据权限
        if (userRoleDataAuthManger.isDataAuthSelf()) {
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_IS_NULL.getCode(), ResponseCode.ASSET_CASE_INFO_IS_NULL.getMsg());
        }
        // 获取用户信息
        SysUserBO userBO = UserContext.get();
        AssetCaseInfoExample assetCaseInfoExample = new AssetCaseInfoExample();
        AssetCaseInfoExample.Criteria criteria = assetCaseInfoExample.createCriteria();
        // 部门
        if (userRoleDataAuthManger.isDataAuthDepartment()) {
            List<String> dataAuthCompanyCode = userBO.getDataAuthCompanyCode();
            if (CollectionUtils.isEmpty(dataAuthCompanyCode)) {
                throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_IS_NULL.getCode(), ResponseCode.ASSET_CASE_INFO_IS_NULL.getMsg());
            }
            criteria.andCompanyCodeIn(dataAuthCompanyCode);
        }
        // 查询条件
        buildAssetCaseInfoCriteria(req, criteria);
        return assetCaseInfoDAO.getOrderNoBySelectParam(assetCaseInfoExample);
    }

    /**
     * 获取案件号
     * @return list
     * @param req req
     */
    List<String> getOrderNoBySelectParam(AssetCaseInfoQueryReq req){
        //获取案件号和批次号
        List<AssetCaseInfo> caseInfos = getOrderNoAndBatchNoBySelectParam(req);
        // 判断是否为空
        if(CollectionUtils.isEmpty(caseInfos)){
            return null;
        }
        return caseInfos.stream().map(AssetCaseInfo::getOrderNo).collect(Collectors.toList());
    }

    /**
     * 批量发送短信校验
     * @return AssetSendMultipleCaseSmsCountResp
     * @param req req
     */
    public AssetSendMultipleCaseSmsCountResp sendMultipleCaseCount(AssetCaseInfoQueryReq req) {
        //批次号为必填
        String batchNo = req.getBatchNo();
        if(org.apache.commons.lang.StringUtils.isEmpty(batchNo)){
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_BATCH_NO_IS_NULL.getCode(), ResponseCode.ASSET_CASE_INFO_BATCH_NO_IS_NULL.getMsg());
        }
        // 数据权限
        if (userRoleDataAuthManger.isDataAuthSelf()) {
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_IS_NULL.getCode(), ResponseCode.ASSET_CASE_INFO_IS_NULL.getMsg());
        }
        //获取用户信息
        SysUserBO userBO = UserContext.get();
        AssetCaseInfoExample assetCaseInfoExample = new AssetCaseInfoExample();
        AssetCaseInfoExample.Criteria criteria = assetCaseInfoExample.createCriteria();
        // 部门
        if (userRoleDataAuthManger.isDataAuthDepartment()) {
            List<String> dataAuthCompanyCode = userBO.getDataAuthCompanyCode();
            if (CollectionUtils.isEmpty(dataAuthCompanyCode)) {
                throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_IS_NULL.getCode(), ResponseCode.ASSET_CASE_INFO_IS_NULL.getMsg());
            }
            criteria.andCompanyCodeIn(dataAuthCompanyCode);
        }
        // 查询条件
        buildAssetCaseInfoCriteria(req, criteria);
        //获取对应的案件
        List<AssetCaseCountBo> assetCaseCountBos = assetCaseInfoDAO.selectCaseSendSmsCountByExample(assetCaseInfoExample);
        //因为前端是必须选择案件状态的，按道理来说就一条数据，但是以防万一
        if(CollectionUtils.isEmpty(assetCaseCountBos)){
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_IS_NULL.getCode(), ResponseCode.ASSET_CASE_INFO_IS_NULL.getMsg());
        }
        AssetCaseCountBo assetCaseCountBo = assetCaseCountBos.get(0);
        // 判断打标状态
        Set<String> tagStatusSet = assetCaseCountBos.stream().map(AssetCaseCountBo::getTagStatus).collect(Collectors.toSet());
        if(tagStatusSet.size() > 1 || !tagStatusSet.contains(TagStatus.SUCCESS.getCode())){
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_TAG_STATUS_NOT_SUC.getCode(), ResponseCode.ASSET_CASE_INFO_TAG_STATUS_NOT_SUC.getMsg());
        }
        // 判断案件状态
        Set<String> caseStatusSet = assetCaseCountBos.stream().map(AssetCaseCountBo::getCaseStatus).collect(Collectors.toSet());
        if(caseStatusSet.size() != 1 || !caseStatusSet.contains(AssetCaseStatus.TO_SEND_TRANSFER_MSG.getCode())){
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_SMS_STATUS_ERROR.getCode(), ResponseCode.ASSET_CASE_INFO_SMS_STATUS_ERROR.getMsg());
        }
        if(assetCaseCountBo.getCaseCount() == 0){
            log.debug("sendMultipleCaseCount:req:{} is not exist", req);
           throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_IS_NULL.getCode(), ResponseCode.ASSET_CASE_INFO_IS_NULL.getMsg());
        }
        //构建
        AssetBatchInfo assetBatchInfo = assetBatchInfoDAO.selectByBatchNo(batchNo);
        AssetSendMultipleCaseSmsCountResp assetSendMultipleCaseSmsCountResp = new AssetSendMultipleCaseSmsCountResp();
        assetSendMultipleCaseSmsCountResp.setBatchNo(assetBatchInfo.getBatchNo());
        assetSendMultipleCaseSmsCountResp.setCaseCount(assetCaseCountBo.getCaseCount());
        assetSendMultipleCaseSmsCountResp.setCaseStatus(assetCaseCountBo.getCaseStatus());
        AssetCaseStatus caseStatus = AssetCaseStatus.getByCode(assetCaseCountBo.getCaseStatus());
        //案件状态
        if(Objects.nonNull(caseStatus)){
            assetSendMultipleCaseSmsCountResp.setCaseStatusDesc(caseStatus.getDesc());
        }
        assetSendMultipleCaseSmsCountResp.setCustomerCount(assetCaseCountBo.getCustomerCount());
        String transferSubject = assetBatchInfo.getTransferSubject();
        assetSendMultipleCaseSmsCountResp.setTransferSubject(transferSubject);
        if(Objects.nonNull(transferSubject)){
            // 债转主体
            String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(transferSubject);
            assetSendMultipleCaseSmsCountResp.setTransferSubjectDesc(transferSubjectDesc);
        }
        assetSendMultipleCaseSmsCountResp.setTotalUnpaidAmt(assetCaseCountBo.getTotalUnpaidAmt());
        assetSendMultipleCaseSmsCountResp.setTotalUnpaidPrincipal(assetCaseCountBo.getTotalUnpaidPrincipal());

        //取一个案件来获取短信模板
        // 根据债转主体、批次状态获取短信模板配置
        List<SmsTemplateConfig> smsTemplateConfigs = smsManger.getSmsTemplateConfigs(assetBatchInfo.getTransferSubject(), AssetCaseStatus.TO_SEND_TRANSFER_MSG.getCode());
        if (CollectionUtils.isEmpty(smsTemplateConfigs)) {
            throw new CjjClientException(ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getCode(), ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getMsg());
        }
        // 转换
        List<SmsTemplateVO> smsTemplateVO = smsRecordConverter.toSmsTemplateVO(smsTemplateConfigs);
        assetSendMultipleCaseSmsCountResp.setSmsTemplates(smsTemplateVO);
        return assetSendMultipleCaseSmsCountResp;
    }

    /**
     * 案件打包统计
     * @param req AssetCaseInfoQueryReq
     * @return AssetCaseCountResp
     */
    public AssetCaseCountResp casePacketCount(AssetCaseInfoQueryReq req) {
        // 数据权限
        if (userRoleDataAuthManger.isDataAuthSelf()) {
            log.debug("casePacketCount:req:{} isDataAuthSelf ture", req);
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_IS_NULL.getCode(), ResponseCode.ASSET_CASE_INFO_IS_NULL.getMsg());
        }
        // 用户信息
        SysUserBO userBO = UserContext.get();
        // 条件
        AssetCaseInfoExample assetCaseInfoExample = new AssetCaseInfoExample();
        AssetCaseInfoExample.Criteria criteria = assetCaseInfoExample.createCriteria();
        // 部门
        if (userRoleDataAuthManger.isDataAuthDepartment()) {
            List<String> dataAuthCompanyCode = userBO.getDataAuthCompanyCode();
            if (CollectionUtils.isEmpty(dataAuthCompanyCode)) {
                log.debug("casePacketCount:req:{} dataAuthCompanyCode is null", req);
                throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_IS_NULL.getCode(), ResponseCode.ASSET_CASE_INFO_IS_NULL.getMsg());
            }
            criteria.andCompanyCodeIn(dataAuthCompanyCode);
        }
        //案件状态必须是INIT
        req.setCaseStatus(AssetCaseStatus.INIT.getCode());
        buildAssetCaseInfoCriteria(req, criteria);
        List<AssetCaseCountBo> assetCaseCountBos = assetCaseInfoDAO.selectCasePacketByExample(assetCaseInfoExample);
        //因为是要求是一个债权主体下的数据汇总，所以只会有一个
        if (CollectionUtils.isEmpty(assetCaseCountBos)) {
            log.debug("casePacketCount:req:{} assetCaseCountBos is null", req);
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_IS_NULL.getCode(), ResponseCode.ASSET_CASE_INFO_IS_NULL.getMsg());
        }
        if(assetCaseCountBos.size() > 1){
            log.debug("casePacketCount:req:{} assetCaseCountBos have many", req);
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_HAVE_MANY_TRANSFER_SUBJECT.getCode(), ResponseCode.ASSET_CASE_INFO_HAVE_MANY_TRANSFER_SUBJECT.getMsg());
        }
        AssetCaseCountBo assetCaseCountBo = assetCaseCountBos.get(0);
        //有特殊情况，存在只有一条数据，但是对象的字段为空
        if(assetCaseCountBo.getCaseCount() == 0){
            log.debug("casePacketCount:req:{} is not exist", req);
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_IS_NULL.getCode(), ResponseCode.ASSET_CASE_INFO_IS_NULL.getMsg());
        }
        if(StringUtils.isEmpty(assetCaseCountBo.getTransferSubject())){
            log.debug("casePacketCount:req:{} transferSubject is null", req);
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_NO_HAVE_TRANSFER_SUBJECT.getCode(), ResponseCode.ASSET_CASE_INFO_NO_HAVE_TRANSFER_SUBJECT.getMsg());
        }
        //构建返回结果
        AssetCaseCountResp assetCaseCountResp = new AssetCaseCountResp();
        // 案件数量
        assetCaseCountResp.setCaseCount(assetCaseCountBo.getCaseCount());
        // 客户数量
        assetCaseCountResp.setCustomerCount(assetCaseCountBo.getCustomerCount());
        // 资产总额
        assetCaseCountResp.setTotalUnpaidAmt(assetCaseCountBo.getTotalUnpaidAmt());
        // 债权主体
        assetCaseCountResp.setTransferSubject(assetCaseCountBo.getTransferSubject());
        // 债转本金总额
        assetCaseCountResp.setTotalUnpaidPrincipal(assetCaseCountBo.getTotalUnpaidPrincipal());
        // 债转主体中文
        String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(assetCaseCountBo.getTransferSubject());
        assetCaseCountResp.setTransferSubjectDesc(transferSubjectDesc);
        return assetCaseCountResp;
    }

    /**
     * 案件打包
     *
     * @param req AssetCasePacketReq
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void casePacket(AssetCasePacketReq req) {
        //修改人信息
        SysUserBO userBO = UserContext.get();
        String realName = userBO.getRealName();
        log.debug("casePacket:req:{},user:{}", req, realName);
        //先再次校验案件汇总信息是否正确
        AssetCaseCountResp checkResp = casePacketCount(req);
        String transferSubject = checkResp.getTransferSubject();
        String reqTransferSubject = req.getTransferSubject();
        if(!checkResp.getCaseCount().equals(req.getCaseCount())
                || !checkResp.getCustomerCount().equals(req.getCustomerCount())
                || checkResp.getTotalUnpaidAmt().compareTo(req.getTotalUnpaidAmt()) !=0
                || checkResp.getTotalUnpaidPrincipal().compareTo(req.getTotalUnpaidPrincipal()) !=0
                || !transferSubject.equals(reqTransferSubject)
        ){
            log.debug("casePacket:checkResp and req is not equal,checkResp:{},req:{}", checkResp, req);
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_DOUBLE_CHECK_ERROR.getCode(), ResponseCode.ASSET_CASE_INFO_DOUBLE_CHECK_ERROR.getMsg());
        }
        String key = RedisLockKey.ASSET_CASE_INFO_PACKET.getCode() + req.getPacketBatchNo();
        boolean res = distributedLock.tryLock(key);
        if(!res){
            log.debug("casePacket:tryLock fail,key:{}", key);
            throw new CjjClientException(ResponseCode.ASSET_PACKET_LOCK_ERROR.getCode(), ResponseCode.ASSET_PACKET_LOCK_ERROR.getMsg());
        }
        try {
            //再次判断资产包是否为待封包
            AssetBatchInfo assetBatchInfo = assetBatchInfoDAO.selectByBatchNo(req.getPacketBatchNo());
            if(Objects.isNull(assetBatchInfo)){
                log.debug("casePacket:assetBatchInfo is null,batchNo:{}", req.getPacketBatchNo());
                throw new CjjClientException(ResponseCode.ASSET_BATCH_INFO_IS_NULL.getCode(), ResponseCode.ASSET_BATCH_INFO_IS_NULL.getMsg());
            }
            if(!AssetBatchStatus.WAIT_PACKET.getCode().equals(assetBatchInfo.getBatchStatus())){
                log.debug("casePacket:assetBatchInfo status is not WAIT_PACKET,batchNo:{}", req.getPacketBatchNo());
                throw new CjjClientException(ResponseCode.ASSET_BATCH_INFO_STATUS_NO_WAIT_SOLD.getCode(), ResponseCode.ASSET_BATCH_INFO_STATUS_NO_WAIT_SOLD.getMsg());
            }
            //再次判断资产包和债权主体是否一致
            if(!reqTransferSubject.equals(assetBatchInfo.getTransferSubject())){
                log.debug("casePacket:assetBatchInfo transferSubject is not equal req transferSubject,batchNo:{},reqTransferSubject:{},assetBatchInfoTransferSubject:{}",
                        req.getPacketBatchNo(), reqTransferSubject, assetBatchInfo.getTransferSubject());
                throw new CjjClientException(ResponseCode.ASSET_BATCH_INFO_TRANSFER_SUBJECT_NO_EQUAL_REQ_TRANSFER_SUBJECT.getCode(), ResponseCode.ASSET_BATCH_INFO_TRANSFER_SUBJECT_NO_EQUAL_REQ_TRANSFER_SUBJECT.getMsg());
            }
            //然后重新获取查询规则下的案件信息
            //案件状态必须是INIT
            req.setCaseStatus(AssetCaseStatus.INIT.getCode());
            //获取对应的orderNos
            List<String> orderNos = this.getOrderNoBySelectParam(req);
            if(CollectionUtils.isEmpty(orderNos)){
                log.debug("casePacket:caseInfos is empty,req:{}", req);
                throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_IS_NULL.getCode(), ResponseCode.ASSET_CASE_INFO_IS_NULL.getMsg());
            }

            // 修改案件状态为待售和初始化
            assetCaseInfoManager.manualGenerateBatch(assetBatchInfo, orderNos, realName);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 全部案件池案件详情
     *
     * @param orderNo      订单号
     * @param caseListType 案件池类型
     * @return AssetCaseDetailInfoResp
     */
    public AssetCaseDetailInfoResp detail(String orderNo, CaseListType caseListType) {
        AssetCaseDetailInfoResp assetCaseDetailInfoResp = new AssetCaseDetailInfoResp();
        //先根据orderNo获取对应数据
        AssetCaseMergeInfo assetCaseMergeInfo = assetCaseMergeInfoDAO.selectByOrderNo(orderNo);
        if (Objects.isNull(assetCaseMergeInfo)) {
            log.debug("detail:orderNo:{} assetCaseMergeInfo is null", orderNo);
            return assetCaseDetailInfoResp;
        }
        // 状态
        //判断是什么类型的案件池
        assetCaseAuthManager.checkCaseAuth(assetCaseMergeInfo.getCompanyCode(), assetCaseMergeInfo.getCaseStatus(), caseListType);
        //转换对象
        assetCaseDetailInfoResp = assetCaseInfoConverter.assetCaseMergeInfo2AssetCaseDetailInfoResp(assetCaseMergeInfo);
        //转换名称
        String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(assetCaseMergeInfo.getSubMai());
        assetCaseDetailInfoResp.setSubMai(transferSubjectDesc);
        return assetCaseDetailInfoResp;
    }

    /**
     * 案件的出让记录
     * @param orderNo orderNo
     * @param pageNum pageNum
     * @param pageSize pageSize
     * @return PageResp<AssetCaseTurnRecordResp>
     */
    public PageResp<AssetCaseTurnRecordResp> queryTurnRecordAll(String orderNo, int pageNum, int pageSize) {
        //判断案件是否存在
        AssetCaseInfo assetCaseInfo = assetCaseInfoDAO.selectByOrderNo(orderNo);
        if(Objects.isNull(assetCaseInfo)){
            return PageResp.empty();
        }
        //判断用户是否有权限
        assetCaseAuthManager.checkCaseAuth(assetCaseInfo.getCompanyCode(), assetCaseInfo.getCaseStatus(), CaseListType.ALL);
        //获取出让记录
        try(Page<AssetCaseTurnRecord> page = PageHelper.startPage(pageNum, pageSize)){
            AssetCaseTurnRecordExample assetCaseTurnRecordExample = new AssetCaseTurnRecordExample();
            AssetCaseTurnRecordExample.Criteria criteria = assetCaseTurnRecordExample.createCriteria();
            criteria.andOrderNoEqualTo(orderNo);
            assetCaseTurnRecordExample.setOrderByClause("created_at desc");
            List<AssetCaseTurnRecord> assetCaseTurnRecords = assetCaseTurnRecordDAO.selectByExample(assetCaseTurnRecordExample);
            if(CollectionUtils.isEmpty(assetCaseTurnRecords)){
                return PageResp.empty();
            }
            //转换
            List<AssetCaseTurnRecordResp> turnRecordResps = assetCaseTurnRecords.stream().map(assetCaseTurnRecordConverter::assetCaseTurnRecord2AssetCaseTurnRecordResp).collect(Collectors.toList());
            return PageResp.of(page.getTotal(), page.getPages(), turnRecordResps);
        }
    }

    /**
     * 案件的阶段计划
     * @param orderNo orderNo
     * @param caseListType caseListType
     * @return List<AssetCaseStagePlanResp>
     */
    public List<AssetCaseStagePlanResp> queryAssetCaseStagePlanResp(String orderNo, CaseListType caseListType) {
        List<AssetCaseStagePlanResp> assetCaseStagePlanResps = new ArrayList<>();
        //判断案件是否存在
        AssetCaseInfo assetCaseInfo = assetCaseInfoDAO.selectByOrderNo(orderNo);
        if(Objects.isNull(assetCaseInfo)){
            return assetCaseStagePlanResps;
        }
        //判断用户是否有权限
        assetCaseAuthManager.checkCaseAuth(assetCaseInfo.getCompanyCode(), assetCaseInfo.getCaseStatus(), caseListType);
        //获取数据
        List<AssetRepayInfo> assetRepayInfos = assetRepayInfoDAO.selectListByOrderNo(orderNo);
        if(CollectionUtils.isEmpty(assetRepayInfos)){
            return assetCaseStagePlanResps;
        }
        //数据转换
        return assetRepayInfos.stream().map(assetRepayInfoConverter::assetRepayInfo2AssetCaseStagePlanResp).collect(Collectors.toList());
    }

    /**
     * 案件的legal证据
     * @param orderNo orderNo
     * @param caseListType caseListType
     * @return List<AssetEvidenceInfoResp>
     */
    public List<AssetEvidenceInfoResp> queryAssetEvidenceInfo(String orderNo, CaseListType caseListType) {
        List<AssetEvidenceInfoResp> resps = new ArrayList<>();
        //判断案件是否存在
        AssetCaseInfo assetCaseInfo = assetCaseInfoDAO.selectByOrderNo(orderNo);
        if(Objects.isNull(assetCaseInfo)){
            return resps;
        }
        //判断用户是否有权限
        assetCaseAuthManager.checkCaseAuth(assetCaseInfo.getCompanyCode(), assetCaseInfo.getCaseStatus(), caseListType);
        // 本地材料完整性补充
        try {
            this.autoLocalEvidenceInfoFix(orderNo, assetCaseInfo);
        } catch (Exception e) {
            log.warn("本地证据材料补充异常 orderNo{}", orderNo, e);
        }

        List<AssetEvidenceInfo> assetEvidenceInfos = assetEvidenceInfoDAO.selectListByOrderNo(orderNo);
        if(CollectionUtils.isEmpty(assetEvidenceInfos)){
            return resps;
        }
        return assetEvidenceInfos.stream().map(assetEvidenceInfoConverter::assetEvidenceInfo2LawEvidenceInfoResp).collect(Collectors.toList());
    }

    /**
     * 本地证据列表修复
     * 若本地缺失需要从线上获取存本地
     *
     * @param orderNo     the order no
     * @param assetCaseInfo assetCaseInfo
     * @throws IOException the io exception
     */
    public void autoLocalEvidenceInfoFix(String orderNo, AssetCaseInfo assetCaseInfo) throws IOException {
        List<AssetEvidenceInfo> assetEvidenceInfoList = assetEvidenceInfoDAO.selectListByOrderNo(orderNo);
        List<String> fileTypesList;
        if (CollectionUtils.isEmpty(assetEvidenceInfoList)) {
            fileTypesList = new ArrayList<>();
        } else {
            fileTypesList = assetEvidenceInfoList.stream().filter(i -> Objects.nonNull(AssetEvidenceFileType.getByCode(i.getFileType()))).map(AssetEvidenceInfo::getFileType).collect(Collectors.toList());
        }
        for (AssetEvidenceFileType assetEvidenceFileType : AssetEvidenceFileType.values()) {
            if (CollectionUtils.isEmpty(fileTypesList) || !fileTypesList.contains(assetEvidenceFileType.name())) {
                assetFetchEvidenceFileService.fetchEvidenceFile(assetEvidenceFileType, assetCaseInfo);
            }
        }
    }

    /**
     * 下载
     * @param response response
     * @param id id
     * @param caseListType caseListType
     * @param logOperation logOperation
     */
    public void downloadAssetEvidence(HttpServletResponse response, Long id, CaseListType caseListType, LogOperation logOperation) {
        AssetEvidenceInfo evidenceInfo = assetEvidenceInfoDAO.selectByPrimaryKey(id);
        if (Objects.isNull(evidenceInfo)) {
            throw new CjjClientException(ResponseCode.CASE_ASSET_EVIDENCE_DOWNLOAD_ERROR.getCode(), ResponseCode.CASE_ASSET_EVIDENCE_DOWNLOAD_ERROR.getMsg());
        }
        // 案件权限check
        String orderNo = evidenceInfo.getOrderNo();
        AssetCaseInfo assetCaseInfo = assetCaseInfoDAO.selectByOrderNo(orderNo);
        if (Objects.isNull(assetCaseInfo)) {
            throw new CjjClientException(ResponseCode.CASE_NOT_EXISTS.getCode(), ResponseCode.CASE_NOT_EXISTS.getMsg());
        }
        assetCaseAuthManager.checkCaseAuth(assetCaseInfo.getCompanyCode(), assetCaseInfo.getCaseStatus(), caseListType);
        String fileType = evidenceInfo.getFileType();
        AssetEvidenceFileType assetEvidenceFileType = AssetEvidenceFileType.getByCode(fileType);
        // 操作日志
        Map<String, String> param = new HashMap<>(2);
        param.put("orderNo", orderNo);
        param.put("fileType", fileType);
        operationLogManger.addOperationLog(logOperation, param);
        //获取证据材料
        byte[] bytes;
        try {
            bytes = assetFetchEvidenceFileService.fetchEvidenceFileLocal(evidenceInfo);
        } catch (Exception e) {
            log.warn("downloadAssetEvidence：获取材料异常,orderNo:{}", orderNo, e);
            throw new CjjClientException(ResponseCode.CASE_ASSET_EVIDENCE_DOWNLOAD_ERROR.getCode(), ResponseCode.CASE_ASSET_EVIDENCE_DOWNLOAD_ERROR.getMsg());
        }
        if (Objects.isNull(bytes) || bytes.length == 0) {
            log.debug("downloadAssetEvidence：获取材料为空,orderNo:{}", orderNo);
            throw new CjjClientException(ResponseCode.CASE_ASSET_EVIDENCE_DOWNLOAD_ERROR.getCode(), ResponseCode.CASE_ASSET_EVIDENCE_DOWNLOAD_ERROR.getMsg());
        }
        try {
            OutputStream out = response.getOutputStream();
            // 设置响应头
            response.reset();
            response.setContentType("application/octet-stream; charset=utf-8");
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(assetEvidenceFileType.getFileName(), "utf-8"));
            // 写入数据
            out.write(bytes);
            out.flush();
        } catch (Exception e) {
            log.error("downloadAssetEvidence：数据流写入异常,orderNo:{}", orderNo, e);
            throw new CjjClientException(ResponseCode.CASE_ASSET_EVIDENCE_DOWNLOAD_ERROR.getCode(), ResponseCode.CASE_ASSET_EVIDENCE_DOWNLOAD_ERROR.getMsg());
        }
    }

    /**
     * 案件基本信息
     * @param orderNo orderNo
     * @param caseListType caseListType
     * @return AssetCaseBaseInfoResp
     */
    public AssetCaseBaseInfoResp base(String orderNo, CaseListType caseListType) {
        AssetCaseBaseInfoResp resp = new AssetCaseBaseInfoResp();
        //先根据orderNo获取对应数据
        AssetCaseMergeInfo assetCaseMergeInfo = assetCaseMergeInfoDAO.selectBaseByOrderNo(orderNo);
        if (Objects.isNull(assetCaseMergeInfo)) {
            log.debug("base:orderNo:{} assetCaseMergeInfo is null", orderNo);
            return resp;
        }
        // 状态
        //判断是什么类型的案件池
        assetCaseAuthManager.checkCaseAuth(assetCaseMergeInfo.getCompanyCode(), assetCaseMergeInfo.getCaseStatus(), caseListType);
        //转换对象
        resp = assetCaseInfoConverter.assetCaseMergeInfo2AssetCaseBaseInfoResp(assetCaseMergeInfo);
        return resp;
    }

    /**
     * 根据还款消息
     * @param enhanceDetails enhanceDetails
     * @param repayDetailList repayDetailList
     */
    public void updateByPayOffCase(List<PlanRepayEnhanceDetail> enhanceDetails, List<PlanRepayDetail> repayDetailList) {
        //获取订单号
        List<String> orderNoList = enhanceDetails.stream().map(PlanRepayEnhanceDetail::getOrderNo).collect(Collectors.toList());
        //获取资产案件
        ArrayList<String> caseStatusList = Lists.newArrayList(AssetCaseStatus.INIT.getCode(), AssetCaseStatus.WAIT_PACKET.getCode());

        //查询条件
        AssetCaseInfoExample assetCaseInfoExample = new AssetCaseInfoExample();
        AssetCaseInfoExample.Criteria criteria = assetCaseInfoExample.createCriteria();
        criteria.andOrderNoIn(orderNoList).andCaseStatusIn(caseStatusList);
        List<AssetCaseInfo> assetCaseInfos = assetCaseInfoDAO.selectByExample(assetCaseInfoExample);
        //再判断一次，以防案件的状态已经被修改
        if(CollectionUtils.isEmpty(assetCaseInfos)){
            log.debug("payOffCase:assetCaseInfos is empty,orderNoList:{}", orderNoList);
            return;
        }
        //将 repayDetailList 按 stagePlanNo 分组，避免在循环中重复遍历
        Map<String, PlanRepayDetail> repayDetailMap = CollectionUtils.isEmpty(repayDetailList)
                ? Collections.emptyMap()
                : repayDetailList.stream().collect(Collectors.toMap(PlanRepayDetail::getStagePlanNo, detail -> detail, (v1, v2) -> v1));
        //只需要过滤后的数据
        List<PlanRepayEnhanceDetail> newList = enhanceDetails.stream().filter(data -> assetCaseInfos.stream().anyMatch(assetCaseInfo -> assetCaseInfo.getOrderNo().equals(data.getOrderNo()))).collect(Collectors.toList());
        //newList再根据orderNo进行分组
        Map<String, List<PlanRepayEnhanceDetail>> newListMap = newList.stream().collect(Collectors.groupingBy(PlanRepayEnhanceDetail::getOrderNo));
        //for循环newListMap
        newListMap.forEach((orderNo, list) -> {
            BillInfoByConditionReq req = new BillInfoByConditionReq();
            req.setTenantCode(Tenant.SHUHE.getCode());
            req.setLoanNos(Arrays.asList(orderNo));
            req.setRange("T");
            TnqBillRespFeignV2 tnqBillRespFeignV2 = null;
            LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = null;
            try {
                tnqBillRespFeignV2 = collectionChannelFeignClient.getBillInfoByCondition(req);
                if (tnqBillRespFeignV2 != null) {
                    List<LoanInfoNewItemFeignV2> loanList = tnqBillRespFeignV2.getLoanList();
                    if (CollectionUtils.isNotEmpty(loanList)) {
                        loanInfoNewItemFeignV2 = loanList.get(0);
                    }
                }
            } catch (Exception e) {
                //获取失败 不影响主流程
                log.warn("updateByPayOffCase:获取tnqBillRespFeignV2失败,orderNo:{}", orderNo, e);
            }
            for(PlanRepayEnhanceDetail data : list) {
                // 从 repayDetailMap 中获取对应的 PlanRepayDetail
                PlanRepayDetail planRepayDetail = repayDetailMap.get(data.getStagePlanNo());
                assetCaseInfoManager.updatePayInfo(data, loanInfoNewItemFeignV2, planRepayDetail);
            }
            //然后再更新案件信息
            updateCaseInfo(tnqBillRespFeignV2, orderNo);
        });
        //最后根据assetCaseInfos是否有batchNo，判断是否更新批次包
        //根据 batchNo进行分组
        Map<String, List<AssetCaseInfo>> batchNoMap = assetCaseInfos.stream()
                .filter(item -> {
                    if (item.getBatchNo() != null && StringUtils.isNotEmpty(item.getBatchNo())){
                        return true;
                    }
                    return false;
                })
                .collect(Collectors.groupingBy(AssetCaseInfo::getBatchNo));
        //遍历
        batchNoMap.forEach((batchNo, assetCaseInfoList)->{
            try {
                //获取assetCaseInfoList的orderNo的集合
                List<String> orderNos = assetCaseInfoList.stream().map(AssetCaseInfo::getOrderNo).collect(Collectors.toList());
                assetCaseInfoManager.updateAssetBatchInfo(batchNo, orderNos);
            } catch (Exception e) {
                log.warn("payOffCase:updateByPayOffCase error,batchNo:{},assetCaseInfoList:{}", batchNo, assetCaseInfoList, e);
            }
        });
    }

    /**
     * 更新案件信息
     *
     * @param tnqBillRespFeignV2 tnqBillRespFeignV2
     */
    private void updateCaseInfo(TnqBillRespFeignV2 tnqBillRespFeignV2, String orderNo) {
        //如果tnqBillRespFeignV2为空，则跳过
        if (tnqBillRespFeignV2 == null) {
            log.debug("updateCaseInfo:tnqBillRespFeignV2 is null,orderNo:{}", orderNo);
            return;
        }
        List<LoanInfoNewItemFeignV2> loanList = tnqBillRespFeignV2.getLoanList();
        if (CollectionUtils.isEmpty(loanList)) {
            log.debug("updateCaseInfo:loanList is empty,orderNo:{}", orderNo);
            return;
        }
        //获取caseInfo
        AssetCaseInfo assetCaseInfo = assetCaseInfoDAO.selectByOrderNo(orderNo);

        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = loanList.get(0);
        List<LoanTermNewItemFeignV2> termList = loanInfoNewItemFeignV2.getTermList();
        if (CollectionUtils.isNotEmpty(termList)) {
            //记录termStatus为S 的term数量
            long count = termList.stream().filter(terms -> (terms.getTermStatus().equals(TermStatus.S))).count();
            assetCaseInfo.setPayOffCnt((int) count);
            //剩余本金
            Integer overDuePrin = 0;
            //剩余利息
            Integer overDueInt = 0;
            //剩余担保费
            Integer overDueGuarFee = 0;
            //剩余罚息
            Integer overDuePenalty = 0;
            //剩余滞纳金
            Integer overDueLateFee = 0;
            for (LoanTermNewItemFeignV2 term : termList) {
                List<LoanBnpNewItemFeignV2> bnpList = term.getBnpList();
                if (CollectionUtils.isNotEmpty(bnpList)){
                   for (LoanBnpNewItemFeignV2 bnp : bnpList) {
                       String bnpType = bnp.getBnpType();
                       if (StringUtils.isNotEmpty(bnpType)){
                           switch (bnpType) {
                               case "PRINCIPAL":
                                   Integer principal = bnp.getUnpaidAmt();
                                   if (principal != null) {
                                       overDuePrin += principal;
                                   }
                                   break;
                               case "INTEREST":
                                   Integer interest = bnp.getUnpaidAmt();
                                   if (interest != null) {
                                       overDueInt += interest;
                                   }
                                   break;
                               case "GUARANTEE_FEE":
                                   Integer guarantee_fee = bnp.getUnpaidAmt();
                                   if (guarantee_fee != null) {
                                       overDueGuarFee += guarantee_fee;
                                   }
                                   break;
                               case "PENALTY":
                                   Integer penalty = bnp.getUnpaidAmt();
                                   if (penalty != null) {
                                       overDuePenalty += penalty;
                                   }
                                   break;
                               case "LATE_FEE":
                                   Integer late_fee = bnp.getUnpaidAmt();
                                   if (late_fee != null) {
                                       overDueLateFee += late_fee;
                                   }
                                   break;
                               default: break;
                           }
                       }
                   }
                }
            }
            //赋值前，需要把分改为元
            //剩余本金
            assetCaseInfo.setLftRepPrc(BigDecimal.valueOf(overDuePrin).divide(new BigDecimal(100)));
            //剩余利息
            assetCaseInfo.setLftRepInt(BigDecimal.valueOf(overDueInt).divide(new BigDecimal(100)));
            //剩余担保费
            assetCaseInfo.setLftRepGuaFee(BigDecimal.valueOf(overDueGuarFee).divide(new BigDecimal(100)));
            //剩余罚息
            assetCaseInfo.setLftRepIts(BigDecimal.valueOf(overDuePenalty).divide(new BigDecimal(100)));
            //剩余滞纳金
            assetCaseInfo.setLftRepLatFee(BigDecimal.valueOf(overDueLateFee).divide(new BigDecimal(100)));
        }
        assetCaseInfoDAO.updateByPrimaryKeySelective(assetCaseInfo);
    }

}
