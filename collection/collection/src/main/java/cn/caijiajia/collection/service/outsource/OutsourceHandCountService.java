package cn.caijiajia.collection.service.outsource;

import cn.caijiajia.collection.common.req.outsource.HandCountReq;
import cn.caijiajia.collection.common.resp.outsource.OutsourceHandsResp;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.domain.OutSourceHands;
import cn.caijiajia.collection.domain.OutSourceHandsExample;
import cn.caijiajia.collection.mapper.OutSourceHandsMapper;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.base.Preconditions;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class OutsourceHandCountService {

    @Autowired
    private OutSourceHandsMapper outSourceHandsMapper;

    @Autowired
    private Configs configs;

    /**
     * 根据委外公司id查询手别
     *
     * @param unitId 委外公司id
     */
    public Object getHandCountDataPage(Long unitId, Integer pageSize, Integer pageNo) {

        try {
            Preconditions.checkNotNull(unitId, "委外公司id不能为空");
        } catch (Exception e) {
            throw new CjjClientException(30030, e.getMessage());
        }

        OutSourceHandsExample outSourceHandsExample = new OutSourceHandsExample();
        outSourceHandsExample.createCriteria().andUnitIdEqualTo(unitId);

        PageHelper.startPage(pageNo, pageSize);
        List<OutSourceHands> outSourceHandsList = outSourceHandsMapper.selectByExample(outSourceHandsExample);

        if (CollectionUtils.isEmpty(outSourceHandsList)) {
            return new OutsourceHandsResp();
        }

        PageInfo<OutSourceHands> pageInfo = new PageInfo<>(outSourceHandsList);

        List<OutsourceHandsResp.Info> infoList = outSourceHandsList.stream()
                .map(echo -> OutsourceHandsResp.Info.builder()
                        .id(echo.getId())
                        .handCount(echo.getHandCount())
                        .sftpAccount(echo.getSftpAccount())
                        .sftpHost(echo.getSftpHost())
                        .sftpPwd(echo.getSftpPwd())
                        .sftpPath(echo.getSftpPath())
                        .dataCols(StringUtils.isNotBlank(echo.getDataCols()) ? JSON.parseObject(echo.getDataCols(), Map.class) : null)
                        .sftpPort(echo.getSftpPort() != null ? echo.getSftpPort().toString() : null)
                        .build())
                .collect(Collectors.toList());

        return OutsourceHandsResp.builder()
                .infoList(infoList)
                .recordTotalCount(pageInfo.getTotal())
                .pages(pageInfo.getPages())
                .build();
    }

    /**
     * 新增指定委外公司的手别配置
     *
     * @param unitId 委外公司id
     * @param handCountReq 请求体
     */
    public Object addHandCount(Long unitId, HandCountReq handCountReq) {

        String handCount = handCountReq.getHandCount();
        try {
            Preconditions.checkNotNull(unitId, "委外公司id不能为空");
            Preconditions.checkArgument(StringUtils.isNotBlank(handCount), "手别不能为空");
            Preconditions.checkArgument(handCount.length() <= 2, "手别有误");
            Preconditions.checkArgument(StringUtils.isNotBlank(handCountReq.getSftpAccount()), "账户不能为空");
            Preconditions.checkArgument(StringUtils.isNotBlank(handCountReq.getSftpHost()), "Host不能为空");
            Preconditions.checkArgument(StringUtils.isNotBlank(handCountReq.getSftpPath()), "路径不能为空");
            Preconditions.checkNotNull(handCountReq.getSftpPort(), "端口不能为空");
            Preconditions.checkArgument(StringUtils.isNotBlank(handCountReq.getSftpPwd()), "密码不能为空");
        } catch (Exception e) {
            throw new CjjClientException(30030, e.getMessage());
        }

        OutSourceHandsExample outSourceHandsExample = new OutSourceHandsExample();
        outSourceHandsExample.createCriteria().andUnitIdEqualTo(unitId).andHandCountEqualTo(handCount);
        List<OutSourceHands> outSourceHandsList = outSourceHandsMapper.selectByExample(outSourceHandsExample);

        if (CollectionUtils.isNotEmpty(outSourceHandsList)) {
            throw new CjjClientException(30031, "委外公司已存在该手别配置");
        }

        OutSourceHands outSourceHands = new OutSourceHands();
        outSourceHands.setHandCount(handCount);
        outSourceHands.setUnitId(unitId);
        outSourceHands.setSftpAccount(handCountReq.getSftpAccount());
        outSourceHands.setSftpHost(handCountReq.getSftpHost());
        outSourceHands.setSftpPath(handCountReq.getSftpPath());
        outSourceHands.setSftpPort(handCountReq.getSftpPort());
        outSourceHands.setSftpPwd(handCountReq.getSftpPwd());

        return outSourceHandsMapper.insertSelective(outSourceHands);
    }


    /**
     * 更新指定手别
     *
     * @param id 手别id
     * @param handCountReq 请求体
     */
    public Object updateHandCount(Long id, HandCountReq handCountReq) {
        try {
            Preconditions.checkNotNull(id, "手别id不能为空");
            Preconditions.checkState(!(StringUtils.isBlank(handCountReq.getSftpHost())
                    && StringUtils.isBlank(handCountReq.getSftpHost())
                    && handCountReq.getSftpPort() == null
                    && StringUtils.isBlank(handCountReq.getSftpAccount())
                    && StringUtils.isBlank(handCountReq.getSftpPwd())
                    && StringUtils.isBlank(handCountReq.getSftpPath())), "未对数据做任何修改，无法保存");
        } catch (Exception e) {
            throw new CjjClientException(30030, e.getMessage());
        }

        OutSourceHands outSourceHands = outSourceHandsMapper.selectByPrimaryKey(id);
        if (outSourceHands == null) {
            throw new CjjClientException(30031, "待更新手别不存在");
        }

        OutSourceHands newRecord = new OutSourceHands();
        newRecord.setId(id);
        newRecord.setSftpPwd(handCountReq.getSftpPwd());
        newRecord.setSftpPort(handCountReq.getSftpPort());
        newRecord.setSftpPath(handCountReq.getSftpPath());
        newRecord.setSftpHost(handCountReq.getSftpHost());
        newRecord.setSftpAccount(handCountReq.getSftpAccount());

        return outSourceHandsMapper.updateByPrimaryKeySelective(newRecord);
    }


    /**
     * 更新指定手别管理的字段
     *
     * @param id 手别id
     * @param handCountReq 请求体
     */
    public Object updateHandCountDataCols(Long id, HandCountReq handCountReq) {
        try {
            Preconditions.checkNotNull(id, "手别id不能为空");
        } catch (Exception e) {
            throw new CjjClientException(30030, e.getMessage());
        }

        String dataCols = null;
        List<String> dataColList = handCountReq.getDataCols();
        if (CollectionUtils.isNotEmpty(dataColList)) {
            LinkedHashMap<String, String> outsourceHandCountField = configs.getOutsourceHandCountField();
            Map<String, String> fieldMap = Maps.newHashMap();
            for (String dataCol : dataColList) {
                fieldMap.put(dataCol, outsourceHandCountField.get(dataCol));
            }
            dataCols = JSON.toJSONString(fieldMap);
        }

        return outSourceHandsMapper.updateDataColsByPrimaryKey(id, dataCols);
    }


    /**
     * 删除指定手别
     *
     * @param id 手别id
     */
    public Object deleteHandCount(Long id) {

        OutSourceHands outSourceHands = outSourceHandsMapper.selectByPrimaryKey(id);
        if (outSourceHands == null) {
            throw new CjjClientException(30031, "待删除手别不存在");
        }

        return outSourceHandsMapper.deleteByPrimaryKey(id);
    }

}
