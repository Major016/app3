package cn.caijiajia.themis.application.service.system;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.outsource.OutSourceCompanyListRequest;
import cn.caijiajia.aresplus.dto.req.outsource.OutSourceCompanyRequest;
import cn.caijiajia.aresplus.dto.resp.outsource.OutSourceCompanyResponse;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.collectionbase.enums.CommonState;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.converter.law.CompanyAssignedSubjectInfoConverter;
import cn.caijiajia.themis.application.converter.law.CompanyConverter;
import cn.caijiajia.themis.application.converter.law.CompanyCoprRepmtAcctInfoConverter;
import cn.caijiajia.themis.application.manager.system.SysRoleDataAuthManger;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.req.law.CompanyConfigReq;
import cn.caijiajia.themis.dto.req.law.CompanyListReq;
import cn.caijiajia.themis.dto.req.law.CompanyReq;
import cn.caijiajia.themis.dto.req.law.CompanyUpdateReq;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.law.CompanyAssignedSubjectInfoResp;
import cn.caijiajia.themis.dto.resp.law.CompanyConfigResp;
import cn.caijiajia.themis.dto.resp.law.CompanyListResp;
import cn.caijiajia.themis.dto.resp.law.CompanyResp;
import cn.caijiajia.themis.dto.vo.system.DictVO;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.CompanyAssignedSubjectInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.CompanyCoprRepmtAcctInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.CompanyExtraInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * The type Company service.
 *
 * @Author dengyuanshuai
 * @Description 公司管理服务
 * @Date 2023 /9/13
 */
@Slf4j
@Service
public class CompanyService {
    @Resource
    private CompanyAssignedSubjectInfoConverter companyAssignedSubjectInfoConverter;
    @Resource
    private CompanyCoprRepmtAcctInfoConverter companyCoprRepmtAcctInfoConverter;
    @Resource
    private CompanyCoprRepmtAcctInfoDAO companyCoprRepmtAcctInfoDAO;
    @Resource
    private SysDepartmentService sysDepartmentService;
    @Resource
    private SysRoleDataAuthManger sysRoleDataAuthManger;
    @Resource
    private CompanyAssignedSubjectInfoDAO companyAssignedSubjectInfoDAO;


    @Resource
    private CompanyExtraInfoDAO companyExtraInfoDAO;
    @Resource
    private Configs configs;
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;
    @Resource
    private CompanyConverter companyConverter;

    /**
     * Query company assigned subject info by company code list.
     *
     * @param companyCode the company code
     * @return the list
     */
    public List<CompanyAssignedSubjectInfoResp> queryCompanyAssignedSubjectInfoByCompanyCode(String companyCode) {
        // 根据公司code查询
        CompanyAssignedSubjectInfoExample companyAssignedSubjectInfoExample = new CompanyAssignedSubjectInfoExample();
        companyAssignedSubjectInfoExample.createCriteria()
                .andCompanyCodeEqualTo(companyCode);
        List<CompanyAssignedSubjectInfo> companyAssignedSubjectInfos = companyAssignedSubjectInfoDAO.selectByExample(companyAssignedSubjectInfoExample);
        if (CollectionUtils.isEmpty(companyAssignedSubjectInfos)) {
            return Collections.emptyList();
        }
        // 转换
        return companyAssignedSubjectInfos.stream().map(companyAssignedSubjectInfoConverter::toAssignedSubjectInfoResp).collect(Collectors.toList());
    }

    /**
     * Query company assigned subject info by company code and name list.
     *
     * @param companyCode the company code
     * @param name        the name
     * @return the list
     */
    public List<CompanyAssignedSubjectInfoResp> queryCompanyAssignedSubjectInfoByCompanyCodeAndName(String companyCode,String name) {
        // 根据公司code、name查询
        CompanyAssignedSubjectInfoExample companyAssignedSubjectInfoExample = new CompanyAssignedSubjectInfoExample();
        CompanyAssignedSubjectInfoExample.Criteria criteria = companyAssignedSubjectInfoExample.createCriteria();
        criteria.andCompanyCodeEqualTo(companyCode);
        if(StringUtils.isNotBlank(name)){
            criteria.andFullNameEqualTo(name);
        }
        List<CompanyAssignedSubjectInfo> companyAssignedSubjectInfos = companyAssignedSubjectInfoDAO.selectByExample(companyAssignedSubjectInfoExample);
        if (CollectionUtils.isEmpty(companyAssignedSubjectInfos)) {
            return Collections.emptyList();
        }
        // 转换
        return companyAssignedSubjectInfos.stream().map(companyAssignedSubjectInfoConverter::toAssignedSubjectInfoResp).collect(Collectors.toList());
    }

