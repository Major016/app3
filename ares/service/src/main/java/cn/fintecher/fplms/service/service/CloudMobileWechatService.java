package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.dto.enums.DeleteStatus;
import cn.caijiajia.contactinfrastructure.feignclient.CloudWorkPhoneFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.PersonalContact;
import cn.fintecher.fplms.entity.domain.PlcCloudMobileAccount;
import cn.fintecher.fplms.service.model.request.CloudMobileWechatRequest;
import cn.fintecher.fplms.service.model.response.CloudMobileWechatAddFriendResponse;
import cn.fintecher.fplms.service.model.response.CloudMobileWechatOpenFriendResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.PersonalContactRepository;
import cn.fintecher.fplms.service.repository.PlcCloudMobileAccountRepository;
import cn.hutool.crypto.digest.DigestUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 云微信服务
 */
@Slf4j
@Service
public class CloudMobileWechatService {


    @Autowired
    private PlcCloudMobileAccountRepository plcCloudMobileAccountRepository;
    @Autowired
    private CloudWorkPhoneFeignClient cloudWorkPhoneFeignClient;

    @Autowired
    private PersonalContactRepository personalContactRepository;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private PlcCallRecordServer plcCallRecordServer;

    /**
     * 获取用户令牌
     *
     * 该方法用于根据用户名获取用户的相关令牌（Token），使用HTTP请求方式获取数据
     *
     * @param userName 用户名，用于查询用户相关的令牌信息
     * @return 返回一个ResponseEntity对象，其中包含有关令牌的字符串信息和HTTP状态码
     */
    public ResponseEntity<String> getToken(String userName){
        PlcCloudMobileAccount userAccount = plcCloudMobileAccountRepository.selectByStaffUserName(userName, DeleteStatus.NO.getCode());
        if(userAccount == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"该用户未绑定云手机账号！");
        }
        return ResponseEntity.ok(cloudWorkPhoneFeignClient.getToken(userAccount.getMobileAccount()).getData());
    }

    /**
     * 获取添加好友信息
     *
     * 该方法用于处理添加好友的请求，根据传入的请求信息和用户模型，构造并发送HTTP请求，
     * 以获取添加好友的相关信息响应这些信息包括但不限于是否可以添加好友、好友添加结果等
     *
     * @param cloudMobileWechatRequest 云移动微信请求对象，包含添加好友所需的各种参数
     * @param userModel 用户模型对象，包含用户的相关信息，用于验证用户身份或权限
     * @return 返回一个包含CloudMobileWechatAddFirendResponse对象的ResponseEntity，
     *         其中CloudMobileWechatAddFirendResponse对象封装了添加好友的响应信息
     */
    public ResponseEntity<CloudMobileWechatAddFriendResponse> getAddFriendInfo(CloudMobileWechatRequest cloudMobileWechatRequest, UserModel userModel){
        PlcCloudMobileAccount userAccount = plcCloudMobileAccountRepository.selectByStaffUserName(userModel.getUserName(), DeleteStatus.NO.getCode());
        if(userAccount == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"该用户未绑定云手机账号！");
        }
        //获取联系人信息
        Optional<PersonalContact> contactOptional =  personalContactRepository.findById(cloudMobileWechatRequest.getContId());
        if(!contactOptional.isPresent()){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"联系人不存在");
        }
        CloudMobileWechatAddFriendResponse cloudMobileWechatAddFriendResponse = new CloudMobileWechatAddFriendResponse();
        cloudMobileWechatAddFriendResponse.setPhoneSha256(DigestUtil.sha256Hex(contactOptional.get().getContValue()));
        cloudMobileWechatAddFriendResponse.setUid(caseInfoRepository.findUidByCaseNumber(cloudMobileWechatRequest.getCaseNumber()));
        cloudMobileWechatAddFriendResponse.setCaseNumber(cloudMobileWechatRequest.getCaseNumber());
        cloudMobileWechatAddFriendResponse.setRealName(contactOptional.get().getCustomerName());
        cloudMobileWechatAddFriendResponse.setSocialRelations(contactOptional.get().getSocialRelation());
        cloudMobileWechatAddFriendResponse.setVirtualPhoneNumber(plcCallRecordServer.numberVirtualCode(contactOptional.get().getContValue()));

        return ResponseEntity.ok(cloudMobileWechatAddFriendResponse);
    }

    /**
     * 获取开放平台好友会话信息
     *
     * @param cloudMobileWechatRequest 移动微信请求对象，包含请求参数
     * @param userModel 用户模型对象，包含用户相关信息
     * @return 返回包含开放平台好友会话信息的响应实体
     */
    public ResponseEntity<CloudMobileWechatOpenFriendResponse> getOpenFriendSessionInfo(CloudMobileWechatRequest cloudMobileWechatRequest, UserModel userModel){
        PlcCloudMobileAccount userAccount = plcCloudMobileAccountRepository.selectByStaffUserName(userModel.getUserName(), DeleteStatus.NO.getCode());
        if(userAccount == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"该用户未绑定云手机账号！");
        }
        //获取联系人信息
        Optional<PersonalContact> contactOptional =  personalContactRepository.findById(cloudMobileWechatRequest.getContId());
        if(!contactOptional.isPresent()){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"联系人不存在");
        }
        CloudMobileWechatOpenFriendResponse cloudMobileWechatOpenFriendResponse = new CloudMobileWechatOpenFriendResponse();
        cloudMobileWechatOpenFriendResponse.setPhoneSha256(DigestUtil.sha256Hex(contactOptional.get().getContValue()));
        cloudMobileWechatOpenFriendResponse.setUid(caseInfoRepository.findUidByCaseNumber(cloudMobileWechatRequest.getCaseNumber()));

        return ResponseEntity.ok(cloudMobileWechatOpenFriendResponse);
    }
}
