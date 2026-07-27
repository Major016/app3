package cn.caijiajia.aresplus.application.service.notary;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.gateway.AresPlusGatewayAdaptor;
import cn.caijiajia.aresplus.application.utils.PasswordUtil;
import cn.caijiajia.aresplus.application.utils.Zip4jUtil;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.enums.notary.NotaryChannelApiEnum;
import cn.caijiajia.aresplus.dto.req.notary.NotaryCreateReq;
import cn.caijiajia.aresplus.dto.req.notary.NotaryExecuteReq;
import cn.caijiajia.aresplus.dto.req.notary.NotaryFaceConfirmReq;
import cn.caijiajia.aresplus.dto.req.notary.NotaryMaterialAppendReq;
import cn.caijiajia.aresplus.dto.resp.notary.*;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class NotaryApiService implements NotaryGwService{

    @Autowired
    private AresPlusGatewayAdaptor aresPlusGatewayAdaptor;
    @Autowired
    private Configs configs;

    private final static String DIGEST_ALGORITHM_MD5 = "MD5";
    private static final String SUPPLIER_NAME = "suyuan";


    @Override
    public NotaryFileUrlResponse queryFileUrl(File file){
        //文件为空不做处理
        NotaryFileUrlResponse notaryFileUrlResponse=null;
        if(!file.exists()){
            notaryFileUrlResponse.setCode("210");
            notaryFileUrlResponse.setMsg("文件内容为空");
            return notaryFileUrlResponse;
        }
        //生成加密的zip文件
        String pwd = PasswordUtil.createPwd(10);
        Zip4jUtil.checkMkdir(Constants.TMP_ZIP_FOLDER);
        String fileName= IdUtil.simpleUUID() +".zip";
        String fileAllPath = Constants.TMP_ZIP_FOLDER+"/"+fileName;

        Zip4jUtil.zipFileWithPassword(file,fileAllPath,pwd);

        File zipFile = new File(fileAllPath);
        String fileEncode=null;
        try{
            fileEncode = Base64.getEncoder().encodeToString(encryptMD5(FileUtils.readFileToByteArray(zipFile)));
        }catch(Exception e){
            e.printStackTrace();
        }

        Map<String,Object> dataMap = new HashMap<>();
        dataMap.put("contentMd5",fileEncode);
        dataMap.put("contentType","application/octet-stream");
        dataMap.put("fileName",fileName);
        dataMap.put("fileSecret",pwd);


        notaryFileUrlResponse = aresPlusGatewayAdaptor.sendMsg(SUPPLIER_NAME, NotaryChannelApiEnum.SUYUAN_FILE_URL, JSON.toJSONString(dataMap), NotaryFileUrlResponse.class);
        log.info("suyan queryUrl result[{}]", JSON.toJSONString(notaryFileUrlResponse));
        notaryFileUrlResponse.setZipPath(fileAllPath);
        return notaryFileUrlResponse;
    }

    @Override
    public NotaryUploadFileResponse uploadFile(String fileUrl, String contentMd5, String zipFile)  {

        NotaryUploadFileResponse notaryUploadFileResponse=null;
        try {
            String domain=configs.getEgressHost().get("suyuan");
            Map<String,Object> dataMap = new HashMap<>();
            dataMap.put("contentMd5",contentMd5);
            dataMap.put("fileUrl",replaceDomainAndPort(domain,fileUrl));
            dataMap.put("body",FileUtils.readFileToByteArray(new File(zipFile)));
            notaryUploadFileResponse= aresPlusGatewayAdaptor.sendMsg(SUPPLIER_NAME, NotaryChannelApiEnum.SUYUAN_FILE_UPLOAD, JSON.toJSONString(dataMap), NotaryUploadFileResponse.class);
        }catch (Exception e){
            log.error("速猿文件上传异常",e);
        }
        return notaryUploadFileResponse;
    }

    @Override
    public SignStatusQueryResponse signStatusQuery(String busId) {
        Map<String,Object> dataMap = new HashMap<>();
        dataMap.put("busId",busId);
        SignStatusQueryResponse signStatusQueryResponse=null;
        try {
            signStatusQueryResponse = aresPlusGatewayAdaptor.sendMsg(SUPPLIER_NAME, NotaryChannelApiEnum.SUYUAN_SIGN_STATUS_QUERY, JSON.toJSONString(dataMap), SignStatusQueryResponse.class);
        }catch (Exception e){
            log.error("公证业务签署状态查询异常",e);
        }
        return signStatusQueryResponse;
    }

    @Override
    public NotaryServiceCancelResponse notaryServiceCancel(String busId) {
        Map<String,Object> dataMap = new HashMap<>();
        dataMap.put("busId",busId);
        NotaryServiceCancelResponse serviceCancelResponse=null;
        try {
            serviceCancelResponse = aresPlusGatewayAdaptor.sendMsg(SUPPLIER_NAME, NotaryChannelApiEnum.NOTARY_SERVICE_CANCEL, JSON.toJSONString(dataMap), NotaryServiceCancelResponse.class);
        }catch (Exception e){
            log.error("赋强公证业务撤销异常",e);
        }
        return serviceCancelResponse;
    }

    @Override
    public NotaryCreateResponse notaryCreate(NotaryCreateReq req) {
        req.setNotifyUrl(configs.getNotifyUrl());
        NotaryCreateResponse notaryCreateResponse=null;
        try {
            notaryCreateResponse = aresPlusGatewayAdaptor.sendMsg(SUPPLIER_NAME, NotaryChannelApiEnum.NOTARY_CREATE, JSON.toJSONString(req), NotaryCreateResponse.class);
        }catch (Exception e){
            log.error("赋强公证业务申请异常",e);
        }
        return notaryCreateResponse;
    }

    @Override
    public NotaryModel notarySms(String busId) {
        Map<String,Object> dataMap = new HashMap<>();
        dataMap.put("busId",busId);
        NotaryModel notaryModel=null;
        try {
            notaryModel = aresPlusGatewayAdaptor.sendMsg(SUPPLIER_NAME, NotaryChannelApiEnum.NOTARY_SMS, JSON.toJSONString(dataMap), NotaryModel.class);
        }catch (Exception e){
            log.error("赋强办理短信异常",e);
        }
        return notaryModel;
    }

    @Override
    public NotaryCreateResponse notaryExecute(NotaryExecuteReq req) {
        NotaryCreateResponse notaryCreateResponse=null;
        try {
            notaryCreateResponse = aresPlusGatewayAdaptor.sendMsg(SUPPLIER_NAME, NotaryChannelApiEnum.NOTARY_EXECUTE, JSON.toJSONString(req), NotaryCreateResponse.class);
        }catch (Exception e){
            log.error("申请执行证书异常",e);
        }
        return notaryCreateResponse;
    }

    @Override
    public NotaryModel notaryFaceConfirm(NotaryFaceConfirmReq req) {
        NotaryModel notaryModel=null;
        try {
            notaryModel = aresPlusGatewayAdaptor.sendMsg(SUPPLIER_NAME, NotaryChannelApiEnum.NOTARY_FACE_CONFIRM, JSON.toJSONString(req), NotaryCreateResponse.class);
        }catch (Exception e){
            log.error("提交意愿视频异常",e);
        }
        return notaryModel;
    }

    @Override
    public NotaryModel notaryMaterialAppend(NotaryMaterialAppendReq req) {
        NotaryModel notaryModel = null;
        try {
            notaryModel = aresPlusGatewayAdaptor.sendMsg(SUPPLIER_NAME, NotaryChannelApiEnum.NOTARY_MATERIAL_APPEND, JSON.toJSONString(req), NotaryModel.class);
        } catch (Exception e) {
            log.error("补充执⾏证书材料,req:{}", req, e);
        }
        return notaryModel;
    }

    public static byte[] encryptMD5(byte[] data) throws IOException {
        try {
            MessageDigest md = MessageDigest.getInstance(DIGEST_ALGORITHM_MD5);
            return md.digest(data);
        } catch (GeneralSecurityException var3) {
            throw new IOException(var3.toString());
        }
    }


    public static String replaceDomainAndPort(String domain,String url){
        String url_bak = "";
        StringBuffer url1=null;
        if(url.indexOf("//") != -1 ){
            String[] splitTemp = url.split("//");
            url_bak = "http:"+"//"+domain;
            if(splitTemp.length >=1 && splitTemp[1].indexOf("/") != -1){
                String[] urlTemp2 = splitTemp[1].split("/");
                url1=new StringBuffer(url_bak);
                if(urlTemp2.length > 1){
                    for(int i = 1;i < urlTemp2.length; i++){
                        StringBuffer bf=new StringBuffer();
                        bf.append("/") ;
                        bf.append(urlTemp2[i]);
                        url1.append(bf);
                    }
                }
            }
        }
        return url1.toString();
    }
}