    /**
     * 根据统一社会信用代码查询
     *
     * @param socialCreditCode 社会统一信用代码
     * @return CompanyAssignedSubjectInfo company assigned subject info
     */
    public CompanyAssignedSubjectInfo selectBySocialCreditCode(String socialCreditCode) {
        // 根据统一社会信用代码查询
        return companyAssignedSubjectInfoDAO.selectBySocialCreditCode(socialCreditCode);
    }

    /**
     * 根据Id查询
     *
     * @param id id
     * @return CompanyAssignedSubjectInfo company assigned subject info
     */
    public CompanyAssignedSubjectInfo selectByAssignedSubjectId(Long id) {
        // 根据统一社会信用代码查询
        return companyAssignedSubjectInfoDAO.selectByPrimaryKey(id);
    }

    /**
     * 公司列表
     *
     * @param req req
     * @return PageResp<CompanyListResp> company list
     */
    public PageResp<CompanyListResp> getCompanyList(CompanyListReq req) {
        OutSourceCompanyListRequest request = companyConverter.companyListReq2OutSourceCompanyListReq(req);
        // 仅仅获取诉讼手别的公司
        request.setHandLevelLike(ConstantConfigCode.COLLECTION_HAND_12.getCode());
        List<String> dataAuthCompanyCodeList;
        String companyCode = req.getCompanyCode();
        try {
            dataAuthCompanyCodeList = sysRoleDataAuthManger.getCompanyCodeList(companyCode);
        } catch (CjjClientException e) {
            log.warn("no data auth,companyCode:{}", companyCode, e);
            return PageResp.empty();
        }
        request.setCompanyCodeList(dataAuthCompanyCodeList);
        // 查询公司列表
        PageResponse<OutSourceCompanyResponse> response = aresPlusFeignClient.getCompanyList(request);
        if (response == null) {
            return PageResp.empty();
        }
        List<OutSourceCompanyResponse> outSourceCompanyResponseList = response.getContent();
        if (CollectionUtils.isEmpty(outSourceCompanyResponseList)) {
            return PageResp.empty();
        }
        // 查询公司附加信息
        Map<String, CompanyExtraInfo> companyExtraInfoMap = this.getStringCompanyExtraInfoMap(outSourceCompanyResponseList);
        // 转换
        List<CompanyListResp> companyListRespList = outSourceCompanyResponseList.stream()
                .map(outSourceCompanyResponse -> {
                    // 转换
                    CompanyListResp companyListResp = companyConverter.outSourceCompanyResponse2CompanyListResp(outSourceCompanyResponse);
                    companyListResp.setStatus(Status.getDescByCode(companyListResp.getStatus()));
                    CompanyExtraInfo companyExtraInfo = companyExtraInfoMap.get(companyListResp.getCompanyCode());
                    if (companyExtraInfo != null) {
                        companyListResp.setFullName(companyExtraInfo.getFullName());
                        companyListResp.setType(CompanyType.getDescByCode(companyExtraInfo.getType()));
                        companyListResp.setCreatedBy(companyExtraInfo.getCreatedBy());
                        companyListResp.setCreatedAt(companyExtraInfo.getCreatedAt());
                        companyListResp.setUpdatedBy(companyExtraInfo.getUpdatedBy());
                        companyListResp.setUpdatedAt(companyExtraInfo.getUpdatedAt());
                    }
                    return companyListResp;
                })
                .collect(Collectors.toList());
        return PageResp.of(response.getTotalElements(), response.getTotalPages(), companyListRespList);
    }

