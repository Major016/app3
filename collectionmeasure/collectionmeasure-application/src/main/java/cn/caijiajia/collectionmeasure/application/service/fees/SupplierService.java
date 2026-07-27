package cn.caijiajia.collectionmeasure.application.service.fees;

import cn.caijiajia.accountingconfig.common.req.settlerule.UpdateChannelRep;
import cn.caijiajia.accountingconfig.feignclient.SettleRuleConfigFeignClient;
import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.PartETag;
import cn.caijiajia.collectionmeasure.application.config.Configs;
import cn.caijiajia.collectionmeasure.application.converter.fees.FeeSupplierAccountInfoConverter;
import cn.caijiajia.collectionmeasure.application.converter.fees.FeeSupplierBasicInfoConverter;
import cn.caijiajia.collectionmeasure.application.converter.fees.FeeSupplierContactInfoConverter;
import cn.caijiajia.collectionmeasure.application.utils.DateUtils;
import cn.caijiajia.collectionmeasure.application.utils.OssUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.ResponseCode;
import cn.caijiajia.collectionmeasure.domain.enums.SupplierStatusEnum;
import cn.caijiajia.collectionmeasure.domain.enums.SupplierTypeEnum;
import cn.caijiajia.collectionmeasure.dto.req.*;
import cn.caijiajia.collectionmeasure.dto.resp.*;
import cn.caijiajia.collectionmeasure.infrastructure.dao.FeeAccountInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.FeeAttachmentsInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.FeeSupplierBasicInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.FeeSupplierContactInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.*;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.oaplus.common.v2.request.srm.supplier.SupplierListReq;
import cn.caijiajia.oaplus.common.v2.request.srm.supplier.SupplierModel;
import cn.caijiajia.oaplus.common.v2.request.srm.supplier.vo.SupplierDetailVo;
import cn.caijiajia.oaplus.feignclient.OaplusSupplierFeignClient;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2023/09/08
 */
@Service
@Slf4j
public class SupplierService {

    @Resource
    private FeeSupplierBasicInfoDAO feeSupplierBasicInfoDao;
    @Resource
    private FeeSupplierBasicInfoConverter supplierBasicInfoConverter;
    @Resource
    private FeeSupplierContactInfoConverter supplierContactInfoConverter;
    @Resource
    private FeeSupplierContactInfoDAO supplierContactInfoDAO;
    @Resource
    private FeeSupplierAccountInfoConverter supplierAccountInfoConverter;
    @Resource
    private FeeAccountInfoDAO accountInfoDAO;
    @Resource
    private RedisClient redisClient;
    @Autowired
    private OssService ossService;
    @Resource
    private FeeAttachmentsInfoDAO attachmentsInfoDAO;
    @Resource
    private OaplusSupplierFeignClient supplierFeignClient;
    @Resource
    private SettleRuleConfigFeignClient settleRuleConfigFeignClient;
    /**
     * 桶名
     */
    @Value("${collectionmeasure.oss.bucketName}")
    private String bucketName;
    @Resource
    private OssUtil ossUtil;
    @Resource
    private Configs configs;
    /**
     * 供应商材料存储文件夹
     */
    public static final String SUPPLIER_MATERIAL_FOLD = "material/";
    private static final String UPLOAD_ID_REDIS_KEY = "collectionmeasure:part:upload:fileId:";
    private static final String UPLOAD_PART_LIST_KEY = "collectionmeasure:part:upload:list:";

