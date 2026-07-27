package cn.caijiajia.aresplus.dto.req.face;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * FaceRecognizeRecordListReq
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class FaceRecognizeRecordListReq extends PageRequest {
    private static final long serialVersionUID = 5650867354042953787L;
    @ApiModelProperty(value = "比对Id")
    private List<Long> ids;
    @ApiModelProperty(value = "用户名")
    private List<String> userNames;
    @ApiModelProperty(value = "比对类型")
    private String comparisonType;
    @ApiModelProperty(value = "结果")
    private String result;
    @ApiModelProperty(value = "供应商比对码释义")
    private List<String> messages;
    @ApiModelProperty(value = "创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtStart;
    @ApiModelProperty(value = "创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtEnd;
}