package cn.caijiajia.aresplus.application.service.outsource;

import cn.caijiajia.aresplus.application.converter.OutSourceCompanyConverter;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.outsource.OutSourceCompanyCodeReq;
import cn.caijiajia.aresplus.dto.req.outsource.OutSourceCompanyListRequest;
import cn.caijiajia.aresplus.dto.req.outsource.OutSourceCompanyRequest;
import cn.caijiajia.aresplus.dto.resp.outsource.OutSourceCompanyResponse;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCompanyDepartmentMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcOutSourceCompanyMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcOutSourceCompany;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcOutSourceCompanyExample;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * @author shijianpeng
 */
@Service
public class OutSourceCompanyService {
    @Resource
    private PlcOutSourceCompanyMapper plcOutSourceCompanyMapper;
    @Resource
    private PlcCompanyDepartmentMapper plcCompanyDepartmentMapper;
    @Resource
    private OutSourceCompanyConverter outSourceCompanyConverter;

    /**
     * 公司信息
     *
     * @param req req
     * @return OutSourceCompanyResponse
     */
    public OutSourceCompanyResponse getCompany(OutSourceCompanyRequest req) {
        if (req.getId() == null && StringUtils.isBlank(req.getCompanyCode())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "公司Id或者公司Code，至少输入一个！");
        }
        try (Page<Object> ignored = PageHelper.startPage(1, 1)) {
            PlcOutSourceCompanyExample plcOutSourceCompanyExample = new PlcOutSourceCompanyExample();
            PlcOutSourceCompanyExample.Criteria criteria = plcOutSourceCompanyExample.createCriteria();
            if (req.getId() != null) {
                criteria.andIdEqualTo(req.getId());
            }
            if (StringUtils.isNotBlank(req.getCompanyCode())) {
                criteria.andCompanyCodeEqualTo(req.getCompanyCode());
            }
            List<PlcOutSourceCompany> plcOutSourceCompanyList = plcOutSourceCompanyMapper.selectByExample(plcOutSourceCompanyExample);
            if (CollectionUtils.isEmpty(plcOutSourceCompanyList)) {
                return null;
            }
            PlcOutSourceCompany plcOutSourceCompany = plcOutSourceCompanyList.get(0);
            return outSourceCompanyConverter.plcOutSourceCompany2Response(plcOutSourceCompany);
        }
    }

    /**
     * 根据公司Id，获取公司Code
     *
     * @param req req
     * @return List<String>
     */
    public List<String> getCompanyCode(OutSourceCompanyCodeReq req) {
        List<Long> deptIdList = req.getDeptIdList();
        List<Long> companyIdList = req.getCompanyIdList();
        // 校验
        if (CollectionUtils.isEmpty(companyIdList) && CollectionUtils.isEmpty(deptIdList)) {
            return Collections.emptyList();
        }
        // 根据机构Id，获取公司Id
        if (CollectionUtils.isNotEmpty(deptIdList)) {
            companyIdList = this.getCompanyIdByDeptIdList(deptIdList);
        }
        return plcOutSourceCompanyMapper.selectCodeByIdList(companyIdList);
    }

    /**
     * 公司列表
     *
     * @param req req
     * @return PageResponse<OutSourceCompanyResponse>
     */
    public PageResponse<OutSourceCompanyResponse> getCompanyList(OutSourceCompanyListRequest req) {
        PlcOutSourceCompanyExample plcOutSourceCompanyExample = new PlcOutSourceCompanyExample();
        PlcOutSourceCompanyExample.Criteria criteria = plcOutSourceCompanyExample.createCriteria();
        if (CollectionUtils.isNotEmpty(req.getCompanyCodeList())) {
            criteria.andCompanyCodeIn(req.getCompanyCodeList());
        }
        if (StringUtils.isNotBlank(req.getStatus())) {
            criteria.andCompanyStatusEqualTo(req.getStatus());
        }
        if (StringUtils.isNotBlank(req.getHandLevelLike())) {
            criteria.andHandLevelLike("%" + req.getHandLevelLike() + "%");
        }
        if (StringUtils.isNotBlank(req.getCompanyName())) {
            criteria.andCompanyNameLike("%" + req.getCompanyName().replaceAll("_", "\\\\_") + "%");
        }
        plcOutSourceCompanyExample.setOrderByClause("created_at DESC");
        try (Page<PlcOutSourceCompany> page = PageHelper.startPage(req.getPage(), req.getSize())) {
            List<PlcOutSourceCompany> plcOutSourceCompanyList = plcOutSourceCompanyMapper.selectByExample(plcOutSourceCompanyExample);
            List<OutSourceCompanyResponse> outSourceCompanyResponseList = outSourceCompanyConverter.plcOutSourceCompany2Response(plcOutSourceCompanyList);
            return PageResponse.of(outSourceCompanyResponseList, page.getTotal(), page.getPages());
        }
    }

    /**
     * 根据机构Id，获取公司Id
     *
     * @param deptIdList 机构Id
     * @return 公司Id
     */
    public List<Long> getCompanyIdByDeptIdList(List<Long> deptIdList) {
        return plcCompanyDepartmentMapper.selectCompanyIdByDeptIdList(deptIdList);
    }

    /**
     * 根据公司Id，获取机构Id
     *
     * @param companyId 公司Id
     * @return List<Long>
     */
    public List<Long> getDeptIdByCompanyId(Long companyId) {
        return plcCompanyDepartmentMapper.selectDeptIdByCompanyId(companyId);
    }
}
