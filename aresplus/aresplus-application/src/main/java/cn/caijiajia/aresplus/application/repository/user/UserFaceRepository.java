package cn.caijiajia.aresplus.application.repository.user;

import cn.caijiajia.aresplus.infrastructure.mapper.PlcFaceRecognizeRecordMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserFacePhotoMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcFaceRecognizeRecord;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUserFacePhoto;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUserFacePhotoExample;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * @author shijianpeng
 */
@Slf4j
@Repository
public class UserFaceRepository {
    @Resource
    private PlcUserFacePhotoMapper plcUserFacePhotoMapper;
    @Resource
    private PlcFaceRecognizeRecordMapper plcFaceRecognizeRecordMapper;

    /**
     * 保存人脸数据
     *
     * @param updatePlcFaceRecognizeRecord 更新的人脸识别记录
     * @param savePlcUserFacePhoto         新增人脸照片数据
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveFaceRecognize(PlcFaceRecognizeRecord updatePlcFaceRecognizeRecord, PlcUserFacePhoto savePlcUserFacePhoto) {
        if (savePlcUserFacePhoto != null) {
            Long userId = savePlcUserFacePhoto.getUserId();
            // by userId 尝试更新
            PlcUserFacePhotoExample plcUserFacePhotoExample = new PlcUserFacePhotoExample();
            plcUserFacePhotoExample.createCriteria().andUserIdEqualTo(userId);
            int row = plcUserFacePhotoMapper.updateByExampleSelective(savePlcUserFacePhoto, plcUserFacePhotoExample);
            if (row == 0) {
                // 无数据，则新增
                plcUserFacePhotoMapper.insertSelective(savePlcUserFacePhoto);
            }
        }
        // 更新人脸识别记录
        plcFaceRecognizeRecordMapper.updateByPrimaryKeySelective(updatePlcFaceRecognizeRecord);
    }
}