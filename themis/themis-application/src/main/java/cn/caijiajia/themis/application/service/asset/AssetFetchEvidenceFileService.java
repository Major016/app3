package cn.caijiajia.themis.application.service.asset;

import cn.caijiajia.contract.common.req.ContractReconSubmitReq;
import cn.caijiajia.contract.common.resp.ContractReconResp;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.esign.common.bo.QuerySnapshotsReq;
import cn.caijiajia.esign.common.bo.SnapshotResponse;
import cn.caijiajia.esign.feignclient.EsignFeignDelegator;
import cn.caijiajia.fundopr.common.req.CertQueryReq;
import cn.caijiajia.fundopr.common.resp.CertQueryResp;
import cn.caijiajia.fundopr.feignclient.CertQueryFeignClient;
import cn.caijiajia.imagedata.common.req.GeneralQueryImgInfo;
import cn.caijiajia.imagedata.common.resp.QueryImageInfoResp;
import cn.caijiajia.imagedata.feignclient.ImagedataFeignClient;
import cn.caijiajia.themis.application.manager.file.OssManager;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.utils.ImageUtil;
import cn.caijiajia.themis.domain.config.OssConfig;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.AssetEvidenceFileType;
import cn.caijiajia.themis.domain.enums.CertEnum;
import cn.caijiajia.themis.domain.enums.IdCardImgEnum;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.AssetEvidenceInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetEvidenceInfo;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.themis.domain.constant.Constants.SEPARATOR;

/**
 * The type Law fetch evidence file service.
 *
 * @Author dengyuanshuai
 * @Description 获取证据材料服务
 * @Date 2023 /9/21
 */
@Slf4j
@Service
public class AssetFetchEvidenceFileService {
    @Resource
    private OssManager ossManager;

    @Resource
    private ImagedataFeignClient imagedataFeignClient;

    @Resource
    private Configs configs;

    @Resource
    private AssetEvidenceInfoDAO assetEvidenceInfoDAO;

    @Resource
    private EsignFeignDelegator esignFeignDelegator;

    @Resource
    private ContractFeignClient contractFeignClient;

    @Resource
    private CertQueryFeignClient certQueryFeignClient;

    /**
     * 获取本地证据文件
     *
     * @param assetEvidenceInfo the asset evidence info
     * @return the byte [ ]
     * @throws IOException the io exception
     */
    public byte[] fetchEvidenceFileLocal(AssetEvidenceInfo assetEvidenceInfo) throws IOException {
        // 判断assetEvidenceInfo是否为空
        if (Objects.isNull(assetEvidenceInfo)) {
            return new byte[0];
        }
        String ossBukNam = assetEvidenceInfo.getOssBukNam();
        String ossUrl = assetEvidenceInfo.getOssUrl();
        //oss文件下载
        if (StringUtils.isBlank(ossBukNam) || StringUtils.isBlank(ossUrl)) {
            log.error("本地证据oss信息缺失，{}", assetEvidenceInfo);
            return new byte[0];
        }
        // 下载
        InputStream inputStream = ossManager.tryDownloadFile(Constants.HUAN_BEI, ossBukNam, ossUrl);
        return IOUtils.toByteArray(inputStream);

    }

