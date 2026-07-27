package cn.fintecher.fplms.service.service.auth;

import cn.caijiajia.collectionbase.enums.RuleCategory;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.PersonalContact;
import cn.fintecher.fplms.service.model.request.CaseSensitiveReq;
import cn.fintecher.fplms.service.model.response.PersonInfoResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.PersonalContactRepository;
import cn.fintecher.fplms.service.service.CardService;
import cn.fintecher.fplms.service.service.CaseOperatorPageService;
import cn.fintecher.fplms.service.service.UserSupplementService;
import cn.fintecher.fplms.service.service.enums.PersonalInfoAttributeEnum;
import cn.fintecher.fplms.service.utils.INameConvertEnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * 案件敏感信息获取
 *
 * @author shijianpeng
 */
@Service
public class CaseSensitiveService {
    @Resource
    private CaseInfoRepository caseInfoRepository;
    @Resource
    private PersonalContactRepository personalContactRepository;
    @Resource
    private CardService cardService;
    @Resource
    private CaseAuthService caseAuthService;
    @Resource
    private UserSupplementService userSupplementService;
    @Resource
    private CaseOperatorPageService caseOperatorPageService;

    /**
     * 个人-获取案件明文信息无鉴权
     *
     * @param req       req
     * @param userModel userModel
     * @return PersonInfoResponse
     */
    public PersonInfoResponse getCaseAttributeAuthPersonal(CaseSensitiveReq req, UserModel userModel) {
        // 公共参数
        String clientIp = req.getClientIp();
        String attribute = req.getAttribute();
        RuleCategory ruleCategory = req.getRuleCategory();
        // 属性
        PersonalInfoAttributeEnum attributeEnum = INameConvertEnumUtils.convertToEnum(PersonalInfoAttributeEnum.class, attribute);
        if (attributeEnum == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.UN_SUPPORT_OPERATION_TYPE_MSG);
        }
        switch (attributeEnum) {
            case email:
                // 邮箱
            case idCard:
                // 证件号
            case identAddress:
                // 证件地址
            case companyName: {
                // 公司名称
                String caseNumber = req.getCaseNumber();
                // 鉴权
                caseAuthService.authPersonal(ruleCategory, caseNumber, userModel);
                // 获取明文
                return caseOperatorPageService.queryPersonalInfoNoSensitive(caseNumber, attribute, clientIp, userModel);
            }
            case cardNo: {
                // 卡号
                String uid = req.getUid();
                String cardId = req.getCardId();
                // 查询客户号
                String caseNumber = caseInfoRepository.findCaseNumberByUidAndTenantCode(uid, userModel.getSelectTenantCode());
                if (StringUtils.isBlank(caseNumber)) {
                    // 不存在
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.DATA_AUTH_ERROR_MSG);
                }
                // 鉴权
                caseAuthService.authPersonal(ruleCategory, caseNumber, userModel);
                // 获取明文
                String cardNo = cardService.queryNotDesensitizationCard(uid, caseNumber, cardId, clientIp, userModel);
                // 组装返回
                PersonInfoResponse personInfoResponse = new PersonInfoResponse();
                personInfoResponse.setCardNo(cardNo);
                return personInfoResponse;
            }
            case contactPhone: {
                // 联系人号码
                Long id = req.getId();
                Optional<PersonalContact> personalContactOptional = personalContactRepository.findById(id);
                if (!personalContactOptional.isPresent()) {
                    // 不存在
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.DATA_AUTH_ERROR_MSG);
                }
                PersonalContact personalContact = personalContactOptional.get();
                String caseNumber = personalContact.getCaseNumber();
                String phone = personalContact.getContValue();
                // 鉴权
                caseAuthService.authPersonal(ruleCategory, caseNumber, userModel);
                // 判断是否展示小眼睛
                caseOperatorPageService.checkStopContact(personalContact);
                // 组装返回
                PersonInfoResponse personInfoResponse = new PersonInfoResponse();
                personInfoResponse.setPhone(phone);
                return personInfoResponse;
            }
            case contactRedStopPhone: {
                // 联系人号码
                Long id = req.getId();
                Optional<PersonalContact> personalContactOptional = personalContactRepository.findById(id);
                if (!personalContactOptional.isPresent()) {
                    // 不存在
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.DATA_AUTH_ERROR_MSG);
                }
                PersonalContact personalContact = personalContactOptional.get();
                String caseNumber = personalContact.getCaseNumber();
                String phone = personalContact.getContValue();
                // 鉴权
                caseAuthService.authPersonal(ruleCategory, caseNumber, userModel);
                // 组装返回
                PersonInfoResponse personInfoResponse = new PersonInfoResponse();
                personInfoResponse.setPhone(phone);
                return personInfoResponse;
            }
            case supplementImg: {
                // 鉴权
                caseAuthService.authPersonal(ruleCategory, req.getCaseNumber(), userModel);
                // 影像材料-图片
                String imgId = req.getImgId();
                String imageType = req.getImageType();
                String img = userSupplementService.getImgBase64ByImgId(imgId, imageType);
                // 组装返回
                PersonInfoResponse personInfoResponse = new PersonInfoResponse();
                personInfoResponse.setImg(img);
                return personInfoResponse;
            }
            default:
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.UN_SUPPORT_OPERATION_TYPE_MSG);
        }
    }

    /**
     * 团队-获取案件明文信息无鉴权
     *
     * @param req       req
     * @param userModel userModel
     * @return PersonInfoResponse
     */
    public PersonInfoResponse getCaseAttributeAuthTeam(CaseSensitiveReq req, UserModel userModel) {
        // 公共参数
        String clientIp = req.getClientIp();
        String attribute = req.getAttribute();
        RuleCategory ruleCategory = req.getRuleCategory();
        // 属性
        PersonalInfoAttributeEnum attributeEnum = INameConvertEnumUtils.convertToEnum(PersonalInfoAttributeEnum.class, attribute);
        if (attributeEnum == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.UN_SUPPORT_OPERATION_TYPE_MSG);
        }
        switch (attributeEnum) {
            case email:
                // 邮箱
            case idCard:
                // 证件号
            case identAddress:
                // 证件地址
            case companyName: {
                // 公司名称
                String caseNumber = req.getCaseNumber();
                // 鉴权
                caseAuthService.authTeam(ruleCategory, caseNumber, userModel);
                // 获取明文
                return caseOperatorPageService.queryPersonalInfoNoSensitive(caseNumber, attribute, clientIp, userModel);
            }
            case cardNo: {
                // 卡号
                String uid = req.getUid();
                String cardId = req.getCardId();
                // 查询客户号
                String caseNumber = caseInfoRepository.findCaseNumberByUidAndTenantCode(uid, userModel.getSelectTenantCode());
                if (StringUtils.isBlank(caseNumber)) {
                    // 不存在
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.DATA_AUTH_ERROR_MSG);
                }
                // 鉴权
                caseAuthService.authTeam(ruleCategory, caseNumber, userModel);
                // 获取明文
                String cardNo = cardService.queryNotDesensitizationCard(uid, caseNumber, cardId, clientIp, userModel);
                // 组装返回
                PersonInfoResponse personInfoResponse = new PersonInfoResponse();
                personInfoResponse.setCardNo(cardNo);
                return personInfoResponse;
            }
            case contactPhone: {
                // 联系人号码
                Long id = req.getId();
                Optional<PersonalContact> personalContactOptional = personalContactRepository.findById(id);
                if (!personalContactOptional.isPresent()) {
                    // 不存在
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.DATA_AUTH_ERROR_MSG);
                }
                PersonalContact personalContact = personalContactOptional.get();
                String caseNumber = personalContact.getCaseNumber();
                String phone = personalContact.getContValue();
                // 鉴权
                caseAuthService.authTeam(ruleCategory, caseNumber, userModel);
                // 判断是否展示小眼睛
                caseOperatorPageService.checkStopContact(personalContact);
                // 组装返回
                PersonInfoResponse personInfoResponse = new PersonInfoResponse();
                personInfoResponse.setPhone(phone);
                return personInfoResponse;
            }
            case contactRedStopPhone: {
                // 联系人号码
                Long id = req.getId();
                Optional<PersonalContact> personalContactOptional = personalContactRepository.findById(id);
                if (!personalContactOptional.isPresent()) {
                    // 不存在
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.DATA_AUTH_ERROR_MSG);
                }
                PersonalContact personalContact = personalContactOptional.get();
                String caseNumber = personalContact.getCaseNumber();
                String phone = personalContact.getContValue();
                // 鉴权
                caseAuthService.authTeam(ruleCategory, caseNumber, userModel);
                // 组装返回
                PersonInfoResponse personInfoResponse = new PersonInfoResponse();
                personInfoResponse.setPhone(phone);
                return personInfoResponse;
            }
            case supplementImg: {
                // 影像材料-图片
                String caseNumber = req.getCaseNumber();
                // 鉴权
                caseAuthService.authTeam(ruleCategory, caseNumber, userModel);
                String imgId = req.getImgId();
                String imageType = req.getImageType();
                String img = userSupplementService.getImgBase64ByImgId(imgId, imageType);
                // 组装返回
                PersonInfoResponse personInfoResponse = new PersonInfoResponse();
                personInfoResponse.setImg(img);
                return personInfoResponse;
            }
            default:
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.UN_SUPPORT_OPERATION_TYPE_MSG);
        }
    }

    /**
     * 获取案件明文信息无鉴权
     *
     * @param req       req
     * @param userModel userModel
     * @return PersonInfoResponse
     */
    public PersonInfoResponse getCaseAttributeNoAuth(CaseSensitiveReq req, UserModel userModel) {
        // 公共参数
        String clientIp = req.getClientIp();
        String attribute = req.getAttribute();
        // 属性
        PersonalInfoAttributeEnum attributeEnum = INameConvertEnumUtils.convertToEnum(PersonalInfoAttributeEnum.class, attribute);
        if (attributeEnum == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.UN_SUPPORT_OPERATION_TYPE_MSG);
        }
        switch (attributeEnum) {
            case email:
                // 邮箱
            case idCard:
                // 证件号
            case identAddress:
                // 证件地址
            case companyName: {
                // 公司名称
                String caseNumber = req.getCaseNumber();
                // 获取明文
                return caseOperatorPageService.queryPersonalInfoNoSensitive(caseNumber, attribute, clientIp, userModel);
            }
            case cardNo: {
                // 卡号
                String uid = req.getUid();
                String cardId = req.getCardId();
                // 查询客户号
                String caseNumber = caseInfoRepository.findCaseNumberByUidAndTenantCode(uid, userModel.getSelectTenantCode());
                if (StringUtils.isBlank(caseNumber)) {
                    // 不存在
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.DATA_AUTH_ERROR_MSG);
                }
                // 获取明文
                String cardNo = cardService.queryNotDesensitizationCard(uid, caseNumber, cardId, clientIp, userModel);
                // 组装返回
                PersonInfoResponse personInfoResponse = new PersonInfoResponse();
                personInfoResponse.setCardNo(cardNo);
                return personInfoResponse;
            }
            case contactPhone: {
                // 联系人号码
                Long id = req.getId();
                Optional<PersonalContact> personalContactOptional = personalContactRepository.findById(id);
                if (!personalContactOptional.isPresent()) {
                    // 不存在
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.DATA_AUTH_ERROR_MSG);
                }
                PersonalContact personalContact = personalContactOptional.get();
                String phone = personalContact.getContValue();
                // 判断是否展示小眼睛
                caseOperatorPageService.checkStopContact(personalContact);
                // 组装返回
                PersonInfoResponse personInfoResponse = new PersonInfoResponse();
                personInfoResponse.setPhone(phone);
                return personInfoResponse;
            }
            case contactRedStopPhone: {
                // 联系人号码
                Long id = req.getId();
                String phone = personalContactRepository.selectContValueById(id);
                // 组装返回
                PersonInfoResponse personInfoResponse = new PersonInfoResponse();
                personInfoResponse.setPhone(phone);
                return personInfoResponse;
            }
            case supplementImg: {
                // 影像材料-图片
                String imgId = req.getImgId();
                String imageType = req.getImageType();
                String img = userSupplementService.getImgBase64ByImgId(imgId, imageType);
                // 组装返回
                PersonInfoResponse personInfoResponse = new PersonInfoResponse();
                personInfoResponse.setImg(img);
                return personInfoResponse;
            }
            default:
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.UN_SUPPORT_OPERATION_TYPE_MSG);
        }
    }

}
