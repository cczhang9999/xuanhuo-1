<template>
  <div class="process" v-loading="loading">
    <div v-if="otherProcess && !resolvedFormComponent" class="dynamic-main">
      <el-row :gutter="10">
        <el-col :span="12">
          <div class="dynamic-main-left">
            <div class="dynamic-main-header-title">{{ title }}</div>
            <div v-if="useTit" class="dynamic-main-title">
              <el-form label-width="86px" label-position="right">
                <el-form-item label="流程标题">
                  <el-input
                    class="dynamic-main-title-input"
                    v-model="titile"
                    placeholder="请输入流程标题"
                    size="small"
                  ></el-input>
                </el-form-item>
              </el-form>
            </div>

            <common-start-fields-block
              v-if="commonStartFieldsOn"
              :enabled="true"
              :hide-disabled-complete="hideDisabledComplete"
            />

            <dynamic-form
              @listenChild="_drop"
              v-if="descriptors"
              ref="dynamic-form"
              v-model="data"
              :descriptors="descriptors"
            >
              <template slot="operations">
                <el-button
                  type="info"
                  size="small"
                  icon="el-icon-back"
                  @click="returnProcessList"
                  :disabled="disable"
                  >返 回</el-button
                >
                <el-button
                  type="primary"
                  size="small"
                  :icon="disable ? 'el-icon-loading' : 'el-icon-check'"
                  @click="processStart"
                  :disabled="disable"
                  >发 布</el-button
                >
              </template>
            </dynamic-form>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 亚博应用发布流程 -->
    <!-- <ybForm v-if="tableShow == 'ybAppReleaseStartForm'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id + ''"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </ybForm> -->

    <!-- BW应用发布流程 -->
    <!-- <bwForm v-if="tableShow == 'bwAppReleaseReapplyForm'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </bwForm> -->

    <!-- BW研发(原集成组)上线流程 -->
    <!-- <bwyfForm v-else-if="tableShow == 'bwstartForm'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </bwyfForm> -->

    <!-- 域名上线流程 -->
    <!-- <ymsxForm v-else-if="tableShow == 'domainOnlineForm'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </ymsxForm> -->

    <!-- 服务器下线流程 -->
    <!-- <fwqxxForm v-else-if="tableShow == 'serverOfflineForm'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </fwqxxForm> -->

    <!-- 服务器上线流程 -->
    <!-- <fwqsxForm v-else-if="tableShow == 'serverOnlineForm'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </fwqsxForm> -->

    <!-- 通讯工具开通申请流程 -->
    <!-- <txgjForm v-else-if="tableShow == 'communicationForm'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </txgjForm> -->

    <!-- 端口映射流程 -->
    <!-- <dkysForm v-else-if="tableShow == 'portMappingForm'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </dkysForm> -->

    <!-- 域名配置变更流程 -->
    <!-- <ymbgForm v-else-if="tableShow == 'domainChangeForm'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </ymbgForm> -->

    <!-- 服务器配置变更流程 -->
    <!-- <fwqbgForm v-else-if="tableShow == 'serverChangeForm'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </fwqbgForm> -->

    <!-- 支付应用发布流程 -->
    <!-- <zfyyForm v-else-if="tableShow == 'paymentAppForm'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </zfyyForm> -->

    <!-- 蜜柚发布变更流程 -->
    <!-- <mybgForm v-else-if="tableShow == 'pomeloChangeForm'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </mybgForm> -->

    <!-- 堡垒机账号申请流程 -->
    <!-- <bljzhForm v-else-if="tableShow == 'fortressAccountForm'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </bljzhForm> -->

    <!-- 亚博DBA发布流程 -->
    <!-- <ybdbaForm v-else-if="tableShow == 'ybDBAForm'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id + ''"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </ybdbaForm> -->

    <!-- BW DBA发布流程 -->
    <!-- <bwdbaForm v-else-if="tableShow == 'bwDBAForm'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </bwdbaForm> -->

    <!-- BW应用下线流程 -->
    <!-- <bwxxForm v-else-if="tableShow == 'bwOfflineForm'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </bwxxForm> -->

    <!-- 运维工单发布流程 -->
    <!-- <ywgdForm v-else-if="tableShow == 'ywWorkOrderForm'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </ywgdForm> -->

    <!-- DBA组工单发布流程 -->
    <!-- <dbazForm v-else-if="tableShow == 'dbaGroupForm'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </dbazForm> -->

    <!-- 支付/财务服务加白流程 -->
    <!-- <cwjbForm v-else-if="tableShow == 'payForm'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </cwjbForm> -->

    <!-- 服务器外网NAT映射访问加白流程 -->
    <!-- <fwqjbForm v-else-if="tableShow == 'natForm'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </fwqjbForm> -->

    <!-- BW应用测试发布流程 -->
    <!-- <bwTestForm v-else-if="tableShow == 'bwTestForm'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </bwTestForm> -->

    <!-- 中间件下线流程 -->
    <!-- <zjjxxForm v-else-if="tableShow == 'middleware_offline'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </zjjxxForm> -->

    <!-- 厚土应用发布流程 -->
    <!-- <htyyForm v-else-if="tableShow == 'thick_soil'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </htyyForm> -->

    <!-- 指定域名购买流程 -->
    <!-- <zdymForm v-else-if="tableShow == 'domain_buy'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </zdymForm> -->

    <!-- 域名自动购买流程 发起页面 -->
    <!-- <dabForm v-else-if="tableShow == 'domain_auto_buy'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </dabForm> -->
    <!-- 域名配置解析操作流程 -->
    <!-- <dcrForm v-else-if="tableShow == 'domain_configuration_resolve_form'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </dcrForm> -->

    <!-- 域名自动购买流程 发起方验收界面 -->
    <!-- <dabdForm v-else-if="tableShow == 'domain_auto_buy_details'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id + ''"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </dabdForm> -->

    <!-- DC应用发布流程 -->
    <!-- <dcForm v-else-if="tableShow == 'dc_app_release'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </dcForm> -->

    <!-- jys应用发布流程,BIB应用发布流程 -->
    <!-- <jysForm v-else-if="tableShow == 'jys_app_release'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </jysForm> -->
    <!-- BAS应用发布流程 2022-04-28 -->
    <!-- <basForm v-else-if="tableShow == 'bas_app_release'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </basForm> -->

    <!-- 运维需求反馈 -->
    <!-- <ywfcForm v-else-if="tableShow == 'oa_feedback'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </ywfcForm> -->

    <!-- 系统应用发布流程 -->
    <!-- <xtyyForm v-else-if="tableShow == 'system_release'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id"
        :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </xtyyForm> -->

    <!-- 运维操作变更流程 2021-10-25 -->
    <!-- <processForm v-else-if="tableShow == 'oa_ywOperationChange_form'" :modelKey="modelKey" :modelId="modelId" :formKey="formKey" :userId="user_id + ''" :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" @refresh="returnView" @jump="jumpAddress">
      </processForm> -->
    <!-- 暂定除了上述规则，都进入到下面这里，之后添加人注意位置 2021-11-16 -->
    <!-- <processForm v-else-if="formKey && modelKey" :modelKey="modelKey" :modelId="modelId" :processInstanceid="processInstanceid" :formKey="formKey" :userId="user_id" :detail="detail" :theTitle="title" :header="header" :reboot="reboot" :draftId="draftId" :pageType="pageType" @refresh="returnView" @jump="jumpAddress">
      </processForm> -->
    <!-- <div v-else>
        no config page, show console ...
        {{errorInfo()}}
      </div> -->
    <!-- <template v-if="modelKey === 'projectRequirementReview'">
        <el-row :gutter="10" :style="{margin: '12px'}">
          <el-col :span="12" :style="{color: '#DA1D21', fontSize: '24px', fontWeight: 'bold', textAlign: 'center'}">
          运维价值观<br /><br />保障业务稳定&nbsp;注重运维安全&nbsp;提高工作效率&nbsp;优化运维成本<br /><br />
          </el-col>
        </el-row>
      </template> -->
    <component
      :class="resolvedFormComponent"
      v-if="resolvedFormComponent"
      :is="resolvedFormComponent"
      :modelKey="modelKey"
      :modelId="modelId"
      :formKey="formKey"
      :userId="user_id + ''"
      :detail="detail"
      :theTitle="title"
      :header="header"
      :reboot="reboot"
      :draftId="draftId"
      @refresh="returnView"
      @jump="jumpAddress"
    >
    </component>
    <!-- 暂定除了上述规则，都进入到下面这里，之后添加人注意位置 2021-11-16 -->
    <processForm
      v-else-if="formKey && modelKey"
      :modelKey="modelKey"
      :modelId="modelId"
      :processInstanceid="processInstanceid"
      :formKey="formKey"
      :userId="user_id"
      :detail="detail"
      :theTitle="title"
      :header="header"
      :reboot="reboot"
      :draftId="draftId"
      :pageType="pageType"
      @refresh="returnView"
      @jump="jumpAddress"
    >
    </processForm>
    <div v-else>
      <!-- no config page, show console ... -->
      <!-- {{errorInfo()}} -->
    </div>
    <!-- <template v-if="modelKey === 'projectRequirementReview'">
        <el-row :gutter="10" :style="{margin: '12px'}">
          <el-col :span="12" :style="{color: '#DA1D21', fontSize: '24px', fontWeight: 'bold', textAlign: 'center'}">
          运维价值观<br /><br />保障业务稳定&nbsp;注重运维安全&nbsp;提高工作效率&nbsp;优化运维成本<br /><br />
          </el-col>
        </el-row>
      </template> -->

    <el-dialog
      width="35%"
      title="重要提示"
      :visible.sync="timeVisible"
      @close="closeTimeVisible"
      center
    >
      <div>
        <p>1、生产环境发版时间默认为上午7点后，特殊情况除外。</p>
        <p>
          2、多节点发布时，请务必先发一个，测试验证无误后再进行其他节点的发布。
        </p>
        <p>3、发版时，请务必认真确认操作步骤，杜绝产线风险。</p>
        <p style="font-weight: 700; color: #ff4d4f">
          4、发布应用时，请务必认真选择是否支持回滚，否则后果自负。
        </p>
      </div>
      <el-checkbox class="time_checked" v-model="timeChecked"
        >今日不再提示</el-checkbox
      >
    </el-dialog>
  </div>