    /**
     * 获取证据文件
     * @param assetEvidenceFileType 证据类型
     * @param assetCaseInfo 案件信息
     */
    public void fetchEvidenceFile(AssetEvidenceFileType assetEvidenceFileType, AssetCaseInfo assetCaseInfo) {
        // 调用实时
        switch (assetEvidenceFileType) {
            case ID_CARD_FRONT:
                // 获取身份证正面
                this.getIdCardImage(assetCaseInfo, assetEvidenceFileType, IdCardImgEnum.IDCARD_FRONT);
                break;
            case ID_CARD_BACK:
                // 获取身份证反面
                this.getIdCardImage(assetCaseInfo, assetEvidenceFileType, IdCardImgEnum.IDCARD_BACK);
                break;
            case LIVING_PHOTO:
                // 获取活体照片
                final String bizImgType = "face";
                this.getFromImageData(assetCaseInfo, assetEvidenceFileType, bizImgType);
                break;
            case GUARANTEE_CONTRACT:
                // 获取担保合同
                this.getContract(assetCaseInfo, assetEvidenceFileType, Constants.GUARANTEE_NAME);
                break;
            case LOAN_CONTRACT:
                // 获取借款合同
                this.getContract(assetCaseInfo, assetEvidenceFileType, Constants.LOAN_NAME);
                break;
            case LOAN_CERTIFICATE:
                // 获取放款凭证
                this.getCert(assetCaseInfo, assetEvidenceFileType, CertEnum.LOAN);
                break;
            case COMPENSATION_CERTIFICATE:
                // 获取代偿凭证
                this.getCert(assetCaseInfo, assetEvidenceFileType, CertEnum.COMPENSATION);
                break;
            default:
                break;
        }
    }

    /**
     * 获取凭证
     * @param assetCaseInfo 案件信息
     * @param assetEvidenceFileType 证据类型
     * @param certEnum 证据类型枚举
     */
    private void getCert(AssetCaseInfo assetCaseInfo, AssetEvidenceFileType assetEvidenceFileType, CertEnum certEnum) {
        SysUserBO userBO = UserContext.get();

        CertQueryReq certQueryReq = new CertQueryReq();
        certQueryReq.setRequestSource("01");
        certQueryReq.setCertType(certEnum.name());
        certQueryReq.setStageOrderNo(assetCaseInfo.getOrderNo());
        certQueryReq.setUid(assetCaseInfo.getUid());
        certQueryReq.setBankCode(assetCaseInfo.getBnkCod());
        certQueryReq.setUpdateBy(userBO.getUserName());
        CertQueryResp certQueryResp = certQueryFeignClient.transLogList(certQueryReq);
        //下载凭证
        if (Objects.isNull(certQueryResp) || CollectionUtils.isEmpty(certQueryResp.getCertQueryRespList())) {
            log.warn("凭证列表为空:{}", certQueryReq);
            return;
        }
        certQueryResp.getCertQueryRespList().forEach(certDataInfo -> {
            if (StringUtils.isNotBlank(certDataInfo.getCertFileName())
                    && StringUtils.isNotBlank(certDataInfo.getBucketName())
                    && StringUtils.isNotBlank(certDataInfo.getTargetOssUrl())) {
                // 保存到数据库
                saveEvidenceInfo(assetCaseInfo, assetEvidenceFileType, certDataInfo.getCertFileName(), certDataInfo.getBucketName(), certDataInfo.getTargetOssUrl());
            }
        });
    }

