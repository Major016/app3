package cn.caijiajia.collection.common.resp.outsource;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OutsourceHandsResp {

    @ApiModelProperty("总记录数")
    private Long recordTotalCount;

    @ApiModelProperty("每页条数")
    private Integer pages;

    @ApiModelProperty("批次数据")
    private List<OutsourceHandsResp.Info> infoList;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Info {
        @ApiModelProperty("自动编号")
        private Long id;

        @ApiModelProperty("手别")
        private String handCount;

        @ApiModelProperty("sftp的host")
        private String sftpHost;

        @ApiModelProperty("sftp端口")
        private String sftpPort;

        @ApiModelProperty("sftp的帐号")
        private String sftpAccount;

        @ApiModelProperty("Sft的密码")
        private String sftpPwd;

        @ApiModelProperty("sftp的路径")
        private String sftpPath;

        @ApiModelProperty("所选列")
        private Map<String, String> dataCols;
    }
}
