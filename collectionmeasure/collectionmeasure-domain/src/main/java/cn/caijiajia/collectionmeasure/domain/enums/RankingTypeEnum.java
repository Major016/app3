package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * @author Vinson
 * @description: 指标排名方式枚举
 * @date 2023/7/24 11:28
 */
public enum RankingTypeEnum {

    RANK_ASC("ASC","升序排名"),
    RANK_DESC("DESC","降序排名");

    private String code;

    private String desc;

    RankingTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}