    /**
     * 获取合同
     * @param assetCaseInfo 案件信息
     * @param assetEvidenceFileType 证据类型
     * @param protocolType 协议类型
     */
    private void getContract(AssetCaseInfo assetCaseInfo, AssetEvidenceFileType assetEvidenceFileType, String protocolType) {
        SysUserBO userBO = UserContext.get();
        // 1.查询协议列表，过滤出模板号
        QuerySnapshotsReq querySnapshotsReq = new QuerySnapshotsReq();
        querySnapshotsReq.setUid(assetCaseInfo.getUid());
        querySnapshotsReq.setBizSerial(assetCaseInfo.getOrderNo());
        querySnapshotsReq.setTemplateCodes(new ArrayList<>());
        List<SnapshotResponse> snapshotResponseList = esignFeignDelegator.querySnapshotsInfo(querySnapshotsReq);
        if (CollectionUtils.isEmpty(snapshotResponseList)) {
            log.error("查找协议列表为空 req：{}", querySnapshotsReq);
            return;
        }
        snapshotResponseList.stream()
                .filter(snapshotResponse -> protocolType.equals(snapshotResponse.getProtocolType()))
                .forEach(snapshotResponse -> {
                    String templateCode = snapshotResponse.getTemplateCode();
                    log.info("协议快照信息：{}", JSON.toJSONString(snapshotResponse));
                    // 2. 提交实时对账，校验合同
                    ContractReconSubmitReq contractReconSubmitReq = new ContractReconSubmitReq();
                    contractReconSubmitReq.setTemplateCodes(Arrays.asList(templateCode));
                    contractReconSubmitReq.setUid(assetCaseInfo.getUid());
                    contractReconSubmitReq.setBizSerial(assetCaseInfo.getOrderNo());
                    contractReconSubmitReq.setEmail(Constants.DEFAULT_EMAIL);
                    contractReconSubmitReq.setSystemSource(Constants.THEMIS);
                    contractReconSubmitReq.setDirectRecon(true);
                    contractReconSubmitReq.setOperator(userBO.getUserName());
                    contractReconSubmitReq.setBatchNo(IdUtil.fastSimpleUUID());
                    ContractReconResp contractReconResp = contractFeignClient.contractReconSubmit(contractReconSubmitReq);
                    if (Objects.isNull(contractReconResp) || CollectionUtils.isEmpty(contractReconResp.getReconInfo()) || !"S".equals(contractReconResp.getReconInfo().get(0).getReconStatus())) {
                        return;
                    }
                    // 对账成功保存合同信息
                    if (StringUtils.isNotBlank(snapshotResponse.getBucketName())
                            && StringUtils.isNotBlank(snapshotResponse.getFilePath())
                            && StringUtils.isNotBlank(snapshotResponse.getName())) {
                        saveEvidenceInfo(assetCaseInfo, assetEvidenceFileType, snapshotResponse.getName() + ".pdf", snapshotResponse.getBucketName(), snapshotResponse.getFilePath());
                    }
                });
    }

    /**
     * 获取图片
     * @param assetCaseInfo 案件信息
     * @param assetEvidenceFileType 证据类型
     * @param bizImgType 图片类型
     */
    private void getFromImageData(AssetCaseInfo assetCaseInfo, AssetEvidenceFileType assetEvidenceFileType, String bizImgType) {
        GeneralQueryImgInfo generalQueryImgInfo = new GeneralQueryImgInfo();
        generalQueryImgInfo.setBizImgType(bizImgType);
        generalQueryImgInfo.setQueryBase64(true);
        generalQueryImgInfo.setQueryLatestPhoto(true);
        generalQueryImgInfo.setUid(assetCaseInfo.getUid());
        List<QueryImageInfoResp> list = imagedataFeignClient.generalQueryImgInfo(generalQueryImgInfo);
        if (CollectionUtils.isEmpty(list)) {
            log.error("证件图片列表为空:{}", generalQueryImgInfo);
            return;
        }
        for (QueryImageInfoResp item : list) {
            try {
                String imgBase64 = item.getImgBase64();
                if (StringUtils.isBlank(imgBase64)) {
                    log.warn("imgBase64 is null,uid:{},type:{},imgId:{}", assetCaseInfo.getUid(), assetEvidenceFileType, item.getImgId());
                    continue;
                }
                byte[] fileBytes = Base64.getDecoder().decode(imgBase64);
                String fileName = IdUtil.simpleUUID();
                String fileFullName = fileName + Constants.JPEG;
                OssConfig ossConfig = configs.getOssConfig();
                // 上传到OSS
                boolean uploadResult = ossManager.tryUploadFile(Constants.HUAN_BEI, ossConfig.getHuanbeiBucketName(), Constants.COMMON_FILE_PATH, fileFullName, new ByteArrayInputStream(fileBytes), null);
                if (!uploadResult) {
                    log.warn("upload file fail,uid:{},type:{},imgId:{}", assetCaseInfo.getUid(), assetEvidenceFileType, item.getImgId());
                    continue;
                }
                // 保存到数据库
                String ossUrl = Constants.COMMON_FILE_PATH + SEPARATOR + fileFullName;
                this.saveEvidenceInfo(assetCaseInfo, assetEvidenceFileType, fileName, ossConfig.getHuanbeiBucketName(), ossUrl);
            } catch (Exception e) {
                log.error("save error", e);
            }
        }
    }