    /**
     * 添加供应商
     *
     * @param supplierAddOrUpdateReq SupplierAddOrUpdateReq
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void addSupplier(SupplierAddOrUpdateReq supplierAddOrUpdateReq) {
        FeeSupplierBasicInfo feeSupplierBasicInfo = supplierBasicInfoConverter.toFeeSupplierBasicInfo(supplierAddOrUpdateReq.getSupplierBasicInfo());
        checkSupplierBasicInfo(supplierAddOrUpdateReq.getSupplierBasicInfo());
        feeSupplierBasicInfo.setCreatedBy(ParameterThreadLocal.getName());
        feeSupplierBasicInfo.setUpdatedBy(ParameterThreadLocal.getName());
        this.add(supplierAddOrUpdateReq,feeSupplierBasicInfo);
    }

    /**
     * 校验供应商
     * @param supplierBasicInfo SupplierBasicInfoReq
     */
    private void checkSupplierBasicInfo(SupplierBasicInfoReq supplierBasicInfo) {
        FeeSupplierBasicInfo feeSupplierBasicInfo = queryBasicInfoBySupplierCode(supplierBasicInfo.getSupplierCode());
        if (!Objects.isNull(feeSupplierBasicInfo)) {
            //供应商code不能重复
            throw new CjjClientException(ResponseCode.SUPPLIER_ERROR.getCode(), "供应商code不能重复");
        }
        if (!Objects.isNull(queryBasicInfoBySupplierShortName(supplierBasicInfo.getSupplierShortName()))) {
            //供应商简称不能重复
            throw new CjjClientException(ResponseCode.SUPPLIER_ERROR.getCode(), ResponseCode.SUPPLIER_ERROR.getMsg());
        }

        String registeredCapital = supplierBasicInfo.getRegisteredCapital();
        if (StringUtils.isNotBlank(registeredCapital)&&registeredCapital.contains(Constants.POINT)){
            String amountSub = registeredCapital.substring(registeredCapital.indexOf(Constants.POINT) + 1);
            if (amountSub.length() > 4) {
                throw new CjjClientException(ResponseCode.AMOUNT_IS_NOT_EXISTS.getCode(), "注册资金不能大于四位小数");
            }
        }
    }

    /**
     * 校验供应商
     * @param supplierCode          supplierCode
     * @param supplierShortName     supplierShortName
     * @param id                    id
     * @return Boolean
     */
    public Boolean checkSupplier(String supplierCode, String supplierShortName,Long id) {
        if(StringUtils.isNotBlank(supplierShortName)){
            FeeSupplierBasicInfoExample basicInfoExample = new FeeSupplierBasicInfoExample();
            FeeSupplierBasicInfoExample.Criteria criteria = basicInfoExample.createCriteria();
            if(id!=null){
                criteria.andIdNotEqualTo(id);
            }
            criteria.andSupplierShortNameEqualTo(supplierShortName);
            List<FeeSupplierBasicInfo> feeSupplierBasicInfos = feeSupplierBasicInfoDao.selectByExample(basicInfoExample);
            if (CollectionUtils.isNotEmpty(feeSupplierBasicInfos)){
                //供应商简称不能重复
                return Boolean.TRUE;
            }
        }
        if(StringUtils.isNotBlank(supplierCode)){
            FeeSupplierBasicInfoExample example = new FeeSupplierBasicInfoExample();
            FeeSupplierBasicInfoExample.Criteria criteria = example.createCriteria();
            criteria.andSupplierCodeEqualTo(supplierCode);
            if(id!=null){
                criteria.andIdNotEqualTo(id);
            }
            List<FeeSupplierBasicInfo> feeSupplierBasicInfoList = feeSupplierBasicInfoDao.selectByExample(example);
            if (CollectionUtils.isNotEmpty(feeSupplierBasicInfoList)){
                //供应商code不能重复
                return Boolean.TRUE;
            }
        }
        return Boolean.FALSE;
    }

    /**
     * 分页查询供应商
     * @param req SupplierPageReq
     * @return PageResponse<SupplierListResp>
     */
    public PageResponse<SupplierListResp> page(SupplierPageReq req) {
        Page<SupplierListResp> page = PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<SupplierListResp> res = feeSupplierBasicInfoDao.page(req);
        res.forEach(info->{
            List<String> newSupplierTypeList =new ArrayList<>();
            List<String> supplierTypeList = Arrays.stream(info.getSupplierType().split(",")).collect(Collectors.toList());
            supplierTypeList.forEach(type->{
                newSupplierTypeList.add(SupplierTypeEnum.getDesc(type).getDesc());
            });
            info.setSupplierType(StringUtils.join(newSupplierTypeList,","));
        });
        return PageResponse.of(page.getTotal(), page.getPages(), res);
    }

