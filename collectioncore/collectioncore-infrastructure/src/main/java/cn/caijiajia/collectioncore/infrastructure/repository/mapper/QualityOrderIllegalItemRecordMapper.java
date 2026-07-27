package cn.caijiajia.collectioncore.infrastructure.repository.mapper;

import cn.caijiajia.collectioncore.common.vo.QualityIllegalItemVo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityOrderIllegalItemRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface QualityOrderIllegalItemRecordMapper extends BaseMapper<QualityOrderIllegalItemRecord> {

    /**
     * 查询绑定的违规项列表
     * @return
     */
    @Select("select iir.illegal_item_code as illegalItemCode,ite.illegal_item_name as illegalItemName,ite.illegal_level as illegalLevel," +
            "  iir.quality_order_no as qualityOrderNo,iir.quality_item_flag as qualityItemFlag " +
            " FROM quality_order_illegal_item_record iir left join quality_illegal_item_define ite " +
            "  ON iir.illegal_item_code = ite.illegal_item_code AND ite.del_flag = 0 " +
            " WHERE iir.quality_order_no = #{orderNo} "
    )
    List<QualityIllegalItemVo> selectByQualityOrderNo(@Param("orderNo") String orderNo);
}