    /**
     * 获取身份证图片
     * @param assetCaseInfo 案件信息
     * @param assetEvidenceFileType 证据类型
     * @param idCardImgEnum 证据类型
     */
    private void getIdCardImage(AssetCaseInfo assetCaseInfo, AssetEvidenceFileType assetEvidenceFileType, IdCardImgEnum idCardImgEnum) {
        GeneralQueryImgInfo generalQueryImgInfo = new GeneralQueryImgInfo();
        generalQueryImgInfo.setBizImgType("idcard");
        generalQueryImgInfo.setQueryBase64(true);
        generalQueryImgInfo.setQueryLatestPhoto(true);
        generalQueryImgInfo.setUid(assetCaseInfo.getUid());
        // 查询身份证
        List<QueryImageInfoResp> list = imagedataFeignClient.generalQueryImgInfo(generalQueryImgInfo);
        if (CollectionUtils.isEmpty(list)) {
            log.error("证件图片列表为空:{}", generalQueryImgInfo);
            return;
        }
        Map<String, String> imageMap = list.stream().collect(Collectors.toMap(QueryImageInfoResp::getImgType, QueryImageInfoResp::getImgBase64, (k1, k2) -> k2));

        String base64 = imageMap.get(idCardImgEnum.name());
        if (StringUtils.isBlank(base64)) {
            log.error("未找到对应类型图片:{}", generalQueryImgInfo);
            return;
        }
        String filepath = ImageUtil.base64ToByte(base64);

        if (StringUtils.isBlank(filepath)) {
            return;
        }
        File imageFile = new File(filepath);
        OssConfig ossConfig = configs.getOssConfig();
        ossManager.tryUploadFile(Constants.HUAN_BEI, ossConfig.getHuanbeiBucketName(), Constants.COMMON_FILE_PATH, imageFile);
        FileUtils.deleteQuietly(imageFile);
        String ossUrl = Constants.COMMON_FILE_PATH + SEPARATOR + FilenameUtils.getName(filepath);
        saveEvidenceInfo(assetCaseInfo, assetEvidenceFileType, FilenameUtils.getName(filepath), ossConfig.getHuanbeiBucketName(), ossUrl);
    }

    /**
     * 保存证据信息
     * @param assetCaseInfo 案件信息
     * @param assetEvidenceFileType 证据类型
     * @param fileName 文件名
     * @param ossBukNam oss桶名
     * @param ossUrl oss地址
     */
    private void saveEvidenceInfo(AssetCaseInfo assetCaseInfo, AssetEvidenceFileType assetEvidenceFileType, String fileName, String ossBukNam, String ossUrl) {
        SysUserBO userBO = UserContext.get();
        AssetEvidenceInfo assetEvidenceInfo = new AssetEvidenceInfo();
        assetEvidenceInfo.setUid(assetCaseInfo.getUid());
        assetEvidenceInfo.setOrderNo(assetCaseInfo.getOrderNo());
        assetEvidenceInfo.setCompanyCode(assetCaseInfo.getCompanyCode());
        assetEvidenceInfo.setFileType(assetEvidenceFileType.name());
        assetEvidenceInfo.setFileName(fileName);
        assetEvidenceInfo.setOssBukNam(ossBukNam);
        assetEvidenceInfo.setOssUrl(ossUrl);
        assetEvidenceInfo.setCreatedBy(userBO.getRealName());
        assetEvidenceInfo.setUpdatedBy(userBO.getRealName());
        assetEvidenceInfoDAO.insertSelective(assetEvidenceInfo);
    }
}
