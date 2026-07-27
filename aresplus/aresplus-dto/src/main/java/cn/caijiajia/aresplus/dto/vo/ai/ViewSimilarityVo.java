package cn.caijiajia.aresplus.dto.vo.ai;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * ai查询相似度
 *
 *      {
 *         "id": String,  // milvus向量数据库id
 *         "uid": String,   // 用户id
 *         "bucket_name": String,  // oss桶名
 *         "bucket_path": String,   // 桶内路径
 *         "distance": Float
 *       }
 */
@Data
public class ViewSimilarityVo {

    @ApiModelProperty(value = "用户id")
    private String uid;

    @ApiModelProperty(value = "相似度")
    private Float distance;

    @ApiModelProperty(value = "milvus向量数据库id")
    private String id;

    @ApiModelProperty(value = "oss桶名")
    private String bucketName;

    @ApiModelProperty(value = "桶内路径")
    private String imgPath;
}
