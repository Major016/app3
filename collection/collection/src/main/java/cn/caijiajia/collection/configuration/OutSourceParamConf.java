package cn.caijiajia.collection.configuration;


import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * @author changyong
 * @date 2020/3/13 | 10:27 AM
 * @Description
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class OutSourceParamConf {

    // 公司内部的egress网关地址
    private String api;
    private String apiV2;

    // 云电猫/鲲鲤令牌
    private String apiYundianmaoUsername; //shuheapi
    private String apiYundianmaoPassword; //dd377a4dfeee7c4e3074002dbfedce20

    // 腾讯云AI令牌
    private String tencentSecretId;
    private String tencentSecretKey;
    private String tencentZipPwd = "0JbU5pGC2pWnEzcwxwdNVueXPEaRC235"; //解压文件密钥
    private String tencentInstId = "ins-eb8tkfui71";
    private String tencentQiAppId;
    private String tencentQiAccessKey;
    private String tencentQiSecretKey;
    // 腾讯AI的很多地址是在下载文件中，因此需要配置key为实际地址，value为网关地址，做地址替换
    private Map<String, String> downTencentApiMap = Maps.newHashMap();

    // 沃央令牌、ftp服务器信息
    private String woyangFtpIp;
    private Integer woyangFtpPort;
    private String woyangFtpUser;
    private String woyangFtpPwd;
    private String woyangFtpPath;
    private String woyangReqCode;
    private String woyangRequestCode = "huanbei";
    //aes加密秘钥seed
    private String woyangEncodeRules;
    private boolean woyangEncodeOpening = false;

    // 马上令牌
    private String apiMashangUserName;
    private String apiMashangPassword;
    private String apiMashangAppId;
    private String apiMashangPublicKey;
    private String apiMashangPrivateKey;
    private String apiMashangTimestamp;
    private String apiMashangSign;

    // 通用sftp服务器信息
    private String sftpIp;
    private Integer sftpPort;
    private String sftpUser;
    private String sftpPwd;
    private String sftpPath;

    // 94AIftp服务器信息
    private String jiusiFtpIp;
    private Integer jiusiFtpPort;
    private String jiusiFtpUser;
    private String jiusiFtpPwd;
    private String jiusiFtpPath;
    private String jiusiReqCode;
    private String jiusiAppKey;
    private String jiusiAppSecret;
    private String jiusiRequestCode = "huanbei";
    //aes加密秘钥seed
    private String jiusiEncodeRules;
    private boolean jiusiEncodeOpening = false;

    //百融登陆用户信息
    private String apiBairongUserName;
    private String apiBairongPassword;
    private String apiBairongCode;
    //
    private String baiRongSpecialCaseName;
    private Integer baiRongSourceCompanyId;
    private String baiRongStrategyNumber;
    private String baiRongModelNumber;

    //委外加密秘钥seed（不包含供应商名 shuhe+时间+随机六位数）
    private String weiwaiEncodeRules;
    private boolean weiwaiEncodeOpening = false;
    private List<String> weiwaiEncodeAccounts = Lists.newArrayList();

}
