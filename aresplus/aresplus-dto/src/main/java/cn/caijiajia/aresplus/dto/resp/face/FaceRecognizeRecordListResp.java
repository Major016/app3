package cn.caijiajia.aresplus.dto.resp.face;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * FaceRecognizeRecordListResp
 *
 * @author shijianpeng
 */
@Data
public class FaceRecognizeRecordListResp implements Serializable {
    private static final long serialVersionUID = -1676037066835630489L;
    @ApiModelProperty(value = "比对Id")
    private Long id;
    @ApiModelProperty(value = "用户名")
    private String userName;
    @ApiModelProperty(value = "比对类型:HAS_SOURCE-有源,NO_SOURCE-无源")
    private String comparisonType;
    @ApiModelProperty(value = "比对类型描述")
    private String comparisonTypeDesc;
    @ApiModelProperty(value = "结果:SUCCESS-成功,FAIL-失败")
    private String result;
    @ApiModelProperty(value = "结果描述")
    private String resultDesc;
    @ApiModelProperty(value = "原因")
    private String msg;
    @ApiModelProperty(value = "活体检测得分")
    private String liveRate;
    @ApiModelProperty(value = "人脸比对得分")
    private String similarity;
    @ApiModelProperty(value = "创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
    @ApiModelProperty(value = "是否有活体照片最佳帧：0-否，1-是")
    private String showPhoto;
}
