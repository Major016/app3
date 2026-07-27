package cn.caijiajia.themis.application.service.law;

import cn.caijiajia.themis.application.utils.StringConvertUtil;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.infrastructure.themis.dao.LawCourtInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCourtInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCourtInfoExample;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * The type Law court info service.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/25
 */
@Slf4j
@Service
public class LawCourtInfoService {
    @Resource
    private LawCourtInfoDAO lawCourtInfoDAO;

    /**
     * Query law court name page page resp.
     *
     * @param courtName the court name
     * @param pageNum   the page num
     * @param pageSize  the page size
     * @return the page resp
     */
    public PageResp<String> queryLawCourtNamePage(String courtName, int pageNum, int pageSize) {
        // 查询
        LawCourtInfoExample lawCourtInfoExample = new LawCourtInfoExample();
        LawCourtInfoExample.Criteria criteria = lawCourtInfoExample.createCriteria();
        if (StringUtils.isNotBlank(courtName)) {
            criteria.andCourtNameLike(StringConvertUtil.escapeAllLike_(courtName));
        }
        Page<String> page = PageHelper.startPage(pageNum, pageSize);
        List<LawCourtInfo> lawCourtInfos = lawCourtInfoDAO.selectByExample(lawCourtInfoExample);
        if (CollectionUtils.isEmpty(lawCourtInfos)) {
            return PageResp.empty();
        }
        // 封装
        List<String> lawCourtNames = lawCourtInfos.stream().map(LawCourtInfo::getCourtName).collect(Collectors.toList());
        return PageResp.of(page.getTotal(), page.getPages(), lawCourtNames);
    }
}
