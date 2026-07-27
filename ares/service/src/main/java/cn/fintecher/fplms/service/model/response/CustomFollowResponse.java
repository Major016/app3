package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.entity.domain.PlcCollectionAccount;
import cn.fintecher.fplms.service.model.CustomFollowDetail;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @Author: chenxiang.xuan
 * @Date: 2021/3/19
 * @Version: 1.0
 */
@Data
public class CustomFollowResponse {

    @ApiModelProperty(value = "是否成功")
    private CommonFlag isSuccess;

    @ApiModelProperty(value = "文件url")
    private String url;

    @ApiModelProperty(value = "自定义催收集合")
    List<CustomFollowDetail> customFollowDetailList;

    @ApiModelProperty(value = "导入excel数据客户姓名集合")
    private String personalNameKey;

    @ApiModelProperty(value = "导入excel数据客户号集合")
    private String personalNoKey;

    @ApiModelProperty(value = "成功数")
    private int successCount;

    @ApiModelProperty(value = "失败数")
    private int errorCount;
}
