package cn.caijiajia.themis.dto.resp.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * CompanyConfigResp
 *
 * @author shijianpeng
 */
@ApiModel(value = "CompanyConfigResp", description = "公司配置响应")
@Data
public class CompanyConfigResp implements Serializable {
    private static final long serialVersionUID = 3376321195170763101L;
    @ApiModelProperty("公司简称")
    private String shortName;
    @ApiModelProperty("公司代码")
    private String companyCode;
    @ApiModelProperty("Sftp地址")
    private String sftpHost;
    @ApiModelProperty("Sftp端口")
    private String sftpPort;
    @ApiModelProperty("Sftp账号")
    private String sftpAccount;
    @ApiModelProperty("Sftp密码")
    private String sftpPassword;
    @ApiModelProperty("Sftp路径")
    private String sftpPath;
    @ApiModelProperty("法诉sftp文件配置")
    private Map<String, Object> sftpFileConfig;
}
