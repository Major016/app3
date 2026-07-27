package cn.caijiajia.aresplus.dto.req.notary;

import lombok.Data;

@Data
public class NotaryFaceConfirmReq {

    private String busId;

    private String intentionFileId;

    private String faceFileId;
}
