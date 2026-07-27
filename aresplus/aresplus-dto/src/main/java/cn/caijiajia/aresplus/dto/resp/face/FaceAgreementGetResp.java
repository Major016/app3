package cn.caijiajia.aresplus.dto.resp.face;

import cn.caijiajia.aresplus.dto.vo.contract.FaceAgreementVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * FaceAgreementGetResp
 *
 * @author shijianpeng
 */
@Data
public class FaceAgreementGetResp implements Serializable {
    private static final long serialVersionUID = 4229957720757228377L;
    @ApiModelProperty(value = "协议")
    private FaceAgreementVO faceAgreement;
}