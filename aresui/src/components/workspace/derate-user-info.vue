<!--
 * @Author: daizigang daizigang@lattebank.com
 * @Date: 2024-01-12 10:00:56
 * @LastEditors: daizigang daizigang@lattebank.com
 * @LastEditTime: 2024-06-26 10:43:05
 * @FilePath: /aresui/src/components/workspace/derate-user-info.vue
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
-->
<template>
  <div class="component derate-user-info">
      <div v-if="isData" class="derate-user-info-text">暂无数据</div>
      <div v-else class="derate-desc-wrapper">
        <div class="desc-column">
            <el-descriptions  :column="3">
                  <el-descriptions-item
                      v-for="(item, index) in derateUserInfoData.data.reductionDataList"
                      :key="index"
                      :label="item.key"
                    >
                      {{ item.value }}
                    </el-descriptions-item>
             </el-descriptions>
             <p style="color: red;">
                 <span>{{derateUserInfoData.data.description}}</span>
             </p>
             </div>
             <div class="refresh" @click="onClickRefresh" v-if="!refreshLoading">
               <svg-icon iconName="refresh"  ></svg-icon>
             </div>
             <div class="disable-refresh" :disable="true"  v-else>
               <svg-icon iconName="refresh" class="spin-icon" ></svg-icon>
             </div>
      </div>
  </div>
</template>


<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";
@Component
export default class DerateUserInfo extends Vue {
  @Prop({
    default: () => {},
  })
  private derateUserInfoData;
  @Prop({ type: Boolean, default: false }) private readonly refreshLoading!: boolean;

  private get isData() {
      const data = this.derateUserInfoData.data;
      if(data && JSON.stringify(data) !== '{}'){
        return false;
      }else{
        return true;
      }
  }

  private onClickRefresh(){
    this.$emit('updDerateUserInfoData',true);
  }
}
</script>

<style lang="less" scoped>
.queueName-class {
  float: right;
}
.el-popover.el-popper.derate-user-info-popover {
  min-height: 80px;
}
.component.derate-user-info {
  padding-top: 10px;
  margin-left: 20px;
}
.derate-user-info-icon {
  width: 25px;
  height: 22px;
  cursor: pointer;
}

.derate-user-info-text {
  display: flex;
  justify-content: center;
  line-height: 100px;
}
.derate-desc-wrapper{
  display:flex;
  justify-content: space-between;
  padding-top:10px;
  .desc-column{
      flex:1;
  }
  .refresh{
    width: 50px;
    .svg-icon{
      cursor: pointer;
      font-size:24px !important;
    }
  }

  .disable-refresh{
    width: 50px;
    .svg-icon{
      cursor: not-allowed;
      font-size: 24px !important;
    }
  }
}

.spin-icon {
  animation: spinRefresh 1.5s linear infinite;
}

@keyframes spinRefresh {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

</style>
