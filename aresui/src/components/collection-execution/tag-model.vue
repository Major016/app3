<template>
  <section class="component tag-model">
    <customer-tag />
  </section>
</template>
<script lang="ts">
import { Vue, Component } from "vue-property-decorator";
import CustomerTag from "./tag-model/customer-tag.vue";
@Component({
  components: {
    CustomerTag
  }
})
export default class TagModel extends Vue {}
</script>
<style lang="less" scoped>
.tag-model {
  background: #fff;
  border: 1px solid #ebeef5;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}
</style>
