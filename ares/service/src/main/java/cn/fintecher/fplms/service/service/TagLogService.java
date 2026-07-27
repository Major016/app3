package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.QTagLog;
import cn.fintecher.fplms.entity.domain.TagLog;
import cn.fintecher.fplms.service.model.request.FindTagLogRequest;
import cn.fintecher.fplms.service.model.response.TagLogResponse;
import cn.fintecher.fplms.service.repository.TagLogRepository;
import com.querydsl.core.BooleanBuilder;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 5:51 下午 2020/12/1
 */

@Service("tagLogService")
@Transactional(rollbackFor = Exception.class)
public class TagLogService {
    @Autowired
    private TagLogRepository tagLogRepository;

    /**
     * 分页查询标签日志
     */
    public Page<TagLogResponse> findAllTagLogs(FindTagLogRequest request, Pageable pageable, UserModel userModel) {
        BooleanBuilder builder = request.getBuilder();
        builder.and(QTagLog.tagLog.caseInfo.tenantCode.eq(userModel.getSelectTenantCode()));
        Page<TagLog> page = tagLogRepository.findAll(builder, pageable);
        List<TagLog> content = page.getContent();
        List<TagLogResponse> result = content.stream().map(tagLog -> {
            TagLogResponse tagLogResponse = new TagLogResponse();
            BeanUtils.copyProperties(tagLog, tagLogResponse);
            tagLogResponse.setCaseNumber(tagLog.getCaseInfo().getCaseNumber());
            return tagLogResponse;
        }).collect(Collectors.toList());
        return new PageImpl<>(result, page.getPageable(), page.getTotalElements());
    }
}
