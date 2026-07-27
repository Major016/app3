package cn.fintecher.fplms.service.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AsrText", description = "asr文本")
public class AsrText {

    @ApiModelProperty("语句id")
    private String statementId;

    @ApiModelProperty("角色")
    private String role;

    @ApiModelProperty("语句内容")
    private String content;

    @ApiModelProperty("语句开始时间")
    private String statementBegin;


}
