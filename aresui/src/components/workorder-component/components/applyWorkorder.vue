<template>
    <section class="workorder-apply">
        <el-form :model="model" ref="model" :rules="rules" label-width="105px" label-position="left" align="left">
            <el-row>
                <el-form-item label="申请类型：" prop="handleType" :required="true">
                    <el-radio-group v-model="model.handleType">
                        <el-radio label="REPLY_APPLY">回复申请</el-radio>
                        <el-radio label="REJECT_APPLY">踢退申请</el-radio>
                    </el-radio-group>
                </el-form-item>
            </el-row>

            <el-row>
                <el-form-item label="处理结果：" prop="handleResult" :required="true">
                    <el-input type="textarea" v-model="model.handleResult" show-word-limit maxlength="200"></el-input>
                </el-form-item>
            </el-row>

        </el-form>
    </section>
</template>

<script lang="ts">
import Vue from 'vue'
import Component from "vue-class-component";
import { Emit, Prop } from "vue-property-decorator";

@Component({
  components: {
  }
})

export default class WorkorderForm extends Vue {
  

    private model: object = {
        handleType: null,
        handleResult: null
    }

    private rules: any = {
        handleType: { required: true, message: "请选择申请类型" },
        handleResult: { required: true, message: "请输入处理结果" }
    };
    
    public checkFrom() {
        const form: any = this.$refs.model;
       
        if (!form) return false;
        let res: any = false
        form.validate(valid => {
            if (valid) res = this.model
        })
         console.log(res, 'form')
        return res
        
    }
}

</script>
<style lang="less" scoped>
.workorder-apply {
    padding-left: 105px;
}



</style>