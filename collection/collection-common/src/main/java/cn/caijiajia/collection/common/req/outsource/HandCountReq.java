package cn.caijiajia.collection.common.req.outsource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "委外自动化--手别请求体")
public class HandCountReq {

    @ApiModelProperty("自动编号")
    private Long id;

    @ApiModelProperty("手别")
    private String handCount;

    @ApiModelProperty("sftp的host")
    private String sftpHost;

    @ApiModelProperty("sftp端口")
    private Integer sftpPort;

    @ApiModelProperty("sftp的帐号")
    private String sftpAccount;

    @ApiModelProperty("Sft的密码")
    private String sftpPwd;

    @ApiModelProperty("sftp的路径")
    private String sftpPath;

    @ApiModelProperty("所选列")
    private List<String> dataCols;
}
