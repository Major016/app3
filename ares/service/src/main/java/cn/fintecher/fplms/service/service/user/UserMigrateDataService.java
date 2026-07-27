package cn.fintecher.fplms.service.service.user;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.dto.UserMigrateDataInputDTO;
import cn.fintecher.fplms.service.dto.UserMigrateDataOutputDTO;
import cn.fintecher.fplms.service.dto.UserMigratePublicDataDTO;
import cn.fintecher.fplms.service.model.request.UserMigrateDataRequest;
import cn.fintecher.fplms.service.repository.UserRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 离职递补用户数据迁移处理
 *
 * @author shijianpeng
 */
@Service
public class UserMigrateDataService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private Map<String, AbstractUserMigrateDataHandler> userMigrateDataProcessorBeanChainMap;
    @Resource
    private UserRepository userRepository;

    /**
     * 离职递补用户数据迁移
     *
     * @param userMigrateDataRequest 输入数据
     * @param userModel              当前用户
     */
    @Transactional(rollbackFor = Exception.class)
    public void migrateData(UserMigrateDataRequest userMigrateDataRequest, UserModel userModel) {
        // 输入数据
        UserMigrateDataInputDTO inputData = this.assembleUserMigrateDataInputDTO(userMigrateDataRequest);
        // 公共数据
        UserMigratePublicDataDTO publicData = this.getUserMigratePublicData(inputData, userModel);
        // 执行数据迁移
        this.doUserMigrateData(publicData, inputData);
    }

    /**
     * 离职递补用户数据迁移
     *
     * @param publicData 输出数据
     * @param inputData  输入数据
     */
    private void doUserMigrateData(UserMigratePublicDataDTO publicData, UserMigrateDataInputDTO inputData) {
        UserMigrateDataOutputDTO outputData = new UserMigrateDataOutputDTO();
        // 遍历处理器
        for (AbstractUserMigrateDataHandler handler : userMigrateDataProcessorBeanChainMap.values()) {
            // 判断处理器是否支持
            if (handler.isSupport(inputData)) {
                // 执行数据迁移
                handler.tryMigrateData(publicData, inputData, outputData);
                // 判断是否迁移成功
                List<AbstractUserMigrateDataHandler.MigrateDataErrorCode> errorCodeList =
                        outputData.getErrorCodeList();
                logger.debug("migrateDataType:{},errorCode:{}", handler.getMigrateDataType(), errorCodeList);
                // 判断是否迁移成功
                if (CollectionUtils.isNotEmpty(errorCodeList)) {
                    // 拼接错误信息
                    List<String> errorMsgList = errorCodeList
                            .stream()
                            .map(AbstractUserMigrateDataHandler.MigrateDataErrorCode::getDesc)
                            .collect(Collectors.toList());
                    // for rollback transaction
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, String.join(Constant.COMMA_EN, errorMsgList));
                }
            }
        }
    }

    /**
     * 组装离职递补用户数据迁移输入数据
     *
     * @param userMigrateDataRequest req
     * @return UserMigrateDataInputDTO
     */
    private UserMigrateDataInputDTO assembleUserMigrateDataInputDTO(UserMigrateDataRequest userMigrateDataRequest) {
        // 输入数据
        UserMigrateDataInputDTO inputData = new UserMigrateDataInputDTO();
        // 用户名
        inputData.setSourceUserName(userMigrateDataRequest.getSourceUserName());
        // 目标用户名
        inputData.setTargetUserName(userMigrateDataRequest.getTargetUserName());
        // 数据类型
        inputData.setMigrateDataTypeList(userMigrateDataRequest.getMigrateDataTypeList());
        return inputData;
    }

    /**
     * 准备离职递补用户数据迁移公共数据
     *
     * @param userMigrateDataInputDTO 输入
     * @param userModel               当前用户
     * @return UserMigratePublicDataDTO 离职递补用户数据迁移公共数据
     */
    private UserMigratePublicDataDTO getUserMigratePublicData(UserMigrateDataInputDTO userMigrateDataInputDTO,
                                                              UserModel userModel) {
        // 获取用户
        String sourceUserName = userMigrateDataInputDTO.getSourceUserName();
        // 目标用户
        String targetUserName = userMigrateDataInputDTO.getTargetUserName();
        // 获取用户
        User sourceUser = userRepository.findOneByUserName(sourceUserName);
        if (sourceUser == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,
                    AbstractUserMigrateDataHandler.MigrateDataErrorCode.SOURCE_USER_MISS.getDesc());
        }
        // 目标用户
        User targetUser = userRepository.findOneByUserName(targetUserName);
        if (targetUser == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,
                    AbstractUserMigrateDataHandler.MigrateDataErrorCode.TARGET_USER_MISS.getDesc());
        }
        // 公共数据
        UserMigratePublicDataDTO userMigratePublicDataDTO = new UserMigratePublicDataDTO();
        userMigratePublicDataDTO.setSourceUser(sourceUser);
        userMigratePublicDataDTO.setTargetUser(targetUser);
        userMigratePublicDataDTO.setUserModel(userModel);
        return userMigratePublicDataDTO;
    }

}