    /**
     * 公司名称列表
     *
     * @param req req
     * @return PageResp<CompanyListResp> company name list
     */
    public PageResp<CompanyListResp> getCompanyNameList(CompanyListReq req) {
        OutSourceCompanyListRequest request = companyConverter.companyListReq2OutSourceCompanyListReq(req);
        // 仅仅获取诉讼手别的公司：法诉、资处均为此手别
        request.setHandLevelLike(ConstantConfigCode.COLLECTION_HAND_12.getCode());
        // 根据公司类型圈选公司Code
        String type = req.getType();
        if (StringUtils.isNotBlank(type)) {
            List<String> companyCodeList = companyExtraInfoDAO.selectCompanyCodeByType(type);
            if (CollectionUtils.isEmpty(companyCodeList)) {
                return PageResp.empty();
            }
            request.setCompanyCodeList(companyCodeList);
        }
        // 状态为启用
        request.setStatus(CommonState.ENABLED.name());
        PageResponse<OutSourceCompanyResponse> response = aresPlusFeignClient.getCompanyList(request);
        if (response == null) {
            return PageResp.empty();
        }
        List<OutSourceCompanyResponse> outSourceCompanyResponseList = response.getContent();
        if (CollectionUtils.isEmpty(outSourceCompanyResponseList)) {
            return PageResp.empty();
        }
        List<CompanyListResp> companyListRespList = outSourceCompanyResponseList.stream()
                .map(outSourceCompanyResponse -> {
                    CompanyListResp companyListResp = new CompanyListResp();
                    companyListResp.setShortName(outSourceCompanyResponse.getCompanyName());
                    companyListResp.setCompanyCode(outSourceCompanyResponse.getCompanyCode());
                    return companyListResp;
                })
                .collect(Collectors.toList());
        return PageResp.of(response.getTotalElements(), response.getTotalPages(), companyListRespList);
    }

