package cn.caijiajia.aresplus.application.service.notary;

import cn.caijiajia.aresplus.dto.req.notary.NotaryCreateReq;
import cn.caijiajia.aresplus.dto.req.notary.NotaryExecuteReq;
import cn.caijiajia.aresplus.dto.req.notary.NotaryFaceConfirmReq;
import cn.caijiajia.aresplus.dto.req.notary.NotaryMaterialAppendReq;
import cn.caijiajia.aresplus.dto.resp.notary.*;

import java.io.File;

/**
 * @author admin
 */
public interface NotaryGwService {

    /**
     * 获取文件上传地址
     * param file
     * @return NotaryFileUrlResponse
     */
    NotaryFileUrlResponse queryFileUrl(File file) ;


    /**
     * 获取文件上传地址
     * param fileUrl content inputStream
     * @return NotaryFileUrlResponse
     */
    NotaryUploadFileResponse uploadFile(String fileUrl, String contentMd5, String zipFile) ;


    /**
     * 公证签署状态查询
     * param busId
     * @return NotaryModel
     */
    SignStatusQueryResponse signStatusQuery(String busId);

    /**
     * 赋强公证业务撤销
     * param busId
     * @return NotaryModel
     */
    NotaryServiceCancelResponse notaryServiceCancel(String busId);


    /**
     * 公证申请
     * param NotaryCreateReq
     * @return NotaryCreateResponse
     */
    NotaryCreateResponse notaryCreate(NotaryCreateReq req);


    /**
     * 公证办理短信
     * param busId
     * @return NotaryModel
     */
    NotaryModel notarySms(String busId);


    /**
     * 申请执行证书
     * param req
     * @return NotaryModel
     */
    NotaryCreateResponse notaryExecute(NotaryExecuteReq req);


    /**
     * 5.2 提交意愿视频确认
     * param req
     * @return NotaryModel
     */
    NotaryModel notaryFaceConfirm(NotaryFaceConfirmReq req);

    /**
     * 5.4 补充执⾏证书材料
     *
     * @param req req
     * @return NotaryModel
     */
    NotaryModel notaryMaterialAppend(NotaryMaterialAppendReq req);
}