    /**
     * 查询供应商详情
     * @param supplierId supplierId
     * @return SupplierDetailsResp
     */
    public SupplierInfoResp querySupplierInfo(String supplierCode) {
        if (StringUtils.isEmpty(supplierCode)) {
            throw new CjjClientException(ResponseCode.SUPPLIER_ERROR.getCode(), "供应商code不能为空");
        }
        SupplierInfoResp supplierInfoResp = new SupplierInfoResp();
        FeeSupplierBasicInfo supplierBasicInfo = queryBasicInfoBySupplierCode(supplierCode);
        if (!Objects.isNull(supplierBasicInfo)) {
            SupplierInfoResp.BasicInfo basicInfo = supplierBasicInfoConverter.toFeeSupplierBasicInfoResp(supplierBasicInfo);
            supplierInfoResp.setBasicInfo(basicInfo);
        }

        FeeSupplierContactInfoExample contactInfoExample = new FeeSupplierContactInfoExample();
        contactInfoExample.createCriteria().andSupplierCodeEqualTo(supplierCode);
        List<FeeSupplierContactInfo> feeSupplierContactInfos = supplierContactInfoDAO.selectByExample(contactInfoExample);
        if (CollectionUtils.isNotEmpty(feeSupplierContactInfos)) {
            List<SupplierInfoResp.ContactInfoResp> feeSupplierContactInfoList = supplierContactInfoConverter.contactInfos(feeSupplierContactInfos);
            supplierInfoResp.setContactInfo(feeSupplierContactInfoList);
        }

        FeeSupplierAccountInfoExample accountInfoExample = new FeeSupplierAccountInfoExample();
        accountInfoExample.createCriteria().andSupplierCodeEqualTo(supplierCode);
        List<FeeSupplierAccountInfo> feeSupplierAccountInfos = accountInfoDAO.selectByExample(accountInfoExample);
        if (CollectionUtils.isNotEmpty(feeSupplierAccountInfos)) {
            List<SupplierInfoResp.AccountInfoResp> resp = supplierAccountInfoConverter.toAccountInfoResp(feeSupplierAccountInfos);
            supplierInfoResp.setAccountInfo(resp);
        }

        FeeAttachmentsInfoExample infoExample = new FeeAttachmentsInfoExample();
        infoExample.createCriteria().andBusinessCodeEqualTo(supplierCode)
                .andTypeEqualTo(String.valueOf(Constants.ONE));
        List<FeeAttachmentsInfo> feeAttachmentsInfos = attachmentsInfoDAO.selectByExample(infoExample);
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(feeAttachmentsInfos)) {
            List<SupplierInfoResp.AttachmentsInfo> attachmentsInfoList = feeAttachmentsInfos.stream().map(info -> SupplierInfoResp.AttachmentsInfo.builder().fileName(info.getFileName()).ossUrl(info.getOssUrl()).build()).collect(Collectors.toList());
            supplierInfoResp.setAttachmentsInfoList(attachmentsInfoList);
        }
        return supplierInfoResp;
    }

    /**
     * 更新供应商
     * @param supplierAddOrUpdateReq SupplierAddOrUpdateReq
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void updateSupplier(SupplierAddOrUpdateReq supplierAddOrUpdateReq) {
        try {
            String supplierCode = supplierAddOrUpdateReq.getSupplierBasicInfo().getSupplierCode();
            String supplierShortName = supplierAddOrUpdateReq.getSupplierBasicInfo().getSupplierShortName();
            //供应商简称变更调用 同步到统一结算
            FeeSupplierBasicInfo supplierBasicInfo = this.queryBasicInfoBySupplierCode(supplierCode);
            if(!supplierShortName.equals(supplierBasicInfo.getSupplierShortName())){
                try {
                    UpdateChannelRep updateChannelRep =new UpdateChannelRep();
                    updateChannelRep.setChannelType("POSTLOAN");
                    updateChannelRep.setChannelCode(supplierCode);
                    updateChannelRep.setChannelName(supplierShortName);
                    settleRuleConfigFeignClient.updateChannelInfo(updateChannelRep);
                }catch (Exception e){
                    log.warn("调用统一结算更新供应商信息异常", e);
                }
            }
            //修改供应商基本信息
            FeeSupplierBasicInfo feeSupplierBasicInfo = supplierBasicInfoConverter.toFeeSupplierBasicInfo(supplierAddOrUpdateReq.getSupplierBasicInfo());
            String supplierType = String.join(",", supplierAddOrUpdateReq.getSupplierBasicInfo().getSupplierType());
            feeSupplierBasicInfo.setSupplierType(supplierType);
            feeSupplierBasicInfo.setUpdatedBy(ParameterThreadLocal.getName());
            feeSupplierBasicInfo.setUpdatedAt(new Date());
            FeeSupplierBasicInfoExample example = new FeeSupplierBasicInfoExample();
            example.createCriteria().andSupplierCodeEqualTo(supplierCode);
            feeSupplierBasicInfoDao.updateByExampleSelective(feeSupplierBasicInfo, example);
            this.addOrUpdateContactInfoAndAccountInfo(supplierCode,supplierAddOrUpdateReq.getContactInfo(),supplierAddOrUpdateReq.getAccountInfoReq());
            this.saveFeeAttachmentsInfo(supplierAddOrUpdateReq.getSupplierBasicInfo().getSupplierCode(), String.valueOf(Constants.ONE), supplierAddOrUpdateReq.getAttachmentReq());
         }catch(Exception e) {
            log.error("供应商编辑异常e", e);
            throw new CjjClientException(ResponseCode.SUPPLIER_ERROR.getCode(), "供应商编辑异常");
        }
    }

    /**
     * 根据供应商code查询供应商基本信息
     * @param supplierCode supplierCode
     * @return FeeSupplierBasicInfo
     */
    public FeeSupplierBasicInfo queryBasicInfoBySupplierCode(String supplierCode) {
        FeeSupplierBasicInfoExample example = new FeeSupplierBasicInfoExample();
        example.createCriteria().andSupplierCodeEqualTo(supplierCode);
        List<FeeSupplierBasicInfo> feeSupplierBasicInfoList = feeSupplierBasicInfoDao.selectByExample(example);
        if (CollectionUtils.isNotEmpty(feeSupplierBasicInfoList)) {
            return feeSupplierBasicInfoList.get(0);
        }
        return null;
    }

    /**
     * 根据供应商简称查询供应商基本信息
     * @param supplierShortName supplierShortName
     * @return FeeSupplierBasicInfo
     */
    public FeeSupplierBasicInfo queryBasicInfoBySupplierShortName(String supplierShortName) {
        FeeSupplierBasicInfoExample example = new FeeSupplierBasicInfoExample();
        example.createCriteria().andSupplierShortNameEqualTo(supplierShortName);
        List<FeeSupplierBasicInfo> feeSupplierBasicInfoList = feeSupplierBasicInfoDao.selectByExample(example);
        if (CollectionUtils.isNotEmpty(feeSupplierBasicInfoList)) {
            return feeSupplierBasicInfoList.get(0);
        }
        return null;
    }

    /**
     * 根据供应商code查询供应商联系人信息
     * @param supplierCode supplierCode
     * @return List<FeeSupplierContactInfo>
     */
    public List<FeeSupplierContactInfo> querySupplierContactInfos(String supplierCode) {
        FeeSupplierContactInfoExample example = new FeeSupplierContactInfoExample();
        example.createCriteria().andSupplierCodeEqualTo(supplierCode);
        List<FeeSupplierContactInfo> feeSupplierContactInfoList = supplierContactInfoDAO.selectByExample(example);
        if (CollectionUtils.isNotEmpty(feeSupplierContactInfoList)) {
            return feeSupplierContactInfoList;
        }
        return Lists.newArrayList();
    }

    /**
     * 根据供应商code查询供应商账户信息
     * @param supplierCode supplierCode
     * @return List<FeeSupplierAccountInfo>
     */
    public List<FeeSupplierAccountInfo> querySupplierAccountInfos(String supplierCode) {
        FeeSupplierAccountInfoExample example = new FeeSupplierAccountInfoExample();
        example.createCriteria().andSupplierCodeEqualTo(supplierCode);
        List<FeeSupplierAccountInfo> feeSupplierContactInfoList = accountInfoDAO.selectByExample(example);
        if (CollectionUtils.isNotEmpty(feeSupplierContactInfoList)) {
            return feeSupplierContactInfoList;
        }
        return Lists.newArrayList();
    }

    /**
     * 上传附件
     * @param uploadAttachmentReq UploadAttachmentReq
     * @return CommonResult
     */
    public CommonResult uploadAttachment(UploadAttachmentReq uploadAttachmentReq) {
        String fileId = uploadAttachmentReq.getFileId();
        Integer currentPartNum = uploadAttachmentReq.getCurrentPartNum();
        Integer totalPart = uploadAttachmentReq.getTotalPart();
        Long partSize = uploadAttachmentReq.getPartSize();
        String fileName = fileId + "_" + uploadAttachmentReq.getFileName();
        String type = "1".equals(uploadAttachmentReq.getType()) ? "supplier/" : "reconciliation/";
        String fileOssPath = SUPPLIER_MATERIAL_FOLD + type + DateUtils.convert2Str(new Date(), DateUtils.YMD) + "/" + fileName;
        String uploadId = getUploadId(fileId, fileOssPath);
        List<PartETag> partTags = getPartEtags(fileId);

        try {
            try {
                AliyunVaultContext.setAccount(Constants.HUAN_BEI);
                PartETag currPartEtag = ossService.uploadPart(uploadId, bucketName, fileOssPath,
                        uploadAttachmentReq.getMultipartFile().getInputStream(), currentPartNum, partSize);
                partTags.add(currPartEtag);
            } catch (Exception e) {
                log.info("上传分片异常", e);
            } finally {
                AliyunVaultContext.removeAccount();
            }
            //全部完成上传
            if (currentPartNum.equals(totalPart)) {
                //step3. 进行文件合并
                try {
                    AliyunVaultContext.setAccount(Constants.HUAN_BEI);
                    if (ossService.completeMultipartUpload(bucketName, fileOssPath, uploadId, partTags)) {
                        //清理缓存
                        redisClient.delete(UPLOAD_ID_REDIS_KEY + fileId, UPLOAD_PART_LIST_KEY + fileId);
                        //返回文件路径
                        return CommonResult.ok(new UploadAttachmentResp(uploadAttachmentReq.getFileName(), fileOssPath));
                    } else {
                        return CommonResult.fail();
                    }
                } catch (Exception e) {
                    log.warn("oss分片合并文件异常", e);
                } finally {
                    AliyunVaultContext.removeAccount();
                }
            } else {
                //未完成，更新缓存信息
                redisClient.getRedisOps().opsForValue().set(UPLOAD_PART_LIST_KEY + fileId, JSON.toJSONString(partTags), 10L, TimeUnit.MINUTES);
                return CommonResult.ok();
            }
            return CommonResult.ok();
        } catch (Exception e) {
            log.error("fileOssPath:{}，第{}个分片上传失败", fileOssPath, currentPartNum, e);
            return CommonResult.fail();
        }
    }

    /**
     * 获取上传id
     * @param fileId fileId
     * @param fileOssPath fileOssPath
     * @return String
     */
    private String getUploadId(String fileId, String fileOssPath) {
        String uploadIdRedisKey = UPLOAD_ID_REDIS_KEY + fileId;
        String uploadId = redisClient.getRedisOps().opsForValue().get(uploadIdRedisKey);
        if (StringUtils.isBlank(uploadId)) {
            AliyunVaultContext.setAccount(Constants.HUAN_BEI);
            try {
                uploadId = ossService.initiateMultipartUpload(bucketName, fileOssPath);
                redisClient.getRedisOps().opsForValue().set(uploadIdRedisKey, uploadId, 10, TimeUnit.MINUTES);
            } catch (Exception e) {
                log.warn("oss初始化分片失败", e);
            } finally {
                AliyunVaultContext.removeAccount();
            }
        }
        return uploadId;
    }

    /**
     * 获取分片信息
     * @param fileId fileId
     * @return List<PartETag>
     */
    private List<PartETag> getPartEtags(String fileId) {
        String partListKey = UPLOAD_PART_LIST_KEY + fileId;
        String partListStr = redisClient.getRedisOps().opsForValue().get(partListKey);
        List<PartETag> partETags;
        if (StringUtils.isNotBlank(partListStr)) {
            partETags = JSON.parseArray(partListStr, PartETag.class);
        } else {
            partETags = new ArrayList<>();
        }
        return partETags;
    }

    /**
     * 显示附件
     * @param showAttachmentReq ShowAttachmentReq
     * @return List<String>
     */
    public List<String> showAttachment(ShowAttachmentReq showAttachmentReq) {
        FeeAttachmentsInfoExample example = new FeeAttachmentsInfoExample();
        example.createCriteria().andBusinessCodeEqualTo(showAttachmentReq.getBusinessCode())
                .andTypeEqualTo(showAttachmentReq.getType());
        List<FeeAttachmentsInfo> feeAttachmentsInfos = attachmentsInfoDAO.selectByExample(example);
        if (CollectionUtils.isNotEmpty(feeAttachmentsInfos)) {
            return feeAttachmentsInfos.stream().map(FeeAttachmentsInfo::getOssUrl).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

    /**
     * 下载附件
     * @param ossUrl ossUrl
     * @param response response
     */
    public void downloadAttachment(String ossUrl, HttpServletResponse response) {
        InputStream inputStream = ossUtil.tryDownloadFile(Constants.HUAN_BEI, bucketName, ossUrl);
        log.info("获取到文件流");
        if (inputStream == null) {
            throw new CjjClientException(ResponseCode.SUPPLIER_ERROR.getCode(), "文件下载失败");
        }
        String fileNameStartWithTimeStamp = ossUrl.substring(ossUrl.lastIndexOf("/") + 1);
        String downFileName = fileNameStartWithTimeStamp.substring(fileNameStartWithTimeStamp.indexOf("_") + 1);
        try {
            response.reset();
            response.setHeader("content-disposition", "attachment;filename*=utf-8''" + URLEncoder.encode(downFileName, "utf-8"));
            response.setContentType("application/octet-stream; charset=utf-8");
            IOUtils.copy(inputStream, response.getOutputStream());
            response.flushBuffer();
        } catch (Exception e) {
            log.error("downloadAttachment", e);
        } finally {
            try {
                inputStream.close();
            } catch (IOException e) {
                log.error("inputStream.close IOException", e);
            }
        }
    }

    /**
     * 保存附件信息
     * @param businessCode      businessCode
     * @param type              type
     * @param attachmentReqs    List<AttachmentReq>
     */
    public void saveFeeAttachmentsInfo(String businessCode, String type, List<AttachmentReq> attachmentReqs) {
        //供应商材料信息
        FeeAttachmentsInfoExample example = new FeeAttachmentsInfoExample();
        example.createCriteria().andBusinessCodeEqualTo(businessCode)
                .andTypeEqualTo(type);
        List<FeeAttachmentsInfo> feeAttachmentsInfos = attachmentsInfoDAO.selectByExample(example);
        if (CollectionUtils.isNotEmpty(feeAttachmentsInfos)){
            example.createCriteria().andIdIn(feeAttachmentsInfos.stream().map(FeeAttachmentsInfo::getId).collect(Collectors.toList()));
            attachmentsInfoDAO.deleteByExample(example);
            ossUtil.tryDeleteObjects(Constants.HUAN_BEI,bucketName,feeAttachmentsInfos.stream().map(FeeAttachmentsInfo::getOssUrl).collect(Collectors.toList()));
        }
        if (CollectionUtils.isNotEmpty(attachmentReqs)){
            attachmentReqs.forEach(attachment -> {
                FeeAttachmentsInfo attachmentsInfo = this.buildFeeAttachmentsInfo(businessCode, type, attachment);
                attachmentsInfoDAO.insertSelective(attachmentsInfo);
            });
        }
    }

    /**
     * 供应商简称列表
     * @param supplierShortName supplierShortName
     * @return List<SupplierShortNameResp>
     */
    public List<SupplierShortNameResp> supplierShortNames(String supplierShortName) {
        FeeSupplierBasicInfoExample example = new FeeSupplierBasicInfoExample();
        example.createCriteria().andSupplierShortNameLike("%" + supplierShortName + "%")
                .andSupplierStatusEqualTo(SupplierStatusEnum.COOPERATION.getCode());
        List<FeeSupplierBasicInfo> feeSupplierBasicInfoList = feeSupplierBasicInfoDao.selectByExample(example);
        if (CollectionUtils.isNotEmpty(feeSupplierBasicInfoList)) {
            return feeSupplierBasicInfoList.stream().map(info -> {
                SupplierShortNameResp supplierShortNameResp = new SupplierShortNameResp();
                supplierShortNameResp.setSupplierCode(info.getSupplierCode());
                supplierShortNameResp.setSupplierShortName(info.getSupplierShortName());
                supplierShortNameResp.setSupplierFullName(info.getSupplierFullName());
                List<SupplierShortNameResp.SupplierTypeResp> newSupplierTypeList =new ArrayList<>();
                List<String> supplierTypeList = Arrays.stream(info.getSupplierType().split(",")).collect(Collectors.toList());
                supplierTypeList.forEach(type->{
                    newSupplierTypeList.add(SupplierShortNameResp.SupplierTypeResp.builder().label(SupplierTypeEnum.getDesc(type).getDesc()).value(type).build());
                });
                supplierShortNameResp.setSupplierTypes(newSupplierTypeList);
                return supplierShortNameResp;
            }).collect(Collectors.toList());
        }
        return Lists.newArrayList();
    }

    /**
     * 供应商列表
     * @param req req
     * @return PageResponse<SuppliersResp>
     */
    public PageResponse<SuppliersResp> suppliers(SuppliersReq req) {
        SupplierListReq supplierListReq = new SupplierListReq();
        if (StringUtils.isNotBlank(req.getSupplierName())) {
            supplierListReq.setName(req.getSupplierName());
        }
        supplierListReq.setPageNum(1);
        supplierListReq.setPageSize(configs.getPageSize());
        cn.caijiajia.oaplus.common.v2.response.PageResponse<SupplierModel> suppliers = null;
        List<SuppliersResp> respList = Lists.newArrayList();
        try {
            suppliers = supplierFeignClient.getSuppliers(supplierListReq);
            if (CollectionUtils.isNotEmpty(suppliers.getData())) {
                for (SupplierModel supplierModel : suppliers.getData()) {
                    if (supplierExists(supplierModel.getName())) {
                        continue;
                    }
                    respList.add(SuppliersResp.builder().supplierId(supplierModel.getSupplierId()).supplierName(supplierModel.getName()).supplierCode(supplierModel.getCode()).build());
                }
            }
        } catch (Exception e) {
            log.error("查询oaplus供应商列表异常", e);
            throw new CjjClientException(ResponseCode.SUPPLIER_ERROR.getCode(), "查询oaplus供应商列表异常");
        }
        return PageResponse.of(suppliers.getTotal(), respList);
    }

    /**
     * 供应商详情
     * @param supplierId supplierId
     * @return SupplierDetailsResp
     */
    public SupplierDetailsResp details(String supplierId) {
        SupplierDetailsResp res = new SupplierDetailsResp();
        try {
            SupplierDetailVo supplierDetail = supplierFeignClient.getSupplierDetail(supplierId, null);
            if (!Objects.isNull(supplierDetail)) {
                res.setSupplierCode(supplierDetail.getCode());
                res.setSupplierFullName(supplierDetail.getName());
                res.setSocialCreditCode(supplierDetail.getUsccCode());
                //联系人信息
                if (CollectionUtils.isNotEmpty(supplierDetail.getSupplierContacts())) {
                    List<SupplierDetailsResp.ContactInfoResp> contactInfos = supplierDetail.getSupplierContacts().stream().map(contact ->
                            SupplierDetailsResp.ContactInfoResp.builder().name(contact.getName()).contactType(contact.getType()).department(contact.getOrg())
                                    .job(contact.getTitle()).mobile(contact.getMobile()).email(contact.getEmail()).officeTel(contact.getPhone())
                                    .defaultContact(contact.getIsDefault()).remark(contact.getDescription()).isEnable(Boolean.TRUE).build()
                    ).collect(Collectors.toList());
                    res.setContactInfo(contactInfos);
                }
                //账号信息
                if (CollectionUtils.isNotEmpty(supplierDetail.getSupplierAccounts())) {
                    List<SupplierDetailsResp.AccountInfoResp> accountInfos = supplierDetail.getSupplierAccounts().stream().map(account ->
                            SupplierDetailsResp.AccountInfoResp.builder().name(account.getAccountName()).accountType(account.getAccountType()).use(account.getPurpose())
                                    .bank(account.getBankName()).branchBank(account.getBankBranch()).headAddress(account.getBankAddress()).correspondentNumber(account.getCnapsCode()).account(account.getAccountCode())
                                    .province(account.getAccountProvince()).city(account.getAccountCity()).provinceCityCode(account.getAccountAreaCode())
                                    .status(String.valueOf(account.getEnabled())).build()
                    ).collect(Collectors.toList());
                    res.setAccountInfo(accountInfos);
                }
            }
        } catch (Exception e) {
            log.error("查询oaplus供应商详情异常", e);
            throw new CjjClientException(ResponseCode.SUPPLIER_ERROR.getCode(), "查询oaplus供应商详情异常");
        }
        return res;
    }

    /**
     * 供应商是否存在
     * @param supplierName supplierName
     * @return Boolean
     */
    public Boolean supplierExists(String supplierName) {
        FeeSupplierBasicInfoExample example = new FeeSupplierBasicInfoExample();
        example.createCriteria().andSupplierFullNameEqualTo(supplierName);
        return feeSupplierBasicInfoDao.countByExample(example) > 0;
    }

    /**
     * 构建供应商材料信息
     * @param businessCode businessCode
     * @param type type
     * @param attachmentReq attachmentReq
     * @return FeeAttachmentsInfo
     */
    public FeeAttachmentsInfo buildFeeAttachmentsInfo(String businessCode, String type, AttachmentReq attachmentReq) {
        //供应商材料信息
        FeeAttachmentsInfo attachmentInfo = new FeeAttachmentsInfo();
        attachmentInfo.setBusinessCode(businessCode);
        attachmentInfo.setBucketName(bucketName);
        attachmentInfo.setFileName(attachmentReq.getFileName());
        attachmentInfo.setOssUrl(attachmentReq.getOssUrl());
        attachmentInfo.setCreatedBy(ParameterThreadLocal.getName());
        attachmentInfo.setUpdatedBy(ParameterThreadLocal.getName());
        attachmentInfo.setType(type);
        return attachmentInfo;
    }

    /**
     * 供应商新增
     * @param req supplierAddOrUpdateReq
     * @param feeSupplierBasicInfo feeSupplierBasicInfo
     */
    public void add(SupplierAddOrUpdateReq req,FeeSupplierBasicInfo feeSupplierBasicInfo){
        try {
            String supplierCode = req.getSupplierBasicInfo().getSupplierCode();
            String supplierType = String.join(",", req.getSupplierBasicInfo().getSupplierType());
            feeSupplierBasicInfo.setSupplierType(supplierType);
            feeSupplierBasicInfoDao.insertSelective(feeSupplierBasicInfo);
            //供应商联系人信息
            this.addOrUpdateContactInfoAndAccountInfo(supplierCode,req.getContactInfo(),req.getAccountInfoReq());
            //供应商材料信息
            this.saveFeeAttachmentsInfo(req.getSupplierBasicInfo().getSupplierCode(), String.valueOf(Constants.ONE), req.getAttachmentReq());
         }catch (Exception e) {
            log.error("供应商新增异常e", e);
            throw new CjjClientException(ResponseCode.SUPPLIER_ERROR.getCode(), "供应商新增异常");
        }
    }


    /**
     *新增或者修改供应商联系人信息
     * @param supplierCode          supplierCode
     * @param contactInfos          List<ContactInfoReq>
     * @param accountInfoReq        List<AccountInfoReq>
     */
    public void addOrUpdateContactInfoAndAccountInfo(String supplierCode,List<ContactInfoReq> contactInfos,List<AccountInfoReq> accountInfoReq){
        //供应商联系人信息
        List<FeeSupplierContactInfo> feeSupplierContactInfoList = querySupplierContactInfos(supplierCode);
        if (CollectionUtils.isNotEmpty(feeSupplierContactInfoList)) {
            FeeSupplierContactInfoExample contactInfoExample = new FeeSupplierContactInfoExample();
            contactInfoExample.createCriteria().andIdIn(feeSupplierContactInfoList.stream().map(FeeSupplierContactInfo::getId).collect(Collectors.toList()));
            supplierContactInfoDAO.deleteByExample(contactInfoExample);
        }

        if (CollectionUtils.isNotEmpty(contactInfos)) {
            List<FeeSupplierContactInfo> feeSupplierContactInfo = supplierContactInfoConverter.toFeeSupplierContactInfo(contactInfos);
            feeSupplierContactInfo.forEach(contactInfo -> {
                contactInfo.setSupplierCode(supplierCode);
                supplierContactInfoDAO.insertSelective(contactInfo);
            });
        }

        //供应商账户信息
        List<FeeSupplierAccountInfo> feeSupplierAccountInfos = querySupplierAccountInfos(supplierCode);
        if (CollectionUtils.isNotEmpty(feeSupplierAccountInfos)) {
            FeeSupplierAccountInfoExample accountInfoExample = new FeeSupplierAccountInfoExample();
            accountInfoExample.createCriteria().andIdIn(feeSupplierAccountInfos.stream().map(FeeSupplierAccountInfo::getId).collect(Collectors.toList()));
            accountInfoDAO.deleteByExample(accountInfoExample);
        }

        if (CollectionUtils.isNotEmpty(accountInfoReq)) {
            List<FeeSupplierAccountInfo> supplierAccountInfos = supplierAccountInfoConverter.toFeeSupplierAccountInfo(accountInfoReq);
            supplierAccountInfos.forEach(accountInfo -> {
                accountInfo.setSupplierCode(supplierCode);
                accountInfoDAO.insertSelective(accountInfo);
            });
        }
    }
}