    /**
     * 获取公司
     *
     * @param req req
     * @return CompanyResp company
     */
    public CompanyResp getCompany(CompanyReq req) {
        String companyCode = req.getCompanyCode();
        // 校验公司权限
        sysRoleDataAuthManger.isCompanyCodeAuth(companyCode);
        // 获取公司
        OutSourceCompanyRequest request = new OutSourceCompanyRequest();
        request.setCompanyCode(companyCode);
        OutSourceCompanyResponse response = aresPlusFeignClient.getCompany(request);
        if (response == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), ResponseCode.COMMON_ERROR.getMsg());
        }
        // 转换
        CompanyResp companyResp = companyConverter.outSourceCompanyResponse2CompanyResp(response);
        // 获取部门
        List<Long> deptIdList = aresPlusFeignClient.getDeptIdByCompanyId(response.getId());
        if (CollectionUtils.isNotEmpty(deptIdList)) {
            companyResp.setDept(sysDepartmentService.getDeptNamePath(deptIdList));
        }
        // 获取附加信息
        CompanyExtraInfo companyExtraInfo = companyExtraInfoDAO.selectByCompanyCode(companyCode);
        if (companyExtraInfo != null) {
            companyResp.setType(companyExtraInfo.getType());
            companyResp.setSocialCreditCode(companyExtraInfo.getSocialCreditCode());
            companyResp.setLegalRepresentative(companyExtraInfo.getLegalRepresentative());
            companyResp.setFullName(companyExtraInfo.getFullName());
            companyResp.setAddress(companyExtraInfo.getAddress());
            companyResp.setOfficialTel(companyExtraInfo.getOfficialTel());
            Optional.ofNullable(companyExtraInfo.getLawsuitMode()).ifPresent(lawsuitMode -> companyResp.setLawsuitMode(Arrays.asList(lawsuitMode.split(Constants.COMMA_EN))));
            Optional.ofNullable(companyExtraInfo.getAssignedSubjectType()).ifPresent(assignedSubjectType -> companyResp.setAssignedSubjectType(Arrays.asList(assignedSubjectType.split(Constants.COMMA_EN))));
        }
        // 获取公司主体
        List<CompanyAssignedSubjectInfo> companyAssignedSubjectInfoList = companyAssignedSubjectInfoDAO.selectByCompanyCode(companyCode);
        // 转换
        companyResp.setAssignedSubjectInfo(companyAssignedSubjectInfoConverter.toSimpleAssignedSubjectInfoResp(companyAssignedSubjectInfoList));

        //获取开户行
        List<CompanyCoprRepmtAcctInfo> companyCoprRepmtAcctInfoList=companyCoprRepmtAcctInfoDAO.selectByCompanyCode(companyCode);
        companyResp.setCoprRepmtAcc(companyCoprRepmtAcctInfoConverter.toSimpleCompanyCoprRepmtAcctInfo(companyCoprRepmtAcctInfoList));
        return companyResp;
    }

    /**
     * 获取公司简要信息
     *
     * @param req req
     * @return CompanyResp simple company
     */
    public CompanyResp getSimpleCompany(CompanyReq req) {
        String companyCode = req.getCompanyCode();
        CompanyExtraInfo companyExtraInfo = companyExtraInfoDAO.selectByCompanyCode(companyCode);
        if (companyExtraInfo == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), ResponseCode.COMMON_ERROR.getMsg());
        }
        return companyConverter.companyExtraInfo2CompanyResp(companyExtraInfo);
    }

    /**
     * 获取公司简称
     *
     * @param companyCodeList 公司Code
     * @return List<String> company short name
     */
    public List<String> getCompanyShortName(List<String> companyCodeList) {
        // 获取公司
        List<OutSourceCompanyResponse> outSourceCompanyResponseList = this.getCompany(companyCodeList);
        if (CollectionUtils.isEmpty(outSourceCompanyResponseList)) {
            return Collections.emptyList();
        }
        return outSourceCompanyResponseList.stream().map(OutSourceCompanyResponse::getCompanyName).collect(Collectors.toList());
    }

    /**
     * 获取公司全称
     *
     * @param companyCode 公司Code
     * @return String 公司全称
     */
    public String getCompanyFullName(String companyCode) {
        // 获取公司
        CompanyExtraInfo companyExtraInfo = companyExtraInfoDAO.selectByCompanyCode(companyCode);
        if (companyExtraInfo == null) {
            return null;
        }
        return companyExtraInfo.getFullName();
    }

    /**
     * 获取公司信息
     *
     * @param companyCodeList 公司Code
     * @return List<OutSourceCompanyResponse> company
     */
    public List<OutSourceCompanyResponse> getCompany(List<String> companyCodeList) {
        //// 获取公司
        OutSourceCompanyListRequest request = new OutSourceCompanyListRequest();
        request.setCompanyCodeList(companyCodeList);
        request.setPage(1);
        request.setSize(companyCodeList.size());
        PageResponse<OutSourceCompanyResponse> response = aresPlusFeignClient.getCompanyList(request);
        if (response == null) {
            return Collections.emptyList();
        }
        return response.getContent();
    }

    /**
     * 获取公司模式
     *
     * @param companyCode 公司Code
     * @return List<DictVO> company law suit mode
     */
    public List<DictVO> getCompanyLawSuitMode(String companyCode) {
        // 获取公司
        CompanyExtraInfo companyExtraInfo = companyExtraInfoDAO.selectByCompanyCode(companyCode);
        if (companyExtraInfo == null) {
            return Collections.emptyList();
        }
        String lawsuitMode = companyExtraInfo.getLawsuitMode();
        if (StringUtils.isBlank(lawsuitMode)) {
            return Collections.emptyList();
        }
        List<String> lawsuitModeList = Arrays.asList(lawsuitMode.split(Constants.COMMA_EN));
        return lawsuitModeList.stream()
                .map(code -> {
                    DictVO dictVO = new DictVO();
                    dictVO.setName(LawMode.getDescByCode(code));
                    dictVO.setCode(code);
                    return dictVO;
                })
                .collect(Collectors.toList());
    }

    /**
     * 公司配置
     *
     * @param req req
     * @return CompanyConfigResp company config
     */
    public CompanyConfigResp getCompanyConfig(CompanyConfigReq req) {
        // 数据权限校验
        String companyCode = req.getCompanyCode();
        sysRoleDataAuthManger.isCompanyCodeAuth(companyCode);
        // 获取公司
        OutSourceCompanyRequest request = new OutSourceCompanyRequest();
        request.setCompanyCode(companyCode);
        OutSourceCompanyResponse response = aresPlusFeignClient.getCompany(request);
        if (response == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), ResponseCode.COMMON_ERROR.getMsg());
        }
        CompanyConfigResp resp = companyConverter.outSourceCompanyResponse2CompanyConfigResp(response);
        resp.setSftpFileConfig(configs.getSftpFileConfig());
        return resp;
    }

    /**
     * 公司编辑校验
     *
     * @param req req
     */
    public void checkBeforeUpdateCompany(CompanyUpdateReq req) {
        //根据公司类型判断业务模式
        String type = req.getType();
        List<String> lawsuitMode = req.getLawsuitMode();
        //资处只能是ASSET_DISPOSAL-资产处置，诉讼不能包含
        if (StringUtils.equals(type, CompanyType.ASSET.getCode())) {
            if (!(lawsuitMode.size() == 1 && lawsuitMode.get(0).equals(LawMode.ASSET_DISPOSAL.getCode()))) {
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "资处公司只能包含 业务模式:资产处置");
            }
            //资处时，受让主体不能为空
            if(CollectionUtils.isEmpty(req.getAssignedSubjectInfo())){
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "资处公司必须包含受让主体内容");
            }
            if(CollectionUtils.isEmpty(req.getAssignedSubjectType())) {
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "资处公司必须包含受让主体");
            }
        } else if(StringUtils.equals(type, CompanyType.LAWSUIT.getCode())){
            if (lawsuitMode.contains(LawMode.ASSET_DISPOSAL.getCode())) {
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "诉讼公司不能包含 业务模式:资产处置");
            }
            //诉讼时，类型为债转诉讼时受让主体不能为空
            if(lawsuitMode.contains(LawMode.DEBT_FOR_DEBT.getCode())){
                //资处时，受让主体不能为空
                if(CollectionUtils.isEmpty(req.getAssignedSubjectInfo())){
                    throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "为债转诉讼时必须包含受让主体内容");
                }
                if(CollectionUtils.isEmpty(req.getAssignedSubjectType())) {
                    throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "为债转诉讼时必须包含受让主体");
                }
            }
        }
        if(CollectionUtils.isNotEmpty(req.getCoprRepmtAcc())){
            Set<String> accountNumberSet = new HashSet<>();
            req.getCoprRepmtAcc().stream().forEach(item -> {
                if(StringUtils.isNotBlank(item.getAccountNumber())){
                    accountNumberSet.add(item.getAccountNumber());
                }
            });
            if(accountNumberSet.size()!=req.getCoprRepmtAcc().size()){
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "银行账号重复请检查后提交");

            }
        }

        String companyCode = req.getCompanyCode();
        // 数据权限校验
        sysRoleDataAuthManger.isCompanyCodeAuth(companyCode);
        // 统一社会信用代码唯一校验
        int count = companyExtraInfoDAO.countBySocialCreditCode(companyCode, req.getSocialCreditCode());
        if (count > 0) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), req.getSocialCreditCode() + "该公司已存在，不可重复添加！");
        }
        Optional.ofNullable(req.getAssignedSubjectInfo())
                .ifPresent(list -> {
                    Set<String> socialCreditCodeSet = new HashSet<>();
                    list.forEach(item -> {
                        String socialCreditCode = item.getSocialCreditCode();
                        // 统一社会信用代码重复校验
                        if (socialCreditCodeSet.contains(socialCreditCode)) {
                            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), item.getSocialCreditCode() + "重复填写，请修改后重新提交！");
                        }
                        socialCreditCodeSet.add(socialCreditCode);
                        // 统一社会信用代码唯一校验
                        int countTmp = companyAssignedSubjectInfoDAO.countBySocialCreditCode(companyCode, socialCreditCode);
                        if (countTmp > 0) {
                            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), item.getSocialCreditCode() + "该公司已存在，不可重复添加！");
                        }
                    });
                });
        // 获取公司
        OutSourceCompanyRequest request = new OutSourceCompanyRequest();
        request.setCompanyCode(companyCode);
        OutSourceCompanyResponse response = aresPlusFeignClient.getCompany(request);
        if (response == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), ResponseCode.COMMON_ERROR.getMsg());
        }
        req.setCompanyId(response.getId());
    }

    /**
     * 公司编辑
     *
     * @param req req
     */
    @Transactional(transactionManager = "transactionManager0",rollbackFor = Exception.class)
    public void updateCompany(CompanyUpdateReq req) {
        // 校验
        String companyCode = req.getCompanyCode();
        CompanyExtraInfo companyExtraInfo = companyConverter.companyUpdateReq2CompanyExtraInfo(req);
        List<String> lawsuitMode = req.getLawsuitMode();
        companyExtraInfo.setLawsuitMode(StringUtils.join(lawsuitMode, Constants.COMMA_EN));
        List<String> assignedSubjectType = req.getAssignedSubjectType();
        if (CollectionUtils.isEmpty(assignedSubjectType)) {
            companyExtraInfo.setAssignedSubjectType(StringUtils.EMPTY);
        } else {
            companyExtraInfo.setAssignedSubjectType(StringUtils.join(assignedSubjectType, Constants.COMMA_EN));
        }
        // 更新
        Long companyExtraId = companyExtraInfoDAO.selectIdByCompanyCode(companyCode);
        SysUserBO sysUserBO = UserContext.get();
        if (companyExtraId == null) {
            companyExtraInfo.setCreatedBy(sysUserBO.getRealName());
            companyExtraInfoDAO.insertSelective(companyExtraInfo);
        } else {
            companyExtraInfo.setId(companyExtraId);
            companyExtraInfo.setUpdatedBy(sysUserBO.getRealName());
            companyExtraInfoDAO.updateByPrimaryKeySelective(companyExtraInfo);
        }
        // 删除
        CompanyAssignedSubjectInfoExample example = new CompanyAssignedSubjectInfoExample();
        example.createCriteria().andCompanyCodeEqualTo(companyCode);
        companyAssignedSubjectInfoDAO.deleteByExample(example);
        // 新增
        List<CompanyAssignedSubjectInfo> companyAssignedSubjectInfoList = companyAssignedSubjectInfoConverter.assignedSubjectInfoUpdateReq2assignedSubjectInfo(req.getAssignedSubjectInfo());
        Optional.ofNullable(companyAssignedSubjectInfoList).ifPresent(list -> list.forEach(companyAssignedSubjectInfo -> {
            companyAssignedSubjectInfo.setCompanyCode(companyCode);
            companyAssignedSubjectInfo.setCreatedBy(sysUserBO.getRealName());
            companyAssignedSubjectInfoDAO.insertSelective(companyAssignedSubjectInfo);
        }));

        // 删除
        CompanyCoprRepmtAcctInfoExample coprRepmtAcctInfoExample = new CompanyCoprRepmtAcctInfoExample();
        coprRepmtAcctInfoExample.createCriteria().andCompanyCodeEqualTo(companyCode);
        companyCoprRepmtAcctInfoDAO.deleteByExample(coprRepmtAcctInfoExample);
        // 新增
        List<CompanyCoprRepmtAcctInfo> companyCoprRepmtAcctInfoList = companyCoprRepmtAcctInfoConverter.updateReq2companyCoprRepmtAccResp(req.getCoprRepmtAcc());
        Optional.ofNullable(companyCoprRepmtAcctInfoList).ifPresent(list -> list.forEach(companyCoprRepmtAcctInfo -> {
            companyCoprRepmtAcctInfo.setCompanyCode(companyCode);
            companyCoprRepmtAcctInfo.setCreatedBy(sysUserBO.getRealName());
            companyCoprRepmtAcctInfoDAO.insertSelective(companyCoprRepmtAcctInfo);
        }));
    }

    /**
     * 获取本地扩展数据
     *
     * @param outSourceCompanyResponseList outSourceCompanyResponseList
     * @return Map<String, CompanyExtraInfo>
     */
    private Map<String, CompanyExtraInfo> getStringCompanyExtraInfoMap(List<OutSourceCompanyResponse> outSourceCompanyResponseList) {
        // 获取公司
        List<String> companyCodeList = outSourceCompanyResponseList.stream().map(OutSourceCompanyResponse::getCompanyCode).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(companyCodeList)) {
            return new HashMap<>(0);
        }
        List<CompanyExtraInfo> companyExtraInfoList = companyExtraInfoDAO.selectByCompanyCodeList(companyCodeList);
        if (CollectionUtils.isEmpty(companyExtraInfoList)) {
            return new HashMap<>(0);
        }
        return companyExtraInfoList.stream()
                .collect(Collectors.groupingBy(CompanyExtraInfo::getCompanyCode, Collectors.collectingAndThen(Collectors.toList(), list -> list.get(0))));
    }

}
