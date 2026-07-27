<template>
  <section class="page private-message-template">
    <data-form :model="dataModel" @onSearch="refreshData" @submit.native.prevent>
      <template slot="inputs">
        <el-form-item label="模板名称：" prop="templateName">
          <el-input v-model="dataModel.templateName"/>
        </el-form-item>
      </template>
    </data-form>

    <data-box @onPageChange="refreshData" :data="templateData" :page="pageService">
      <template slot="buttons">
        <el-button @click="butAdd()">新增模板</el-button>
      </template>
      <!--数据列区域-->
      <template slot="columns">
        <el-table-column label="模板名称" prop="templateName"/>
        <el-table-column label="模板内容" prop="templateContent"/>
        <el-table-column label="创建人" prop="operatorRealName"/>
        <el-table-column label="创建时间" prop="createdAt">
          <template slot-scope="scope">
            <span>{{ dateTime(new Date(scope.row.createdAt), "YYYY-MM-DD HH:mm:ss") }}</span>
          </template>
        </el-table-column>
        <el-table-column label="修改人" prop="updatedRealName"/>
        <el-table-column label="修改时间" prop="updatedAt">
          <template slot-scope="scope">
            <span>{{ dateTime(new Date(scope.row.updatedAt), "YYYY-MM-DD HH:mm:ss") }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template slot-scope="scope">
            <el-button type="text" @click="editBut(scope.row)">编辑</el-button>
            <el-button type="text" @click="delBut(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <!--申请弹框-->
    <el-dialog title="新增私有模板短信" width="700px" :visible.sync="dialogADD" v-if="dialogADD" @close="clear()" :close-on-click-modal="false">
      <el-form :model="messageModelAdd" :rules="rules.Add" ref="dialogADD" inline label-width="120px" class="text-left"
               @submit.native.prevent>
        <el-form-item label="模板名称:" prop="templateName" style="display: block;">
          <el-input v-model="messageModelAdd.templateName" style="width: 500px;"/>
        </el-form-item>
        <el-form-item label="模板变量:">
          <el-col style="width: 76%;margin-left: 118px;position: relative;top: -25px">
            <el-tag class="marginLR" type="info" v-for="(item,index) in templateVar" :key="index"
                    @click="insert(item.value,'messageModelAdd')">{{ item.label }}
            </el-tag>
            <br/>
            <span style="color:#929292"> * 选择变量，将变量字段插到模板内容中</span>
          </el-col>
        </el-form-item>
        <el-form-item label="模板内容: " prop="templateContent" style="display: block;">
          <el-input  type="textarea" ref="addTemplateContent" v-model="messageModelAdd.templateContent" :maxlength="70" show-word-limit style="width: 500px;"/>
            <p style="color:#929292"> 
            {{ messageModelAdd.templateContent && messageModelAdd.templateContent.length || 0 }} 个字符，
            预计将按 {{ messageModelAdd.templateContent && Math.ceil(messageModelAdd.templateContent.length / 70) || 0 }} 条计费。<br/>
            说明:非行业短信话术后需要加“退订回T”。<br/>
            注:一条短信的容量为70个字符；大于70个字符，即为二条短信；大于140个字符<br/>
            即为三条短信；以此类推。
            </p>
        </el-form-item>
      </el-form>
      <div class="operate-buttons">
        <el-button @click="clearDialog('dialogADD')">取消</el-button>
        <el-button @click="submint('dialogADD', messageModelAdd)">申请</el-button>
      </div>
    </el-dialog>

    <!--编辑弹框-->
    <el-dialog title="编辑私有模板短信" width="700px" :visible.sync="dialogEdit" v-if="dialogEdit" @close="clear()" :close-on-click-modal="false">
      <el-form :model="messageModelEdit" :rules="rules.Edit" ref="dialogEdit" inline label-width="120px"
               class="text-left" @submit.native.prevent>
        <el-form-item label="模板名称:" prop="templateName" style="display: block;">
          <el-input v-model="messageModelEdit.templateName" style="width: 500px;"/>
        </el-form-item>
        <el-form-item label="模板变量:">
          <el-col style="width: 76%;margin-left: 118px;position: relative;top: -25px">
            <el-tag class="marginLR" type="info" v-for="(item,index) in templateVar" :key="index"
                    @click="insert(item.value,'messageModelEdit')">{{ item.label }}
            </el-tag>
            <br/>
            <span style="color:#929292"> * 选择变量，将变量字段插到模板内容中</span>
          </el-col>
        </el-form-item>
        <el-form-item label="模板内容: " prop="templateContent" style="display: block;">
          <el-input type="textarea" ref="editTemplateContent" v-model="messageModelEdit.templateContent"
                    :maxlength="70" show-word-limit style="width: 500px;"/>
            <p style="color:#929292"> 
            {{ messageModelEdit.templateContent && messageModelEdit.templateContent.length || 0 }} 个字符，
            预计将按 {{ messageModelEdit.templateContent && Math.ceil(messageModelEdit.templateContent.length / 70) || 0 }} 条计费。<br/>
            说明:非行业短信话术后需要加“退订回T”。<br/>
            注:一条短信的容量为70个字符；大于70个字符，即为二条短信；大于140个字符<br/>
            即为三条短信；以此类推。
            </p>
        </el-form-item>
      </el-form>
      <div class="operate-buttons">
        <el-button @click="clearDialog('dialogEdit')">取消</el-button>
        <el-button @click="submint('dialogEdit', messageModelEdit)">确定</el-button>
      </div>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import {Auth, Layout, Dependencies} from "~/core/decorator";
import { Ref } from "vue-property-decorator";

import {PrivateManageTemplateService} from "~/services/template-manage-private/private-manage-template.service";
import { PageService } from "~/utils/page.service";
import {format as DateFormat} from "date-fns";
import Component from "vue-class-component";
import {Form} from "element-ui";

@Layout("workspace")
@Component({
  components: {}
})
export default class PrivateManageTemplate extends Vue {
  @Dependencies(PrivateManageTemplateService)
  private privateManageTemplateService: PrivateManageTemplateService;
  @Dependencies(PageService) private pageService: PageService;

  @Ref("addTemplateContent") private addTemplateContent;
  @Ref("editTemplateContent") private editTemplateContent;

  private dataModel: any = {
    templateName: '',
  };
  private templateData: any = [];
  private messageModelAdd: any = {
    templateName: '',
    templateContent: '',
  };
  private messageModelEdit: any = {
    templateName: '',
    templateContent: '',
  };
  private rules: any = {
    Add: {
      templateName: {required: true, message: "请选择模板名称！", trigger: "change"},
      templateContent: {required: true, message: "请选择模板内容！", trigger: "change"}
    },
    Edit: {
      templateName: {required: true, message: "请选择模板名称！", trigger: "change"},
      templateContent: {required: true, message: "请选择模板内容！", trigger: "change"}
    }
  };
  // private templateDataFilter: any = {};
  private dialogADD: boolean = false;
  private dialogEdit: boolean = false;
  private templateVar: any[] = [
    {label: '客户姓名', value: '$' + '{name}'},
    {label: '逾期天数', value: '$' + '{dpd}'},
    {label: '逾期日期', value: '$' + '{delqDate}'},
    {label: '客户逾期总金额', value: '$' + '{debt_sum_fee}'},
    {label: '可调整金额', value: '$' + '{amountStr}'},
    {label: '客户欠款金额', value: '$' + '{total_loan_amount_fee}'},
    {label: '进线电话', value: '$' + '{servNum}'},
    {label: '工作手机号码', value: '$' + '{workPhoneNum}'},
    {label: ' 当期应还金额', value: '$' + '{currentScheduleTotalAmount}'},
    {label: '-7天内到期金额', value: '$' + '{amountDueWithInSevDays}'}
  ]
  private dateTime = DateFormat;

  // /**
  //  * 筛选
  //  */
  // get getTemplateData() {
  //   const data = this.templateData.filter(tempItem => {
  //     const tempData = this.templateDataFilter;
  //     return [...Object.keys(tempData)].every(contentItem => tempData[contentItem] === tempItem[contentItem]);
  //   })
  //   return data;
  // }

  private created() {
    this.refreshData()
  }

  private refreshData() {
    this.privateManageTemplateService.list({smsPrivatization:'PRIVATE',...this.dataModel}, this.pageService).subscribe(v => {
      this.templateData = v;
    });
  }

  // private refreshData() {
  //    this.privateManageTemplateService.list({smsPrivatization:'PRIVATE',templateName:this.dataModel.templateName,}).subscribe(v => {
  //     this.templateData = v;
  //   });
  //   // const keys: string[] = [...Object.keys(this.dataModel)].filter(i => this.dataModel[i] !== '');
  //   // const obj: object = {};
  //   // keys.forEach(key => {
  //   //   obj[key] = this.dataModel[key]
  //   // });
  //   // this.templateDataFilter = obj;
  // }

  // private handleResetForm() {
  //   this.templateDataFilter = {
  //     templateName: ''
  //   };
  // }

  private butAdd() {
    this.privateManageTemplateService.check({type: 1}).subscribe(v => {
      if (v) {
        this.dialogADD = true;
      } else {
        this.$message({
          type: 'info',
          message: '私有模板总数已达上限，无法新增!'
        });
      }
    })
  }

  private editBut(item) {
    this.privateManageTemplateService.check({type: 2}).subscribe((v) => {
      console.log(v)
      if (v) {
        this.messageModelEdit = JSON.parse(JSON.stringify(item));
        this.dialogEdit = true;
      } else {
        this.$message({
          type: 'info',
          message: '本月模板调整次数已达上限!'
        });
      }
    })
  }

  private clear() {
    this.messageModelAdd = {
      templateName: '',
      templateContent: '',
    };
    this.messageModelEdit = {
      templateName: '',
      templateContent: '',
    };
  }

  private clearDialog(val) {
    this[val] = false;
    this.clear();
  }

  private submint(val, item) {
    const templateForm = this.$refs[val] as Form;
    templateForm.validate(validate => {
      if (!validate) return;
      this.okDialog(val, item)
    })
  }

  private okDialog(val, item) {
    const {id, templateName, templateContent} = item;
    const params = {
      id: (val === 'dialogEdit' && id) || undefined,
      templateName,
      templateContent,
      channel: 'AO_CHUANG'
    }
    this.privateManageTemplateService.apply(JSON.parse(JSON.stringify(params))).subscribe(v => {
      if (v !== 500 && v !== 422) {
        this.$message({
          type: 'success',
          message: '已发起申请，详情可在 "我的申请" 中查看',
        });
        this.clearDialog(val);
        this.refreshData();
      }
    })
  }

  private delBut(item) {
    this.$confirm('此操作将永久删除, 是否继续?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      this.privateManageTemplateService.delete({templateId: item.id}).subscribe(() => {
        this.$message({
          type: 'success',
          message: '删除成功!'
        });
        this.refreshData();
      })
    });
  }

  private insert(variable, type) {
    if (this[type].templateContent.length + variable.length <= 70) {
      if (type === "messageModelAdd") {
      const descSelectionStart = this.addTemplateContent.$refs.textarea.selectionStart;
      const descSelectionEnd = this.addTemplateContent.$refs.textarea.selectionEnd;

      const content =
      this[type].templateContent.substring(0, descSelectionStart) +
      variable +
      this[type].templateContent.substring(
        descSelectionEnd,
        this[type].templateContent.length);
      this[type].templateContent = content;

    } else {
      const descSelectionStart = this.editTemplateContent.$refs.textarea.selectionStart;
      const descSelectionEnd = this.editTemplateContent.$refs.textarea.selectionEnd;

      const content =
      this[type].templateContent.substring(0, descSelectionStart) +
      variable +
      this[type].templateContent.substring(
        descSelectionEnd,
        this[type].templateContent.length);
      this[type].templateContent = content;

      }
    }
  }
}
</script>


<style lang="less" scoped>
.marginLR {
  margin: 2px 2px;
  cursor: pointer;
}
</style>
