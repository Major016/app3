package cn.caijiajia.aresplus.infrastructure.pojo;

import java.io.Serializable;
import lombok.Data;


@Data
public class PlcCaseTag implements Serializable {

    private Long caseId;

    private Long tagId;

    private static final long serialVersionUID = 1L;
}