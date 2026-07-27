package cn.fintecher.fplms.common.utils;


/**
 * @Description: 内部服务调用URL
 * @Author: peishouwen
 * @Date Created in 2018/7/25 0:31
 */
public class InnerServiceUrl {
    /**
     * 通过文件ID获取文件流
     */
    public static final String COMMON_SERVICE_GETFILEBYID = "http://common-service/api/uploadFileController/getFileStreamById";

    public static final String COMMON_SERVICE_UPLOAD_FILE = "http://common-service/api/uploadFileController/upload";

    public static final String COMMON_SERVICE_FILE_INFO = "http://common-service/api/uploadFileController/getAllUploadFileByIds/";

    public static final String MANAGEMENT_SERVICE_GET_USER = "http://management-service/rest/userResource/getUserById?userId=";

    public static final String MANAGEMENT_SERVICE_GET_DPARTMENT = "http://management-service/rest/departmentResource/getDepartment?id=";

}
