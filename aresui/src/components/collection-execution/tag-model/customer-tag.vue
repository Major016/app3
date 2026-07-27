<template>
  <section class="component customer-tag panel">
    <div class="model">
      <div>客户层标签</div>
      <tag-component :tags="customerTag" class="tag" />
    </div>
    <div class="model">
      <div>账户层标签</div>
      <tag-component :tags="accountTag" class="tag" />
    </div>
    <!-- <div class="model">
      <div>手工标识</div>
      <manual-tag />
    </div> -->
  </section>
</template>
<script lang="ts">
import { Vue, Component, Watch } from "vue-property-decorator";
import TagComponent from "./tag-component.vue";
import { Dependencies } from "~/core/decorator";
const CollectionExecutionModule = namespace("collection-execution");
import { namespace } from "vuex-class";
import ManualTag from "./manual-tag.vue";
import { CustomerGroupManageService } from "~/services/domain-service/customer-group-manage.service";
@Component({
  components: {
    TagComponent,
    ManualTag
  }
})
export default class CustomerTag extends Vue {
  @Dependencies(CustomerGroupManageService)
  private customerGroupManageService: CustomerGroupManageService;
  @CollectionExecutionModule.State private caseNo;
  @CollectionExecutionModule.State private personalNo;

  private customerTag: any = [];
  private accountTag: any = [];

  @Watch("caseNo") private atChange(value) {
    this.atParamsHandler();
  }
  @Watch("personalNo") private ctChange() {
    this.ctParamsHandler();
  }
  private atParamsHandler() {
    this.customerGroupManageService
      .getCaseTags({ caseNumber: this.caseNo })
      .subscribe(data => {
        this.accountTag = [];
        const arr = this.sortHandler(data);
        arr.forEach(v => {
          if (v.property === "YES") this.accountTag.push(v.description);
        });
      });
  }

  private ctParamsHandler() {
    this.customerGroupManageService
      .getPersonalTags({ personalId: this.personalNo })
      .subscribe(data => {
        this.customerTag = [];
        const arr = this.sortHandler(data);
        arr.forEach(v => {
          if (v.property === "YES") this.customerTag.push(v.description);
        });
      });
  }

  private sortHandler(data) {
    return data.sort((a, b) => a.priority - b.priority);
  }
}
</script>
<style lang="less" scoped>
.component.customer-tag {
  display: flex;
  padding: 7px 10px;

  .model {
    width: 32%;
    display: flex;
    line-height: 36px;
    flex-wrap: wrap;
    & > div {
      width: 80px;
      margin-right: 5px;
    }
  }
}
</style>
