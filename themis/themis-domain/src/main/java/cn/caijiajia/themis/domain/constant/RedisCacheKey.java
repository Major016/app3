package cn.caijiajia.themis.domain.constant;

/**
 * RedisCacheKey
 *
 * @author shijianpeng
 */
public interface RedisCacheKey {

    /**
     * RedisCacheKey
     */
    String USER_LOGIN_INFO = Constants.THEMIS + Constants.COLON_EN + "USER_LOGIN_INFO" + Constants.COLON_EN;
    String USER_RESOURCE_INFO = Constants.THEMIS + Constants.COLON_EN + "USER_RESOURCE_INFO" + Constants.COLON_EN;
    String FILE_UPLOAD_ID = Constants.THEMIS + Constants.COLON_EN + "FILE_UPLOAD_ID" + Constants.COLON_EN;
    String FILE_UPLOAD_PART_E_TAG = Constants.THEMIS + Constants.COLON_EN + "FILE_UPLOAD_PART_E_TAG" + Constants.COLON_EN;
    String TRANSFER_SUBJECT_LIST = Constants.THEMIS + Constants.COLON_EN + "TRANSFER_SUBJECT_LIST" + Constants.COLON_EN;
    /**
     * 法诉回收并剔除订单列表
     */
    String LAW_RECYCLE_ELIMINATE_LIST = Constants.THEMIS + Constants.COLON_EN + "LAW_RECYCLE_ELIMINATE_LIST" + Constants.COLON_EN;
    /**
     * 验证码发送时间限制
     */
    String THEMIS_VCODE_SEND_TIME_LIMIT = Constants.THEMIS + Constants.COLON_EN + "THEMIS_VCODE_TIME_LIMIT" + Constants.COLON_EN;
    /**
     * 验证码有效期
     */
    String THEMIS_VCODE_SAVE_TIME_KEY =  Constants.THEMIS + Constants.COLON_EN + "THEMIS_VCODE_SAVE_TIME_KEYS" + Constants.COLON_EN;
    /**
     * 获取调解申请书的缓存key
     */
    String THEMIS_GET_MED_CONTRACT_KEY = Constants.THEMIS + Constants.COLON_EN + "GET_MED_CONTRACT" + Constants.COLON_EN;
    String THEMIS_AUTO_CLOSE_LOCK = Constants.THEMIS + Constants.COLON_EN + "AUTO_CLOSE" + Constants.COLON_EN;

    /**
     * 资产包DpBatchNo列表
     */
    String THEMIS_ASSET_DP_BATCH_NO_LIST = Constants.THEMIS + Constants.COLON_EN + "ASSET_DP_BATCH_NO_LIST" + Constants.COLON_EN;

    /**
     * 调解中心转为作业租户映射
     */
    String MED_CENTER_CONVERT_TENANT = Constants.THEMIS + Constants.COLON_EN + "MED_CENTER_CONVERT_TENANT" + Constants.COLON_EN;
    /**
     * 作业租户转为调解中心映射
     */
    String TENANT_CONVERT_MED_CENTER = Constants.THEMIS + Constants.COLON_EN + "TENANT_CONVERT_MED_CENTER" + Constants.COLON_EN;

    String API_RESULT = Constants.THEMIS + Constants.COLON_EN + "API_RESULT" + Constants.COLON_EN;
}