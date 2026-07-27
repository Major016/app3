<!-- 客户画像 -->
<template>
    <div class="tab-wrapper" :associatedList="associatedList">
        <div class="charadiv">
            <el-row class="chararow" :getters="20">
                <el-col class="characol" :key="index" v-for=" (item, index)  in blacklist" :span="6">
                    <el-col class="featureTypes">{{item.featureType}}</el-col>
                    <div class="coldiv">
                        <el-col v-for="(item, index) in item.labs" :key="index" class="itemcol">
                            <span class="coldname">{{item.featureName}}： </span>
                            <span>{{item.featureValue}}</span>
                        </el-col>
                    </div>
                </el-col>
            </el-row>
        </div>
    </div>
</template>

<script lang="ts">
    import Vue from 'vue';
import Component from 'vue-class-component';
import { State } from "vuex-class";
import { Dependencies } from "~/core/decorator"
import { PageService } from "~/utils/page.service";
import {CustomerPortraitService} from '~/services/common-service/customer-portrait.service'
import { Prop } from "vue-property-decorator";
    @Component({
      components: {}
    })
    export default class AssociatedOrderTab extends Vue {
        @Dependencies(PageService) private pageService: PageService;
        @Dependencies(CustomerPortraitService) private customerPortraitService: CustomerPortraitService;
        @Prop({type: String,default: ''}) private uid
        @State private userData: any
        private blacklist:any = [];
        private caseInfo = {
            featureType:'',
            featureName:'',
            featureValue:''
        }
        /**
         * 获取当前租户的特征类型列表
         */
        private associatedList () {
            // 获取当前租户的特征类型
            const params = {
                uid:this.uid
            }
            this.customerPortraitService.queryPortraitList(params).subscribe(res => {
                if (Array.isArray(res.data)) {
                    res?.data?.forEach(item =>{
                        this.blacklist.push(item)
                    })
                }
            })
        }
        /**
         * 初始化
         */
        private mounted (){
            this.associatedList()
        }
    }
</script>

<style lang="less" scoped>
.tab-wrapper{
    height: 375px;
    overflow-y: auto;
}
.charadiv{
    .characol{
        margin: 15px;
        width: 312px;
        display: flex;
        align-items: center;
        border: 1px solid rgb(233, 232, 232);
        min-height: 240px;
        .featureTypes{
            display: flex;
            align-items: center;
            font-size: 1em;
            height: 100%;
            width: 40px;
            background: rgb(237, 234, 234);
            color: rgb(112, 112, 112);
            text-align: center;
            flex-shrink: 0;
            justify-content: center;
        }
    }
}
.coldiv{
    display: flex;
    flex-direction: column;
    box-sizing: border-box;
    margin: 0 15px;
}
.itemcol{
    display: flex;
    margin: 5px 0;

}
.chararow{
    display: flex;
    flex-wrap: wrap;
}
.coldname{
    display: flex;
    flex-shrink: 0;
    max-width: 120px;
}
</style>
