package cn.fintecher.fplms.service.service.user;

import cn.fintecher.fplms.service.dto.UserMigrateDataInputDTO;
import cn.fintecher.fplms.service.dto.UserMigrateDataOutputDTO;
import cn.fintecher.fplms.service.dto.UserMigratePrivateDataDTO;
import cn.fintecher.fplms.service.dto.UserMigratePublicDataDTO;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * 离职递补用户数据迁移
 *
 * @author shijianpeng
 */
public abstract class AbstractUserMigrateDataHandler {

    /**
     * 是否支持
     *
     * @param inputData 输入数据
     * @return boolean true 支持 false 否
     */
    public boolean isSupport(UserMigrateDataInputDTO inputData) {
        // 判断迁移数据类型是否支持
        return Optional.ofNullable(inputData.getMigrateDataTypeList()).orElse(Collections.emptyList()).contains(this.getMigrateDataType());
    }

    /**
     * 尝试迁移数据
     *
     * @param publicData 公用数据
     * @param inputData  输入数据
     * @param outputData 输出数据
     */
    public void tryMigrateData(UserMigratePublicDataDTO publicData,
                               UserMigrateDataInputDTO inputData,
                               UserMigrateDataOutputDTO outputData) {
        // 准备私有数据
        UserMigratePrivateDataDTO privateData = new UserMigratePrivateDataDTO();
        // 准备私有数据
        List<MigrateDataErrorCode> errorCodeList = this.checkAndPreparePrivateData(publicData, privateData, inputData);
        if (CollectionUtils.isNotEmpty(errorCodeList)) {
            outputData.setErrorCodeList(errorCodeList);
            return;
        }
        // 迁移数据
        this.migrateData(publicData, privateData, inputData, outputData);
    }

    /**
     * 校验并且准备私有数据
     *
     * @param publicData  公用数据
     * @param privateData 私有数据
     * @param inputData   输入数据
     * @return List<MigrateDataErrorCode> 错误信息
     */
    protected abstract List<MigrateDataErrorCode> checkAndPreparePrivateData(UserMigratePublicDataDTO publicData,
                                                                             UserMigratePrivateDataDTO privateData,
                                                                             UserMigrateDataInputDTO inputData);

    /**
     * 迁移数据
     *
     * @param publicData  公用数据
     * @param privateData 私有数据
     * @param inputData   输入数据
     * @param outputData  输出数据
     */
    protected abstract void migrateData(UserMigratePublicDataDTO publicData,
                                        UserMigratePrivateDataDTO privateData,
                                        UserMigrateDataInputDTO inputData,
                                        UserMigrateDataOutputDTO outputData);

    /**
     * 获取迁移类型
     *
     * @return MigrateDataType
     */
    protected abstract MigrateDataType getMigrateDataType();

    /**
     * 迁移数据类型
     */
    public enum MigrateDataType {
        /**
         * 月度累计分案金额
         */
        MONTH_ALLOCATED_REC
    }

    /**
     * 迁移数据错误码
     */
    public enum MigrateDataErrorCode {
        /**
         * 迁移数据错误码
         */
        SOURCE_USER_MISS("主办人不存在，请输入正确的用户名！"),
        TARGET_USER_MISS("递补人用户名不存在，请输入正确的用户名！"),
        TARGET_USER_PROFESSIONAL_STATUS_ERROR("递补人状态为【离职】！"),
        SOURCE_USER_ROLE_CODE_MISS("主办人未配置规则码"),
        TARGET_USER_ROLE_CODE_MISS("递补人未配置规则码"),
        USER_ROLE_CODE_DIFFERENT("主办人、递补人规则码不一致"),
        SOURCE_USER_MONTH_ALLOCATED_RECORD_MISS("主办人规则码月度分案记录不存在！"),
        TARGET_USER_MONTH_ALLOCATED_RECORDE_MISS("递补人规则码月度分案记录不存在！"),
        USER_MONTH_ALLOCATED_RECORD_SIZE_DIFFERENT("主办人、递补人月度分案记录不一致"),
        ;

        private final String desc;

        MigrateDataErrorCode(String desc) {
            this.desc = desc;
        }

        public String getDesc() {
            return desc;
        }
    }

}
