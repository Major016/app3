 <!--
<template>
  <div class="content contact-info" ref="contact-info" data-area-id="366" :data-area-attach-value="getCaseNumber">
    <h4 class="title">联系人信息</h4>
    <div class="operat-space" v-if="!readonly">
      <el-button size="small" @click="stopSms()" v-auth="auth.h" data-btn-id="367">
        停催短信
      </el-button>
      <el-button size="small" @click="stopPhone()" v-auth="auth.i" data-btn-id="372">
        停催电话
      </el-button>
      <el-button size="small" class="stop-all-btn" @click="stopContact()" v-auth="auth.stopContact" data-btn-id="588">
        停催所有三方
      </el-button>
      <el-button size="small" @click="dialog.addTelFlag = true" v-auth="auth.j" data-btn-id="377">
        新增联系人
      </el-button>
      <el-button size="small" @click="handleClickAddedSummary" v-auth="auth.as" data-btn-id="382">
        补充总结
      </el-button>
      <el-button size="small" @click="handleClickUserInfo" v-auth="auth.userInfo" data-btn-id="386">
        用户通知
      </el-button>
      <div class="right">
        <el-input v-model="telephone" placeholder="请输入电话号码" @input="validTelephone"
          oninput="value=value.replace(/[^\d]/g, '')" maxlength="12" size="small"
          style="width: 200px; margin-right: 15px;"></el-input>
         <el-button class="elbutt"
          v-if="isDuyanAgent || hangupBtnIndex !== 1"
          :style="{ 'background': '#fff', 'border-color': '#fff' }" size="small" @click="dial(1, -1)"
          :disabled="(!isEnd || customCall ? true : !(validPass && isAllowCall)) || dialing" v-auth="auth.k" data-btn-id="391">
          <span v-show="isDuyanAgent || hangupBtnIndex !== 1">
            <img class="dial1" :src="!((!isEnd ||customCall ? true : !(validPass && isAllowCall)) || dialing)?require('../../icon/dial1.png'):require('../../icon/dial1easyui.png')" title="拨号1" alt="拨号1">
          </span>
        </el-button>
         <el-button class="elbutt"
          v-else-if="hangupBtnIndex === 1 && dialing"
          v-auth="auth.k"
          :style="{ 'background': '#fff', 'border-color': '#fff' }" size="small"
          :disabled="true"  data-btn-id="391">
          <img class="dial1"  :src="require('../../icon/dial1easyui.png')" title="拨号1" alt="拨号1">
        </el-button>
        <el-button class="elbutt" size="small" :style="{ 'background': '#fff', 'border-color': '#fff' }"
          @click="hangup(-1)" :disabled="disabledHangup" v-else-if="!isDuyanAgent && customCall && agentIsCalling && [1].includes(hangupBtnIndex)" data-btn-id="393">
          <img class="hangUp" src="../../icon/hangUp.png" title="挂断" alt="挂断">
        </el-button>

        <el-button class="elbutt" size="small" :style="{ 'background': '#fff', 'border-color': '#fff' }"
          v-if="isDuyanAgent || hangupBtnIndex !== 2"
          @click="dial(2, -1)" :disabled="
            (!isEnd || customCall ? true : !(validPass && isAllowCall)) || dialing
          " v-auth="auth.l" data-btn-id="392">
          <span  v-show="isDuyanAgent || hangupBtnIndex !== 2">
             <img class="dial2" :src="!((!isEnd || customCall ? true : !(validPass && isAllowCall)) || dialing)?require('../../icon/dial2.png'):require('../../icon/dial2easyui.png')" title="拨号2" alt="拨号2">
          </span>
        </el-button>
         <el-button class="elbutt"
          v-else-if="hangupBtnIndex === 2 && dialing"
          v-auth="auth.l"
          :style="{ 'background': '#fff', 'border-color': '#fff' }" size="small"
          :disabled="true"  data-btn-id="392">
          <img class="dial2"  :src="require('../../icon/dial2easyui.png')" title="拨号1" alt="拨号1">
        </el-button>
        <el-button class="elbutt" size="small" :style="{ 'background': '#fff', 'border-color': '#fff' }"
          @click="hangup(-1)" :disabled="disabledHangup" v-else-if="!isDuyanAgent && customCall && agentIsCalling && [2].includes(hangupBtnIndex)" data-btn-id="393">
          <img class="hangUp" src="../../icon/hangUp.png" title="挂断" alt="挂断">
        </el-button>

          <el-button class="elbutt"
           v-if="isDuyanAgent"
           v-auth="auth.inputCloudPhone"
           :style="{ 'background': '#fff', 'border-color': '#fff' }"
           :disabled="true"
            data-btn-id="505">
            <span>
              <svg-icon   iconSize="23" iconName="cloud-call-disabled"/>
            </span>
        </el-button>
        <el-button class="elbutt"
           v-else-if="hangupBtnIndex !== 3"
           v-auth="auth.inputCloudPhone"
           :style="{ 'background': '#fff', 'border-color': '#fff' }"
           @click="dial(3, -1)"
           :disabled="(!isEnd || customCall ? true : !(validPass && isAllowCall)) || dialing"
            data-btn-id="505">
            <span  v-show="hangupBtnIndex !== 3">
              <svg-icon v-if="(!isEnd || customCall ? true : !(validPass && isAllowCall)) || dialing"  iconSize="23" iconName="cloud-call-disabled"/>
               <svg-icon v-else iconSize="23" iconName="cloud-call"/>
            </span>
        </el-button>
        <el-button class="elbutt"
          v-else-if="hangupBtnIndex === 3 && dialing"
          v-auth="auth.inputCloudPhone"
          :style="{ 'background': '#fff', 'border-color': '#fff' }" size="small"
          :disabled="true"  data-btn-id="517">
         <svg-icon   iconSize="23" iconName="cloud-call-disabled"/>
        </el-button>
        <el-button class="elbutt" size="small" :style="{ 'background': '#fff', 'border-color': '#fff' }"
          @click="hangup(-1)" :disabled="disabledHangup" v-else-if="!isDuyanAgent && customCall && agentIsCalling &&[3].includes(hangupBtnIndex)" data-btn-id="516">
          <img class="hangUp" src="../../icon/hangUp.png" title="挂断" alt="挂断">
        </el-button>
        <el-button class="elbutt" size="small" :style="{ 'background': '#fff', 'border-color': '#fff' }" v-auth="auth.ph"
          @click="phoneDial()" :disabled="!(validPass && isEnd)" data-btn-id="394">
          <img class="takePhone" :src="!(!validPass)?require('../../icon/takePhone.png'):require('../../icon/takePhoneeasyui.png')" title="手机拨号" alt="手机拨号">
        </el-button>
        <el-button class="elbutt" size="small" @click="addSummaryFn(telephone)" v-auth="auth.m"
          :style="{ 'background': '#fff', 'border-color': '#fff' }" data-btn-id="395">
          <img class="sumUp" src="../../icon/sumUp.png" title="总结" alt="总结" width="30" height="25">
        </el-button>
      </div>
    </div>

    <el-table :data="contactList" @selection-change="handleSelectionChange" :cell-class-name="cellBgFn" size="small"
      class="out-table" height="300" highlight-current-row ref="table" row-key="id">
      <el-table-column type="selection" width="55" align="center"></el-table-column>
      <el-table-column prop="contactRelation" width="120" label="号码类型" align="center" :show-overflow-tooltip="true">
      </el-table-column>
      <el-table-column class="socialRelation" prop="socialRelation" label="社会关系" align="center">
      </el-table-column>
      <el-table-column class="contName" prop="contName" width="120" label="联系人姓名" align="center" :show-overflow-tooltip="true">
      </el-table-column>
      <el-table-column prop="contValue" width="210" label="电话号码" align="center">
        <template slot-scope="scope">
          {{ scope.row.phoneHome }}<span v-if="scope.row.phoneHome.length > 9" v-html="'<br />'"></span>
          {{
              viewPhoneList.indexOf(scope.row.id) > -1
                ? scope.row.virlValue
                : scope.row.contValue
          }}
          <el-tooltip class="tooltips" effect="dark" content="已进线" placement="top-start">
            <i v-if="scope.row.inboundTag" class="el-icon-phone"></i>
          </el-tooltip>
          <template v-if="['本人(号码1)', '本人(号码2)'].indexOf(scope.row.contactRelation) === -1" >
            <span class="OTrackSdk-secret-node">
                <span v-if="Array.isArray(permission.phoneNumber)">
                   <i v-if="viewPhoneList.indexOf(scope.row.id) < 0"
                        v-auth-or="permission.phoneNumber"
                        class="el-icon-view"
                        @click="phoneview(scope.row, scope.$index)"
                        data-btn-id="503" :data-btn-attach-value="scope.row.id"
                      ></i>
                </span>
                <span v-else>
                  <i v-if="viewPhoneList.indexOf(scope.row.id) < 0"
                        v-auth="permission.phoneNumber"
                        class="el-icon-view"
                        @click="phoneview(scope.row, scope.$index)"
                        data-btn-id="503" :data-btn-attach-value="scope.row.id"
                      ></i>
                </span>
                <a @click="closeNumber(scope.row)" data-btn-id="504" :data-btn-attach-value="scope.row.id">
                  <svg-icon v-if="viewPhoneList.indexOf(scope.row.id) >= 0" iconName="eye-slash"></svg-icon>
                </a>
            </span>
          </template>
        </template>
      </el-table-column>
      <el-table-column class="todayAccepted" prop="todayAccepted+todayDial" width="130" label="今日已接/拨" align="center">
        <template slot-scope="scope">
          <span>{{ scope.row.todayAccepted }}/{{ scope.row.todayDial }}</span>
        </template>
      </el-table-column>
      <el-table-column  prop="relationTag" width="130" label="号码推荐度" align="center" :show-overflow-tooltip="true">
      </el-table-column>
      <el-table-column class="tagsAndStatus" prop="tagsAndStatus" width="140" label="号码状态" align="center"
        :show-overflow-tooltip="true">
      </el-table-column>
      <el-table-column v-for="(item, index) in featureValues[0]" :label="item.featureName" :key="index" width="140" align="center" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span>{{ featureValues[scope.$index] && featureValues[scope.$index][index] && featureValues[scope.$index][index].featureValue }}</span>
        </template>
      </el-table-column>
      <el-table-column class="phoneCode" prop="phoneCode" label="电话码" align="center" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span>{{ getTelCodeName(scope.row.phoneCode) }}</span>
        </template>
      </el-table-column>
      <el-table-column class="followTime" prop="followTime" width="145" label="最近跟进时间" align="center" :show-overflow-tooltip="true">
      </el-table-column>
      <el-table-column class="followAcceptedTime" prop="followAcceptedTime" width="145" label="最近接通时间" align="center"
        :show-overflow-tooltip="true"></el-table-column>
      <el-table-column width="145" prop="listHubTag" label="敏感类型" align="center" :show-overflow-tooltip="true">
        <template slot-scope="{row}">
          {{ row.listHubTag ? row.listHubTag : '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="operatorRealName" label="创建人" align="center" width="120" :show-overflow-tooltip="true">
      </el-table-column>
      <el-table-column class="createdAt" prop="createdAt" :min-width="$helper.getColumnWidth(4.5)" label="电话创建时间"
        align="center" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span>{{
              scope.row.createdAt && scope.row.createdAt.substr
                ? scope.row.createdAt.substr(0, 10)
                : "-"
          }}</span>
        </template>
      </el-table-column>
      <el-table-column fixed="right" id="parentwidth" ref="parentwidth" :width="`${operationWidth}px`"
        label="操作" align="center">
        <template slot-scope="scope">
          <div id="oprawidth" v-if="$route.query.from === '9'">
            <div class="elbuttons" size="mini" v-show="scope.row.isCalling && agentIsCalling">
              <img class="hangUp" @click="hangup(scope.$index)" src="../../icon/hangUp.png" title="挂断" alt="挂断" data-btn-id="398" :data-btn-attach-value="scope.row.id">
            </div>
            <div class="elbuttons" size="mini"
              :disabled="scope.row.pauseSms === 'YES'"
              :style="{ 'background': '#fff', 'border-color': '#fff' }">
              <div @click="sms(scope.row)" title="短信" data-btn-id="405" :data-btn-attach-value="scope.row.id">
                <svg-icon v-if="!(scope.row.pauseSms === 'YES')" iconSize="20" iconName="duanxin-sms"/>
                <svg-icon v-else iconSize="20" iconName="duanxin-sms1"/>
              </div>
            </div>
            <div class="elbuttons" size="mini"
              :disabled="scope.row.pauseSms === 'YES'"
              :style="{ 'background': '#fff', 'border-color': '#fff' }">
              <div  @click="phoneSms(scope.row)" title="手机短信" data-btn-id="410" :data-btn-attach-value="scope.row.id">
                <svg-icon v-if="!(scope.row.pauseSms === 'YES')" iconSize="21" iconName="short-message"/>
                <svg-icon v-else iconSize="21" iconName="short-message1"/>
              </div>
            </div>
            <div class="elbuttons" size="mini"
              :style="{ 'background': '#fff', 'border-color': '#fff' }">
              <img class="sumUp" @click="addSummaryFn(scope.row.contValue, scope.row)" src="../../icon/sumUp.png" title="总结" alt="总结" data-btn-id="400" :data-btn-attach-value="scope.row.id">
            </div>
            <div class="elbuttons" size="mini"
              :style="{ 'background': '#fff', 'border-color': '#fff' }">
              <img class="telephoneCode" @click="queryTelCodeFlow(scope.row)" src="../../icon/telephoneCode.png" title="电话码流水" data-btn-id="415" :data-btn-attach-value="scope.row.id">
            </div>
          </div>
          <div id="oprawidth" ref="oprawidth" v-else>
            <div class="elbuttons" size="mini" :style="{ 'background': '#fff', 'border-color': '#fff' }"
              v-show="dialBtnShow(scope.row, 1)"
              :disabled="dialBtnDisabled(scope.row)"
            >
              <img class="dial1" @click="dial(1, scope.$index, scope.row)" v-auth="auth.n" :src="!dialBtnDisabled(scope.row) ? require('../../icon/dial1.png') : require('../../icon/dial1easyui.png')" title="拨号1" alt="拨号1" data-btn-id="396" :data-btn-attach-value="scope.row.id">
            </div>
            <div class="elbuttons" size="mini" :style="{ 'background': '#fff', 'border-color': '#fff' }"
              :disabled="disabledHangup" v-if="hangupBtnShow(scope.row)&& [1,2].includes(line)">
              <img @click="hangup(scope.$index)" class="hangUp" src="../../icon/hangUp.png" title="挂断" alt="挂断" data-btn-id="398" :data-btn-attach-value="scope.row.id">
            </div>
            <div class="elbuttons" size="mini"
              v-show="dialBtnShow(scope.row, 2)"
              :style="{ 'background': '#fff', 'border-color': '#fff' }"
              :disabled="dialBtnDisabled(scope.row)"
              v-auth="auth.o">
              <img @click="dial(2, scope.$index, scope.row)" class="dial2" :src="!dialBtnDisabled(scope.row) ? require('../../icon/dial2.png' ): require('../../icon/dial2easyui.png')" title="拨号2" alt="拨号2" data-btn-id="397" :data-btn-attach-value="scope.row.id">
            </div>

            <div class="elbuttons" size="mini"
                v-if="!dialBtnDisabled(scope.row) && !isDuyanAgent"
                v-auth="auth.cloudPhone"
                @click="dial(3, scope.$index, scope.row)"
                  data-btn-id="509" :data-btn-attach-value="scope.row.id"
            >
              <svg-icon iconSize="20" iconName="cloud-call"/>
            </div>
             <div class="elbuttons" size="mini"
                v-else-if="!(hangupBtnShow(scope.row)&& [3].includes(line))"
                v-auth="auth.cloudPhone"
                :disabled="true"
                data-btn-id="510" :data-btn-attach-value="scope.row.id"
            >
              <svg-icon  iconSize="20" iconName="cloud-call-disabled"/>
            </div>

            <div class="elbuttons" size="mini" :style="{ 'background': '#fff', 'border-color': '#fff' }"
              :disabled="disabledHangup" v-if="hangupBtnShow(scope.row)&& [3].includes(line)">
              <img @click="hangup(scope.$index)" class="hangUp" src="../../icon/hangUp.png" title="挂断" alt="挂断" data-btn-id="511" :data-btn-attach-value="scope.row.id">
            </div>

            <div class="elbuttons" size="mini" v-show="$route.query.from" v-auth="auth.ph"
              :style="{ 'background': '#fff', 'border-color': '#fff' }"
              :disabled="scope.row.pausePhone === 'YES' || !isEnd">
              <img @click="phoneDial(scope.row)" class="takePhone" :src="!(scope.row.pausePhone === 'YES')?require('../../icon/takePhone.png'):require('../../icon/takePhoneeasyui.png')" title="手机拨号" alt="手机拨号" data-btn-id="399" :data-btn-attach-value="scope.row.id">
            </div>
            <div class="elbuttons"
              :disabled="scope.row.pauseSms === 'YES'" v-auth="auth.q"
              :style="{ 'background': '#fff', 'border-color': '#fff' }">
              <div @click="sms(scope.row)" title="短信" data-btn-id="405" :data-btn-attach-value="scope.row.id">
                <svg-icon v-if="!(scope.row.pauseSms === 'YES')" iconSize="20" iconName="duanxin-sms"/>
                <svg-icon v-else iconSize="20" iconName="duanxin-sms1"/>
              </div>
            </div>
            <div class="elbuttons"  v-auth="auth.cloudSms"  :disabled="scope.row.pauseSms === 'YES'">
              <div @click="cloudSms(scope.row)" title="云短信" data-btn-id="505" :data-btn-attach-value="scope.row.id">
                <svg-icon v-if="!(scope.row.pauseSms === 'YES')" iconSize="20" iconName="cloud-sms"/>
                <svg-icon v-else iconSize="20" iconName="cloud-sms-disabled"/>
              </div>
            </div>

            <div class="elbuttons" size="mini" :style="{ 'background': '#fff', 'border-color': '#fff' }"
              :disabled="scope.row.pauseSms === 'YES'"
              v-auth="auth.mobileSms">
              <div @click="phoneSms(scope.row)" title="手机短信" data-btn-id="410" :data-btn-attach-value="scope.row.id">
                <svg-icon v-if="!(scope.row.pauseSms === 'YES')" iconSize="21" iconName="short-message"/>
                <svg-icon v-else iconSize="21" iconName="short-message1"/>
              </div>
            </div>


            <div class="elbuttons" size="mini" v-auth="auth.wechatGreeting" v-if="aochuangLogin"  v-show="showWechatGreeting(scope.row)"
             :style="{ 'background': '#fff', 'border-color': '#fff' }"   >
              <div @click="wechatGreeting(scope.row)" title="微信打招呼" data-btn-id="545" :data-btn-attach-value="scope.row.id">
                <svg-icon  iconSize="22" iconName="wechat-single"/>
              </div>
            </div>
             <div class="elbuttons" size="mini" v-auth="auth.wechatGreeting" :disabled="true" v-show="showWechatGreeting(scope.row)"
            :style="{ 'background': '#fff', 'border-color': '#fff' }"  v-else  >
              <div title="微信打招呼" data-btn-id="546" :data-btn-attach-value="scope.row.id">
                <svg-icon  iconSize="22" iconName="wechat-single-disable"/>
              </div>
            </div>

            <div class="elbuttons" size="mini" v-auth="auth.wechatChat"
            :style="{ 'background': '#fff', 'border-color': '#fff' }"  v-if="aochuangLogin" v-show="showWechatChat(scope.row)" >
              <div @click="wechatChat(scope.row)" title="微信聊天" data-btn-id="543" :data-btn-attach-value="scope.row.id">
                <svg-icon  iconSize="24" iconName="wechat-double"/>
              </div>
            </div>
            <div class="elbuttons" size="mini" v-auth="auth.wechatChat" v-show="showWechatChat(scope.row)"
            :style="{ 'background': '#fff', 'border-color': '#fff' }"  v-else  :disabled="true">
              <div title="微信聊天" data-btn-id="544" :data-btn-attach-value="scope.row.id">
                <svg-icon  iconSize="24" iconName="wechat-double-disable"/>
              </div>
            </div>

            <div class="elbuttons" size="mini"
              v-auth="auth.p" :style="{ 'background': '#fff', 'border-color': '#fff' }">
              <img @click="addSummaryFn(scope.row.contValue, scope.row)" class="sumUp" src="../../icon/sumUp.png" title="总结" alt="总结" data-btn-id="400" :data-btn-attach-value="scope.row.id">
            </div>
            <div class="elbuttons" alt="电话码流水" size="mini" :style="{ 'background': '#fff', 'border-color': '#fff' }"
              v-auth="auth.r">
              <img @click="queryTelCodeFlow(scope.row)" class="telephoneCode" src="../../icon/telephoneCode.png" title="电话码流水" alt="电话码流水" data-btn-id="415" :data-btn-attach-value="scope.row.id">
            </div>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <user-inform-modal
      :caseNumber="getCaseNumber"
      ref="userInformModal"
      :userInfoModalData="userInfoModalData"
      @handleUsersInfoSubmit="handleUsersInfoSubmit"
    />

    <el-dialog v-dialogDrag title="补充总结" :visible.sync="dialog.addedSummaryVisible" :close-on-click-modal="false"
      :close-on-press-escape="false" append-to-body @close="closeDialog('added-summary')" :before-close="onAddedSummaryBeforeClose" width="1000px" >
      <added-summary
      :tableData="addedSummaryTableList"
      :pagination="addedSummaryPages"
      data-area-id="383"
      :data-area-attach-value="getCaseNumber"
      @handleSizeChange="handleSizeChange"
      @handleCurrentChange="handleCurrentChange"
      @handleClickTelSummary="handleClickTelSummary"/>
    </el-dialog>

    <el-dialog title="新增联系人" :visible.sync="dialog.addTelFlag" :close-on-click-modal="false"
      :close-on-press-escape="false" append-to-body @close="closeDialog('add-tel')" width="800px" :before-close="onAddTelBeforeClose">
      <add-tel v-if="dialog.addTelFlag" @close="dialog.addTelFlag = false" ref="add-tel" @addSuccess="refresh" data-area-id="378" :data-area-attach-value="getCaseNumber"></add-tel>
    </el-dialog>

    <el-dialog v-dialogDrag title="电话总结" :visible.sync="dialog.summaryFlag" :close-on-click-modal="false"
      :close-on-press-escape="false" :before-close="onSummaryBeforeClose" append-to-body @close="closeDialog('add-summary')" width="800px">
      <add-summary v-if="dialog.summaryFlag" @getAddedSummaryList="getAddedSummaryList" @close="closeAddSummary" @addSuccess="summarySuccess" ref="add-summary"
        :contPhone="contValue" :isContId="dialog.addedSummaryVisible" :curCaseNumber="getCaseNumber" :recordInfo="addRecordInfo" :defaultCallType="defaultCallType"
         data-area-id="401" :data-area-attach-value="getCaseNumber"></add-summary>
    </el-dialog>

    <el-dialog title="电话码流水" :visible.sync="dialog.telFlow" :close-on-click-modal="false" :close-on-press-escape="false"
      append-to-body @close="closeDialog('tel-flow')" :before-close="onTelFlowBeforeClose" width="1000px" data-area-id="416"  :data-area-attach-value="curTelCodeObj.id">
      <tel-flow @close="dialog.telFlow = false" @handleClickAudioText="handleClickAudioText" ref="tel-flow" :telObj="curTelCodeObj" v-if="dialog.telFlow"></tel-flow>
    </el-dialog>

    <el-dialog title="发送短信" :visible.sync="dialog.sms" :close-on-click-modal="false" :close-on-press-escape="false"
      append-to-body @close="closeDialog('send-sms')" :before-close="onSmsBeforeClose" @open="$nextTick(() => $refs['send-sms'].refreshData())"
      width="570px" data-area-id="406" :data-area-attach-value="getCaseNumber">
      <send-sms v-if="dialog.sms" @close="dialog.sms = false" ref="send-sms" :smsObj="smsData" :caseData="passData"></send-sms>
    </el-dialog>

    <el-dialog title="发送云短信" :visible.sync="dialog.cloudPhoneVisible" :close-on-click-modal="false"
      :close-on-press-escape="false" append-to-body @close="closeDialog('cloud-phone-sms')" :before-close="onCloudSmsBeforeClose"
      @open="$nextTick(() => $refs['cloud-phone-sms'].refreshData())" data-area-id="411" :data-area-attach-value="getCaseNumber">
      <cloud-phone-sms v-if="dialog.cloudPhoneVisible" @close="dialog.cloudPhoneVisible = false" ref="cloud-phone-sms" :smsObj="cloudPhoneSmsData" :caseData="passData">
      </cloud-phone-sms>
    </el-dialog>

    <el-dialog title="发送手机短信" :visible.sync="dialog.phoneSms" :close-on-click-modal="false"
      :close-on-press-escape="false" append-to-body @close="closeDialog('send-phone-sms')" :before-close="onPhoneSmsBeforeClose"
      @open="$nextTick(() => $refs['send-phone-sms'].refreshData())" data-area-id="411" :data-area-attach-value="getCaseNumber">
      <send-phone-sms v-if="dialog.phoneSms" @close="dialog.phoneSms = false" ref="send-phone-sms" :smsObj="phoneSmsData" :caseData="passData">
      </send-phone-sms>
    </el-dialog>


    <el-dialog :title="dialog.title" :visible.sync="dialog.stop" :close-on-click-modal="false"
      :close-on-press-escape="false" @close="dialog.stop = false" :before-close="onStopBeforeClose" width="600px" @open="
        $nextTick(() =>
          $refs['stop-manage'].rest(passData, type, multipleSelection)
        )
      ">
      <sms-phone-customer-stop-manage  destroy-on-close :stopAuth="
        stopAuth[this.$route.query.from]
          ? stopAuth[this.$route.query.from]
          : 99001001
      " ref="stop-manage" @close="dialog.stop = false" @refreshList="refresh" :data-area-id="stopTraceValues.areaId" :data-area-attach-value="caseNumber" :traceValues="stopTraceValues"></sms-phone-customer-stop-manage>
    </el-dialog>

    <el-dialog class="component" title="号码停催" width="600px" :close-on-click-modal="false" :visible.sync="dialog.phoneStopConfirm" @close="dialog.phoneStopConfirm = false">
      <i class="el-icon-warning el-alert--warning is-light"></i>&nbsp;当前停催号码包含了客户本人可催收的最后一个号码，页面将为您跳转至案件停催页面！
      <div class="operate-buttons">
        <el-button @click="dialog.phoneStopConfirm = false">取消</el-button>
        <el-button @click="phoneStopConfirmCommit">确定</el-button>
      </div>
    </el-dialog>

     <el-dialog  destroy-on-close title="停催所有三方" width="600px"  :close-on-click-modal="false" :visible.sync="dialog.stopContact" @close="dialog.stopContact = false" :before-close="onStopContactBeforeClose">
      <stop-contact-manage
       :stopAuth="
        stopAuth[this.$route.query.from]
          ? stopAuth[this.$route.query.from]
          : 99001001
       "
       @close="dialog.stopContact = false"
       @refreshList="refresh"
       data-area-id="588"
       :stopSmsAuth="auth.h"
       :stopPhoneAauth="auth.i"
       :data-area-attach-value="caseNumber"
       :caseNumber="caseNumber"
       :customerName="caseInfo.customerName"
      />
    </el-dialog>
  </div>
</template>
 -->

// <script lang="ts">
// import Vue from "vue";
// import store from "~/store";
// import pick from "lodash.pick";
// import Component from "vue-class-component";
// import { Watch, Emit, Prop, Ref } from "vue-property-decorator";
// import { namespace, State } from "vuex-class";
// import { Dependencies } from "~/core/decorator";
// import { SoftphoneService } from "~/services/common-service/softphone.service";
// import { CaseInfoSpaceService } from "~/services/collection-workbench/case-info-space.service";
// import { CollectionWorkbenchService } from "~/services/collection-workbench/collection-workbench.service";
// import { CaseFollowSpaceController } from '~/services/collection-workbench/case-follow-space.service'
// import { UserSupplement } from "~/services/collection-workbench/user-upliad-service";
// import { CaseOperatorPageService } from "~/services/domain-service/case-operator-page.service";
// import AddSummary from "./dialog/add-summary.vue";
// import AddTel from "./dialog/add-tel.vue";
// import TelFlow from "./dialog/tel-flow.vue";
// import SendSms from "./send-sms.vue";
// import SendPhoneSms from "./send-phone-sms.vue";
// import CloudPhoneSms from "./cloud-phone-sms.vue";
// import app from "~/config/app.config";
// import SmsPhoneCustomerStopManage from "./sms-phone-customer-stop-manage.vue";
// import StopContactManage from "./stop-contact-manage.vue";
// import axios from "axios";
// import { StorageService } from "~/utils/storage.service";
// import { Table } from "element-ui";
// import { DepartmentService } from "~/services/management-service/department.service";
// import  AddedSummary , { RowItem, Pagination } from './dialog/added-summary.vue';
// import { CloudWechatService } from '~/services/common-service/cloud-wechat.service';
// import  UserInformModal from './dialog/user-inform-modal.vue';
// import { AGENT_TYPE , PEMISSION_TYPE} from "~/config/enum.config";
// import { getAuthBtn , getPermissions } from "~/utils/contact-info-utils";
// import { HeccSoftphoneService } from '~/services/common-service/hecc-softphone.service';
// import { CommonService } from "~/utils/common.service";

// const SoftphoneModule = namespace("softphone");
// const CollectionWorkbenchStore = namespace("collection-workbench");
// const SoftphoneMutations = namespace("softphone");
// const CaseBackStore = namespace("case-back");
// const WorkCall = namespace("workCall");

// @Component({
//   components: {
//     UserInformModal,
//     AddedSummary,
//     AddSummary,
//     AddTel,
//     TelFlow,
//     SendSms,
//     SendPhoneSms,
//     CloudPhoneSms,
//     SmsPhoneCustomerStopManage,
//     StopContactManage
//   }
// })
// export default class ContactInfo extends Vue {
//   public $refs: { table: Table };
//   @State private controlResource: any[];
//   @State(state => state.softphone) private softphone;
//   @State private aochuangLogin;
//   private userInfoModalData = [];
//   private contactList: any = [];
//   private contactIds: any = [];
//   private telephone: any = "";
//   private line = 0;
//   private validPass = false;
//   private customCall = false;
//   private multipleSelection: any = [];
//   private addRecordInfo: any = {};
//   private dialog = {
//     addedSummaryVisible: false,
//     summaryFlag: false,
//     addTelFlag: false,
//     telFlow: false,
//     sms: false,
//     phoneSms: false,
//     stop: false,
//     phoneStopConfirm: false,
//     title: "",
//     cloudPhoneVisible:false,
//     stopContact:false,
//   };
//   private viewPhoneList: any = [];
//   private stopAuth: any = {
//     0: 20200120,
//     1: 20300420,
//     2: 2515600121,
//     3: 2515500320,
//     4: 1210100120,
//     5: 1210400120,
//     9: 20200120
//   };
//   private type = "";
//   private contValue = "";
//   private operationWidth = 0
//   private recordInfo: any = {};
//   private defaultCallType: string = "";
//   private curTelCodeObj: any = {};
//   private smsData: any = {};
//   private phoneSmsData: any = {};
//   private cloudPhoneSmsData:any= {};
//   private adaptWidth: any[] = [];
//   private dialing = false;
//   private disabledHangup: boolean = false;
//   private phoneCallBtn: boolean = false;
//   private phoneCallTime: any = undefined;
//   private auth: Record<string, any> = getAuthBtn(this.$route.query.from);
//   private permission:any = getPermissions(this.$route.query.permission)
//   private dialMethod: boolean = false
//   private rowData: any = {}
//   private featureValues: Array<Array<Record<string, any>>> = []
//   private addedSummaryPages: Pagination = {
//     current: 1,
//     pageSize: 5,
//     total: 0,
//   };
//   private addedSummaryTableList = [];
//   private firstDial: boolean = true;
//   private stopTraceValues: any = {}
//   @Ref("userInformModal") private userInformModal!: any;

//   @Prop({ default: '' }) private caseNumber;
//   @Prop({
//     type: Object, default() {
//       return { caseNumber: null, uid: null }
//     }
//   })
//   private readInfo;
//   @Prop() private passData
//   @State private telCodeList;
//   @State private userData;
//   @WorkCall.State private isEnd;
//   @SoftphoneModule.State private sessionId;
//   @SoftphoneModule.State private isAllowCall;
//   @SoftphoneModule.State private hangupBtnIndex;
//   @SoftphoneModule.State private connId;
//   @SoftphoneModule.State private readonly;
//   @SoftphoneModule.State private agentIsCalling;
//   @SoftphoneModule.State private isEstablished;
//   @SoftphoneModule.State private incomingInfo;
//   @SoftphoneModule.State private disposableCall;
//   @SoftphoneModule.State private noAnswerCallId;
//   @SoftphoneModule.State private autoCaseNumber;
//   @SoftphoneModule.Mutation private setIsAllowCall;
//   @SoftphoneModule.Mutation private setHangupBtnIndex;
//   @SoftphoneModule.Mutation private setRecordInfo;
//   @SoftphoneModule.Mutation private setScreenCallId;
//   @SoftphoneModule.Mutation private setIsEstablished;
//   @SoftphoneModule.Mutation private setDisposableCall;
//   @SoftphoneModule.Mutation private setNoAnswerCallId;
//   @SoftphoneModule.Mutation private setCircuit;
//   @SoftphoneModule.Mutation private setAutoCaseNumber;
//   @SoftphoneModule.Getter private contId!: number;
//   @SoftphoneMutations.State private message: any;
//   @CollectionWorkbenchStore.State private caseInfo;
//   @CollectionWorkbenchStore.State private caseEventType;
//   @SoftphoneMutations.Mutation private setCallOuterFlag;
//   @CaseBackStore.Action private showCase
//   @CaseBackStore.Action private setWorkState;
//   @State(state => state.softphone)
//   private isPrepare;
//   @SoftphoneMutations.State private isCallReady;
//   @SoftphoneMutations.State private workRouter;
//   @SoftphoneMutations.State private inboundWorkRouter;
//   @CollectionWorkbenchStore.State private nextCaseInfo;

//   @Dependencies(UserSupplement) private userSupplement: UserSupplement;
//   @Dependencies(CaseFollowSpaceController) private CaseFollowSpaceController: CaseFollowSpaceController;
//   @Dependencies(DepartmentService) private departmentService: DepartmentService;
//   @Dependencies(SoftphoneService) private softphoneService: SoftphoneService;
//   @Dependencies(CloudWechatService) private cloudWechatService: CloudWechatService;
//   @Dependencies(CaseInfoSpaceService)
//   private caseInfoSpaceService: CaseInfoSpaceService;
//   @Dependencies(CollectionWorkbenchService)
//   private collectionWorkbenchService: CollectionWorkbenchService;
//   @Dependencies(CaseOperatorPageService)
//   private caseOperatorPageService: CaseOperatorPageService;
//   @Dependencies(HeccSoftphoneService)
//   private heccSoftphoneService: HeccSoftphoneService;

//   @Watch("agentIsCalling") private changeCalling(val) {
//     if (this.isDuyanAgent) {
//       // NOTE: 度言时需要监听挂断状态来恢复拨号按钮高亮
//       this.customCall = false;
//     }
//     if (!val) {
//       this.line = 0;
//       this.customCall = false;
//       this.setHangupBtnIndex(0);
//       this.contactList.map(item => (item.isCalling = false));
//     } else {
//       this.disabledHangup = true;
//       setTimeout(() => {
//         this.disabledHangup = false;
//       }, 3000);
//     }
//   }

//   @Watch("$route.query") private change(newVal, oldVal) {
//     if(oldVal.caseNumber === newVal.caseNumber) {
//       this.$router.go(0);
//     }
//   }

//   @Watch("isEstablished") private changeEstablished(val) {
//     if (val) {
//       if (this.$route.query.callType === "1") {
//         this.contValue = this.incomingInfo.ani; // 呼入虚拟号
//         this.addRecordInfo = this.incomingInfo; // 呼入
//       }
//       this.dialog.summaryFlag = true;
//       this.setIsEstablished(false);
//       this.contValue = "";
//       this.recordInfo = {};
//     }
//   }

//   @Emit("addRecordInfo") private addRecordInfoEmit() {
//     return this.addRecordInfo;
//   }
//   @Emit("visibleCustomerStop")
//   private visibleCustomerStop() {}

//   @Watch('message', { deep: true }) private updateMessage(newMessage) {
//     if (newMessage.eventType === 'EVENT_DIALING' && this.$route.query.callType !== '10') {
//       const readonly = this.readonly
//       const estable = this.isEstablished
//       const workRouter = this.workRouter
//       const inbound = this.inboundWorkRouter
//       const info = this.nextCaseInfo
//       const caseType = this.caseEventType
//       this.setWorkState({ info, readonly, estable, workRouter, inbound, caseType })
//       const query = this.$route.query;
//       query.caseNumber = this.$route.params.id;
//       const name = this.caseInfo.customerName
//       const row = this.rowData
//       const path = this.$route.fullPath
//       const tel = this.telephone
//       this.showCase({ row: (row ? row : tel), name, query, path })
//       this.dialMethod = false
//     }
//     // 一键多呼
//     if (this.message.ani === 'SSG_GTRUNK') {
//       if (
//         ['CallStateChangeMessage','VoiceCallStateChangeMessage'].includes(newMessage.messageType) &&
//          ['EVENT_ESTABLISHED','EVENT_INCALL'].includes(newMessage.eventType)
//       ) {
//         const row = this.contactList.find(x => x.id === this.contId);
//         if (!row) return;
//         this.$nextTick(() => {
//           (this.$refs.table as any)?.setCurrentRow(row);
//           this.$refs.table?.toggleRowSelection(row);
//         });
//       }
//     }
//   }

//   private selfAdaption() {
//     const {
//       as,  n, o,  ph, p,  q, mobileSms,   r,  cloudSms,
//        cloudPhone,
//     } = this.auth
//     this.adaptWidth = [
//       as, n, o, ph, p,  q, mobileSms, r,
//       cloudSms, cloudPhone,
//     ].filter((item) => this.$store.state.controlResource.some(sub => sub.id === item))
//     this.operationWidth = this.adaptWidth.length
//     this.operationWidth = this.operationWidth > 3 ? this.operationWidth * 45:140
//   }

//   private mounted() {
//     this.selfAdaption()
//     const msgName = this.$route.query.msgName;
//     if (msgName === "SELF_CALL_IN" || msgName === "THIRD_CALL_IN") {
//       this.dialog.summaryFlag = true;
//       this.defaultCallType = "4";
//       StorageService.setItem("isHangup", '', StorageService.session); // FIX: BUG-2798
//     }
//     (this.$refs["contact-info"] as any).oncopy = () => {
//       if (this.userData.isOpenPaste) {
//         return true;
//       } else {
//         this.$message.info("禁止复制！");
//         return false;
//       }
//     };
//   }

//   private showWechatGreeting(row){
//     return row.wechatStatus && ['NOT_FRIEND','DEL_FRIEND'].includes(row.wechatStatus);
//   }

//   private showWechatChat(row) {
//      return row.wechatStatus && ['FRIEND', 'DEL_FRIEND'].includes(row.wechatStatus);
//   }

//   private get isDuyanAgent() {
//     return this.userData.agentType === AGENT_TYPE.DUYAN
//   }

//   private get isHeccAgent() { // 判断是否是自研呼叫中心
//     return this.userData.agentType === AGENT_TYPE.HECC
//   }

//   private phoneStopConfirmCommit() {
//     this.dialog.phoneStopConfirm = false;
//     this.visibleCustomerStop();
//   }

//   private dialBtnShow(row, num) {
//     const isCallType9 = this.$route.query.callType === '9';
//     const isCalling = row.isCalling;
//     const notLine = this.line !== num;
//     const isAgentCalling = this.agentIsCalling;
//     if (isCallType9) return false;
//     if (this.isDuyanAgent) return true;
//     if (!isAgentCalling) return true;
//     if (isCalling) return notLine;
//     return true;
//   }

//   private dialBtnDisabled(row) {
//     const isPausePhone = row.pausePhone === 'YES';
//     if (!this.isAllowCall || this.dialing || isPausePhone || !this.isEnd) return true;
//     if (this.isDuyanAgent) return !this.isCallReady;
//     return false;
//   }

//   private hangupBtnShow(row) {
//     if (this.isDuyanAgent) return false;
//     if (!row.isCalling) return false;
//     if (!this.agentIsCalling) return false;
//     if (this.$route.query.from === '12') return false;
//     return true;
//   }

//   private get getTelCodeName() {
//     return code => {
//       if (!Array.isArray(this.telCodeList)) return "";
//       const idx = this.telCodeList.findIndex(
//         item => item.telephoneCode === code
//       );
//       return idx > -1 ? this.telCodeList[idx].phoneCodeParaphrase : "";
//     };
//   }
//   private get getCaseNumber() {
//     return this.$route.params.id || this.caseNumber || this.readInfo.caseNumber;
//   }

//   private stopSms() {
//     this.type = "STOP_SMS";
//     if (!this.rexSelection(this.type)) return;
//     this.dialog.title = "短信停催";
//     this.dialog.stop = true;
//     this.stopTraceValues = {
//       areaId: 368,
//       submit: 369,
//       cancel: 370,
//       close: 371,
//     }
//   }

//   private stopPhone() {
//     this.type = "STOP_PHONE";
//     if (!this.rexSelection(this.type)) return;
//     // 针对停催电话场景：校验是否可停催 canStopPersonalContact 1-是，0-否
//     // 接口通过，弹窗电话停催弹窗；不通过，弹出案件停催弹窗
//     const stopContIds = this.multipleSelection ? this.multipleSelection.map(v => v.id) : null
//     this.caseOperatorPageService.stopPhoneCheck({ allContIds: this.contactIds, stopContIds, stopType: 'PHONE'})
//       .subscribe((res) => {
//         if (res.canStopPersonalContact ===0) {
//           this.dialog.phoneStopConfirm = true;
//         } else {
//           this.dialog.title = "电话停催";
//           this.dialog.stop = true;
//           this.stopTraceValues = {
//             areaId: 373,
//             submit: 374,
//             cancel: 375,
//             close: 376,
//           }
//         }
//       })
//   }

//   private stopContact(){
//     this.dialog.stopContact = true;   // 停催联系人
//   }

//   private created() {
//     const type = this.$route.query.type;
//     const controlResource = Array.isArray(this.controlResource)
//       ? this.controlResource
//       : [];
//     if (type === "OUTER") {
//         if (controlResource.some(button => button.id === 16002001)) {
//           this.refresh();
//         }
//     } else if (type === "tel") {
//         if (controlResource.some(button => button.id === 15002001)) {
//           this.refresh();
//         }
//     }else {
//        this.refresh();
//     }
//   }


//   private handleUsersInfoSubmit(paramCode) {
//     const contId = this.multipleSelection.reduce((pre, cur) => {
//       const tmpArr = pre;
//       tmpArr.push(cur.id);
//       return tmpArr;
//     }, []);
//     this.userSupplement
//       .userSupplementSend({
//         paramCode,
//         contId,
//         caseNumber: this.getCaseNumber,
//         uid: this.$route.query.uid || this.caseInfo.uid,
//       })
//       .subscribe((res) => {
//         if (res.code === 200) {
//           this.$message.success(res.data);
//         } else if (res.code === 201) {
//           this.$message.warning(res.data);
//         }
//         if (res !== 400 && res !== 422 && res !== 500) {
//           this.userInformModal.userInformVisible = false;
//         }
//       });
//   }

//   private handleClickUserInfo() {
//     if (this.multipleSelection.length === 0)
//       return this.$message.warning("请选择联系人信息");
//     this.userSupplement
//       .queryListByParentParamCode({ parentParamCode: "YHTZCLPZ" })
//       .subscribe((res) => {
//         if (Array.isArray(res.data)) {
//           this.userInfoModalData = res.data;
//           this.userInformModal.userInformVisible = true;
//         }
//       });
//   }

//   private getAddedSummaryList() {
//     this.CaseFollowSpaceController.queryFellowUpRecordRepairList({
//       caseNumber: this.getCaseNumber,
//     }, this.addedSummaryPages).subscribe((res) => {
//       const { content, totalElements, pageable: { pageSize } } = res;
//       if(!content.length) return this.dialog.addedSummaryVisible = false;
//       this.addedSummaryPages.pageSize = pageSize;
//       this.addedSummaryPages.total = totalElements;
//       this.addedSummaryTableList = content;
//     });
//   }

//   private handleSizeChange(pageSize: string | number) {
//     this.addedSummaryPages.current = 1;
//     this.addedSummaryPages.pageSize = pageSize;
//     this.getAddedSummaryList()
//   }

//   private handleCurrentChange(current: string | number) {
//     this.addedSummaryPages.current = current;
//     this.getAddedSummaryList()
//   }

//   private handleClickAddedSummary() {
//     this.CaseFollowSpaceController.queryFellowUpRecordRepairList({
//       caseNumber: this.getCaseNumber,
//     }, this.addedSummaryPages).subscribe((res)=>{
//       const { content, totalElements, pageable: { pageSize } } = res;

//       if(!content.length) return this.$message.error("没有可补充的数据");
//       this.dialog.addedSummaryVisible = true;
//       this.addedSummaryPages.pageSize = pageSize;
//       this.addedSummaryPages.total = totalElements;
//       this.addedSummaryTableList = content;
//     })
//   }

//   private handleClickTelSummary(contValue: string, row: RowItem) {
//     this.contValue = contValue;
//     this.recordInfo = {...row};
//     this.addRecordInfo = {...row};
//     this.dialog.summaryFlag = true;
//     StorageService.setItem("isHangup", '', StorageService.session);
//   }

//   private handleClickAudioText(row) {
//     this.$emit("handleClickAudioText", row);
//   }

//   private refreshData(res){
//      if (Array.isArray(res)) {
//             this.featureValues = res?.map((item) => item.featureValues || []);
//             this.contactList = res;
//             this.contactIds = res.map(item => item.id);
//             this.$emit("phoneWorkOptions", res);
//             this.viewPhoneList = [];
//             if (this.disposableCall.calloutType) {
//               const canMountedCall = (this.isPrepare.isLogin && this.isPrepare.isReady) || (this.isDuyanAgent && this.isCallReady)
//               if (canMountedCall) {
//                 this.mountedCall();
//               } else {
//                 this.setDisposableCall({});
//                 this.$message.info("请先签入和就绪！");
//                 this.$router.go(-1);
//               }
//             }
//             if (this.$route.query.callType === '10') {
//               this.autoDial();
//             }
//             this.$nextTick(() => {
//               this.$refs?.table?.doLayout();
//             });
//             const row = res.find(x => x.id === (this.contId || this.disposableCall.contactId));
//             if (!row) return;
//             this.$nextTick(() => {
//               (this.$refs.table as any)?.setCurrentRow(row);
//               this.$refs.table?.toggleRowSelection(row);
//             });
//           }
//   }

//   private refresh() {
//     const from:any = this.$route.query.from;
//     const params = {
//       caseNumber: this.getCaseNumber,
//     }
//     if(["0", "1", "2", "3", "12", "9","99999"].includes(from?.toString())){
//         this.caseInfoSpaceService.personalContactsByNumberStrategy(params).subscribe(res => {
//           this.refreshData(res);
//         });
//     }else{
//         this.caseInfoSpaceService.personalContacts(params).subscribe(res => {
//              this.refreshData(res);
//          });
//     }
//   }


//  private cellBgFn({ row }) {
//   return row.id === +this.incomingInfo.contId ? 'bg-cell' : '';
//  }

//   private addSummaryFn(contValue, row?) {
//     this.contValue = contValue;
//     this.dialog.summaryFlag = true;
//     this.recordInfo = row;
//     this.addRecordInfo = row;
//     StorageService.setItem("isHangup", '', StorageService.session);
//   }

//   private closeDialog(name) {
//     const dom: any = this.$refs[name];
//     if (dom && typeof dom.reset === "function") {
//       dom.reset();
//     }
//     if (name === "add-summary") {
//       this.closeAddSummary();
//     }
//   }
//   private closeAddSummary() {
//     this.dialog.summaryFlag = false;
//     this.defaultCallType = "";
//     // NOTE: x号关闭下催弹窗清理一键外呼随路数据缓存
//     this.$store.commit("softphone/setOutboundData", {}, { root: true });
//   }

//   private handleSelectionChange(val) {
//     this.multipleSelection = val;
//   }

//   private rexSelection(type) {
//     if (this.multipleSelection.length === 0) {
//       this.$message.warning("请选择停催联系人");
//       return false;
//     } else {
//       switch (type) {
//         case "STOP_SMS": {
//           if (
//             this.multipleSelection.some(v => v.pauseSms === "YES")
//           ) {
//             let info: string = ''
//             this.multipleSelection.forEach((element, i) => {
//               if(element.pauseSms === "YES") {
//                 this.contactList.forEach((item, index) => {
//                   if (item.id === element.id) {
//                     info += `${index+1}行号码，`
//                   }
//                 });

//               }
//             });
//             this.$message.warning(`联系人信息第${info}已短信停催，请重新选择！`);
//             return false;
//           } else {
//             return true;
//           }
//         }

//         case "STOP_PHONE":
//           if (
//             this.multipleSelection.some(v => v.pausePhone === "YES")
//           ) {
//             let info: string = ''
//             this.multipleSelection.forEach((element, i) => {
//               if(element.pausePhone === "YES") {
//                 this.contactList.forEach((item, index) => {
//                   if (item.id === element.id) {
//                     info += `${index+1}行号码，`
//                   }
//                 });
//               }
//             });
//             this.$message.warning(`联系人信息第${info}已电话停催，请重新选择！`);
//             return false;
//           } else {
//             return true;
//           }
//       }
//     }
//   }

//   // 手机号校验新正则：1开头的任意11位数字即可
//   private checkTel(value) {
//     const isPhone: any = /^1\d{10}$/;
//     if (isPhone.test(value)) {
//       return true;
//     } else {
//       return false;
//     }
//   }
//   private validTelephone() {
//     if (!this.checkTel(this.telephone)) {
//       this.validPass = false;
//       return false;
//     } else {
//       this.validPass = true;
//       return true;
//     }
//   }

//   private handleCallTime(params, row, telephone, inboundFlag) {
//     // inboundFlag true是呼入时
//     return new Promise(resovle => {
//       const requested: any = inboundFlag
//         ? "getVirtualCodeForNoAnswerForCallIn"
//         : "callTimes";
//       this.collectionWorkbenchService[requested](params).subscribe(
//         res => {
//           this.softphoneService
//             .addLog({
//               content: `HTTP gensyswss ${requested}请求发出前LOG_collectionWorkbench > contactInfo => params is ${JSON.stringify(
//                 params
//               )}、row: ${JSON.stringify(row)}`
//             })
//             .subscribe(() => { });
//           if (res === 422 || res === 403 || res === 500) {
//             this.dialing = false;
//             this.setIsAllowCall(true);
//             resovle(false);
//           } else {
//             if (res.msg !== undefined) {
//               this.$message.warning(res.msg);
//             }
//             const recordInfo = {
//               ...res,
//               ...row,
//               contPhone: telephone ? telephone : this.telephone,
//               noAnswerCallId: inboundFlag ? this.noAnswerCallId : undefined
//             };
//             inboundFlag
//               ? this.setCallOuterFlag(2)
//               : this.setCallOuterFlag(false);
//             this.setRecordInfo(recordInfo);
//              this.setScreenCallId(recordInfo ? recordInfo.callId : '');
//             this.addRecordInfo = res;
//             this.addRecordInfoEmit();
//             this.softphoneService
//               .addLog({
//                 content: `HTTP gensyswss ${requested}请求结束后响应LOG_collectionWorkbench > contactInfo => res is ${JSON.stringify(
//                   res
//                 )}、recordInfo: ${JSON.stringify(recordInfo)}`
//               })
//               .subscribe(() => { });
//             resovle(res);
//           }
//         },
//         err => console.log(err)
//       );
//     });
//   }
//   private sms(row) {
//     this.softphoneService
//       .addLog({
//         content: `【工作台-联系人行-操作-短信按钮】(pauseSms:${row.pauseSms})(row:${JSON.stringify(row)})`,
//       })
//       .subscribe(() => {});
//     this.smsData = row;
//     this.dialog.sms = true;
//   }
//   private phoneSms(row) {
//     this.softphoneService
//       .addLog({
//         content: `【工作台-联系人行-操作-手机短信按钮】(pauseSms:${row.pauseSms})(row:${JSON.stringify(row)})`,
//       })
//       .subscribe(() => {});
//     this.phoneSmsData = row;
//     this.dialog.phoneSms = true;
//   }


//   private addCommonLog(content){ // 添加日志
//       this.softphoneService.addLog({  content  }).subscribe(() => {});
//   }

//   // 云微信打招呼
//   private wechatGreeting(row){
//       this.addCommonLog(`【工作台-联系人行-操作-云微信打招呼】(row:${JSON.stringify(row)})`)
//       // 调用接口
//       this.cloudWechatService.getAddFriendInfo({caseNumber:this.getCaseNumber,contId:row.id}).subscribe((res) => {
//          if (res !== 422 && res !== 500) {
//             const {phoneSha256,realName,socialRelations,uid,virtualPhoneNumber,caseNumber} =res;
//             this.addCommonLog(`getAddFriendInfo data: ${JSON.stringify(res)}`);
//             const reqData = {
//               uid, // uid
//               phone_sha256: phoneSha256,  // 手机号
//               real_name: realName, // 姓名
//               social_relations: socialRelations, // 关系
//               virtual_phone_number: virtualPhoneNumber, // 虚拟号码
//               cust_no: caseNumber, // 案件编号
//             }
//             console.log(`AoChuang.openAddFriend 参数: ${JSON.stringify(reqData)}`);
//             (window as any)?.AoChuang?.openAddFriend?.(reqData).then(()=>{
//                 this.addCommonLog(`调用打招呼弹窗成功 ${JSON.stringify(res)}`)
//             },err=>{
//                 this.addCommonLog(`调用打招呼弹窗失败 ${JSON.stringify(res)}`)
//                 console.log(`调用打招呼弹窗成功 ${JSON.stringify(res)}`);
//             })
//           }
//         },err=>{

//         });
//   }

//   // 云微信聊天
//   private wechatChat(row){
//     // 打开微信聊天界面
//      this.softphoneService
//       .addLog({
//         content: `【工作台-联系人行-操作-云微信聊天】(row:${JSON.stringify(row)})`,
//       })
//       .subscribe(() => {});
//       // 调用接口
//       this.cloudWechatService.getOpenFriendSessionInfo({caseNumber:this.getCaseNumber,contId:row.id}).subscribe((res) => {
//         if (res !== 422 && res !== 500) {
//             const {phoneSha256, uid } =res; // 获取到phoneSha256和uid
//             // 打开微信聊天界面
//             const reqData= {
//               cust_phone_sha256:phoneSha256, // sha256
//               uid // uid
//             }
//              console.log(`AoChuang.getOpenFriendSessionInfo 参数: ${JSON.stringify(reqData)}`);
//             (window as any).AoChuang?.openFriendSession?.(reqData).then(()=>{
//               console.log('AoChuang 打开微信聊天界面成功');
//               // this.addCommonLog('AoChuang 打开微信聊天界面成功')
//             },err=>{
//                 console.log('打开失败');
//                 // this.addCommonLog(`AoChuang 登录失败，err: ${JSON.stringify(err)}`);
//             })
//         }
//       },err=>{
//   //     this.addCommonLog(`云微信聊天接口失败，err: ${JSON.stringify(err)}`);
//       });
//   }

//   /**
//    * 云短信
//    */
//   private cloudSms(row) {
//     this.softphoneService
//       .addLog({
//         content: `【工作台-联系人行-操作-云短信按钮】(pauseSms:${row.pauseSms})(row:${JSON.stringify(row)})`,
//       })
//       .subscribe(() => {});
//     this.cloudPhoneSmsData = row;
//     this.dialog.cloudPhoneVisible = true;
//   }


//   private queryTelCodeFlow(row) {
//     this.curTelCodeObj = row;
//     this.dialog.telFlow = true;
//   }

//   private beforeDestroy() {
//     clearTimeout(this.phoneCallTime);
//   }

//   // 手机拨号
//   private phoneDial(row: any) {
//     this.softphoneService
//       .addLog({
//         content: `【工作台-联系人行-手机拨号】(validPass: ${this.validPass})(isEnd: ${this.isEnd})(pauseSms:${row?.pauseSms})(row:${JSON.stringify(row)})`,
//       })
//       .subscribe(() => {});
//     this.getRow(row);
//     if (this.phoneCallBtn) {
//       return;
//     }
//     this.phoneCallBtn = true;
//     this.phoneCallTime = setTimeout(() => {
//       this.phoneCallBtn = false;
//     }, 1000);
//     const token = StorageService.getItem("userToken", StorageService.session) || "";
//     // NOTE: this.caseInfo.caseNumber来自queryCaseDetailInfo接口
//     if (this.caseInfo.caseNumber !== this.getCaseNumber) {
//       this.softphoneService
//         .addLog({
//           content: `[手机拨号uid传错标记]caseInfo => ${JSON.stringify(this.caseInfo)}、父级activeName => ${(this.$parent as any).activeName}、url => ${window.location.href}`
//         })
//         .subscribe(() => { });
//     }
//     axios({
//       url: `${app.url.server}api/PlcCallRecordController/callWorkPhone`,
//       method: "post",
//       data: {
//         uid: this.caseInfo.uid,
//         caseNumber: this.getCaseNumber,
//         contPhone: row ? row.contValue : this.telephone,
//         id: row ? row.id : undefined
//       },
//       headers: {
//         "X-UserToken": token
//       }
//     })
//       .then(res => {
//         this.$message.info("呼叫成功");
//       })
//       .catch(error => {
//         if (error.response) {
//           this.$notify.error({
//             title: "",
//             message: error.response.data.message
//           });
//         } else if (error.request) {
//           console.log(error.request);
//         } else {
//           console.log("Error", error.message);
//         }
//         console.log(error.config);
//       });
//   }


//   private mountedCall() {
//     this.setNoAnswerCallId(this.disposableCall.callId);
//     const num = [2, 4, 6].includes(this.disposableCall.callType) ? this.disposableCall.ani : this.disposableCall.dnis
//    if (this.disposableCall.calloutType === 3) {
//       this.setIsAllowCall(false);
//       this.telephone = num;
//       this.dial(this.disposableCall.line, -1, undefined, this.telephone, true);
//     } else if (this.disposableCall.calloutType === 2) {
//       this.addSummaryFn(num);
//     } else if (this.disposableCall.calloutType === 1) {
//       let row: any = {};
//       let fund: any = 0;
//       this.contactList.map((item, index) => {
//         if (item.id === this.disposableCall.contactId) {
//           row = item;
//           fund = index;
//         }
//       });
//       this.dial(this.disposableCall.line, fund, row, undefined, true);
//     }
//     this.setDisposableCall({});
//   }

//     // 发送闪信
//   private sendFlashLetter(handleCallTimeResult){
//       try { // 发送闪信任何错误，都不允许影响呼叫
//           if(handleCallTimeResult.isNeedSendFlashLetter === 'YES'){
//               const { flashLetterTemplateNo, callId, contId } =  handleCallTimeResult;
//               this.collectionWorkbenchService.sendFlashLetter({callId, contId, flashLetterTemplateNo}).subscribe(()=>{
//                 console.log('闪信发送成功');
//               },
//               err => console.log(err))
//           }
//         }  catch (error) {
//               console.log(error);
//         }
//   }

//   private heccSingleCall(userData, handleCallTimeResult,index){
//     const newHandleCallTimeResult = CommonService.heccHandleCallTimeResultData(handleCallTimeResult);
//     const {contId, businessCode, virtualCode, circuitPrefix, caseNumber, callId:bizCallId, callingNumber } = newHandleCallTimeResult;
//     const singleCallParams = {
//         contId, businessCode, userData, virtualCode, caseNumber, bizCallId, callingNumber, sessionId:this.sessionId,circuitPrefix
//     }
//     this.heccSoftphoneService.singleCall(singleCallParams).subscribe(res => {
//             this.dialing = false;
//             this.setIsAllowCall(false);
//             if (typeof res === "number") {
//                 this.line = 0;
//                 this.setIsAllowCall(true);
//                 if(index!==-1){
//                   this.contactList[index].isCalling = false;
//                   this.setHangupBtnIndex(0);
//                 }
//                 return
//             }
//             if(index!== -1){  // 手工输入的不需要发送闪信
//                 this.sendFlashLetter(handleCallTimeResult);
//             }
//         });
//   }

//   // 自研 发起外呼
//   private  async heccDial(line: number, index: number, row?: any, num?, inboundFlag?){
//     this.setCircuit(line)
//     this.getRow(row);
//     this.softphoneService
//       .addLog({
//         content: `hecc dial拨号函数执行开始LOG_collectionWorkbench > contactInfo => line is ${line}、index: ${index}、num: ${num}、row: ${JSON.stringify(
//           row
//         )}`
//       })
//       .subscribe(() => { });
//     this.addRecordInfo = row;
//     this.dialing = true;
//     this.line = line;
//     const telephone: any = num ? num : this.telephone;
//     let userData = {};
//     let params = {};
//      if (index === -1) {
//       // 手工拨号
//       this.contValue = telephone;
//       let handleCallTimeResult;
//       params = {
//         caseNumber: this.getCaseNumber,
//         contPhone: telephone,
//         contId: num ? 0 : undefined,
//         inboundCallId: num ? this.noAnswerCallId : undefined,
//         paramCode: `rule0${line}`,
//         circuit: line,
//         telService: this.userData.agentType,
//         callId: num ? this.noAnswerCallId : undefined,
//       };
//       try {
//         handleCallTimeResult = await this.handleCallTime(params, row, telephone, inboundFlag); // obj 请求参数， telephone 手机号码， inboundFlag 是否为进线列表inbound类型;
//       } catch (err) {
//         console.log(err);
//       }
//       if (handleCallTimeResult) {
//         this.customCall = true;
//         this.setHangupBtnIndex(line);
//         userData = { caseNumber: handleCallTimeResult.caseNumber, ...this.addRecordInfo, inboundBusinessCode: this.addRecordInfo.businessCode };
//         this.heccSingleCall(userData, handleCallTimeResult, index);
//       }
//     } else {
//       this.contValue = row.contValue;
//       this.recordInfo = row;
//       let handleCallTimeResult;
//       const tempCallId = inboundFlag ? this.noAnswerCallId : undefined;
//       params = {
//         telService: this.userData.agentType,
//         caseNumber: this.getCaseNumber,
//         contId: row.id,
//         contName: row.contName,
//         socialRelation: row.socialRelation,
//         phoneType: row.phoneType,
//         paramCode: `rule0${line}`,
//         noAnswerCallId: tempCallId,
//         inboundCallId: tempCallId,
//         callId: tempCallId,
//         circuit: line
//       };
//       try {
//         handleCallTimeResult = await this.handleCallTime(params, row, telephone, inboundFlag);
//       } catch (err) {
//         console.log(err);
//       }
//       this.customCall = false;
//       this.contactList[index].isCalling = this.dialing; // 如果handleCallTime报错，dialing会被置为false
//       if (handleCallTimeResult) {
//          userData = { caseNumber: handleCallTimeResult?.caseNumber, ...this.addRecordInfo, inboundBusinessCode:this.addRecordInfo.businessCode };
//          this.heccSingleCall(userData, handleCallTimeResult, index);
//        }
//     }
//     this.softphoneService
//       .addLog({
//         content: `hecc dial拨号函数执行结束LOG_collectionWorkbench > contactInfo => userData is ${JSON.stringify(
//           userData
//         )}、params: ${JSON.stringify(params)}`
//       })
//       .subscribe(() => { });
//   }

//   // 发起外呼，先调用后端接口获取id作为随路数据传给亿讯
//   private async dial(line: number, index: number, row?: any, num?, inboundFlag?) {
//     if(this.isHeccAgent){
//         this.heccDial(line, index, row, num, inboundFlag);
//     }else{
//         if(line === 3 && this.isDuyanAgent){
//             return;
//         }
//         this.setCircuit(line)
//         this.getRow(row);
//         this.softphoneService
//           .addLog({
//             content: `HTTP gensyswss dial拨号函数执行开始LOG_collectionWorkbench > contactInfo => line is ${line}、index: ${index}、num: ${num}、row: ${JSON.stringify(
//               row
//             )}`
//           })
//           .subscribe(() => { });
//         this.addRecordInfo = row;
//         this.dialing = true;
//         this.line = line;
//         const telephone: any = num ? num : this.telephone;
//         let userData = {};
//         let params = {};
//         if (index === -1) {
//           // 手工拨号
//           this.contValue = telephone;
//           let handleCallTimeResult;
//           params = {
//             caseNumber: this.getCaseNumber,
//             contPhone: telephone,
//             contId: num ? 0 : undefined,
//             inboundCallId: num ? this.noAnswerCallId : undefined,
//             paramCode: `rule0${line}`,
//             circuit: line,
//             telService: this.userData.agentType,
//             callId: num ? this.noAnswerCallId : undefined,
//           };
//           try {
//             handleCallTimeResult = await this.handleCallTime(params, row, telephone, inboundFlag); // obj 请求参数， telephone 手机号码， inboundFlag 是否为进线列表inbound类型;
//           } catch (err) {
//             console.log(err);
//           }
//           if (handleCallTimeResult) {
//             this.customCall = true;
//             this.setHangupBtnIndex(line);
//             userData = { caseNumber: handleCallTimeResult.caseNumber, ...this.addRecordInfo, inboundBusinessCode: this.addRecordInfo.businessCode };
//             if (this.userData.agentType === AGENT_TYPE.DUYAN) {
//               const flowUserData = pick(userData, ['caseNumber', 'virtualCode', 'callId', 'contId']);
//               this.softphoneService.addLog({
//                 content: `duyan事件5手工拨号开始 > contactInfo => virtualCode is ${this.addRecordInfo.virtualCode}、flowUserData: ${JSON.stringify(flowUserData)}、params is ${JSON.stringify(params)}`
//               }).subscribe(() => { });
//               DYSDK.call(this.addRecordInfo.virtualCode, (res) => {
//                 console.log('事件5 call res:', res)
//                 this.dialing = false;
//                 if(res.status === -1) {
//                   this.line = 0;
//                   this.customCall = false;
//                   this.setIsAllowCall(true);
//                   this.setHangupBtnIndex(0);
//                   if (res.message) this.$message.error(res.message);
//                 }
//               }, JSON.stringify(flowUserData));
//             } else {
//               const extensions = !!this.addRecordInfo.callingNumber
//                     ? { CPNDigits: this.addRecordInfo.callingNumber }
//                     : undefined;
//               let tel = !num
//                       ? app.softphone.perfix + telephone
//                       : this.addRecordInfo.virtualCode
//               if(line === 3 && !inboundFlag){ // 云手机的手机前缀，从策略里去取。
//                 const virtualCode = this.addRecordInfo.virtualCode
//                 let prefix = app.softphone.perfix;
//                 if(virtualCode && virtualCode.indexOf('-') > -1){
//                     prefix = virtualCode &&  virtualCode.split('-')[0];
//                 }
//                 tel = prefix + telephone;
//               }
//               this.softphoneService.call({
//                     userData,
//                     tel,
//                     extensions,
//                   },
//                   this.sessionId
//                 )
//                 .subscribe(res => {
//                   this.dialing = false;
//                   if (res.result !== 0) {
//                     this.line = 0;
//                     this.setIsAllowCall(true);
//                     this.setHangupBtnIndex(0);
//                     if (res.description) this.$message.error(res.description);
//                   }
//                 });
//             }
//           }
//         } else {
//           this.contValue = row.contValue;
//           this.recordInfo = row;
//           let handleCallTimeResult;
//           const tempCallId = inboundFlag ? this.noAnswerCallId : undefined;
//           params = {
//             telService: this.userData.agentType,
//             caseNumber: this.getCaseNumber,
//             contId: row.id,
//             contName: row.contName,
//             socialRelation: row.socialRelation,
//             phoneType: row.phoneType,
//             paramCode: `rule0${line}`,
//             noAnswerCallId: tempCallId,
//             inboundCallId: tempCallId,
//             callId: tempCallId,
//             circuit: line
//           };
//           try {
//             handleCallTimeResult = await this.handleCallTime(params, row, telephone, inboundFlag);
//           } catch (err) {
//             console.log(err);
//           }
//           this.customCall = false;
//           this.contactList[index].isCalling = this.dialing; // 如果handleCallTime报错，dialing会被置为false
//           userData = { caseNumber: handleCallTimeResult?.caseNumber, ...this.addRecordInfo, inboundBusinessCode:this.addRecordInfo.businessCode };
//           if (handleCallTimeResult) {
//             if (this.userData.agentType === AGENT_TYPE.DUYAN) {
//               const flowUserData = pick(userData, ['caseNumber', 'virtualCode', 'callId', 'contId']);
//               this.softphoneService.addLog({
//                 content: `duyan事件5拨号开始 > contactInfo => virtualCode is ${this.addRecordInfo.virtualCode}、flowUserData: ${JSON.stringify(flowUserData)}、params is ${JSON.stringify(params)}`
//               }).subscribe(() => { });
//               DYSDK.call(this.addRecordInfo.virtualCode, (res) => {
//                 console.log('事件5 call res:', res)
//                 this.dialing = false;
//                 this.setIsAllowCall(false);
//                 if(res.status === -1) {
//                   this.line = 0;
//                   this.contactList[index].isCalling = false;
//                   this.setIsAllowCall(true);
//                   if (res.message) this.$message.error(res.message);
//                 }
//               }, JSON.stringify(flowUserData));
//             } else {
//               const extensions = !!this.addRecordInfo.callingNumber ? { CPNDigits: this.addRecordInfo.callingNumber } : undefined;
//               this.softphoneService
//                 .callEncodedial(
//                   {
//                     userData,
//                     tel: this.addRecordInfo.virtualCode,
//                     isEncodeCustomer: 1,
//                     extensions,
//                   },
//                   this.sessionId
//                 )
//                 .subscribe(
//                   res => {
//                     this.dialing = false;
//                     this.setIsAllowCall(false);
//                     if (res && typeof res === "object") {
//                       if (res.result !== 0) {
//                         this.line = 0;
//                         this.contactList[index].isCalling = false;
//                         this.setIsAllowCall(true);
//                         if (res.description) this.$message.error(res.description);
//                       }else{
//                         this.sendFlashLetter(handleCallTimeResult);
//                       }
//                     }
//                   },
//                   err => console.log(err)
//                 );
//             }
//           }
//         }
//         this.softphoneService
//           .addLog({
//             content: `HTTP gensyswss dial拨号函数执行结束LOG_collectionWorkbench > contactInfo => userData is ${JSON.stringify(
//               userData
//             )}、params: ${JSON.stringify(params)}`
//           })
//           .subscribe(() => { });
//     }
//   }

//   private hangup(index: number) {
//     if(this.isHeccAgent){
//       this.heccSoftphoneService.hangupCall(
//         {
//           connId: this.connId,
//           sessionId: this.sessionId,
//         },
//       ).subscribe(res => {
//         if (res.result === 0) { // TODO:
//           this.setIsAllowCall(true);
//           this.line = 0;
//           this.setHangupBtnIndex(0);
//           if (index > -1)
//             this.contactList[index].isCalling = false;
//         }
//       })
//     }else{
//       this.softphoneService
//       .callHangup(
//         {
//           connId: this.connId
//         },
//         this.sessionId
//       )
//       .subscribe(res => {
//          this.setIsAllowCall(true);
//         if (res.result === 0) {
//           this.line = 0;
//           this.setHangupBtnIndex(0);
//           if (index > -1) this.contactList[index].isCalling = false;
//         }
//       });
//     }
//   }

//   private closeNumber(row) {
//     const index: number = this.viewPhoneList.findIndex(i => i === row.id);
//     if (index !== -1) {
//       this.viewPhoneList.splice(index, 1);
//     }
//   }

//   private summarySuccess() {
//     this.refresh();
//     this.$emit("addSuccessSummary");
//   }

//    private getQueryPlainTextUrl(permission) {
//     if (permission === PEMISSION_TYPE.TEL_PERSONAL) {
//       //从电催个人案件池页面进入
//       return "tel/personal/";
//     } else if (permission === PEMISSION_TYPE.TEL_TEAM) {
//       //从电催团队案件池页面进入
//       return "tel/team/";
//     } else if (permission === PEMISSION_TYPE.TEL_ALL) {
//       //从电催全部案件池页面进入
//       return "tel/all/";
//     } else if (permission === PEMISSION_TYPE.OUTER_PERSONAL) {
//       //从委外个人案件池页面进入
//       return "outer/personal/";
//     } else if (permission === PEMISSION_TYPE.OUTER_TEAM) {
//       //从委外团队案件池页面进入
//       return "outer/team/";
//     } else if (permission === PEMISSION_TYPE.COMPREHENSIVE_QUERY) {
//       //从综合查询进入
//       return "synthesize/";
//     } else if (permission === PEMISSION_TYPE.INBOUND_LIST) {
//       //从进线列表进入
//       return "inbound/";
//     }  else {
//       return "";
//     }
//   }

//   // 查看明文
//   private phoneview(row, index) {
//     const controlResource = Array.isArray(this.controlResource)
//       ? this.controlResource
//       : [];
//     const permission:any = this.$route.query.permission;
//     const authidBycaseEventType = {
//       [PEMISSION_TYPE.COMPREHENSIVE_QUERY]: 202009,
//       [PEMISSION_TYPE.OUTER_TEAM]: 202008,
//       [PEMISSION_TYPE.TEL_ALL]: 202007,
//       [PEMISSION_TYPE.TEL_TEAM]: 202006
//     };
//     const append = this.getQueryPlainTextUrl(permission);
//      if(!append){
//       this.$message.info("您暂无权限！");
//       return ;
//     }
//     if (controlResource.some(button => button.id === authidBycaseEventType[permission])) {
//       this.caseInfoSpaceService
//       .queryPlainText(
//         {
//           id: row?.id,
//         },
//         `${append}contactRedStopPhone/get`
//       )
//       .subscribe((res) => {
//         if (typeof res === "number") return;
//         let strRes = "";
//         if (typeof res === 'object' && res !== null && 'phone' in res) {
//           strRes = String((res as { phone: string | number }).phone)
//         }
//           if (strRes.length < 11) return; //异常状态422，响应电话号码不足11位
//           this.contactList[index].virlValue = strRes;
//           this.viewPhoneList.push(row.id);
//           this.departmentService
//             .saveOperationLog({
//               caseNumber: this.getCaseNumber,
//               eventType: "电话明文查询",
//               eventDetail: row.contValue
//             })
//             .subscribe();

//       });
//     } else {
//       this.caseInfoSpaceService
//       .queryPlainText(
//         {
//           id: row?.id,
//         },
//         `${append}contactPhone/get`
//       )
//       .subscribe((res:any) => {
//         if (typeof res === "number") return;
//         let strRes = "";
//         if (typeof res === 'object' && res !== null && 'phone' in res) {
//           strRes = String((res as { phone: string | number }).phone)
//         }
//         if (strRes.length < 11) return; //异常状态422，响应电话号码不足11位
//         this.contactList[index].virlValue = strRes;
//         this.viewPhoneList.push(row.id);

//         this.departmentService
//           .saveOperationLog({
//             caseNumber: this.getCaseNumber,
//             eventType: "电话明文查询",
//             eventDetail: row.contValue
//           })
//           .subscribe();
//       });
//     }
//   }

//   private getRow(row) {
//     this.dialMethod = true;
//     this.rowData = row;
//   }

//   /**
//    * 推荐-自动拨号
//    */
//   private autoDial() {
//     const caseNumber = this.$route.params.id;
//     if (this.autoCaseNumber === caseNumber) return;
//     this.contactList.forEach((el, index) => {
//       if (el.pausePhone !== 'YES' && el.contactRelation === '本人(注册号码)' && this.firstDial) {
//         this.dial(1, index, el);
//         this.firstDial = false;
//         this.setAutoCaseNumber(caseNumber);
//         return;
//       }
//     });
//   }

//   private onStopBeforeClose(done) {
//     done();
//     window.$logReport('关闭icon', { xAreaId: this.stopTraceValues.areaId, xBtnId: this.stopTraceValues.close, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onAddTelBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 378, xBtnId: 381, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onAddedSummaryBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 383, xBtnId: 385, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onSummaryBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 401, xBtnId: 404, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onSmsBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 406, xBtnId: 409, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onPhoneSmsBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 411, xBtnId: 414, xAreaAttachValue: this.getCaseNumber });
//   }
//    private onCloudSmsBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 506, xBtnId: 506, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onTelFlowBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 416, xBtnId: 420, xAreaAttachValue: this.curTelCodeObj?.id });
//   }

//    private onStopContactBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 588, xBtnId: 592, xAreaAttachValue: this.getCaseNumber});
//   }
// }

// </script>

// <style lang="less" scoped>
// .stop-all-btn{
//   background:#ec5757 !important;
//   border-color: #ec5757 !important;
// }

// .content {
//   margin: 0 10px;
// }

// .title {
//   background: #02a7f0;
//   color: #fff;
//   padding: 5px;
//   margin: 5px 0;
// }

// .operat-space {
//   height: 32px;
//   // border:1px solid red;
//   margin: 10px 0;
//   position: relative;

//   .right {
//     float: right;
//   }
// }

// .el-table {
//   ::v-deep .current-row {
//     background: #81d3f8 !important;
//   }
// }

// .dial1 {
//   padding: 0px;
//   margin: 0px;
//   width: 20px;
//   height: 20px;
// }

// .hangUp {
//   padding: 0px;
//   margin: 0px;
//   width: 20px;
//   height: 20px;
// }

// .dial2 {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .takePhone {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .sumUp {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .shortNote {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .shortMessage {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .telephoneCode {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .StopPushphone {
//   padding: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .newNumber {
//   padding: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// #oprawidth {
//   display: flex;
//   justify-content: center;
// }

// .elbuttons {
//   cursor: pointer;
//   display: flex;
//   justify-content: center;
//   width: 20px;
//   height: 20px;
//   margin: 0px 8px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
//   img {
//     width: 100%;
//     height: 100%;
//   }
// }

// .elbuttons[disabled] {
//   cursor: not-allowed;
//   > img {
//     pointer-events: none;
//   }
//   > div {
//     pointer-events: none;
//   }
// }

// .elbutt{
//   width: 30px;
//   height: 25px;
//   padding: 2px 0px 0px 0px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
//   img{
//     width: 20px;
//     height: 20px;
//   }
// }

// .easyui {
//   width: 20px;
//   height: 20px;
//   padding: 0px 5px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
// }
// </style>

// <style>
// .contact-info .bg-cell {
//   background: #81d3f8 !important;
//   color: #fff !important;
// }

// .tooltips {
//   display: inline;
// }

// .el-icon-view {
//   color: #409eff;
//   cursor: pointer;
//   font-size: 18px;
// }
// </style>

// <script lang="ts">
// import Vue from "vue";
// import store from "~/store";
// import pick from "lodash.pick";
// import Component from "vue-class-component";
// import { Watch, Emit, Prop, Ref } from "vue-property-decorator";
// import { namespace, State } from "vuex-class";
// import { Dependencies } from "~/core/decorator";
// import { SoftphoneService } from "~/services/common-service/softphone.service";
// import { CaseInfoSpaceService } from "~/services/collection-workbench/case-info-space.service";
// import { CollectionWorkbenchService } from "~/services/collection-workbench/collection-workbench.service";
// import { CaseFollowSpaceController } from '~/services/collection-workbench/case-follow-space.service'
// import { UserSupplement } from "~/services/collection-workbench/user-upliad-service";
// import { CaseOperatorPageService } from "~/services/domain-service/case-operator-page.service";
// import AddSummary from "./dialog/add-summary.vue";
// import AddTel from "./dialog/add-tel.vue";
// import TelFlow from "./dialog/tel-flow.vue";
// import SendSms from "./send-sms.vue";
// import SendPhoneSms from "./send-phone-sms.vue";
// import CloudPhoneSms from "./cloud-phone-sms.vue";
// import app from "~/config/app.config";
// import SmsPhoneCustomerStopManage from "./sms-phone-customer-stop-manage.vue";
// import StopContactManage from "./stop-contact-manage.vue";
// import axios from "axios";
// import { StorageService } from "~/utils/storage.service";
// import { Table } from "element-ui";
// import { DepartmentService } from "~/services/management-service/department.service";
// import  AddedSummary , { RowItem, Pagination } from './dialog/added-summary.vue';
// import { CloudWechatService } from '~/services/common-service/cloud-wechat.service';
// import  UserInformModal from './dialog/user-inform-modal.vue';
// import { AGENT_TYPE , PEMISSION_TYPE} from "~/config/enum.config";
// import { getAuthBtn , getPermissions } from "~/utils/contact-info-utils";
// import { HeccSoftphoneService } from '~/services/common-service/hecc-softphone.service';
// import { CommonService } from "~/utils/common.service";

// const SoftphoneModule = namespace("softphone");
// const CollectionWorkbenchStore = namespace("collection-workbench");
// const SoftphoneMutations = namespace("softphone");
// const CaseBackStore = namespace("case-back");
// const WorkCall = namespace("workCall");

// @Component({
//   components: {
//     UserInformModal,
//     AddedSummary,
//     AddSummary,
//     AddTel,
//     TelFlow,
//     SendSms,
//     SendPhoneSms,
//     CloudPhoneSms,
//     SmsPhoneCustomerStopManage,
//     StopContactManage
//   }
// })
// export default class ContactInfo extends Vue {
//   public $refs: { table: Table };
//   @State private controlResource: any[];
//   @State(state => state.softphone) private softphone;
//   @State private aochuangLogin;
//   private userInfoModalData = [];
//   private contactList: any = [];
//   private contactIds: any = [];
//   private telephone: any = "";
//   private line = 0;
//   private validPass = false;
//   private customCall = false;
//   private multipleSelection: any = [];
//   private addRecordInfo: any = {};
//   private dialog = {
//     addedSummaryVisible: false,
//     summaryFlag: false,
//     addTelFlag: false,
//     telFlow: false,
//     sms: false,
//     phoneSms: false,
//     stop: false,
//     phoneStopConfirm: false,
//     title: "",
//     cloudPhoneVisible:false,
//     stopContact:false,
//   };
//   private viewPhoneList: any = [];
//   private stopAuth: any = {
//     0: 20200120,
//     1: 20300420,
//     2: 2515600121,
//     3: 2515500320,
//     4: 1210100120,
//     5: 1210400120,
//     9: 20200120
//   };
//   private type = "";
//   private contValue = "";
//   private operationWidth = 0
//   private recordInfo: any = {};
//   private defaultCallType: string = "";
//   private curTelCodeObj: any = {};
//   private smsData: any = {};
//   private phoneSmsData: any = {};
//   private cloudPhoneSmsData:any= {};
//   private adaptWidth: any[] = [];
//   private dialing = false;
//   private disabledHangup: boolean = false;
//   private phoneCallBtn: boolean = false;
//   private phoneCallTime: any = undefined;
//   private auth: Record<string, any> = getAuthBtn(this.$route.query.from);
//   private permission:any = getPermissions(this.$route.query.permission)
//   private dialMethod: boolean = false
//   private rowData: any = {}
//   private featureValues: Array<Array<Record<string, any>>> = []
//   private addedSummaryPages: Pagination = {
//     current: 1,
//     pageSize: 5,
//     total: 0,
//   };
//   private addedSummaryTableList = [];
//   private firstDial: boolean = true;
//   private stopTraceValues: any = {}
//   @Ref("userInformModal") private userInformModal!: any;

//   @Prop({ default: '' }) private caseNumber;
//   @Prop({
//     type: Object, default() {
//       return { caseNumber: null, uid: null }
//     }
//   })
//   private readInfo;
//   @Prop() private passData
//   @State private telCodeList;
//   @State private userData;
//   @WorkCall.State private isEnd;
//   @SoftphoneModule.State private sessionId;
//   @SoftphoneModule.State private isAllowCall;
//   @SoftphoneModule.State private hangupBtnIndex;
//   @SoftphoneModule.State private connId;
//   @SoftphoneModule.State private readonly;
//   @SoftphoneModule.State private agentIsCalling;
//   @SoftphoneModule.State private isEstablished;
//   @SoftphoneModule.State private incomingInfo;
//   @SoftphoneModule.State private disposableCall;
//   @SoftphoneModule.State private noAnswerCallId;
//   @SoftphoneModule.State private autoCaseNumber;
//   @SoftphoneModule.Mutation private setIsAllowCall;
//   @SoftphoneModule.Mutation private setHangupBtnIndex;
//   @SoftphoneModule.Mutation private setRecordInfo;
//   @SoftphoneModule.Mutation private setScreenCallId;
//   @SoftphoneModule.Mutation private setIsEstablished;
//   @SoftphoneModule.Mutation private setDisposableCall;
//   @SoftphoneModule.Mutation private setNoAnswerCallId;
//   @SoftphoneModule.Mutation private setCircuit;
//   @SoftphoneModule.Mutation private setAutoCaseNumber;
//   @SoftphoneModule.Getter private contId!: number;
//   @SoftphoneMutations.State private message: any;
//   @CollectionWorkbenchStore.State private caseInfo;
//   @CollectionWorkbenchStore.State private caseEventType;
//   @SoftphoneMutations.Mutation private setCallOuterFlag;
//   @CaseBackStore.Action private showCase
//   @CaseBackStore.Action private setWorkState;
//   @State(state => state.softphone)
//   private isPrepare;
//   @SoftphoneMutations.State private isCallReady;
//   @SoftphoneMutations.State private workRouter;
//   @SoftphoneMutations.State private inboundWorkRouter;
//   @CollectionWorkbenchStore.State private nextCaseInfo;

//   @Dependencies(UserSupplement) private userSupplement: UserSupplement;
//   @Dependencies(CaseFollowSpaceController) private CaseFollowSpaceController: CaseFollowSpaceController;
//   @Dependencies(DepartmentService) private departmentService: DepartmentService;
//   @Dependencies(SoftphoneService) private softphoneService: SoftphoneService;
//   @Dependencies(CloudWechatService) private cloudWechatService: CloudWechatService;
//   @Dependencies(CaseInfoSpaceService)
//   private caseInfoSpaceService: CaseInfoSpaceService;
//   @Dependencies(CollectionWorkbenchService)
//   private collectionWorkbenchService: CollectionWorkbenchService;
//   @Dependencies(CaseOperatorPageService)
//   private caseOperatorPageService: CaseOperatorPageService;
//   @Dependencies(HeccSoftphoneService)
//   private heccSoftphoneService: HeccSoftphoneService;

//   @Watch("agentIsCalling") private changeCalling(val) {
//     if (this.isDuyanAgent) {
//       // NOTE: 度言时需要监听挂断状态来恢复拨号按钮高亮
//       this.customCall = false;
//     }
//     if (!val) {
//       this.line = 0;
//       this.customCall = false;
//       this.setHangupBtnIndex(0);
//       this.contactList.map(item => (item.isCalling = false));
//     } else {
//       this.disabledHangup = true;
//       setTimeout(() => {
//         this.disabledHangup = false;
//       }, 3000);
//     }
//   }

//   @Watch("$route.query") private change(newVal, oldVal) {
//     if(oldVal.caseNumber === newVal.caseNumber) {
//       this.$router.go(0);
//     }
//   }

//   @Watch("isEstablished") private changeEstablished(val) {
//     if (val) {
//       if (this.$route.query.callType === "1") {
//         this.contValue = this.incomingInfo.ani; // 呼入虚拟号
//         this.addRecordInfo = this.incomingInfo; // 呼入
//       }
//       this.dialog.summaryFlag = true;
//       this.setIsEstablished(false);
//       this.contValue = "";
//       this.recordInfo = {};
//     }
//   }

//   @Emit("addRecordInfo") private addRecordInfoEmit() {
//     return this.addRecordInfo;
//   }
//   @Emit("visibleCustomerStop")
//   private visibleCustomerStop() {}

//   @Watch('message', { deep: true }) private updateMessage(newMessage) {
//     if (newMessage.eventType === 'EVENT_DIALING' && this.$route.query.callType !== '10') {
//       const readonly = this.readonly
//       const estable = this.isEstablished
//       const workRouter = this.workRouter
//       const inbound = this.inboundWorkRouter
//       const info = this.nextCaseInfo
//       const caseType = this.caseEventType
//       this.setWorkState({ info, readonly, estable, workRouter, inbound, caseType })
//       const query = this.$route.query;
//       query.caseNumber = this.$route.params.id;
//       const name = this.caseInfo.customerName
//       const row = this.rowData
//       const path = this.$route.fullPath
//       const tel = this.telephone
//       this.showCase({ row: (row ? row : tel), name, query, path })
//       this.dialMethod = false
//     }
//     // 一键多呼
//     if (this.message.ani === 'SSG_GTRUNK') {
//       if (
//         ['CallStateChangeMessage','VoiceCallStateChangeMessage'].includes(newMessage.messageType) &&
//          ['EVENT_ESTABLISHED','EVENT_INCALL'].includes(newMessage.eventType)
//       ) {
//         const row = this.contactList.find(x => x.id === this.contId);
//         if (!row) return;
//         this.$nextTick(() => {
//           (this.$refs.table as any)?.setCurrentRow(row);
//           this.$refs.table?.toggleRowSelection(row);
//         });
//       }
//     }
//   }

//   private selfAdaption() {
//     const {
//       as,  n, o,  ph, p,  q, mobileSms,   r,  cloudSms,
//        cloudPhone,
//     } = this.auth
//     this.adaptWidth = [
//       as, n, o, ph, p,  q, mobileSms, r,
//       cloudSms, cloudPhone,
//     ].filter((item) => this.$store.state.controlResource.some(sub => sub.id === item))
//     this.operationWidth = this.adaptWidth.length
//     this.operationWidth = this.operationWidth > 3 ? this.operationWidth * 45:140
//   }

//   private mounted() {
//     this.selfAdaption()
//     const msgName = this.$route.query.msgName;
//     if (msgName === "SELF_CALL_IN" || msgName === "THIRD_CALL_IN") {
//       this.dialog.summaryFlag = true;
//       this.defaultCallType = "4";
//       StorageService.setItem("isHangup", '', StorageService.session); // FIX: BUG-2798
//     }
//     (this.$refs["contact-info"] as any).oncopy = () => {
//       if (this.userData.isOpenPaste) {
//         return true;
//       } else {
//         this.$message.info("禁止复制！");
//         return false;
//       }
//     };
//   }

//   private showWechatGreeting(row){
//     return row.wechatStatus && ['NOT_FRIEND','DEL_FRIEND'].includes(row.wechatStatus);
//   }

//   private showWechatChat(row) {
//      return row.wechatStatus && ['FRIEND', 'DEL_FRIEND'].includes(row.wechatStatus);
//   }

//   private get isDuyanAgent() {
//     return this.userData.agentType === AGENT_TYPE.DUYAN
//   }

//   private get isHeccAgent() { // 判断是否是自研呼叫中心
//     return this.userData.agentType === AGENT_TYPE.HECC
//   }

//   private phoneStopConfirmCommit() {
//     this.dialog.phoneStopConfirm = false;
//     this.visibleCustomerStop();
//   }

//   private dialBtnShow(row, num) {
//     const isCallType9 = this.$route.query.callType === '9';
//     const isCalling = row.isCalling;
//     const notLine = this.line !== num;
//     const isAgentCalling = this.agentIsCalling;
//     if (isCallType9) return false;
//     if (this.isDuyanAgent) return true;
//     if (!isAgentCalling) return true;
//     if (isCalling) return notLine;
//     return true;
//   }

//   private dialBtnDisabled(row) {
//     const isPausePhone = row.pausePhone === 'YES';
//     if (!this.isAllowCall || this.dialing || isPausePhone || !this.isEnd) return true;
//     if (this.isDuyanAgent) return !this.isCallReady;
//     return false;
//   }

//   private hangupBtnShow(row) {
//     if (this.isDuyanAgent) return false;
//     if (!row.isCalling) return false;
//     if (!this.agentIsCalling) return false;
//     if (this.$route.query.from === '12') return false;
//     return true;
//   }

//   private get getTelCodeName() {
//     return code => {
//       if (!Array.isArray(this.telCodeList)) return "";
//       const idx = this.telCodeList.findIndex(
//         item => item.telephoneCode === code
//       );
//       return idx > -1 ? this.telCodeList[idx].phoneCodeParaphrase : "";
//     };
//   }
//   private get getCaseNumber() {
//     return this.$route.params.id || this.caseNumber || this.readInfo.caseNumber;
//   }

//   private stopSms() {
//     this.type = "STOP_SMS";
//     if (!this.rexSelection(this.type)) return;
//     this.dialog.title = "短信停催";
//     this.dialog.stop = true;
//     this.stopTraceValues = {
//       areaId: 368,
//       submit: 369,
//       cancel: 370,
//       close: 371,
//     }
//   }

//   private stopPhone() {
//     this.type = "STOP_PHONE";
//     if (!this.rexSelection(this.type)) return;
//     // 针对停催电话场景：校验是否可停催 canStopPersonalContact 1-是，0-否
//     // 接口通过，弹窗电话停催弹窗；不通过，弹出案件停催弹窗
//     const stopContIds = this.multipleSelection ? this.multipleSelection.map(v => v.id) : null
//     this.caseOperatorPageService.stopPhoneCheck({ allContIds: this.contactIds, stopContIds, stopType: 'PHONE'})
//       .subscribe((res) => {
//         if (res.canStopPersonalContact ===0) {
//           this.dialog.phoneStopConfirm = true;
//         } else {
//           this.dialog.title = "电话停催";
//           this.dialog.stop = true;
//           this.stopTraceValues = {
//             areaId: 373,
//             submit: 374,
//             cancel: 375,
//             close: 376,
//           }
//         }
//       })
//   }

//   private stopContact(){
//     this.dialog.stopContact = true;   // 停催联系人
//   }

//   private created() {
//     const type = this.$route.query.type;
//     const controlResource = Array.isArray(this.controlResource)
//       ? this.controlResource
//       : [];
//     if (type === "OUTER") {
//         if (controlResource.some(button => button.id === 16002001)) {
//           this.refresh();
//         }
//     } else if (type === "tel") {
//         if (controlResource.some(button => button.id === 15002001)) {
//           this.refresh();
//         }
//     }else {
//        this.refresh();
//     }
//   }


//   private handleUsersInfoSubmit(paramCode) {
//     const contId = this.multipleSelection.reduce((pre, cur) => {
//       const tmpArr = pre;
//       tmpArr.push(cur.id);
//       return tmpArr;
//     }, []);
//     this.userSupplement
//       .userSupplementSend({
//         paramCode,
//         contId,
//         caseNumber: this.getCaseNumber,
//         uid: this.$route.query.uid || this.caseInfo.uid,
//       })
//       .subscribe((res) => {
//         if (res.code === 200) {
//           this.$message.success(res.data);
//         } else if (res.code === 201) {
//           this.$message.warning(res.data);
//         }
//         if (res !== 400 && res !== 422 && res !== 500) {
//           this.userInformModal.userInformVisible = false;
//         }
//       });
//   }

//   private handleClickUserInfo() {
//     if (this.multipleSelection.length === 0)
//       return this.$message.warning("请选择联系人信息");
//     this.userSupplement
//       .queryListByParentParamCode({ parentParamCode: "YHTZCLPZ" })
//       .subscribe((res) => {
//         if (Array.isArray(res.data)) {
//           this.userInfoModalData = res.data;
//           this.userInformModal.userInformVisible = true;
//         }
//       });
//   }

//   private getAddedSummaryList() {
//     this.CaseFollowSpaceController.queryFellowUpRecordRepairList({
//       caseNumber: this.getCaseNumber,
//     }, this.addedSummaryPages).subscribe((res) => {
//       const { content, totalElements, pageable: { pageSize } } = res;
//       if(!content.length) return this.dialog.addedSummaryVisible = false;
//       this.addedSummaryPages.pageSize = pageSize;
//       this.addedSummaryPages.total = totalElements;
//       this.addedSummaryTableList = content;
//     });
//   }

//   private handleSizeChange(pageSize: string | number) {
//     this.addedSummaryPages.current = 1;
//     this.addedSummaryPages.pageSize = pageSize;
//     this.getAddedSummaryList()
//   }

//   private handleCurrentChange(current: string | number) {
//     this.addedSummaryPages.current = current;
//     this.getAddedSummaryList()
//   }

//   private handleClickAddedSummary() {
//     this.CaseFollowSpaceController.queryFellowUpRecordRepairList({
//       caseNumber: this.getCaseNumber,
//     }, this.addedSummaryPages).subscribe((res)=>{
//       const { content, totalElements, pageable: { pageSize } } = res;

//       if(!content.length) return this.$message.error("没有可补充的数据");
//       this.dialog.addedSummaryVisible = true;
//       this.addedSummaryPages.pageSize = pageSize;
//       this.addedSummaryPages.total = totalElements;
//       this.addedSummaryTableList = content;
//     })
//   }

//   private handleClickTelSummary(contValue: string, row: RowItem) {
//     this.contValue = contValue;
//     this.recordInfo = {...row};
//     this.addRecordInfo = {...row};
//     this.dialog.summaryFlag = true;
//     StorageService.setItem("isHangup", '', StorageService.session);
//   }

//   private handleClickAudioText(row) {
//     this.$emit("handleClickAudioText", row);
//   }

//   private refreshData(res){
//      if (Array.isArray(res)) {
//             this.featureValues = res?.map((item) => item.featureValues || []);
//             this.contactList = res;
//             this.contactIds = res.map(item => item.id);
//             this.$emit("phoneWorkOptions", res);
//             this.viewPhoneList = [];
//             if (this.disposableCall.calloutType) {
//               const canMountedCall = (this.isPrepare.isLogin && this.isPrepare.isReady) || (this.isDuyanAgent && this.isCallReady)
//               if (canMountedCall) {
//                 this.mountedCall();
//               } else {
//                 this.setDisposableCall({});
//                 this.$message.info("请先签入和就绪！");
//                 this.$router.go(-1);
//               }
//             }
//             if (this.$route.query.callType === '10') {
//               this.autoDial();
//             }
//             this.$nextTick(() => {
//               this.$refs?.table?.doLayout();
//             });
//             const row = res.find(x => x.id === (this.contId || this.disposableCall.contactId));
//             if (!row) return;
//             this.$nextTick(() => {
//               (this.$refs.table as any)?.setCurrentRow(row);
//               this.$refs.table?.toggleRowSelection(row);
//             });
//           }
//   }

//   private refresh() {
//     const from:any = this.$route.query.from;
//     const params = {
//       caseNumber: this.getCaseNumber,
//     }
//     if(["0", "1", "2", "3", "12", "9","99999"].includes(from?.toString())){
//         this.caseInfoSpaceService.personalContactsByNumberStrategy(params).subscribe(res => {
//           this.refreshData(res);
//         });
//     }else{
//         this.caseInfoSpaceService.personalContacts(params).subscribe(res => {
//              this.refreshData(res);
//          });
//     }
//   }


//  private cellBgFn({ row }) {
//   return row.id === +this.incomingInfo.contId ? 'bg-cell' : '';
//  }

//   private addSummaryFn(contValue, row?) {
//     this.contValue = contValue;
//     this.dialog.summaryFlag = true;
//     this.recordInfo = row;
//     this.addRecordInfo = row;
//     StorageService.setItem("isHangup", '', StorageService.session);
//   }

//   private closeDialog(name) {
//     const dom: any = this.$refs[name];
//     if (dom && typeof dom.reset === "function") {
//       dom.reset();
//     }
//     if (name === "add-summary") {
//       this.closeAddSummary();
//     }
//   }
//   private closeAddSummary() {
//     this.dialog.summaryFlag = false;
//     this.defaultCallType = "";
//     // NOTE: x号关闭下催弹窗清理一键外呼随路数据缓存
//     this.$store.commit("softphone/setOutboundData", {}, { root: true });
//   }

//   private handleSelectionChange(val) {
//     this.multipleSelection = val;
//   }

//   private rexSelection(type) {
//     if (this.multipleSelection.length === 0) {
//       this.$message.warning("请选择停催联系人");
//       return false;
//     } else {
//       switch (type) {
//         case "STOP_SMS": {
//           if (
//             this.multipleSelection.some(v => v.pauseSms === "YES")
//           ) {
//             let info: string = ''
//             this.multipleSelection.forEach((element, i) => {
//               if(element.pauseSms === "YES") {
//                 this.contactList.forEach((item, index) => {
//                   if (item.id === element.id) {
//                     info += `${index+1}行号码，`
//                   }
//                 });

//               }
//             });
//             this.$message.warning(`联系人信息第${info}已短信停催，请重新选择！`);
//             return false;
//           } else {
//             return true;
//           }
//         }

//         case "STOP_PHONE":
//           if (
//             this.multipleSelection.some(v => v.pausePhone === "YES")
//           ) {
//             let info: string = ''
//             this.multipleSelection.forEach((element, i) => {
//               if(element.pausePhone === "YES") {
//                 this.contactList.forEach((item, index) => {
//                   if (item.id === element.id) {
//                     info += `${index+1}行号码，`
//                   }
//                 });
//               }
//             });
//             this.$message.warning(`联系人信息第${info}已电话停催，请重新选择！`);
//             return false;
//           } else {
//             return true;
//           }
//       }
//     }
//   }

//   // 手机号校验新正则：1开头的任意11位数字即可
//   private checkTel(value) {
//     const isPhone: any = /^1\d{10}$/;
//     if (isPhone.test(value)) {
//       return true;
//     } else {
//       return false;
//     }
//   }
//   private validTelephone() {
//     if (!this.checkTel(this.telephone)) {
//       this.validPass = false;
//       return false;
//     } else {
//       this.validPass = true;
//       return true;
//     }
//   }

//   private handleCallTime(params, row, telephone, inboundFlag) {
//     // inboundFlag true是呼入时
//     return new Promise(resovle => {
//       const requested: any = inboundFlag
//         ? "getVirtualCodeForNoAnswerForCallIn"
//         : "callTimes";
//       this.collectionWorkbenchService[requested](params).subscribe(
//         res => {
//           this.softphoneService
//             .addLog({
//               content: `HTTP gensyswss ${requested}请求发出前LOG_collectionWorkbench > contactInfo => params is ${JSON.stringify(
//                 params
//               )}、row: ${JSON.stringify(row)}`
//             })
//             .subscribe(() => { });
//           if (res === 422 || res === 403 || res === 500) {
//             this.dialing = false;
//             this.setIsAllowCall(true);
//             resovle(false);
//           } else {
//             if (res.msg !== undefined) {
//               this.$message.warning(res.msg);
//             }
//             const recordInfo = {
//               ...res,
//               ...row,
//               contPhone: telephone ? telephone : this.telephone,
//               noAnswerCallId: inboundFlag ? this.noAnswerCallId : undefined
//             };
//             inboundFlag
//               ? this.setCallOuterFlag(2)
//               : this.setCallOuterFlag(false);
//             this.setRecordInfo(recordInfo);
//              this.setScreenCallId(recordInfo ? recordInfo.callId : '');
//             this.addRecordInfo = res;
//             this.addRecordInfoEmit();
//             this.softphoneService
//               .addLog({
//                 content: `HTTP gensyswss ${requested}请求结束后响应LOG_collectionWorkbench > contactInfo => res is ${JSON.stringify(
//                   res
//                 )}、recordInfo: ${JSON.stringify(recordInfo)}`
//               })
//               .subscribe(() => { });
//             resovle(res);
//           }
//         },
//         err => console.log(err)
//       );
//     });
//   }
//   private sms(row) {
//     this.softphoneService
//       .addLog({
//         content: `【工作台-联系人行-操作-短信按钮】(pauseSms:${row.pauseSms})(row:${JSON.stringify(row)})`,
//       })
//       .subscribe(() => {});
//     this.smsData = row;
//     this.dialog.sms = true;
//   }
//   private phoneSms(row) {
//     this.softphoneService
//       .addLog({
//         content: `【工作台-联系人行-操作-手机短信按钮】(pauseSms:${row.pauseSms})(row:${JSON.stringify(row)})`,
//       })
//       .subscribe(() => {});
//     this.phoneSmsData = row;
//     this.dialog.phoneSms = true;
//   }


//   private addCommonLog(content){ // 添加日志
//       this.softphoneService.addLog({  content  }).subscribe(() => {});
//   }

//   // 云微信打招呼
//   private wechatGreeting(row){
//       this.addCommonLog(`【工作台-联系人行-操作-云微信打招呼】(row:${JSON.stringify(row)})`)
//       // 调用接口
//       this.cloudWechatService.getAddFriendInfo({caseNumber:this.getCaseNumber,contId:row.id}).subscribe((res) => {
//          if (res !== 422 && res !== 500) {
//             const {phoneSha256,realName,socialRelations,uid,virtualPhoneNumber,caseNumber} =res;
//             this.addCommonLog(`getAddFriendInfo data: ${JSON.stringify(res)}`);
//             const reqData = {
//               uid, // uid
//               phone_sha256: phoneSha256,  // 手机号
//               real_name: realName, // 姓名
//               social_relations: socialRelations, // 关系
//               virtual_phone_number: virtualPhoneNumber, // 虚拟号码
//               cust_no: caseNumber, // 案件编号
//             }
//             console.log(`AoChuang.openAddFriend 参数: ${JSON.stringify(reqData)}`);
//             (window as any)?.AoChuang?.openAddFriend?.(reqData).then(()=>{
//                 this.addCommonLog(`调用打招呼弹窗成功 ${JSON.stringify(res)}`)
//             },err=>{
//                 this.addCommonLog(`调用打招呼弹窗失败 ${JSON.stringify(res)}`)
//                 console.log(`调用打招呼弹窗成功 ${JSON.stringify(res)}`);
//             })
//           }
//         },err=>{

//         });
//   }

//   // 云微信聊天
//   private wechatChat(row){
//     // 打开微信聊天界面
//      this.softphoneService
//       .addLog({
//         content: `【工作台-联系人行-操作-云微信聊天】(row:${JSON.stringify(row)})`,
//       })
//       .subscribe(() => {});
//       // 调用接口
//       this.cloudWechatService.getOpenFriendSessionInfo({caseNumber:this.getCaseNumber,contId:row.id}).subscribe((res) => {
//         if (res !== 422 && res !== 500) {
//             const {phoneSha256, uid } =res; // 获取到phoneSha256和uid
//             // 打开微信聊天界面
//             const reqData= {
//               cust_phone_sha256:phoneSha256, // sha256
//               uid // uid
//             }
//              console.log(`AoChuang.getOpenFriendSessionInfo 参数: ${JSON.stringify(reqData)}`);
//             (window as any).AoChuang?.openFriendSession?.(reqData).then(()=>{
//               console.log('AoChuang 打开微信聊天界面成功');
//               // this.addCommonLog('AoChuang 打开微信聊天界面成功')
//             },err=>{
//                 console.log('打开失败');
//                 // this.addCommonLog(`AoChuang 登录失败，err: ${JSON.stringify(err)}`);
//             })
//         }
//       },err=>{
//   //     this.addCommonLog(`云微信聊天接口失败，err: ${JSON.stringify(err)}`);
//       });
//   }

//   /**
//    * 云短信
//    */
//   private cloudSms(row) {
//     this.softphoneService
//       .addLog({
//         content: `【工作台-联系人行-操作-云短信按钮】(pauseSms:${row.pauseSms})(row:${JSON.stringify(row)})`,
//       })
//       .subscribe(() => {});
//     this.cloudPhoneSmsData = row;
//     this.dialog.cloudPhoneVisible = true;
//   }


//   private queryTelCodeFlow(row) {
//     this.curTelCodeObj = row;
//     this.dialog.telFlow = true;
//   }

//   private beforeDestroy() {
//     clearTimeout(this.phoneCallTime);
//   }

//   // 手机拨号
//   private phoneDial(row: any) {
//     this.softphoneService
//       .addLog({
//         content: `【工作台-联系人行-手机拨号】(validPass: ${this.validPass})(isEnd: ${this.isEnd})(pauseSms:${row?.pauseSms})(row:${JSON.stringify(row)})`,
//       })
//       .subscribe(() => {});
//     this.getRow(row);
//     if (this.phoneCallBtn) {
//       return;
//     }
//     this.phoneCallBtn = true;
//     this.phoneCallTime = setTimeout(() => {
//       this.phoneCallBtn = false;
//     }, 1000);
//     const token = StorageService.getItem("userToken", StorageService.session) || "";
//     // NOTE: this.caseInfo.caseNumber来自queryCaseDetailInfo接口
//     if (this.caseInfo.caseNumber !== this.getCaseNumber) {
//       this.softphoneService
//         .addLog({
//           content: `[手机拨号uid传错标记]caseInfo => ${JSON.stringify(this.caseInfo)}、父级activeName => ${(this.$parent as any).activeName}、url => ${window.location.href}`
//         })
//         .subscribe(() => { });
//     }
//     axios({
//       url: `${app.url.server}api/PlcCallRecordController/callWorkPhone`,
//       method: "post",
//       data: {
//         uid: this.caseInfo.uid,
//         caseNumber: this.getCaseNumber,
//         contPhone: row ? row.contValue : this.telephone,
//         id: row ? row.id : undefined
//       },
//       headers: {
//         "X-UserToken": token
//       }
//     })
//       .then(res => {
//         this.$message.info("呼叫成功");
//       })
//       .catch(error => {
//         if (error.response) {
//           this.$notify.error({
//             title: "",
//             message: error.response.data.message
//           });
//         } else if (error.request) {
//           console.log(error.request);
//         } else {
//           console.log("Error", error.message);
//         }
//         console.log(error.config);
//       });
//   }


//   private mountedCall() {
//     this.setNoAnswerCallId(this.disposableCall.callId);
//     const num = [2, 4, 6].includes(this.disposableCall.callType) ? this.disposableCall.ani : this.disposableCall.dnis
//    if (this.disposableCall.calloutType === 3) {
//       this.setIsAllowCall(false);
//       this.telephone = num;
//       this.dial(this.disposableCall.line, -1, undefined, this.telephone, true);
//     } else if (this.disposableCall.calloutType === 2) {
//       this.addSummaryFn(num);
//     } else if (this.disposableCall.calloutType === 1) {
//       let row: any = {};
//       let fund: any = 0;
//       this.contactList.map((item, index) => {
//         if (item.id === this.disposableCall.contactId) {
//           row = item;
//           fund = index;
//         }
//       });
//       this.dial(this.disposableCall.line, fund, row, undefined, true);
//     }
//     this.setDisposableCall({});
//   }

//     // 发送闪信
//   private sendFlashLetter(handleCallTimeResult){
//       try { // 发送闪信任何错误，都不允许影响呼叫
//           if(handleCallTimeResult.isNeedSendFlashLetter === 'YES'){
//               const { flashLetterTemplateNo, callId, contId } =  handleCallTimeResult;
//               this.collectionWorkbenchService.sendFlashLetter({callId, contId, flashLetterTemplateNo}).subscribe(()=>{
//                 console.log('闪信发送成功');
//               },
//               err => console.log(err))
//           }
//         }  catch (error) {
//               console.log(error);
//         }
//   }

//   private heccSingleCall(userData, handleCallTimeResult,index){
//     const newHandleCallTimeResult = CommonService.heccHandleCallTimeResultData(handleCallTimeResult);
//     const {contId, businessCode, virtualCode, circuitPrefix, caseNumber, callId:bizCallId, callingNumber } = newHandleCallTimeResult;
//     const singleCallParams = {
//         contId, businessCode, userData, virtualCode, caseNumber, bizCallId, callingNumber, sessionId:this.sessionId,circuitPrefix
//     }
//     this.heccSoftphoneService.singleCall(singleCallParams).subscribe(res => {
//             this.dialing = false;
//             this.setIsAllowCall(false);
//             if (typeof res === "number") {
//                 this.line = 0;
//                 this.setIsAllowCall(true);
//                 if(index!==-1){
//                   this.contactList[index].isCalling = false;
//                   this.setHangupBtnIndex(0);
//                 }
//                 return
//             }
//             if(index!== -1){  // 手工输入的不需要发送闪信
//                 this.sendFlashLetter(handleCallTimeResult);
//             }
//         });
//   }

//   // 自研 发起外呼
//   private  async heccDial(line: number, index: number, row?: any, num?, inboundFlag?){
//     this.setCircuit(line)
//     this.getRow(row);
//     this.softphoneService
//       .addLog({
//         content: `hecc dial拨号函数执行开始LOG_collectionWorkbench > contactInfo => line is ${line}、index: ${index}、num: ${num}、row: ${JSON.stringify(
//           row
//         )}`
//       })
//       .subscribe(() => { });
//     this.addRecordInfo = row;
//     this.dialing = true;
//     this.line = line;
//     const telephone: any = num ? num : this.telephone;
//     let userData = {};
//     let params = {};
//      if (index === -1) {
//       // 手工拨号
//       this.contValue = telephone;
//       let handleCallTimeResult;
//       params = {
//         caseNumber: this.getCaseNumber,
//         contPhone: telephone,
//         contId: num ? 0 : undefined,
//         inboundCallId: num ? this.noAnswerCallId : undefined,
//         paramCode: `rule0${line}`,
//         circuit: line,
//         telService: this.userData.agentType,
//         callId: num ? this.noAnswerCallId : undefined,
//       };
//       try {
//         handleCallTimeResult = await this.handleCallTime(params, row, telephone, inboundFlag); // obj 请求参数， telephone 手机号码， inboundFlag 是否为进线列表inbound类型;
//       } catch (err) {
//         console.log(err);
//       }
//       if (handleCallTimeResult) {
//         this.customCall = true;
//         this.setHangupBtnIndex(line);
//         userData = { caseNumber: handleCallTimeResult.caseNumber, ...this.addRecordInfo, inboundBusinessCode: this.addRecordInfo.businessCode };
//         this.heccSingleCall(userData, handleCallTimeResult, index);
//       }
//     } else {
//       this.contValue = row.contValue;
//       this.recordInfo = row;
//       let handleCallTimeResult;
//       const tempCallId = inboundFlag ? this.noAnswerCallId : undefined;
//       params = {
//         telService: this.userData.agentType,
//         caseNumber: this.getCaseNumber,
//         contId: row.id,
//         contName: row.contName,
//         socialRelation: row.socialRelation,
//         phoneType: row.phoneType,
//         paramCode: `rule0${line}`,
//         noAnswerCallId: tempCallId,
//         inboundCallId: tempCallId,
//         callId: tempCallId,
//         circuit: line
//       };
//       try {
//         handleCallTimeResult = await this.handleCallTime(params, row, telephone, inboundFlag);
//       } catch (err) {
//         console.log(err);
//       }
//       this.customCall = false;
//       this.contactList[index].isCalling = this.dialing; // 如果handleCallTime报错，dialing会被置为false
//       if (handleCallTimeResult) {
//          userData = { caseNumber: handleCallTimeResult?.caseNumber, ...this.addRecordInfo, inboundBusinessCode:this.addRecordInfo.businessCode };
//          this.heccSingleCall(userData, handleCallTimeResult, index);
//        }
//     }
//     this.softphoneService
//       .addLog({
//         content: `hecc dial拨号函数执行结束LOG_collectionWorkbench > contactInfo => userData is ${JSON.stringify(
//           userData
//         )}、params: ${JSON.stringify(params)}`
//       })
//       .subscribe(() => { });
//   }

//   // 发起外呼，先调用后端接口获取id作为随路数据传给亿讯
//   private async dial(line: number, index: number, row?: any, num?, inboundFlag?) {
//     if(this.isHeccAgent){
//         this.heccDial(line, index, row, num, inboundFlag);
//     }else{
//         if(line === 3 && this.isDuyanAgent){
//             return;
//         }
//         this.setCircuit(line)
//         this.getRow(row);
//         this.softphoneService
//           .addLog({
//             content: `HTTP gensyswss dial拨号函数执行开始LOG_collectionWorkbench > contactInfo => line is ${line}、index: ${index}、num: ${num}、row: ${JSON.stringify(
//               row
//             )}`
//           })
//           .subscribe(() => { });
//         this.addRecordInfo = row;
//         this.dialing = true;
//         this.line = line;
//         const telephone: any = num ? num : this.telephone;
//         let userData = {};
//         let params = {};
//         if (index === -1) {
//           // 手工拨号
//           this.contValue = telephone;
//           let handleCallTimeResult;
//           params = {
//             caseNumber: this.getCaseNumber,
//             contPhone: telephone,
//             contId: num ? 0 : undefined,
//             inboundCallId: num ? this.noAnswerCallId : undefined,
//             paramCode: `rule0${line}`,
//             circuit: line,
//             telService: this.userData.agentType,
//             callId: num ? this.noAnswerCallId : undefined,
//           };
//           try {
//             handleCallTimeResult = await this.handleCallTime(params, row, telephone, inboundFlag); // obj 请求参数， telephone 手机号码， inboundFlag 是否为进线列表inbound类型;
//           } catch (err) {
//             console.log(err);
//           }
//           if (handleCallTimeResult) {
//             this.customCall = true;
//             this.setHangupBtnIndex(line);
//             userData = { caseNumber: handleCallTimeResult.caseNumber, ...this.addRecordInfo, inboundBusinessCode: this.addRecordInfo.businessCode };
//             if (this.userData.agentType === AGENT_TYPE.DUYAN) {
//               const flowUserData = pick(userData, ['caseNumber', 'virtualCode', 'callId', 'contId']);
//               this.softphoneService.addLog({
//                 content: `duyan事件5手工拨号开始 > contactInfo => virtualCode is ${this.addRecordInfo.virtualCode}、flowUserData: ${JSON.stringify(flowUserData)}、params is ${JSON.stringify(params)}`
//               }).subscribe(() => { });
//               DYSDK.call(this.addRecordInfo.virtualCode, (res) => {
//                 console.log('事件5 call res:', res)
//                 this.dialing = false;
//                 if(res.status === -1) {
//                   this.line = 0;
//                   this.customCall = false;
//                   this.setIsAllowCall(true);
//                   this.setHangupBtnIndex(0);
//                   if (res.message) this.$message.error(res.message);
//                 }
//               }, JSON.stringify(flowUserData));
//             } else {
//               const extensions = !!this.addRecordInfo.callingNumber
//                     ? { CPNDigits: this.addRecordInfo.callingNumber }
//                     : undefined;
//               let tel = !num
//                       ? app.softphone.perfix + telephone
//                       : this.addRecordInfo.virtualCode
//               if(line === 3 && !inboundFlag){ // 云手机的手机前缀，从策略里去取。
//                 const virtualCode = this.addRecordInfo.virtualCode
//                 let prefix = app.softphone.perfix;
//                 if(virtualCode && virtualCode.indexOf('-') > -1){
//                     prefix = virtualCode &&  virtualCode.split('-')[0];
//                 }
//                 tel = prefix + telephone;
//               }
//               this.softphoneService.call({
//                     userData,
//                     tel,
//                     extensions,
//                   },
//                   this.sessionId
//                 )
//                 .subscribe(res => {
//                   this.dialing = false;
//                   if (res.result !== 0) {
//                     this.line = 0;
//                     this.setIsAllowCall(true);
//                     this.setHangupBtnIndex(0);
//                     if (res.description) this.$message.error(res.description);
//                   }
//                 });
//             }
//           }
//         } else {
//           this.contValue = row.contValue;
//           this.recordInfo = row;
//           let handleCallTimeResult;
//           const tempCallId = inboundFlag ? this.noAnswerCallId : undefined;
//           params = {
//             telService: this.userData.agentType,
//             caseNumber: this.getCaseNumber,
//             contId: row.id,
//             contName: row.contName,
//             socialRelation: row.socialRelation,
//             phoneType: row.phoneType,
//             paramCode: `rule0${line}`,
//             noAnswerCallId: tempCallId,
//             inboundCallId: tempCallId,
//             callId: tempCallId,
//             circuit: line
//           };
//           try {
//             handleCallTimeResult = await this.handleCallTime(params, row, telephone, inboundFlag);
//           } catch (err) {
//             console.log(err);
//           }
//           this.customCall = false;
//           this.contactList[index].isCalling = this.dialing; // 如果handleCallTime报错，dialing会被置为false
//           userData = { caseNumber: handleCallTimeResult?.caseNumber, ...this.addRecordInfo, inboundBusinessCode:this.addRecordInfo.businessCode };
//           if (handleCallTimeResult) {
//             if (this.userData.agentType === AGENT_TYPE.DUYAN) {
//               const flowUserData = pick(userData, ['caseNumber', 'virtualCode', 'callId', 'contId']);
//               this.softphoneService.addLog({
//                 content: `duyan事件5拨号开始 > contactInfo => virtualCode is ${this.addRecordInfo.virtualCode}、flowUserData: ${JSON.stringify(flowUserData)}、params is ${JSON.stringify(params)}`
//               }).subscribe(() => { });
//               DYSDK.call(this.addRecordInfo.virtualCode, (res) => {
//                 console.log('事件5 call res:', res)
//                 this.dialing = false;
//                 this.setIsAllowCall(false);
//                 if(res.status === -1) {
//                   this.line = 0;
//                   this.contactList[index].isCalling = false;
//                   this.setIsAllowCall(true);
//                   if (res.message) this.$message.error(res.message);
//                 }
//               }, JSON.stringify(flowUserData));
//             } else {
//               const extensions = !!this.addRecordInfo.callingNumber ? { CPNDigits: this.addRecordInfo.callingNumber } : undefined;
//               this.softphoneService
//                 .callEncodedial(
//                   {
//                     userData,
//                     tel: this.addRecordInfo.virtualCode,
//                     isEncodeCustomer: 1,
//                     extensions,
//                   },
//                   this.sessionId
//                 )
//                 .subscribe(
//                   res => {
//                     this.dialing = false;
//                     this.setIsAllowCall(false);
//                     if (res && typeof res === "object") {
//                       if (res.result !== 0) {
//                         this.line = 0;
//                         this.contactList[index].isCalling = false;
//                         this.setIsAllowCall(true);
//                         if (res.description) this.$message.error(res.description);
//                       }else{
//                         this.sendFlashLetter(handleCallTimeResult);
//                       }
//                     }
//                   },
//                   err => console.log(err)
//                 );
//             }
//           }
//         }
//         this.softphoneService
//           .addLog({
//             content: `HTTP gensyswss dial拨号函数执行结束LOG_collectionWorkbench > contactInfo => userData is ${JSON.stringify(
//               userData
//             )}、params: ${JSON.stringify(params)}`
//           })
//           .subscribe(() => { });
//     }
//   }

//   private hangup(index: number) {
//     if(this.isHeccAgent){
//       this.heccSoftphoneService.hangupCall(
//         {
//           connId: this.connId,
//           sessionId: this.sessionId,
//         },
//       ).subscribe(res => {
//         if (res.result === 0) { // TODO:
//           this.setIsAllowCall(true);
//           this.line = 0;
//           this.setHangupBtnIndex(0);
//           if (index > -1)
//             this.contactList[index].isCalling = false;
//         }
//       })
//     }else{
//       this.softphoneService
//       .callHangup(
//         {
//           connId: this.connId
//         },
//         this.sessionId
//       )
//       .subscribe(res => {
//          this.setIsAllowCall(true);
//         if (res.result === 0) {
//           this.line = 0;
//           this.setHangupBtnIndex(0);
//           if (index > -1) this.contactList[index].isCalling = false;
//         }
//       });
//     }
//   }

//   private closeNumber(row) {
//     const index: number = this.viewPhoneList.findIndex(i => i === row.id);
//     if (index !== -1) {
//       this.viewPhoneList.splice(index, 1);
//     }
//   }

//   private summarySuccess() {
//     this.refresh();
//     this.$emit("addSuccessSummary");
//   }

//    private getQueryPlainTextUrl(permission) {
//     if (permission === PEMISSION_TYPE.TEL_PERSONAL) {
//       //从电催个人案件池页面进入
//       return "tel/personal/";
//     } else if (permission === PEMISSION_TYPE.TEL_TEAM) {
//       //从电催团队案件池页面进入
//       return "tel/team/";
//     } else if (permission === PEMISSION_TYPE.TEL_ALL) {
//       //从电催全部案件池页面进入
//       return "tel/all/";
//     } else if (permission === PEMISSION_TYPE.OUTER_PERSONAL) {
//       //从委外个人案件池页面进入
//       return "outer/personal/";
//     } else if (permission === PEMISSION_TYPE.OUTER_TEAM) {
//       //从委外团队案件池页面进入
//       return "outer/team/";
//     } else if (permission === PEMISSION_TYPE.COMPREHENSIVE_QUERY) {
//       //从综合查询进入
//       return "synthesize/";
//     } else if (permission === PEMISSION_TYPE.INBOUND_LIST) {
//       //从进线列表进入
//       return "inbound/";
//     }  else {
//       return "";
//     }
//   }

//   // 查看明文
//   private phoneview(row, index) {
//     const controlResource = Array.isArray(this.controlResource)
//       ? this.controlResource
//       : [];
//     const permission:any = this.$route.query.permission;
//     const authidBycaseEventType = {
//       [PEMISSION_TYPE.COMPREHENSIVE_QUERY]: 202009,
//       [PEMISSION_TYPE.OUTER_TEAM]: 202008,
//       [PEMISSION_TYPE.TEL_ALL]: 202007,
//       [PEMISSION_TYPE.TEL_TEAM]: 202006
//     };
//     const append = this.getQueryPlainTextUrl(permission);
//      if(!append){
//       this.$message.info("您暂无权限！");
//       return ;
//     }
//     if (controlResource.some(button => button.id === authidBycaseEventType[permission])) {
//       this.caseInfoSpaceService
//       .queryPlainText(
//         {
//           id: row?.id,
//         },
//         `${append}contactRedStopPhone/get`
//       )
//       .subscribe((res) => {
//         if (typeof res === "number") return;
//         let strRes = "";
//         if (typeof res === 'object' && res !== null && 'phone' in res) {
//           strRes = String((res as { phone: string | number }).phone)
//         }
//           if (strRes.length < 11) return; //异常状态422，响应电话号码不足11位
//           this.contactList[index].virlValue = strRes;
//           this.viewPhoneList.push(row.id);
//           this.departmentService
//             .saveOperationLog({
//               caseNumber: this.getCaseNumber,
//               eventType: "电话明文查询",
//               eventDetail: row.contValue
//             })
//             .subscribe();

//       });
//     } else {
//       this.caseInfoSpaceService
//       .queryPlainText(
//         {
//           id: row?.id,
//         },
//         `${append}contactPhone/get`
//       )
//       .subscribe((res:any) => {
//         if (typeof res === "number") return;
//         let strRes = "";
//         if (typeof res === 'object' && res !== null && 'phone' in res) {
//           strRes = String((res as { phone: string | number }).phone)
//         }
//         if (strRes.length < 11) return; //异常状态422，响应电话号码不足11位
//         this.contactList[index].virlValue = strRes;
//         this.viewPhoneList.push(row.id);

//         this.departmentService
//           .saveOperationLog({
//             caseNumber: this.getCaseNumber,
//             eventType: "电话明文查询",
//             eventDetail: row.contValue
//           })
//           .subscribe();
//       });
//     }
//   }

//   private getRow(row) {
//     this.dialMethod = true;
//     this.rowData = row;
//   }

//   /**
//    * 推荐-自动拨号
//    */
//   private autoDial() {
//     const caseNumber = this.$route.params.id;
//     if (this.autoCaseNumber === caseNumber) return;
//     this.contactList.forEach((el, index) => {
//       if (el.pausePhone !== 'YES' && el.contactRelation === '本人(注册号码)' && this.firstDial) {
//         this.dial(1, index, el);
//         this.firstDial = false;
//         this.setAutoCaseNumber(caseNumber);
//         return;
//       }
//     });
//   }

//   private onStopBeforeClose(done) {
//     done();
//     window.$logReport('关闭icon', { xAreaId: this.stopTraceValues.areaId, xBtnId: this.stopTraceValues.close, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onAddTelBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 378, xBtnId: 381, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onAddedSummaryBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 383, xBtnId: 385, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onSummaryBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 401, xBtnId: 404, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onSmsBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 406, xBtnId: 409, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onPhoneSmsBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 411, xBtnId: 414, xAreaAttachValue: this.getCaseNumber });
//   }
//    private onCloudSmsBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 506, xBtnId: 506, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onTelFlowBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 416, xBtnId: 420, xAreaAttachValue: this.curTelCodeObj?.id });
//   }

//    private onStopContactBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 588, xBtnId: 592, xAreaAttachValue: this.getCaseNumber});
//   }
// }

// </script>

// <style lang="less" scoped>
// .stop-all-btn{
//   background:#ec5757 !important;
//   border-color: #ec5757 !important;
// }

// .content {
//   margin: 0 10px;
// }

// .title {
//   background: #02a7f0;
//   color: #fff;
//   padding: 5px;
//   margin: 5px 0;
// }

// .operat-space {
//   height: 32px;
//   // border:1px solid red;
//   margin: 10px 0;
//   position: relative;

//   .right {
//     float: right;
//   }
// }

// .el-table {
//   ::v-deep .current-row {
//     background: #81d3f8 !important;
//   }
// }

// .dial1 {
//   padding: 0px;
//   margin: 0px;
//   width: 20px;
//   height: 20px;
// }

// .hangUp {
//   padding: 0px;
//   margin: 0px;
//   width: 20px;
//   height: 20px;
// }

// .dial2 {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .takePhone {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .sumUp {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .shortNote {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .shortMessage {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .telephoneCode {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .StopPushphone {
//   padding: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .newNumber {
//   padding: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// #oprawidth {
//   display: flex;
//   justify-content: center;
// }

// .elbuttons {
//   cursor: pointer;
//   display: flex;
//   justify-content: center;
//   width: 20px;
//   height: 20px;
//   margin: 0px 8px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
//   img {
//     width: 100%;
//     height: 100%;
//   }
// }

// .elbuttons[disabled] {
//   cursor: not-allowed;
//   > img {
//     pointer-events: none;
//   }
//   > div {
//     pointer-events: none;
//   }
// }

// .elbutt{
//   width: 30px;
//   height: 25px;
//   padding: 2px 0px 0px 0px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
//   img{
//     width: 20px;
//     height: 20px;
//   }
// }

// .easyui {
//   width: 20px;
//   height: 20px;
//   padding: 0px 5px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
// }
// </style>

// <style>
// .contact-info .bg-cell {
//   background: #81d3f8 !important;
//   color: #fff !important;
// }

// .tooltips {
//   display: inline;
// }

// .el-icon-view {
//   color: #409eff;
//   cursor: pointer;
//   font-size: 18px;
// }
// </style>
// .easyui {
//   width: 20px;
//   height: 20px;
//   padding: 0px 5px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
// }
// </style>

// <style>
// .contact-info .bg-cell {
//   background: #81d3f8 !important;
//   color: #fff !important;
// }

// .tooltips {
//   display: inline;
// }

// .el-icon-view {
//   color: #409eff;
//   cursor: pointer;
//   font-size: 18px;
// }
// </style>
// .easyui {
//   width: 20px;
//   height: 20px;
//   padding: 0px 5px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
// }
// </style>

// <style>
// .contact-info .bg-cell {
//   background: #81d3f8 !important;
//   color: #fff !important;
// }

// .tooltips {
//   display: inline;
// }

// .el-icon-view {
//   color: #409eff;
//   cursor: pointer;
//   font-size: 18px;
// }
// </style>
// .easyui {
//   width: 20px;
//   height: 20px;
//   padding: 0px 5px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
// }
// </style>

// <style>
// .contact-info .bg-cell {
//   background: #81d3f8 !important;
//   color: #fff !important;
// }

// .tooltips {
//   display: inline;
// }

// .el-icon-view {
//   color: #409eff;
//   cursor: pointer;
//   font-size: 18px;
// }
// </style>
//   private phoneview(row, index) {
//     const controlResource = Array.isArray(this.controlResource)
//       ? this.controlResource
//       : [];
//     const permission:any = this.$route.query.permission;
//     const authidBycaseEventType = {
//       [PEMISSION_TYPE.COMPREHENSIVE_QUERY]: 202009,
//       [PEMISSION_TYPE.OUTER_TEAM]: 202008,
//       [PEMISSION_TYPE.TEL_ALL]: 202007,
//       [PEMISSION_TYPE.TEL_TEAM]: 202006
//     };
//     const append = this.getQueryPlainTextUrl(permission);
//      if(!append){
//       this.$message.info("您暂无权限！");
//       return ;
//     }
//     if (controlResource.some(button => button.id === authidBycaseEventType[permission])) {
//       this.caseInfoSpaceService
//       .queryPlainText(
//         {
//           id: row?.id,
//         },
//         `${append}contactRedStopPhone/get`
//       )
//       .subscribe((res) => {
//         if (typeof res === "number") return;
//         let strRes = "";
//         if (typeof res === 'object' && res !== null && 'phone' in res) {
//           strRes = String((res as { phone: string | number }).phone)
//         }
//           if (strRes.length < 11) return; //异常状态422，响应电话号码不足11位
//           this.contactList[index].virlValue = strRes;
//           this.viewPhoneList.push(row.id);
//           this.departmentService
//             .saveOperationLog({
//               caseNumber: this.getCaseNumber,
//               eventType: "电话明文查询",
//               eventDetail: row.contValue
//             })
//             .subscribe();

//       });
//     } else {
//       this.caseInfoSpaceService
//       .queryPlainText(
//         {
//           id: row?.id,
//         },
//         `${append}contactPhone/get`
//       )
//       .subscribe((res:any) => {
//         if (typeof res === "number") return;
//         let strRes = "";
//         if (typeof res === 'object' && res !== null && 'phone' in res) {
//           strRes = String((res as { phone: string | number }).phone)
//         }
//         if (strRes.length < 11) return; //异常状态422，响应电话号码不足11位
//         this.contactList[index].virlValue = strRes;
//         this.viewPhoneList.push(row.id);

//         this.departmentService
//           .saveOperationLog({
//             caseNumber: this.getCaseNumber,
//             eventType: "电话明文查询",
//             eventDetail: row.contValue
//           })
//           .subscribe();
//       });
//     }
//   }

//   private getRow(row) {
//     this.dialMethod = true;
//     this.rowData = row;
//   }

//   /**
//    * 推荐-自动拨号
//    */
//   private autoDial() {
//     const caseNumber = this.$route.params.id;
//     if (this.autoCaseNumber === caseNumber) return;
//     this.contactList.forEach((el, index) => {
//       if (el.pausePhone !== 'YES' && el.contactRelation === '本人(注册号码)' && this.firstDial) {
//         this.dial(1, index, el);
//         this.firstDial = false;
//         this.setAutoCaseNumber(caseNumber);
//         return;
//       }
//     });
//   }

//   private onStopBeforeClose(done) {
//     done();
//     window.$logReport('关闭icon', { xAreaId: this.stopTraceValues.areaId, xBtnId: this.stopTraceValues.close, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onAddTelBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 378, xBtnId: 381, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onAddedSummaryBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 383, xBtnId: 385, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onSummaryBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 401, xBtnId: 404, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onSmsBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 406, xBtnId: 409, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onPhoneSmsBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 411, xBtnId: 414, xAreaAttachValue: this.getCaseNumber });
//   }
//    private onCloudSmsBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 506, xBtnId: 506, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onTelFlowBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 416, xBtnId: 420, xAreaAttachValue: this.curTelCodeObj?.id });
//   }

//    private onStopContactBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 588, xBtnId: 592, xAreaAttachValue: this.getCaseNumber});
//   }
// }

// </script>

// <style lang="less" scoped>
// .stop-all-btn{
//   background:#ec5757 !important;
//   border-color: #ec5757 !important;
// }

// .content {
//   margin: 0 10px;
// }

// .title {
//   background: #02a7f0;
//   color: #fff;
//   padding: 5px;
//   margin: 5px 0;
// }

// .operat-space {
//   height: 32px;
//   // border:1px solid red;
//   margin: 10px 0;
//   position: relative;

//   .right {
//     float: right;
//   }
// }

// .el-table {
//   ::v-deep .current-row {
//     background: #81d3f8 !important;
//   }
// }

// .dial1 {
//   padding: 0px;
//   margin: 0px;
//   width: 20px;
//   height: 20px;
// }

// .hangUp {
//   padding: 0px;
//   margin: 0px;
//   width: 20px;
//   height: 20px;
// }

// .dial2 {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .takePhone {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .sumUp {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .shortNote {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .shortMessage {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .telephoneCode {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .StopPushphone {
//   padding: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .newNumber {
//   padding: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// #oprawidth {
//   display: flex;
//   justify-content: center;
// }

// .elbuttons {
//   cursor: pointer;
//   display: flex;
//   justify-content: center;
//   width: 20px;
//   height: 20px;
//   margin: 0px 8px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
//   img {
//     width: 100%;
//     height: 100%;
//   }
// }

// .elbuttons[disabled] {
//   cursor: not-allowed;
//   > img {
//     pointer-events: none;
//   }
//   > div {
//     pointer-events: none;
//   }
// }

// .elbutt{
//   width: 30px;
//   height: 25px;
//   padding: 2px 0px 0px 0px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
//   img{
//     width: 20px;
//     height: 20px;
//   }
// }

// .easyui {
//   width: 20px;
//   height: 20px;
//   padding: 0px 5px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
// }
// </style>

// <style>
// .contact-info .bg-cell {
//   background: #81d3f8 !important;
//   color: #fff !important;
// }

// .tooltips {
//   display: inline;
// }

// .el-icon-view {
//   color: #409eff;
//   cursor: pointer;
//   font-size: 18px;
// }
// </style>
// .easyui {
//   width: 20px;
//   height: 20px;
//   padding: 0px 5px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
// }
// </style>

// <style>
// .contact-info .bg-cell {
//   background: #81d3f8 !important;
//   color: #fff !important;
// }

// .tooltips {
//   display: inline;
// }

// .el-icon-view {
//   color: #409eff;
//   cursor: pointer;
//   font-size: 18px;
// }
// </style>
// .easyui {
//   width: 20px;
//   height: 20px;
//   padding: 0px 5px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
// }
// </style>

// <style>
// .contact-info .bg-cell {
//   background: #81d3f8 !important;
//   color: #fff !important;
// }

// .tooltips {
//   display: inline;
// }

// .el-icon-view {
//   color: #409eff;
//   cursor: pointer;
//   font-size: 18px;
// }
// </style>
// .easyui {
//   width: 20px;
//   height: 20px;
//   padding: 0px 5px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
// }
// </style>

// <style>
// .contact-info .bg-cell {
//   background: #81d3f8 !important;
//   color: #fff !important;
// }

// .tooltips {
//   display: inline;
// }

// .el-icon-view {
//   color: #409eff;
//   cursor: pointer;
//   font-size: 18px;
// }
// </style>
//   private onPhoneSmsBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 411, xBtnId: 414, xAreaAttachValue: this.getCaseNumber });
//   }
//    private onCloudSmsBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 506, xBtnId: 506, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onTelFlowBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 416, xBtnId: 420, xAreaAttachValue: this.curTelCodeObj?.id });
//   }

//    private onStopContactBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 588, xBtnId: 592, xAreaAttachValue: this.getCaseNumber});
//   }
// }

// </script>

// <style lang="less" scoped>
// .stop-all-btn{
//   background:#ec5757 !important;
//   border-color: #ec5757 !important;
// }

// .content {
//   margin: 0 10px;
// }

// .title {
//   background: #02a7f0;
//   color: #fff;
//   padding: 5px;
//   margin: 5px 0;
// }

// .operat-space {
//   height: 32px;
//   // border:1px solid red;
//   margin: 10px 0;
//   position: relative;

//   .right {
//     float: right;
//   }
// }

// .el-table {
//   ::v-deep .current-row {
//     background: #81d3f8 !important;
//   }
// }

// .dial1 {
//   padding: 0px;
//   margin: 0px;
//   width: 20px;
//   height: 20px;
// }

// .hangUp {
//   padding: 0px;
//   margin: 0px;
//   width: 20px;
//   height: 20px;
// }

// .dial2 {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .takePhone {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .sumUp {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .shortNote {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .shortMessage {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .telephoneCode {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .StopPushphone {
//   padding: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .newNumber {
//   padding: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// #oprawidth {
//   display: flex;
//   justify-content: center;
// }

// .elbuttons {
//   cursor: pointer;
//   display: flex;
//   justify-content: center;
//   width: 20px;
//   height: 20px;
//   margin: 0px 8px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
//   img {
//     width: 100%;
//     height: 100%;
//   }
// }

// .elbuttons[disabled] {
//   cursor: not-allowed;
//   > img {
//     pointer-events: none;
//   }
//   > div {
//     pointer-events: none;
//   }
// }

// .elbutt{
//   width: 30px;
//   height: 25px;
//   padding: 2px 0px 0px 0px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
//   img{
//     width: 20px;
//     height: 20px;
//   }
// }

// .easyui {
//   width: 20px;
//   height: 20px;
//   padding: 0px 5px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
// }
// </style>

// <style>
// .contact-info .bg-cell {
//   background: #81d3f8 !important;
//   color: #fff !important;
// }

// .tooltips {
//   display: inline;
// }

// .el-icon-view {
//   color: #409eff;
//   cursor: pointer;
//   font-size: 18px;
// }
// </style>
// .easyui {
//   width: 20px;
//   height: 20px;
//   padding: 0px 5px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
// }
// </style>

// <style>
// .contact-info .bg-cell {
//   background: #81d3f8 !important;
//   color: #fff !important;
// }

// .tooltips {
//   display: inline;
// }

// .el-icon-view {
//   color: #409eff;
//   cursor: pointer;
//   font-size: 18px;
// }
// </style>
// .easyui {
//   width: 20px;
//   height: 20px;
//   padding: 0px 5px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
// }
// </style>

// <style>
// .contact-info .bg-cell {
//   background: #81d3f8 !important;
//   color: #fff !important;
// }

// .tooltips {
//   display: inline;
// }

// .el-icon-view {
//   color: #409eff;
//   cursor: pointer;
//   font-size: 18px;
// }
// </style>
// .easyui {
//   width: 20px;
//   height: 20px;
//   padding: 0px 5px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
// }
// </style>

// <style>
// .contact-info .bg-cell {
//   background: #81d3f8 !important;
//   color: #fff !important;
// }

// .tooltips {
//   display: inline;
// }

// .el-icon-view {
//   color: #409eff;
//   cursor: pointer;
//   font-size: 18px;
// }
// </style>
//   private phoneview(row, index) {
//     const controlResource = Array.isArray(this.controlResource)
//       ? this.controlResource
//       : [];
//     const permission:any = this.$route.query.permission;
//     const authidBycaseEventType = {
//       [PEMISSION_TYPE.COMPREHENSIVE_QUERY]: 202009,
//       [PEMISSION_TYPE.OUTER_TEAM]: 202008,
//       [PEMISSION_TYPE.TEL_ALL]: 202007,
//       [PEMISSION_TYPE.TEL_TEAM]: 202006
//     };
//     const append = this.getQueryPlainTextUrl(permission);
//      if(!append){
//       this.$message.info("您暂无权限！");
//       return ;
//     }
//     if (controlResource.some(button => button.id === authidBycaseEventType[permission])) {
//       this.caseInfoSpaceService
//       .queryPlainText(
//         {
//           id: row?.id,
//         },
//         `${append}contactRedStopPhone/get`
//       )
//       .subscribe((res) => {
//         if (typeof res === "number") return;
//         let strRes = "";
//         if (typeof res === 'object' && res !== null && 'phone' in res) {
//           strRes = String((res as { phone: string | number }).phone)
//         }
//           if (strRes.length < 11) return; //异常状态422，响应电话号码不足11位
//           this.contactList[index].virlValue = strRes;
//           this.viewPhoneList.push(row.id);
//           this.departmentService
//             .saveOperationLog({
//               caseNumber: this.getCaseNumber,
//               eventType: "电话明文查询",
//               eventDetail: row.contValue
//             })
//             .subscribe();

//       });
//     } else {
//       this.caseInfoSpaceService
//       .queryPlainText(
//         {
//           id: row?.id,
//         },
//         `${append}contactPhone/get`
//       )
//       .subscribe((res:any) => {
//         if (typeof res === "number") return;
//         let strRes = "";
//         if (typeof res === 'object' && res !== null && 'phone' in res) {
//           strRes = String((res as { phone: string | number }).phone)
//         }
//         if (strRes.length < 11) return; //异常状态422，响应电话号码不足11位
//         this.contactList[index].virlValue = strRes;
//         this.viewPhoneList.push(row.id);

//         this.departmentService
//           .saveOperationLog({
//             caseNumber: this.getCaseNumber,
//             eventType: "电话明文查询",
//             eventDetail: row.contValue
//           })
//           .subscribe();
//       });
//     }
//   }

//   private getRow(row) {
//     this.dialMethod = true;
//     this.rowData = row;
//   }

//   /**
//    * 推荐-自动拨号
//    */
//   private autoDial() {
//     const caseNumber = this.$route.params.id;
//     if (this.autoCaseNumber === caseNumber) return;
//     this.contactList.forEach((el, index) => {
//       if (el.pausePhone !== 'YES' && el.contactRelation === '本人(注册号码)' && this.firstDial) {
//         this.dial(1, index, el);
//         this.firstDial = false;
//         this.setAutoCaseNumber(caseNumber);
//         return;
//       }
//     });
//   }

//   private onStopBeforeClose(done) {
//     done();
//     window.$logReport('关闭icon', { xAreaId: this.stopTraceValues.areaId, xBtnId: this.stopTraceValues.close, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onAddTelBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 378, xBtnId: 381, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onAddedSummaryBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 383, xBtnId: 385, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onSummaryBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 401, xBtnId: 404, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onSmsBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 406, xBtnId: 409, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onPhoneSmsBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 411, xBtnId: 414, xAreaAttachValue: this.getCaseNumber });
//   }
//    private onCloudSmsBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 506, xBtnId: 506, xAreaAttachValue: this.getCaseNumber });
//   }
//   private onTelFlowBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 416, xBtnId: 420, xAreaAttachValue: this.curTelCodeObj?.id });
//   }

//    private onStopContactBeforeClose(done) {
//     done();
//     window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 588, xBtnId: 592, xAreaAttachValue: this.getCaseNumber});
//   }
// }

// </script>

// <style lang="less" scoped>
// .stop-all-btn{
//   background:#ec5757 !important;
//   border-color: #ec5757 !important;
// }

// .content {
//   margin: 0 10px;
// }

// .title {
//   background: #02a7f0;
//   color: #fff;
//   padding: 5px;
//   margin: 5px 0;
// }

// .operat-space {
//   height: 32px;
//   // border:1px solid red;
//   margin: 10px 0;
//   position: relative;

//   .right {
//     float: right;
//   }
// }

// .el-table {
//   ::v-deep .current-row {
//     background: #81d3f8 !important;
//   }
// }

// .dial1 {
//   padding: 0px;
//   margin: 0px;
//   width: 20px;
//   height: 20px;
// }

// .hangUp {
//   padding: 0px;
//   margin: 0px;
//   width: 20px;
//   height: 20px;
// }

// .dial2 {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .takePhone {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .sumUp {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .shortNote {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .shortMessage {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .telephoneCode {
//   margin: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .StopPushphone {
//   padding: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// .newNumber {
//   padding: 0 5px 0 5px;
//   width: 20px;
//   height: 20px;
// }

// #oprawidth {
//   display: flex;
//   justify-content: center;
// }

// .elbuttons {
//   cursor: pointer;
//   display: flex;
//   justify-content: center;
//   width: 20px;
//   height: 20px;
//   margin: 0px 8px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
//   img {
//     width: 100%;
//     height: 100%;
//   }
// }

// .elbuttons[disabled] {
//   cursor: not-allowed;
//   > img {
//     pointer-events: none;
//   }
//   > div {
//     pointer-events: none;
//   }
// }

// .elbutt{
//   width: 30px;
//   height: 25px;
//   padding: 2px 0px 0px 0px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
//   img{
//     width: 20px;
//     height: 20px;
//   }
// }

// .easyui {
//   width: 20px;
//   height: 20px;
//   padding: 0px 5px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
// }
// </style>

// <style>
// .contact-info .bg-cell {
//   background: #81d3f8 !important;
//   color: #fff !important;
// }

// .tooltips {
//   display: inline;
// }

// .el-icon-view {
//   color: #409eff;
//   cursor: pointer;
//   font-size: 18px;
// }
// </style>
// .easyui {
//   width: 20px;
//   height: 20px;
//   padding: 0px 5px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
// }
// </style>

// <style>
// .contact-info .bg-cell {
//   background: #81d3f8 !important;
//   color: #fff !important;
// }

// .tooltips {
//   display: inline;
// }

// .el-icon-view {
//   color: #409eff;
//   cursor: pointer;
//   font-size: 18px;
// }
// </style>
// .easyui {
//   width: 20px;
//   height: 20px;
//   padding: 0px 5px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
// }
// </style>

// <style>
// .contact-info .bg-cell {
//   background: #81d3f8 !important;
//   color: #fff !important;
// }

// .tooltips {
//   display: inline;
// }

// .el-icon-view {
//   color: #409eff;
//   cursor: pointer;
//   font-size: 18px;
// }
// </style>
// .easyui {
//   width: 20px;
//   height: 20px;
//   padding: 0px 5px;
//   background-color: #fff;
//   background: #fff;
//   color: #fff;
//   border-color: #fff;
// }
// </style>

// <style>
// .contact-info .bg-cell {
//   background: #81d3f8 !important;
//   color: #fff !important;
// }

// .tooltips {
//   display: inline;
// }

// .el-icon-view {
//   color: #409eff;
//   cursor: pointer;
//   font-size: 18px;
// }
// </style>
