package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcLoanInfo;
import cn.caijiajia.aresjob.ares.domain.PlcLoanInfoExample;
import cn.caijiajia.aresjob.ares.mapper.PlcLoanInfoMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * The type Plc loan info service.
 */
@Service
@Slf4j
public class PlcLoanInfoService {

    @Autowired
    private PlcLoanInfoMapper plcLoanInfoMapper;

    /**
     * Query by order nos list.
     *
     * @param orderNos   the order nos
     * @param tenantCode the tenant code
     * @return the list
     */
    public List<PlcLoanInfo> queryByOrderNos(List<String> orderNos, String tenantCode){
        PlcLoanInfoExample ex2= new PlcLoanInfoExample();
        ex2.createCriteria()
                .andLoanNoIn(orderNos)
                .andTenantCodeEqualTo(tenantCode);
        List<PlcLoanInfo> loanInfos =plcLoanInfoMapper.selectByExample(ex2);
        return  loanInfos;
    }

    /**
     * 根据订单号查询订单信息
     *
     * @param loanNoList loanNoList
     * @return List<PlcLoanInfo> list
     */
    public List<PlcLoanInfo> findLoanNoByLoanNo(List<String> loanNoList) {
        return plcLoanInfoMapper.findLoanNoByLoanNo(loanNoList);
    }

    /**
     * 批量插入
     *
     * @param list list
     */
    public void plcBatchInsert(List<PlcLoanInfo> list){
        plcLoanInfoMapper.plcBatchInsert(list);
    }

    /**
     * 批量更新
     *
     * @param list list
     */
    public void plcBatchUpdate(List<PlcLoanInfo> list){
        plcLoanInfoMapper.plcBatchUpdate(list);
    }

    /**
     * 插入一条数据
     *
     * @param plcLoanInfo plcLoanInfo
     */
    public void insertOne(PlcLoanInfo plcLoanInfo){
        plcLoanInfoMapper.plcOneInsert(plcLoanInfo);
    }

    /**
     * 更新一条数据
     *
     * @param plcLoanInfo plcLoanInfo
     */
    public void updateOne(PlcLoanInfo plcLoanInfo){
        plcLoanInfoMapper.plcOneUpdate(plcLoanInfo);
    }
}