</template>

<script>
import {
  resetCommonProcessFields,
  hydrateCommonProcessFields,
  setCommonFieldsEnabled,
} from "./commonProcessFields";
import CommonStartFieldsBlock from "./CommonStartFieldsBlock.vue";
import {
  isCommonStartFieldsEnabled,
  shouldHideDisabledComplete,
} from "../Approval/Renew/expectCompleteTimeRules";
// import ybForm from "./ybForm";
// import bwForm from "./bwForm";
// import bwyfForm from "./bwyfForm";
// import ymsxForm from "./ymsxForm";
// import fwqxxForm from "./fwqxxForm";
// import fwqsxForm from "./fwqsxForm";
// import txgjForm from "./txgjForm";
// import dkysForm from "./dkysForm";
// import ymbgForm from "./ymbgForm";
// import fwqbgForm from "./fwqbgForm";
// import zfyyForm from "./zfyyForm";
// import mybgForm from "./mybgForm";
// import bljzhForm from "./bljzhForm";
// import ywfcForm from "./ywfcForm";
// import bwdbaForm from "./bwdbaForm";
// import bwxxForm from "./bwxxForm";
// import ywgdForm from "./ywgdForm";
// import dbazForm from "./dbazForm";
// import cwjbForm from "./cwjbForm";
// import fwqjbForm from "./fwqjbForm";
// import bwTestForm from "./bwTestForm";
// import zjjxxForm from "./zjjxxForm";
// import htyyForm from "./htyyForm";
// import zdymForm from "./zdymForm";
// import dcForm from "./dcForm";
// import xtyyForm from "./xtyyForm";
// import dabForm from "./dabForm";
// import jysForm from "./jysForm"; // BIB应用发布流程
// import basForm from "./basForm"; // BAS应用发布流程 2022-04-28
// import dcrForm from "./dcrForm"
// import processForm from "./processForm"; // add 2021-10-25

