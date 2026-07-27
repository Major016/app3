package cn.caijiajia.aresplus.application.service.login;

import cn.caijiajia.aresplus.application.converter.FaceRecognizeRecordListRespConverter;
import cn.caijiajia.aresplus.domain.bo.file.PictureFile;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.PhotoType;
import cn.caijiajia.aresplus.dto.enums.RemarkTypeEnum;
import cn.caijiajia.aresplus.dto.req.face.FaceRecognizeRecordListReq;
import cn.caijiajia.aresplus.dto.req.face.FaceRecognizeRecordPhotoReq;
import cn.caijiajia.aresplus.dto.resp.face.FaceRecognizeRecordListResp;
import cn.caijiajia.aresplus.dto.resp.face.FaceRecognizeRecordPhotoResp;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcFaceRecognizeRecordMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcSystemLoginLogMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcFaceRecognizeRecord;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcFaceRecognizeRecordExample;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcSystemLoginLog;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 人脸
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class FaceRecognizeMangeService {
    @Resource
    private PlcSystemLoginLogMapper plcSystemLoginLogMapper;
    @Resource
    private PlcFaceRecognizeRecordMapper plcFaceRecognizeRecordMapper;
    @Resource
    private OssService ossService;
    @Value("${aresplus.oss.buketName}")
    private String bucketName;
    @Resource
    private FaceRecognizeRecordListRespConverter faceRecognizeRecordListRespConverter;

    /**
     * 人脸识别记录
     *
     * @param req req
     * @return PageResponse<FaceRecognizeRecordListResp>
     */
    public PageResponse<FaceRecognizeRecordListResp> getFaceRecognizeRecord(FaceRecognizeRecordListReq req) {
        // 构建查询条件
        PlcFaceRecognizeRecordExample example = this.assemblePlcFaceRecognizeRecordExample(req);
        // 分页查询
        return this.getFaceRecognizeRecordByExample(example, req.getPage(), req.getSize());
    }

    /**
     * 人脸识别照片查看
     *
     * @param req req
     * @return FaceRecognizeRecordPhotoResp
     */
    public FaceRecognizeRecordPhotoResp getFaceRecognizeRecordPhoto(FaceRecognizeRecordPhotoReq req) {
        Long id = req.getId();
        // 查询记录
        PlcFaceRecognizeRecord plcFaceRecognizeRecord = plcFaceRecognizeRecordMapper.selectByPrimaryKey(id);
        if (plcFaceRecognizeRecord == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "记录不存在!");
        }
        Set<String> photoTypes = req.getPhotoTypes();
        List<PictureFile> photos = new ArrayList<>(2);
        // 比对源照片
        String comparisonPhotoPath = plcFaceRecognizeRecord.getComparisonPhotoPath();
        if (photoTypes.contains(PhotoType.COMPARISON.getCode()) && StringUtils.isNotBlank(comparisonPhotoPath)) {
            // 下载文件
            PictureFile pictureFile = this.downloadPhoto(PhotoType.COMPARISON.getCode(), comparisonPhotoPath);
            photos.add(pictureFile);
        }
        // 返回的活体照片
        String returnPhotoPath = plcFaceRecognizeRecord.getReturnPhotoPath();
        if (photoTypes.contains(PhotoType.RETURN.getCode()) && StringUtils.isNotBlank(returnPhotoPath)) {
            // 下载文件
            PictureFile pictureFile = this.downloadPhoto(PhotoType.RETURN.getCode(), returnPhotoPath);
            photos.add(pictureFile);
        }
        // 无照片
        if (CollectionUtils.isEmpty(photos)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "人脸识别照片不存在，请检查后重试!");
        }
        // 稽核
        this.saveFileViewOperationLog(id, req.getIp(), plcFaceRecognizeRecord.getUserName(), req.getUserName());
        // 组装返回
        FaceRecognizeRecordPhotoResp resp = new FaceRecognizeRecordPhotoResp();
        resp.setPhotos(photos);
        return resp;
    }

    /**
     * 下载照片
     *
     * @param photoType 照片类型
     * @param photoPath 照片地址
     * @return PictureFile
     */
    private PictureFile downloadPhoto(String photoType, String photoPath) {
        // 下载文件
        try (InputStream inputStream = ossService.downloadFile(bucketName, photoPath)) {
            byte[] bytes = IOUtils.toByteArray(inputStream);
            // 转化数据
            PictureFile pictureFile = new PictureFile();
            pictureFile.setPhotoType(photoType);
            pictureFile.setFileBase64(Base64.getEncoder().encodeToString(bytes));
            return pictureFile;
        } catch (IOException e) {
            log.error("download file Error,photoPath:{}", photoPath, e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "照片获取异常，请稍后重试！");
        }
    }

    /**
     * 组装查询条件
     *
     * @param req req
     * @return PlcFaceRecognizeRecordExample
     */
    private PlcFaceRecognizeRecordExample assemblePlcFaceRecognizeRecordExample(FaceRecognizeRecordListReq req) {
        PlcFaceRecognizeRecordExample example = new PlcFaceRecognizeRecordExample();
        PlcFaceRecognizeRecordExample.Criteria criteria = example.createCriteria();
        // 比对Id
        List<Long> ids = req.getIds();
        if (CollectionUtils.isNotEmpty(ids)) {
            criteria.andIdIn(ids);
        }
        // 用户名
        List<String> userNames = req.getUserNames();
        if (CollectionUtils.isNotEmpty(userNames)) {
            if (userNames.size() == 1) {
                criteria.andUserNameEqualTo(userNames.get(0));
            } else {
                criteria.andUserNameIn(userNames);
            }
        }
        // 比对类型
        String comparisonType = req.getComparisonType();
        if (StringUtils.isNotBlank(comparisonType)) {
            criteria.andComparisonTypeEqualTo(comparisonType);
        }
        // 结果
        String result = req.getResult();
        if (StringUtils.isNotBlank(result)) {
            criteria.andResultEqualTo(result);
        }
        // 供应商比对码释义
        List<String> messages = req.getMessages();
        if (CollectionUtils.isNotEmpty(messages)) {
            criteria.andMsgIn(messages);
        }
        // 创建时间开始
        Date createdAtStart = req.getCreatedAtStart();
        if (createdAtStart != null) {
            criteria.andCreatedAtGreaterThanOrEqualTo(createdAtStart);
        }
        // 创建时间结束
        Date createdAtEnd = req.getCreatedAtEnd();
        if (createdAtEnd != null) {
            criteria.andCreatedAtLessThanOrEqualTo(createdAtEnd);
        }
        return example;
    }

    /**
     * 查询列表
     *
     * @param example  条件
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return PageResp<FaceRecognizeRecordListResp>
     */
    private PageResponse<FaceRecognizeRecordListResp> getFaceRecognizeRecordByExample(PlcFaceRecognizeRecordExample example, int pageNum, int pageSize) {
        try (Page<FaceRecognizeRecordListResp> page = PageHelper.startPage(pageNum, pageSize)) {
            // 默认排序
            example.setOrderByClause("id desc");
            // 查询
            List<PlcFaceRecognizeRecord> list = plcFaceRecognizeRecordMapper.selectByExample(example);
            if (CollectionUtils.isEmpty(list)) {
                // 未查询的数据
                return PageResponse.empty();
            }
            // 组装数据
            List<FaceRecognizeRecordListResp> respList = list.stream()
                    .map(plcFaceRecognizeRecord -> {
                        // 数据转换
                        return faceRecognizeRecordListRespConverter.toFaceRecognizeRecordListResp(plcFaceRecognizeRecord);
                    })
                    .collect(Collectors.toList());
            return PageResponse.of(respList, page.getTotal(), page.getPages());
        }
    }

    /**
     * 保存稽核
     *
     * @param id           id
     * @param ip           ip
     * @param faceUserName faceUserName
     * @param userName     用户名称
     */
    private void saveFileViewOperationLog(Long id, String ip, String faceUserName, String userName) {
        // 保存
        PlcSystemLoginLog plcSystemLoginLog = new PlcSystemLoginLog();
        plcSystemLoginLog.setClientIp(ip);
        plcSystemLoginLog.setLoginStatus(CommonFlag.NO.getCode());
        plcSystemLoginLog.setFailureReason("比对id：" + id + "，用户名：" + faceUserName);
        plcSystemLoginLog.setOperator(userName);
        plcSystemLoginLog.setOperateTime(new Date());
        plcSystemLoginLog.setRemark(RemarkTypeEnum.VIEW_FACE_RECOGNIZE_PHOTO.getDesc());
        plcSystemLoginLogMapper.insertSelective(plcSystemLoginLog);
    }

}
