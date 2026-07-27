package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.ContractInfoMapper;
import org.apache.ibatis.annotations.Param;

/**
 * The interface Contract info dao.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/5
 */
public interface ContractInfoDAO extends ContractInfoMapper {

    /**
     * 根据协议号统计
     *
     * @param contractNo 协议号
     * @return int
     */
    int countByContractNo(@Param("contractNo") String contractNo);

}