export default {
  components: {
    // xtyyForm,
    // bwForm,
    // bwyfForm,
    // ymsxForm,
    // fwqxxForm,
    // fwqsxForm,
    // txgjForm,
    // dkysForm,
    // ymbgForm,
    // fwqbgForm,
    // zfyyForm,
    // mybgForm,
    // bljzhForm,
    // // ybdbaForm,
    // bwdbaForm,
    // bwxxForm,
    // ywgdForm,
    // dbazForm,
    // cwjbForm,
    // fwqjbForm,
    // bwTestForm,
    // zjjxxForm,
    // htyyForm,
    // zdymForm,
    // dcForm,
    // ywfcForm,
    // dabForm,
    // jysForm,
    // basForm, // add 2022-04-28
    // dcrForm,
    // processForm, // add 2021-10-25
    xtyyForm: () => import("./xtyyForm"),
    dxyyForm: () => import("./dxyyForm"), // add 2024-04-08
    biyyForm: () => import("./biyyForm"), // add 2023-04-07
    imyyForm: () => import("./imyyForm"),
    bwForm: () => import("./bwForm"),
    bwyfForm: () => import("./bwyfForm"),
    ymsxForm: () => import("./ymsxForm"),
    fwqxxForm: () => import("./fwqxxForm"),
    fwqsxForm: () => import("./fwqsxForm"),
    fwqsxForm2303: () => import("./fwqsxForm2303"),
    txgjForm: () => import("./txgjForm"),
    dkysForm: () => import("./dkysForm"),
    ymbgForm: () => import("./ymbgForm"),
    fwqbgForm: () => import("./fwqbgForm"),
    zfyyForm: () => import("./zfyyForm"),
    intPaymentAppForm: () => import("./intPaymentAppForm"),
    cwyyForm: () => import("./cwyyForm"), // 2023-10-06
    syyyForm: () => import("./syyyForm"), // 2024-05-04
    dpyyForm: () => import("./dpyyForm"), // 2024-02-26
    dpzrForm: () => import("./dpzrForm"), // 2024-05-06
    mybgForm: () => import("./mybgForm"),
    bljzhForm: () => import("./bljzhForm"),
    bwdbaForm: () => import("./bwdbaForm"),
    bwxxForm: () => import("./bwxxForm"),
    ywgdForm: () => import("./ywgdForm"),
    dbazForm: () => import("./dbazForm"),
    cwjbForm: () => import("./cwjbForm"),
    fwqjbForm: () => import("./fwqjbForm"),
    bwTestForm: () => import("./bwTestForm"),
    zjjxxForm: () => import("./zjjxxForm"),
    htyyForm: () => import("./htyyForm"),
    zdymForm: () => import("./zdymForm"),
    dcForm: () => import("./dcForm"),
    dcReleaseForm: () => import("./dcReleaseForm"),
    ywfcForm: () => import("./ywfcForm"),
    dabForm: () => import("./dabForm"),
    ymzdgmpzForm: () => import("./ymzdgmpzForm"), // 2023-04-17
    ymzdgmpzCeshiForm: () => import("./ymzdgmpzCeshiForm"), // 2023-08-14
    jysForm: () => import("./jysForm"),
    basForm: () => import("./basForm"),
    dcrForm: () => import("./dcrForm"),
    dxxForm: () => import("./dxxForm"),
    processForm: () => import("./processForm"),
    ipWhiteForm: () => import("./ipWhiteForm"),
    bytebaseForm: () => import("./bytebaseForm"),
    zfServiceOfflineForm: () => import("./groupServiceOffline"),
    groupServerOnlineForm: () => import("./groupServiceOnline"),
    zfServiceUpForm: () => import("./zfServiceUpForm"),
    zfserverOfflineForm: () => import("./zfserverOfflineForm"),
    appPermissionForm: () => import("./appPermissionForm"),
    yhform: () => import("./yhform"),
    rotaChangeform: () => import("./rotaChangeform"),
    hybridCloudProcess: () => import("./hybridCloudProcess.vue"),
    bigDataBytebaseForm: () => import("./bigDataBytebaseForm"),
    bigDataPublishForm: () => import("./bigDataPublishForm"),
    dnsAddWhiteForm: () => import("./dnsAddWhiteForm"),
    serverConfigChangeForm: () => import("./serverConfigChangeForm"),
    dcNexusReleaseForm: () => import("./dcNexusReleaseForm"),
    JsPublicWhiteFrom: () => import("./JsPublicWhiteFrom"),
    dcUpayForm:()=>import("./dcUpayForm"),
    CommonStartFieldsBlock,
  },
  data: function () {
    return {
      // icon_submit: 'el-icon-check',
      titile: "",
      pageType: "", // 页面类型 add 2021-12-19
      tableData: [],
      loading: true,
      modelId: "",
      fromData: [],
      user_id: "",
      modelKey: "",
      descriptors: null,
      data: {},
      cont: [],
      title: "",
      alertimg: "",
      process_title: "",
      /** 表单生成规则 */
      files: [],
      disable: false,
      user_id: "",
      noTitle: true,
      H001Scope: null,
      tableShow: null,
      otherProcess: null,
      /** 重启流程 */
      header: null,
      title: null,
      draftId: null,
      modelId: null,
      detail: null,
      reboot: null,
      formKey: null,
      /** 草稿箱 */
      /** 编辑 */
      processInstanceid: undefined, // 编辑过来的流程id 2021-12-20
      useTit: true, // 是否使用“流程标题” 2021-10-26
      timeVisible: false, //重要提示
      timeChecked: false, //今日不在提示
      visibleList: [
        "mobilePublishProcess",
        "dcReleaseProcess",
        "payReleaseProcess",
        "appReleasePublishProcess",
        "imReleasePublishProcess", // add 2023-03-01
        "dxReleasePublishProcess", // add 2024-04-08
        "sysDeptAppReleaseProcess",
        "appTestReleasePublishProcess",
      ],
      which_to_show: "",
      _commonFieldsVm: null,
      _injectTimer: null,
    };
  },
  computed: {
    resolvedFormComponent() {
      // DC-ebpay 始终使用专用发布单，避免旧 / 空 formKey 回退到通用表单。
      return this.modelKey === "dcEbpayReleaseProcess" ? "dcForm" : this.which_to_show;
    },
    hideDisabledComplete() {
      return shouldHideDisabledComplete({
        processName: this.title || this.header,
        modelKey: this.modelKey,
        formComponent: this.which_to_show,
      });
    },
    commonStartFieldsOn() {
      return isCommonStartFieldsEnabled({
        processName: this.title || this.header,
        modelKey: this.modelKey,
        formComponent: this.which_to_show,
      });
    },
  },
  watch: {
    tableShow(val) {
      let fromName = "";
      // console.log(` watch tableshow -> modelKey [${this.modelKey}] ... `);
      switch (val) {
        // 亚博应用发布流程
        // case "ybAppReleaseStartForm": fromName='ybForm'
        //   break;
        // BW应用发布流程 appReleasePublishProcess
        case "bwAppReleaseReapplyForm":
          fromName = "bwForm";
          break;
        // BW研发(原集成组)上线流程
        case "bwstartForm":
          fromName = "bwyfForm";
          break;
        case "intPaymentAppForm":
          fromName = val;
          break;
        // 域名上线流程
        case "domainOnlineForm":
          fromName = "ymsxForm";
          break;
        // 服务器下线流程
        case "serverOfflineForm":
          fromName = "fwqxxForm";
          break;
        // 服务器下线流程
        case "zfserverOfflineForm":
          fromName = "zfserverOfflineForm";
          break;
        // 服务器上线流程
        case "serverOnlineForm":
          fromName = "fwqsxForm";
          break;
        // 分组服务器上线流程
        case "groupServerOnlineForm":
          fromName = "groupServiceOffline" || "groupServerOnlineForm";
          fromName = "groupServerOnlineForm";
          break;
        // 分组服务器下线流程
        case "zfServiceOfflineForm":
          fromName = "zfServiceOfflineForm";
          break;
        // 服务器上线流程2
        case "cloudOnlineForm":
          fromName = "fwqsxForm2303";
          break;
        // 易换
        case "yh_rel_form":
          fromName = "yhform";
          break;
        // 通讯工具开通申请流程
        case "communicationForm":
          fromName = "txgjForm";
          break;
        // 端口映射流程
        case "portMappingForm":
          fromName = "dkysForm";
          break;
        // 支付应用发布流程、财务应用发布流程
        case "paymentAppForm":
          console.log("this.modelKey", this.modelKey);
          if (this.modelKey === "cwReleaseProcess") {
            // 2023-10-06 财务
            fromName = "cwyyForm";
          } else if (this.modelKey === "syfReleaseProcess") {
            // 2024-05-04 实业
            fromName = "syyyForm";
          } else if (this.modelKey === "dp2ReleaseProcess") {
            // 2024-02-26
            fromName = "dpyyForm";
          } else if (this.modelKey === "dpzr2ReleaseProcess") {
            // 2024-05-06
            fromName = "dpzrForm";
          } else {
            fromName = "zfyyForm";
          }
          break;
        // 蜜柚发布变更流程
        case "pomeloChangeForm":
          fromName = "mybgForm";
          break;
        // 服务器配置变更流程
        case "serverChangeForm":
          fromName = "fwqbgForm";
          break;
        // 支付应用发布流程、财务应用发布流程
        case "paymentAppForm":
          if (this.modelKey === "cwReleaseProcess") {
            // 2023-10-06 财务
            fromName = "cwyyForm";
          } else if (this.modelKey === "syfReleaseProcess") {
            // 2024-05-04 实业
            fromName = "syyyForm";
          } else if (this.modelKey === "dp2ReleaseProcess") {
            // 2024-02-26
            fromName = "dpyyForm";
          } else if (this.modelKey === "dpzr2ReleaseProcess") {
            // 2024-05-06
            fromName = "dpzrForm";
          } else {
            fromName = "zfyyForm";
          }
          break;
        // 蜜柚发布变更流程
        case "pomeloChangeForm":
          fromName = "mybgForm";
          break;
        // 堡垒机账号申请流程
        case "fortressAccountForm":
          fromName = "bljzhForm";
          break;
        // 亚博DBA发布流程
        case "ybDBAForm":
          fromName = "ybdbaForm";
          break;
        // BW DBA发布流程
        case "bwDBAForm":
          fromName = "bwdbaForm";
          break;
        // BW应用下线流程
        case "bwOfflineForm":
          fromName = "bwxxForm";
          break;
        // 运维工单发布流程
        case "ywWorkOrderForm":
          fromName = "ywgdForm";
          break;
        // DBA组工单发布流程
        case "dbaGroupForm":
          fromName = "dbazForm";
          break;
        // IP加白
        case "ipWhiteForm":
          fromName = "ipWhiteForm";
          break;
        case "zfServiceUpForm":
          fromName = "zfServiceUpForm";
          break;
        case "bytebaseForm":
          fromName = "bytebaseForm";
          break;
        // 支付/财务服务加白流程
        case "payForm":
          fromName = "cwjbForm";
          break;
        // 服务器外网NAT映射访问加白流程
        case "natForm":
          fromName = "fwqjbForm";
          break;
        // BW应用测试发布流程
        case "bwTestForm":
          fromName = "bwTestForm";
          break;
        // 中间件下线流程
        case "middleware_offline":
          fromName = "zjjxxForm";
          break;
        // 厚土应用发布流程
        case "thick_soil":
          fromName = "htyyForm";
          break;
        // 指定域名购买流程
        case "domain_buy":
          fromName = "zdymForm";
          break;
        // 域名自动购买流程 发起页面
        case "domain_auto_buy":
          fromName = "dabForm";
          break;
        // 域名自动购买及自动配置流程 发起页面 2023-04-17
        case "domain_auto_buy_config":
          if (this.modelKey == "domainAutoBuyConfProcess4") {
            fromName = "ymzdgmpzCeshiForm"; // 测试用 2023-08-14
          } else {
            fromName = "ymzdgmpzForm";
          }
          break;
        // 域名配置解析操作流程
        case "domain_configuration_resolve_form":
          fromName = "dcrForm";
          break;
        // 域名自动购买流程 发起方验收界面
        //  case "domain_auto_buy_details": fromName='dabdForm'
        // break;
        //DC-UPAY应用发布流程
        case "dc_upay_form":
          fromName = "dcUpayForm";
          break;
        // DC应用发布流程
        case "dc_app_release":
          console.log("this.modelKey", this.modelKey);
          if (this.modelKey == "dcEbpayReleaseProcess") {
            fromName = "dcForm";
          } else if (this.modelKey == "dcNexusReleaseProcess") {
            fromName = "dcNexusReleaseForm";
          } else {
            fromName = "dcReleaseForm";
          }
          break;
        // jys应用发布流程,BIB应用发布流程
        case "jys_app_release":
          fromName = "jysForm";
          break;
        // BAS应用发布流程 2022-04-28
        case "bas_app_release":
          fromName = "basForm";
          break;
        // 运维需求反馈
        case "oa_feedback":
          fromName = "ywfcForm";
          break;
        // 混合云
        case "hybridCloudForm":
          fromName = "hybridCloudProcess";
          break;

        // 系统应用发布流程
        case "system_release":
          if (this.modelKey === "imReleasePublishProcess") {
            fromName = "imyyForm";
          } else if (this.modelKey === "dxReleasePublishProcess") {
            // 2024-04-08
            fromName = "dxyyForm";
          } else {
            fromName = "xtyyForm";
          }
          break;
        case "biStartForm":
          // if (this.modelKey === 'biApplicationProcess')
          fromName = "biyyForm";
          break;
        // 运维操作变更流程 2021-10-25
        case "oa_ywOperationChange_form":
          fromName = "processForm";
          break;
        // 域名下线流程 2022-08-28
        case "domainOfflineProcess":
          fromName = "dxxForm";
          break;
        // 域名下线流程 2022-08-28
        case "appPermissionForm":
          fromName = "appPermissionForm";
          break;
        // 域名下线流程 2022-08-28
        case "bigDataBytebaseForm":
          fromName = "bigDataBytebaseForm";
          break;
        // 调班申请
        case "rotaChangeform":
          fromName = "rotaChangeform";
          break;
        case "bigDataBytebaseForm":
          fromName = "bigDataBytebaseForm";
          break;
        case "bigDataPublishForm":
          fromName = "bigDataPublishForm";
          break;
        case "dnsAddWhiteForm":
          fromName = "dnsAddWhiteForm";
          break;
        case "serverConfigChangeForm":
          fromName = "serverConfigChangeForm";
          break;
        case "dcNexusReleaseForm":
          fromName = "dcNexusReleaseForm";
          break;
        case "JsPublicWhiteFrom":
          fromName = "JsPublicWhiteFrom";
          break;
      }
      this.which_to_show = fromName;
      this.initCommonStartFields(this.detail);
      this.scheduleInjectCommonFields();
    },
    loading(val) {
      if (!val) {
        this.scheduleInjectCommonFields();
      }
    },
    otherProcess(val) {
      if (val) {
        this.scheduleInjectCommonFields();
      }
    },
  },
  mounted() {
    let userData = JSON.parse(sessionStorage.getItem("user"));
    if (userData && userData.user && userData.user.id) {
      this.user_id = userData.user.id;
    }

    const savedParams = sessionStorage.getItem("params");
    try {
      this.params = savedParams ? JSON.parse(savedParams) : null;
    } catch (error) {
      this.params = null;
    }
    if (!this.params || !this.params.type) {
      this.loading = false;
      this.$message.error("流程页面参数已失效，请从流程列表重新打开");
      this.$router.replace({ name: "processList" });
      return;
    }
    this.showTable(this.params);
    this.sessionVisible();
  },
  beforeDestroy() {
    setCommonFieldsEnabled(false);
    this.destroyInjectedCommonFields();
    if (this._injectTimer) {
      clearTimeout(this._injectTimer);
    }
  },

  methods: {
    /** 将公共字段行插入到发起表单表格内（原型：上线环境之后；原生 tr，与 ZF 对齐） */
    scheduleInjectCommonFields() {
      if (this._injectTimers && this._injectTimers.length) {
        this._injectTimers.forEach((t) => clearTimeout(t));
      }
      this._injectTimers = [];
      const run = () => this.injectCommonFieldsIntoForm();
      this.$nextTick(run);
      // 懒加载表单异步挂载，多次重试
      [120, 350, 800, 1500].forEach((ms) => {
        this._injectTimers.push(setTimeout(run, ms));
      });
    },
    destroyInjectedCommonFields() {
      const list = this._commonFieldsVms || [];
      list.forEach((vm) => {
        if (!vm) return;
        try {
          vm.$destroy();
          if (vm.$el && vm.$el.parentNode) {
            vm.$el.parentNode.removeChild(vm.$el);
          }
        } catch (e) {
          // ignore
        }
      });
      this._commonFieldsVms = null;
      // 兼容旧字段
      this._commonFieldsVm = null;
    },
    injectCommonFieldsIntoForm() {
      // 白名单表单均已模板内嵌公共字段；otherProcess 用 CommonStartFieldsBlock。
      // 不再 DOM 注入，避免懒加载下首次/再次打开结构不一致。
      this.destroyInjectedCommonFields();
    },

    sessionVisible() {
      const _interval = setInterval(() => {
        // 获取当前时间
        let date = new Date();
        const timestamp = Date.parse(
          `${date.getFullYear()}-${
            date.getMonth() + 1
          }-${date.getDate()} 23:30:00`
        );
        const nowTimestamp = Date.parse(date);
        if (nowTimestamp > timestamp) {
          sessionStorage.removeItem("visibleList");
          clearInterval(_interval);
        }
      }, 10 * 1000);
      const isVisible = JSON.parse(sessionStorage.getItem("visibleList"));
      if (!isVisible) {
        sessionStorage.setItem("visibleList", JSON.stringify(this.visibleList));
      }
    },
    /** 重要提示缓存处理 */
    closeTimeVisible() {
      this.timeVisible = false;
      if (this.timeChecked) {
        let visibleList = JSON.parse(sessionStorage.getItem("visibleList"));
        visibleList.map((val, i) => {
          if (val == this.modelKey) {
            visibleList.splice(i, 1);
          }
        });
        sessionStorage.setItem("visibleList", JSON.stringify(visibleList));
      }
    },
    /** 根据传入的数据展示表单 */
    showTable(table) {
      // console.log({key:table?.data?.key},table.type)
      this.pageType = table.type; // add 2021-12-19
      switch (table.type) {
        case "issue":
          this.startTheProcess(table.data);
          break;
        case "reboot":
          this.restartProcess();
          break;
        case "join":
          this.restartProcess();
          break;
        case "all":
          this.restartProcess();
          break;
        case "draft":
          this.openTheDraft();
          break;
        case "edit": // add 2021-12-19
          this.openEdit();
          break;
        default:
          break;
      }
    },

    /** 返回流程列表 */
    returnProcessList() {
      this.$router.push({ name: "processList" });
    },

    /** 跳转我的流程 */
    jumpAddress() {
      this.$router.push({ name: "processMy" });
    },

    /** 返回上一级 */
    returnView() {
      switch (this.params.type) {
        case "issue":
          this.$router.push({ name: "processList" });
          break;
        case "reboot":
          this.$router.push({ name: "processMy" });
          break;
        case "draft":
          this.$router.push({ name: "processDraft" });
          break;
        case "edit": // add 2021-12-19
          this.$router.push({ name: "processMy" });
          break;
        case "join":
          this.$router.push({ name: "processParticipate" });
          break;
        case "all":
          this.$router.push({ name: "processAll" });
          break;
        default:
          break;
      }
    },

    /** 打开草稿 */
    openTheDraft() {
      this.loading = true;
      this.header = this.params.header;
      this.title = this.params.title;
      this.formKey = this.params.formKey; // add 2021-11-20
      this.modelKey = this.params.modelKey;
      this.modelId = this.params.modelId;
      this.draftId = this.params.draftId;
      this.detail = this.params.detail;
      this.tableShow = this.params.formKey;
      this.initCommonStartFields(this.detail);
      this.loading = false;
      this.scheduleInjectCommonFields();
    },
    /**
     * 打开编辑
     * add 2021-12-19
     */
    openEdit() {
      this.loading = true;
      this.header = this.params.header;
      this.title = this.params.title;
      this.formKey = this.params.formKey;
      this.modelKey = this.params.modelKey;
      this.modelId = this.params.modelId;
      this.processInstanceid = this.params.processInstanceid;
      this.detail = this.params.detail;
      this.tableShow = this.params.formKey;
      this.initCommonStartFields(this.detail);
      this.loading = false;
      this.scheduleInjectCommonFields();
    }, // openEdit

    /** 重启流程 */
    restartProcess() {
      this.loading = true;
      this.header = this.params.header;
      this.title = this.params.title;
      this.formKey = this.params.formKey; // add 2021-11-20
      this.modelKey = this.params.modelKey;
      this.modelId = this.params.modelId;
      this.reboot = this.params.reboot;
      this.detail = this.params.detail;
      this.tableShow = this.params.formKey;
      this.initCommonStartFields(this.detail);
      this.loading = false;
      this.scheduleInjectCommonFields();
    },
    /**
     * @description: 创建统一的弹窗样式
     * @param {*} title 弹窗标题
     * @param {*} remark 补充说明
     * @param {*} message 消息体
     * @return {Promise}
     * @author: Rico
     */

    /** 初始化发起页公共字段（紧急度/期望时间）——仅白名单流程 */
    initCommonStartFields(detail) {
      const formComponent = this.which_to_show || this.formKey || this.tableShow;
      const enabled = isCommonStartFieldsEnabled({
        processName: this.title || this.header,
        modelKey: this.modelKey,
        formComponent,
      });
      const hideDisabled = shouldHideDisabledComplete({
        processName: this.title || this.header,
        modelKey: this.modelKey,
        formComponent,
      });
      resetCommonProcessFields({
        enabled,
        hideDisabledComplete: hideDisabled,
      });
      if (enabled && detail) {
        hydrateCommonProcessFields(detail);
      }
      setCommonFieldsEnabled(enabled);
    },

    /** 启动流程 */
    startTheProcess(data) {
      this.loading = true;
      this.modelId = data.id;
      this.title = data.name;
      let self = this;
      self
        .$get(self.baseURL + self.site.processFormData + "/" + data.id)
        .then((res) => {
          if (res.code == 0) {
            const formKey = res.object.modelKey === "dcEbpayReleaseProcess"
              ? "dc_app_release" : res.object.formKey;
            this.formKey = formKey || null;
            this.otherProcess = false;
            this.modelKey = res.object.modelKey;
            this.initCommonStartFields(null);
            // 弹窗提示逻辑
            const visibleList = JSON.parse(
              sessionStorage.getItem("visibleList") || "[]"
            ) || [];
            if (visibleList.includes(this.modelKey)) {
              this.timeVisible = true;
            }

            if (formKey) {
              this.tableShow = formKey;
              this.header = data.name;
            }

            // 其他节点动态生成表单
            if (!formKey) {
              this.otherProcess = true;
              // 构建表单类型：
              // this.rule = []
              let descriptors = {};
              let properties = [];
              if (res.object.properties) {
                properties = JSON.parse(res.object.properties);
              }
              this.useTit = false; // add 2021-10-26
              let fkHasTit = false; // add 2021-10-26

              properties.forEach((e, i) => {
                // let a = fromDataRendering(e)
                // this.rule.push(a)

                let type = e.type;
                if (e.type == "long") {
                  type = "number";
                }

                if (e.type == "hide") {
                  type = "string";
                }

                descriptors[e.idField] = {
                  type: type,
                  label: e.name,
                  required: e.required,
                  message: e.placeholder,
                  textarea: e.textarea,
                  placeholder: e.placeholder,
                  hidden: e.hidden,
                  defaultValue: e.defaultValue,
                };
                if (e.idField === "title") {
                  fkHasTit = true;
                }

                if (e.type == "enum" && e.multiple) {
                  // 适配多选
                  descriptors[e.idField].type = "array";
                  descriptors[e.idField]["defaultField"] = {
                    type: "enum",
                    multiple: true,
                    enum: e.options.map((obj) => {
                      return obj.value;
                    }),
                    options: e.options,
                  };
                } else if (e.type == "enum" && !e.multiple) {
                  descriptors[e.idField]["enum"] = e.options.map((obj) => {
                    return obj.value;
                  });
                  descriptors[e.idField]["options"] = e.options;
                }

                if (e.type == "array") {
                  descriptors[e.idField].defaultField = {
                    type: "object",
                    fields: {},
                  };
                  let ArrayChildren = {};
                  e.children.forEach((j) => {
                    ArrayChildren[j.idField] = {
                      type: j.type,
                      label: j.name,
                      required: j.required,
                      message: j.placeholder,
                      textarea: j.textarea,
                      placeholder: j.placeholder,
                    };
                    if (j.type == "enum" && j.multiple) {
                      // 适配多选
                      ArrayChildren[j.idField].type = "array";
                      ArrayChildren[j.idField]["defaultField"] = {
                        type: "enum",
                        multiple: true,
                        enum: j.options.map((obj) => {
                          return obj.value;
                        }),
                        options: j.options,
                      };
                    } else if (j.type == "enum" && !j.multiple) {
                      ArrayChildren[j.idField]["enum"] = j.options.map(
                        (obj) => {
                          return obj.value;
                        }
                      );
                      ArrayChildren[j.idField]["options"] = j.options;
                    }
                  });
                  descriptors[e.idField].defaultField.fields = ArrayChildren;
                }
              });
              if (fkHasTit) {
                this.descriptors = descriptors;
              } else {
                // add 2021-10-26
                this.descriptors = {
                  title: {
                    type: "string",
                    label: "流程标题",
                    required: true,
                    message: "",
                    textarea: false,
                    placeholder: "",
                  },
                  ...descriptors,
                };
              }
              this.cont = properties;
            }
            this.loading = false;
            this.scheduleInjectCommonFields();
          } else {
            this.loading = false;
            this.$message.error(res.msg || res.message || "流程表单加载失败，请刷新重试");
          }
        })
        .catch(() => {
          this.loading = false;
          this.$message.error("流程表单加载失败，请刷新重试");
        });
    },

    /** 接收上传得文件 */
    _drop(obj) {
      if (obj.code == 0) {
        let self = this;
        self.disable = false;

        let data = obj.object;
        if (data.length != 0) {
          self.files = [];
          for (let i = 0; i < data.length; i++) {
            if (data[i].result) {
              self.$message.error(
                data[i].result +
                  "，请在上传列表中删除后尝试重新上传或联系管理员。"
              );
            } else {
              self.files.push(data[i]);
              setTimeout(() => {
                self.$message.success("上传文件成功" + "：" + data[i].fileName);
              }, 500);
            }
          }
        } else {
          self.files = [];
          self.$message.info("上传0个文件");
        }
      } else {
        self.disable = true;
        self.$message.error(obj.msg);
      }
    },

    /** 启动流程 processFormData */
    async processStart() {
      if (this.data["title"]) {
        this.titile = this.data["title"];
      }
      if (this.titile == "") {
        this.$message.warning("请输入标题");
        this.noTitle = false;
        return;
      }
      // this.icon_submit = 'el-icon-loading';
      const valid = await this.$refs["dynamic-form"].validate();
      if (valid) {
        let self = this;
        // 处理提交数据方便前端取出来
        let contValue = [{ status: "申请详情" }];
        for (let j in this.data) {
          if (j === "title") {
            continue;
          }
          //找出对应字段
          let iconData = this.cont.filter((e) => {
            return e.idField == j;
          })[0];

          let a = {
            id: iconData.idField,
            name: iconData.name,
            value: this.data[j],
          };
          // 时间戳转换
          if (iconData.type == "date") {
            if (a.value) {
              a.value = this.$moment(new Date(this.data[j])).format(
                "YYYY-MM-DD HH:mm:ss"
              );
            }
          } else if (iconData.type == "array") {
            // 嵌套表格数据组合
            a.value = "";

            a["children"] = this._isFordataFliter(
              iconData.children,
              this.data[j]
            );
          } else if (iconData.type == "upload") {
            // 嵌套表格数据组合
            a.files = [];
            a.type = "upload";
            if (this.files.length != 0) {
              this.files.forEach((item) => {
                a.files.push({ value: item.fileName, link: item.filePath });
              });
            }
          } else if (iconData.type == "hide") {
            a.type = "hide";
          } else {
            // 把数组改为字符串
            if (a.value instanceof Array) {
              a.value = this.data[j].join("、");
            }
          }
          contValue.push(a);
        }

        this.noTitle = true;
        self.disable = true;
        self
          .$post(self.baseURL + self.site.taskStart + "/" + this.modelId, {
            detail: JSON.stringify([contValue]),
            type: this.modelKey,
            userId: this.user_id,
            title: this.titile,
          })
          .then((res) => {
            if (res.code == 0) {
              this.descriptors = null;
              this.$message.success("发布成功");
              self.disable = false;
              // self.icon_submit = 'el-icon-check';
              self.$router.push({ name: "processMy" });
            } else {
              this.$message.error(res.msg);
              self.disable = false;
            }
          })
          .catch((err) => {
            this.$message.error("发布失败");
            self.disable = false;
          });
      }
    },

    _isFordataFliter(ajaxContChild, fromDataChild) {
      let childrenArray = [];
      fromDataChild.forEach((e) => {
        // 构建二维数组
        let mainFromData = [];
        for (let k in e) {
          // 逻辑与上面相同
          let iconData = ajaxContChild.filter((g) => g.idField == k)[0];
          let a = { id: iconData.idField, name: iconData.name, value: e[k] };
          if (iconData.type == "date") {
            a.value = this.$moment(new Date(e[k])).format(
              "YYYY-MM-DD HH:mm:ss"
            );
          }
          mainFromData.push(a);
        }
        childrenArray.push(mainFromData);
      });
      return childrenArray;
    },
    /**
     * 问题信息控制台显示
     * add 2021-11-20
     */
    errorInfo() {
      if (this.params) {
      }
    }, // errorInfo
  },
};
</script>

<style lang="scss" scoped>
.process {
  height: 100%;
}

.dynamic-main-left {
  padding: 10px;
  background-color: #ffffff;
  border: 1px solid #dfe6ec;
}

.dynamic-main-title-input {
  width: calc(100% - 60px);
}

.dynamic-main-header-title {
  padding: 10px;
  font-size: 16px;
  font-weight: 700;
  text-align: center;
  margin-bottom: 18px;
  background-color: #eef1f6;
}

.time_checked {
  float: right;
}
</style>
