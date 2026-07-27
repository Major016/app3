import { DetailOptions } from "~/types/case-detail";

declare module "vue-router/types/router" {
  interface VueRouter {
    /**
     * 打开催收执行页面
     * @param caseId 案件ID
     */
    openCaseDetail(
      caseId: string,
      detailOptions: DetailOptions
    ): any;
  }
}
