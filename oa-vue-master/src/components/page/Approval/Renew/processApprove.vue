<template>
  <div
    class="detail content-main"
    v-loading="drawerLoading"
    element-loading-text="加载中"
    element-loading-spinner="el-icon-loading"
  >
    <div class="detail-header">
      <div class="detail-header-left">
        <div class="buttom-header">
          <el-button
            size="small"
            type="info"
            icon="el-icon-back"
            @click="returnView"
            >返 回</el-button
          >
          <el-button
            size="small"
            plain
            type="primary"
            icon="el-icon-error"
            @click="onterminate"
            >终止流程
          </el-button>
          <template v-if="modelKey !== 'subSystemOperation'">
            <el-button
              v-if="
                turn_down_btn &&
                (unlock == 'unlock' ||
                  unlock == 'delegate' ||
                  unlock == 'aotification')
              "
              size="small"
              type="warning"
              icon="el-icon-d-arrow-left"
              @click="turnDownView"
              >驳 回
            </el-button>
          </template>
          <el-button
            v-if="unlock == 'withdraw'"
            size="small"
            type="warning"
            icon="el-icon-d-arrow-left"
            @click="turnDownTask"
            >撤 回
          </el-button>
          <!-- TODO: -->
          <template v-if="release">
            <el-tooltip effect="dark" placement="left"
              ><!-- add 2022-07-29 -->
              <div slot="content">发布后点这里查看详情</div>
              <el-button
                style="float: right; margin-right: 32px"
                size="small"
                type="primary"
                :loading="published.loading"
                @click="showPublishedRelase"
                >发布详情</el-button
              >
            </el-tooltip>
          </template>
        </div>
        <el-dialog
          title="驳回流程"
          :visible.sync="turn_down_view"
          @close="resetForm('ruleForm')"
          :close-on-click-modal="false"
          center
          width="30%"
        >
          <el-form
            size="small"
            label-position="top"
            :model="ruleForm"
            :rules="rules"
            ref="ruleForm"
          >
            <el-form-item label="驳回节点" prop="taskIdAny">
              <el-select
                v-model="ruleForm.taskIdAny"
                placeholder="请选择驳回到哪一个节点"
                filterable
                style="width: 100%"
              >
                <el-option
                  v-for="item in turn_down_list"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
                >
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="驳回理由" prop="remark">
              <el-input
                v-model="ruleForm.remark"
                type="textarea"
                placeholder="请输入驳回理由"
              ></el-input>
            </el-form-item>
          </el-form>
          <div slot="footer" class="dialog-footer">
            <el-button
              size="small"
              type="info"
              icon="el-icon-close"
              @click="resetForm('ruleForm')"
              >关 闭</el-button
            >
            <el-button
              size="small"
              type="primary"
              icon="el-icon-check"
              @click="submitTurnDown('ruleForm')"
              >提 交
            </el-button>
          </div>
        </el-dialog>

        <table class="table">
          <tbody>
            <tr>
              <td class="td-name">流程标题</td>
              <td class="td-title" colspan="5" style="max-width: 800px">
                <span style="font-weight: 700">{{
                  scope.processApply.title
                }}</span>
              </td>
            </tr>
            <tr>
              <td class="td-name">流程编号</td>
              <td>
                <span class="text">{{ scope.processInstanceId }}</span>
                <!-- <el-button v-if="!finished" class="tag-read" size="small" type="text" icon="el-icon-document-copy" :data-clipboard-text="urltest" @click="copy">复制编号</el-button> -->
              </td>
              <td class="td-name">申请人</td>
              <td>
                <el-tag type="info" size="">{{
                  scope.processApply.userName
                }}</el-tag>
              </td>
              <td class="td-name">申请类型</td>
              <td>
                <el-tag type="info" size="">{{ scope.type }}</el-tag>
              </td>
            </tr>
            <tr>
              <td class="td-name">当前审批人</td>
              <td>
                <div
                  v-for="(item, udInd) in undertakeData"
                  class="detail-header-user"
                  style="max-width: 800px"
                  :key="'ud_' + udInd"
                >
                  <el-tag type="primary" v-for="key in item.users" :key="key">{{
                    key
                  }}</el-tag>
                </div>
              </td>
              <td class="td-name">当前审批节点</td>
              <td>
                <el-tag type="primary" size="" v-if="scope.name">{{
                  scope.name
                }}</el-tag>
              </td>
              <td class="td-name">申请时间</td>
              <td>
                {{ scope.processApply.applyTime }}
              </td>
            </tr>
            <tr>
              <td class="td-name">紧急度</td>
              <td>
                <span
                  v-if="displayUrgency"
                  :style="{ color: urgencyColor(displayUrgency), fontWeight: 600 }"
                >{{ displayUrgency }}</span>
                <span v-else>—</span>
              </td>
              <td class="td-name">期望完成时间</td>
              <td colspan="3">
                {{ displayExpectDate || '—' }}
              </td>
            </tr>
          </tbody>
        </table>
        <div class="end">
          <!-- <el-button v-if="roles == 'my' && finished == false" size="mini" type="info" plain icon="el-icon-switch-button"
            @click="onterminate">终止流程
          </el-button>
        

          <el-button v-else-if="roles == 'dl' && finished == false" size="mini" type="info" plain icon="el-icon-switch-button"
            @click="onterminate">终止流程
          </el-button>

          <el-button v-else-if="buttons.termination_btn && finished == false" size="mini" type="info" plain
            icon="el-icon-switch-button" @click="onterminate">终止流程
          </el-button> -->

          <!-- <el-button size="mini" type="info" plain icon="el-icon-switch-button"
            @click="onterminate">终止流程
          </el-button> -->
          <!-- <el-button  size="mini" type="info" plain icon="el-icon-switch-button"
            @click="onterminate">终止流程
          </el-button> -->
          <!-- <el-button  size="mini" type="info" plain
            icon="el-icon-switch-button" @click="onterminate">终止流程
          </el-button> -->
        </div>
      </div>
      <div class="detail-header-right">
        <div class="detail-header-img-box">
          <div class="detail-header-img" v-viewer>
            <img :src="alertimg" />
          </div>
          <div class="detail-header-img-text">点击图片查看流程模型</div>
        </div>
      </div>
    </div>
    <div v-if="modelKey !== 'subSystemOperation'" class="detail-content">
      <el-row :gutter="10">
        <el-col :span="12">
          <div class="detail-main relative">
            <div v-if="detailId == 'environment'" class="environment_img">
              <img
                v-if="detailName == '生产灰度'"
                src="../../../../assets/img/PRODGAY.png"
              />
              <img
                v-else-if="detailName == '预发灰度'"
                src="../../../../assets/img/UATGAY.png"
              />
              <img
                v-else-if="detailName == '生产环境' || detailName == '生产'"
                src="../../../../assets/img/PRO.png"
              />
              <img
                v-else-if="detailName == '预发环境' || detailName == '预发'"
                src="../../../../assets/img/UAT.png"
              />
              <img
                v-else-if="detailName == '压测环境' || detailName == '压测'"
                src="../../../../assets/img/UAT02.png"
              />
            </div>
            <el-button
              @click="showNode = true"
              type="primary"
              size="small"
              v-if="
                scope.processApply.type === 'zfServerOnlineProcess' &&
                nodeNameContent == '值班确认' &&
                editData.length
              "
              style="margin-bottom: 10px"
              >编辑机器配置</el-button
            >
            <detail :detail="detail" :process-key="modelKey" :entrance="authority">
              <template
                v-if="scope.processApply.type === 'ipAddWhiteProcess'"
                slot="extraHtml"
              >
                <div class="ip_result">
                  <el-button
                    @click="downImg"
                    v-if="isDownImg"
                    type="primary"
                    size="mini"
                    >下载图片</el-button
                  >
                </div>
              </template>
              <template
                v-if="scope.processApply.type === 'byteBaseProcess'"
                slot="extraHtml"
              >
                <div class="ip_result">
                  <el-button
                    @click="downImg"
                    v-if="isDownImg"
                    type="primary"
                    size="mini"
                    >下载图片</el-button
                  >
                </div>
              </template>
              <template
                v-if="scope.processApply.type === 'yanFaGongDanShenPi'"
                slot="extraHtml"
              >
                <div class="ip_result">
                  <el-button
                    @click="downImg"
                    v-if="isDownImg"
                    type="primary"
                    size="mini"
                    >下载图片</el-button
                  >
                </div>
              </template>
            </detail>
            <!-- 接单人填写本段预期完成时间（白名单流程展示；非接单节点置灰） -->
            <div
              v-if="!finished && modelId && showExpectCompleteTimeBox"
              class="node-expect-box"
            >
              <div class="node-expect-row">
                <span class="node-expect-label">预期完成时间 <span class="node-expect-opt">(非必填)</span></span>
                <el-date-picker
                  v-model="myExpectCompleteTime"
                  type="date"
                  size="small"
                  value-format="yyyy-MM-dd"
                  placeholder="选择预期完成时间"
                  style="width: 200px"
                  :disabled="!canEditExpectCompleteTime"
                  :clearable="false"
                  :editable="false"
                  :picker-options="expectCompleteTimePickerOptions"
                  @change="onExpectCompleteTimeChange"
                />
                <el-button
                  type="primary"
                  size="small"
                  icon="el-icon-check"
                  :loading="expectTimeSubmitting"
                  :disabled="!canEditExpectCompleteTime"
                  @click="submitExpectCompleteTime"
                >提交预期时间</el-button>
              </div>
              <div class="node-expect-hint">
                <template v-if="canEditExpectCompleteTime">
                  非必填：有需要则填本段预期完成时间（填了即视为负责本段），点「提交预期时间」单独提交本字段；不涉及本段可不填。
                </template>
                <template v-else>
                  仅接单环节可填写预期完成时间，当前节点不可编辑。
                </template>
              </div>
              <div v-if="nodeExpectTimes && nodeExpectTimes.length" class="node-expect-list">
                <div
                  v-for="(item, idx) in nodeExpectTimes"
                  :key="'net_' + idx"
                  class="node-expect-item"
                >
                  {{ item.userName }} · {{ item.taskName }} · {{ formatExpectDate(item.expectCompleteTime) }}
                </div>
              </div>
            </div>
          </div>

          <div
            style="margin-top: 10px"
            v-if="scope.processApply.type == 'domainOfflineProcess'"
          >
            <el-table
              v-loading="domainLoading"
              :data="offineDomainList"
              stripe
              border
              :header-cell-style="tableBgColor"
              size="small"
            >
              <el-table-column
                prop="domain"
                label="域名"
                align="center"
              ></el-table-column>
              <el-table-column prop="project" label="关联项目" align="center">
                <template slot-scope="scope">
                  <el-tag
                    size="small"
                    type="info"
                    style="margin: 0 0 5px 5px"
                    v-for="(item, index) in (scope.row.project || '').split(',')"
                    :key="index"
                    >{{ item }}
                  </el-tag>
                </template>
              </el-table-column>

              <el-table-column
                prop="tagGroup"
                label="关联标签分组"
                align="center"
              >
                <template slot-scope="scope">
                  <el-tag
                    size="small"
                    type="info"
                    style="margin: 0 0 5px 5px"
                    v-for="(item, index) in (scope.row.tagGroup || '').split(',')"
                    :key="index"
                    >{{ item }}
                  </el-tag>
                </template>
              </el-table-column>

              <el-table-column prop="tag" label="标签名称" align="center">
                <template slot-scope="scope">
                  <el-tag
                    size="small"
                    type="primary"
                    style="margin: 0 0 5px 5px"
                    v-for="(item, index) in (scope.row.tag || '').split(',')"
                    :key="index"
                    >{{ item }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <footer
            class="footer clearfix"
            v-if="scope.processApply.type == 'domainOfflineProcess'"
          >
            <div class="pagination">
              <el-pagination
                background
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
                :page-sizes="[10, 15, 20, 25]"
                :page-size="10"
                layout="total, sizes, prev, pager, next, jumper"
                :total="total"
              >
              </el-pagination>
            </div>
          </footer>

          <template v-if="modelKey === 'projectRequirementReview'">
            <el-row :gutter="10" :style="{ margin: '12px' }">
              <el-col
                :style="{
                  color: '#DA1D21',
                  fontSize: '24px',
                  fontWeight: 'bold',
                  textAlign: 'center',
                }"
              >
                运维价值观<br /><br />保障业务稳定&nbsp;注重运维安全&nbsp;提高工作效率&nbsp;优化运维成本<br /><br />
              </el-col>
            </el-row>
          </template>
        </el-col>
        <el-col :span="12">
          <!-- 审批操作 -->
          <div
            class="detail-main"
            v-if="
              unlock == 'unlock' ||
              unlock == 'delegate' ||
              unlock == 'aotification'
            "
          >
            <!-- 自动生成表单 -->
            <section v-if="!formKey && !modelKey">
              <dynamic-form
                @listenChild="_drop"
                v-if="descriptors"
                ref="dynamic-form"
                v-model="data"
                :descriptors="descriptors"
                :tips="tips"
                @specialChange="specialChange"
              >
                <template slot="operations">
                  <!-- 有发布和回滚按钮时 ，提交需再次确认 -->
                  <!-- <el-radio-group size="small" v-model="release_value" @change="jumpDirectRelease">
                    <el-radio-button v-for="item in release_List" :label="item.name" :key="item.name">
                      发布{{ item.name }}
                    </el-radio-button>
                  </el-radio-group> -->
                  <!-- release_List.length > 0 -->
                  <div
                    v-if="release_List.length > 0"
                    style="padding: 30px; text-align: center"
                  >
                    <el-button
                      type="primary"
                      v-for="item in release_List"
                      :label="item.name"
                      :key="item.name"
                      @click="jumpDirectRelease(item.name)"
                    >
                      发布{{ item.name }}
                    </el-button>
                  </div>
                  <!-- <span style="padding: 0 100px;"></span> -->

                  <el-button
                    size="small"
                    v-if="release_List.length == 0"
                    type="primary"
                    icon="el-icon-check"
                    :loading="disabled"
                    :disabled="disable"
                    @click="processStart"
                    >提 交
                  </el-button>

                  <el-button
                    v-if="release_List.length != 0"
                    size="small"
                    type="primary"
                    icon="el-icon-check"
                    :disabled="disabled"
                    :loading="disabled"
                    @click="onConfirm"
                    >提 交</el-button
                  >

                  <!-- <el-radio-group size="small" v-model="release_value" @change="handleJumpRelease">
                    <el-radio-button v-for="item in release_List" :label="item.name" :key="item.name">发布{{item.name}}</el-radio-button>
                  </el-radio-group> -->
                  <!-- <el-radio-group size="small" v-model="release_value" @change="handleJumpRelease3"> -->
                  <!-- <el-radio-group size="small" v-model="release_value" @change="directRelease3"> -->
                </template>
              </dynamic-form>
            </section>

            <!-- 服务器上线——（服务器创建、初始化、网络加白云锁端口） -->
            <!-- <section v-else-if="formKey == 'serviceInitForm' && modelKey == 'serverOnlineProcess'">
              <fwqsxForm :userId="user_id + ''" :modelId="modelId" :nodeName="nodeName" :detail="detail"
                         @operating="returnView"></fwqsxForm>
            </section> -->

            <!-- 专用出口映射节点自定义审批 -->
            <!-- <section v-else-if="formKey == 'executeForm' && modelKey == 'serviceWhiteningProcess'">
              <dkysForm :userId="user_id + ''" :modelId="modelId" :nodeName="nodeName" :detail="detail"
                        @operating="returnView"></dkysForm>
            </section> -->

            <!-- 运维需求工单节点自定义 -->
            <!-- <section v-else-if="formKey == 'YWxqGongdanCheck' && modelKey == 'yanFaGongDanShenPi'">
              <ywgdChoice :userId="user_id + ''" :modelId="modelId" :nodeName="nodeName" :detail="detail"
                          @operating="returnView"></ywgdChoice>
            </section> -->

            <!-- 运维需求工单节点自定义/二次审批 -->
            <!-- <section v-else-if="formKey == 'YWxqGongdanTwoCheck' && modelKey == 'yanFaGongDanShenPi'">
              <ywgdDate :userId="user_id + ''" :modelId="modelId" :nodeName="nodeName" :detail="detail"
                        @operating="returnView"></ywgdDate>
            </section> -->

            <!-- 域名自动购买流程审批一 -->
            <!-- <section v-else-if="formKey == 'domain_auto_buy_approve' && modelKey == 'domainAutoBuyProcess'">
              <dabaForm :userId="user_id + ''" :modelId="modelId" :nodeName="nodeName" :detail="detail"
                        @operating="returnView"></dabaForm>
            </section> -->

            <!-- 域名自动购买流程审批二 -->
            <!-- <section v-else-if="formKey == 'domainAutoBuyResult' && modelKey == 'domainAutoBuyProcess'">
              <dabrForm :userId="user_id + ''" :modelId="modelId" :nodeName="nodeName" :detail="detail"
                        @operating="returnView"></dabrForm>
            </section> -->

            <!-- 发布人员操作节点自定义 -->
            <!-- <section
                v-else-if="formKey == 'network_confirm' && (modelKey == 'appReleasePublishProcess' || modelKey == 'sysDeptAppReleaseProcess')">
              <publishForm :userId="user_id + ''" :modelId="modelId" :instanceId="instanceId" :nodeName="nodeName"
                           :modeType="scope.processApply.type" :detail="detail" @operating="returnView"></publishForm>
            </section> -->

            <!-- DBA组确认节点:主工单审批（之后考虑从头至尾的通用模型） 2021-10-18 -->
            <!-- <section v-else-if="formKey == 'dbaGroupConfirmForm' && modelKey == 'dbaZhuGongDanShenPi'">
              <dbaGdspForm :userId="user_id + ''" :modelId="modelId" :nodeName="nodeName" :detail="detail"
                           :allDetail="allDetail" @operating="returnView"></dbaGdspForm>
            </section> -->
            <!-- DBA组确认节点:处理人节点（之后考虑从头至尾的通用模型） 2021-10-18 -->
            <!-- <section v-else-if="formKey == 'dbaGroupHandlerForm' && modelKey == 'dbaZhuGongDanShenPi'">
              <clrjdForm :userId="user_id + ''" :modelId="modelId" :nodeName="nodeName" :detail="detail"
                         :allDetail="allDetail" @operating="returnView"></clrjdForm>
            </section> -->
            <!-- 通用前端定制节点 2021-10-27 -->
            <!-- <section v-else-if="modelKey === 'subSystemOperation'">
              <subSysForm :userId="user_id + ''" :modelKey="modelKey" :formKey="formKey" :modelId="modelId"
                          :instanceId="instanceId" :nodeName="nodeName" :detail="detail" :allDetail="allDetail"
                          @operating="returnView"></subSysForm>
            </section> -->
            <!-- <section v-else>
              <nodeForm :userId="user_id + ''" :modelKey="modelKey" :formKey="formKey" :modelId="modelId"
                        :nodeName="nodeName" :detail="detail" :allDetail="allDetail" @operating="returnView"></nodeForm>
            </section> -->
            <section v-else>
              <component
                :is="which_to_show"
                :userId="user_id + ''"
                :modelKey="modelKey"
                :formKey="formKey"
                :modelId="modelId"
                :nodeName="nodeName"
                :detail="detail"
                @operating="tryReturnView"
                :allDetail="allDetail"
                :instanceId="instanceId"
                :modeType="scope.processApply.type"
                :category="category"
              >
              </component>
            </section>
          </div>

          <!-- 流程节点 -->
          <div class="detail-main" v-if="bignContent.length > 1">
            <el-timeline :reverse="true">
              <el-timeline-item
                v-for="(item, bcInd) in bignContent.slice(1)"
                :timestamp="item.status"
                placement="top"
                :key="'bc_' + bcInd"
              >
                <el-card>
                  <div class="card-title">
                    <div class="card-title-row">
                      <div class="card-title-name">审批人员</div>
                      <div class="card-row-border"></div>
                      <div class="card-title-text">
                        <el-tag type="primary">{{ item.userName }}</el-tag>
                      </div>
                    </div>
                    <div class="card-title-row">
                      <div class="card-title-name">审批时间</div>
                      <div class="card-row-border"></div>
                      <div class="card-title-text">{{ item.operateTime }}</div>
                    </div>
                  </div>

                  <div class="card-title">
                    <div class="card-title-row">
                      <div class="card-title-name">审批用时</div>
                      <div class="card-row-border"></div>
                      <div class="card-title-text">{{ item.useTime }}</div>
                    </div>
                  </div>

                  <div class="card-row">
                    <template v-for="(row, index) in item.detail.slice(1)">
                      <!-- 有 children -->
                      <div
                        v-if="row.children"
                        class="card-children"
                        :key="index"
                      >
                        <div
                          class="card-item-children"
                          :class="
                            row.children.length === 1
                              ? 'card-item-children-one'
                              : ''
                          "
                          v-for="(oneFloorItem, ofInd) in row.children"
                          :key="'of_' + ofInd"
                        >
                          <div
                            class="card-item-children-row"
                            v-for="(twoFloorItem, tfInd) in oneFloorItem"
                            :key="'tf_' + tfInd"
                          >
                            <div class="card-item-children-info">
                              {{ twoFloorItem.name }}
                            </div>
                            <div class="card-item-children-info">
                              <div
                                v-if="typeof twoFloorItem.value == 'boolean'"
                              >
                                <el-tag
                                  v-if="twoFloorItem.value"
                                  type="success"
                                  size="mini"
                                  >是</el-tag
                                >
                                <el-tag v-else type="danger" size="mini"
                                  >否</el-tag
                                >
                                <span
                                  v-if="twoFloorItem.addi"
                                  style="margin-left: 18px"
                                  ><!-- 是否存在附加信息 2021-12-08 -->
                                  {{ twoFloorItem.addi }}
                                </span>
                              </div>
                              <div v-else-if="twoFloorItem.label">
                                {{ twoFloorItem.label }}
                              </div>
                              <div
                                v-else
                                class="row-html"
                                v-html="twoFloorItem.value"
                              ></div>
                            </div>
                          </div>
                        </div>
                      </div>
                      <!-- 是fulltext 2021-11-19 -->
                      <div
                        v-else-if="row.fulltext"
                        class="card-single-row"
                        :key="index"
                      >
                        <div class="single-row-name">{{ row.name }}wwee</div>
                        <div class="card-row-border"></div>
                        <div class="single-fulltext">
                          <div
                            :id="'ft_menu_' + row.id"
                            style="height: 0 !important; display: hidden"
                          ></div>
                          <div
                            :id="'ft_cont_' + row.id"
                            v-html="row.value"
                          ></div>
                          <!-- 下为主动出发富文本生成 -->
                          {{ initFulltext(row.id) }}
                        </div>
                      </div>

                      <!-- 是子表单，当前先处理为简单的复制代码 2021-11-19 -->
                      <template
                        v-else-if="
                          row.tp === 'subForm' || row.tp === 'subFormStart'
                        "
                      >
                        <div
                          class="card-single-row single-row-tit"
                          :key="'sft_' + index"
                        >
                          {{ row.name }} - 改
                          <i
                            :class="
                              row.noShow
                                ? 'el-icon-arrow-up'
                                : 'el-icon-arrow-down'
                            "
                            style="margin-left: 24px"
                            @click="changeSubShow(row)"
                          ></i>
                        </div>
                        <!-- 子表单标题 -->
                        <div
                          class="card-row"
                          :style="{ display: row.noShow ? '' : 'none' }"
                          :key="'sfc_' + index"
                        >
                          <template v-for="(subRow, subInd) in row.value">
                            <!-- 当前先处理为简单的复制代码，之后在考虑使用qian 2021-11-19 -->

                            <!-- 有 children -->
                            <div
                              v-if="subRow.children"
                              class="card-children"
                              :key="subInd"
                            >
                              <div
                                class="card-item-children"
                                :class="
                                  subRow.children.length === 1
                                    ? 'card-item-children-one'
                                    : ''
                                "
                                v-for="(oneFloorItem, ofInd) in subRow.children"
                                :key="'of_' + ofInd"
                              >
                                <div
                                  class="card-item-children-row"
                                  v-for="(twoFloorItem, tfInd) in oneFloorItem"
                                  :key="'tf_' + tfInd"
                                >
                                  <div class="card-item-children-info">
                                    {{ twoFloorItem.name }}
                                  </div>
                                  <div class="card-item-children-info">
                                    <div
                                      v-if="
                                        typeof twoFloorItem.value == 'boolean'
                                      "
                                    >
                                      <el-tag
                                        v-if="twoFloorItem.value"
                                        type="success"
                                        size="mini"
                                        >是</el-tag
                                      >
                                      <el-tag v-else type="danger" size="mini"
                                        >否</el-tag
                                      >
                                      <span
                                        v-if="twoFloorItem.addi"
                                        style="margin-left: 18px"
                                        ><!-- 是否存在附加信息 2021-12-08 -->
                                        {{ twoFloorItem.addi }}
                                      </span>
                                    </div>
                                    <div v-else-if="twoFloorItem.label">
                                      {{ twoFloorItem.label }}
                                    </div>
                                    <div
                                      v-else
                                      class="row-html"
                                      v-html="
                                        (twoFloorItem.value === true ||
                                          twoFloorItem.value === false) &&
                                        twoFloorItem.vid
                                          ? twoFloorItem.vid
                                          : twoFloorItem.value
                                      "
                                    ></div>
                                  </div>
                                </div>
                              </div>
                            </div>
                            <!-- 是fulltext 2021-11-19 -->
                            <div
                              v-else-if="subRow.fulltext"
                              class="card-single-row"
                              :key="subInd"
                            >
                              <div class="single-row-name">
                                {{ subRow.name }}1122
                              </div>
                              <div class="card-row-border"></div>
                              <div class="single-fulltext">
                                <div
                                  :id="'ft_menu_' + subRow.id"
                                  style="height: 0 !important; display: hidden"
                                ></div>
                                <div
                                  :id="'ft_cont_' + subRow.id"
                                  v-html="subRow.value"
                                ></div>
                                <!-- 下为主动出发富文本生成 -->
                                {{ initFulltext(subRow.id) }}
                              </div>
                            </div>
                            <!-- 其他 -->
                            <div v-else class="card-row-list" :key="subInd">
                              <div class="card-row-name">{{ subRow.name }}</div>
                              <div class="card-row-border"></div>
                              <div class="card-row-text">
                                <div v-if="typeof subRow.value == 'boolean'">
                                  <el-tag
                                    v-if="subRow.value"
                                    type="success"
                                    size="small"
                                    >是</el-tag
                                  >
                                  <el-tag v-else type="info" size="small"
                                    >否</el-tag
                                  >
                                  <span
                                    v-if="subRow.addi"
                                    style="margin-left: 18px"
                                    ><!-- 是否存在附加信息 2021-12-08 -->
                                    {{ subRow.addi }}
                                  </span>
                                </div>
                                <div
                                  v-else-if="
                                    subRow.id == 'upload' ||
                                    subRow.type == 'upload' ||
                                    subRow.tp === 'upload' ||
                                    (subRow.files && subRow.files.length)
                                  "
                                >
                                  <div v-if="!subRow.files">
                                    <el-tooltip
                                      effect="dark"
                                      content="点击下载"
                                      placement="right-end"
                                    >
                                      <el-link
                                        @click="
                                          onDownloadfile(
                                            subRow.link,
                                            subRow.value
                                          )
                                        "
                                        type="primary"
                                      >
                                        {{ subRow.value }}
                                      </el-link>
                                    </el-tooltip>
                                  </div>
                                  <div
                                    v-else
                                    v-for="(file, fInd) in subRow.files"
                                    :key="'f_' + fInd"
                                  >
                                    <el-tooltip
                                      effect="dark"
                                      content="点击下载"
                                      placement="right-end"
                                    >
                                      <el-link
                                        @click="
                                          onDownloadfile(file.link, file.value)
                                        "
                                        type="primary"
                                      >
                                        {{ file.value }}
                                      </el-link>
                                    </el-tooltip>
                                  </div>
                                </div>
                                <div
                                  v-else-if="
                                    subRow.value &&
                                    typeof subRow.value === 'string' &&
                                    subRow.value.indexOf('T') !== -1 &&
                                    subRow.value.indexOf('+') !== -1 &&
                                    subRow.value.indexOf('-') !== -1 &&
                                    subRow.value.indexOf(':') !== -1
                                  "
                                  class="row-html"
                                >
                                  {{ subRow.value | gmtToNor }}
                                </div>
                                <!-- 暂定认为标准时间处理 add 2021-10-15 -->
                                <div v-else class="row-html">
                                  {{ subRow.show ? subRow.show : subRow.value }}
                                </div>
                              </div>
                            </div>
                          </template>
                        </div>
                      </template>
                      <!-- 其他 -->
                      <div v-else class="card-row-list" :key="index">
                        <div class="card-row-name">{{ row.name }}</div>
                        <div class="card-row-border"></div>
                        <div class="card-row-text">
                          <div v-if="typeof row.value == 'boolean'">
                            <el-tag v-if="row.value" type="success" size="small"
                              >是</el-tag
                            >
                            <el-tag v-else type="info" size="small">否</el-tag>
                            <span v-if="row.addi" style="margin-left: 18px"
                              ><!-- 是否存在附加信息 2021-12-08 -->
                              {{ row.addi }}
                            </span>
                          </div>
                          <div
                            v-else-if="
                              row.id == 'upload' ||
                              row.type == 'upload' ||
                              row.tp === 'upload' ||
                              (row.files && row.files.length)
                            "
                          >
                            <div v-if="!row.files">
                              <el-tooltip
                                effect="dark"
                                content="点击下载"
                                placement="right-end"
                              >
                                <el-link
                                  @click="onDownloadfile(row.link, row.value)"
                                  type="primary"
                                  >{{ row.value }}
                                </el-link>
                              </el-tooltip>
                            </div>
                            <div
                              v-else
                              v-for="(file, fInd) in row.files"
                              :key="'f_' + fInd"
                            >
                              <el-tooltip
                                effect="dark"
                                content="点击下载"
                                placement="right-end"
                              >
                                <el-link
                                  @click="onDownloadfile(file.link, file.value)"
                                  type="primary"
                                  >{{ file.value }}
                                </el-link>
                              </el-tooltip>
                            </div>
                          </div>
                          <div
                            v-else-if="
                              row.value &&
                              typeof row.value === 'string' &&
                              row.value.indexOf('T') !== -1 &&
                              row.value.indexOf('+') !== -1 &&
                              row.value.indexOf('-') !== -1 &&
                              row.value.indexOf(':') !== -1
                            "
                            class="row-html"
                          >
                            {{ row.value | gmtToNor }}
                          </div>
                          <!-- 暂定认为标准时间处理 add 2021-10-15 -->
                          <div v-else class="row-html">
                            {{ row.show ? row.show : row.value }}
                          </div>
                        </div>
                      </div>
                    </template>
                  </div>
                  <!-- card-row -->
                </el-card>
              </el-timeline-item>
            </el-timeline>
          </div>
        </el-col>
      </el-row>
    </div>
    <div v-else class="detail-content">
      <section>
        <subSysForm
          :userId="user_id + ''"
          :modelKey="modelKey"
          :formKey="formKey"
          :modelId="modelId"
          :instanceId="instanceId"
          :nodeName="nodeName"
          :detail="detail"
          :allDetail="allDetail"
          @operating="tryReturnView"
        >
        </subSysForm>
      </section>
    </div>

    <el-dialog
      title="发布详情"
      width="calc(100% - 480px)"
      style="max-height: 98vh"
      :visible.sync="published.show"
    >
      <el-table :data="published.datas" height="66vh">
        <!-- <el-table-column type="selection" align="center" width="55"></el-table-column> -->
        <el-table-column prop="projectName" label="项目" width="80px">
        </el-table-column>
        <el-table-column
          prop="environment"
          label="发布环境"
          align="center"
          width="80px"
        >
        </el-table-column>
        <el-table-column prop="jobName" label="应用名"></el-table-column>
        <el-table-column label="分组" width="160px">
          <template slot-scope="scope">
            <template v-if="scope.row.groupName">
              {{ scope.row.groupName }}
            </template>
            <template v-else-if="scope.row.groupVO">
              <template v-for="(group, gind) in scope.row.groupVO"
                >{{ group.groupName
                }}{{ scope.row.groupVO.length - 1 > gind ? "," : "" }}</template
              >
            </template>
          </template>
        </el-table-column>
        <el-table-column label="发布节点" align="center" width="240px">
          <template slot-scope="scope">
            <template v-if="!scope.row.cbList"> --- </template>
            <template v-else-if="scope.row.cbList.length < 5">
              <template v-for="(cb, cbInd) in scope.row.cbList">
                <el-tag
                  :key="'cb_' + cbInd"
                  type="info"
                  effect="plain"
                  size="mini"
                  >{{ cb }}</el-tag
                >{{ cbInd >= scope.row.cbList.length - 1 ? "" : " , " }}
              </template>
            </template>
            <template v-else>
              <el-popover placement="right" width="400" trigger="hover">
                <template v-for="(cb, cbInd) in scope.row.cbList">
                  <el-tag
                    :key="'cb_' + cbInd"
                    type="info"
                    effect="plain"
                    size="mini"
                    >{{ cb }}</el-tag
                  >{{ cbInd >= scope.row.cbList.length - 1 ? "" : " , " }}
                </template>
                <template
                  v-for="(cb, cbInd) in scope.row.cbList"
                  slot="reference"
                >
                  <el-tag
                    v-if="cbInd < 4"
                    :key="'cb_' + cbInd"
                    type="info"
                    effect="plain"
                    size="mini"
                    >{{ cb }}</el-tag
                  >{{ cbInd >= 3 ? "" : " , " }}
                </template>
              </el-popover>
            </template>
          </template>
        </el-table-column>
        <el-table-column
          prop="operator"
          align="center"
          label="节点数量"
          width="120px"
        >
          <template slot-scope="scope">
            <span v-if="scope.row.cbList && scope.row.cbList.length">{{
              scope.row.cbList.length
            }}</span>
            <span v-else>--</span>
          </template>
        </el-table-column>
        <el-table-column
          prop="operator"
          label="操作人"
          width="120px"
        ></el-table-column>
        <el-table-column
          prop="startTime"
          align="center"
          label="发布时间"
          width="140px"
        ></el-table-column>
        <el-table-column
          prop="useTime"
          label="耗时"
          align="center"
          width="100px"
        >
          <template slot-scope="scope">
            <div style="width: 100%; text-align: right">
              {{
                scope.row.useTime || scope.row.useTime === 0
                  ? scope.row.useTime + "秒"
                  : "执行中"
              }}
            </div>
          </template>
        </el-table-column>
        <el-table-column align="center" label="重新发布" width="120">
          <template slot-scope="scope">
            <!-- <el-button type="text" @click="openDetail(scope.row)" size="mini" icon="el-icon-info">详情</el-button> -->
            <el-button
              type="primary"
              v-if="scope.row.currentUndertakeStatus"
              size="mini"
              @click="jumpDirectRelease2(scope.row)"
            >
              重新发布
            </el-button>
          </template>
        </el-table-column>
        <el-table-column
          prop="publishStatus"
          label="状态"
          align="center"
          width="80px"
        >
          <template slot-scope="scope">
            <div>
              <div v-if="scope.row.publishStatus == 'SUCCESS'">
                <el-tooltip
                  class="item"
                  effect="dark"
                  content="成功"
                  placement="top-start"
                >
                  <el-button
                    type="success"
                    size="mini"
                    icon="el-icon-check"
                    circle
                  ></el-button>
                </el-tooltip>
              </div>
              <div v-else-if="scope.row.publishStatus == 'ABORTED'">
                <el-tooltip
                  class="item"
                  effect="dark"
                  content="终止"
                  placement="top-start"
                >
                  <el-button
                    type="warning"
                    size="mini"
                    icon="el-icon-minus"
                    circle
                  ></el-button>
                </el-tooltip>
              </div>
              <div v-else-if="scope.row.publishStatus == 'FAILURE'">
                <el-tooltip
                  class="item"
                  effect="dark"
                  content="失败"
                  placement="top-start"
                >
                  <el-button
                    type="danger"
                    size="mini"
                    icon="el-icon-close"
                    circle
                  ></el-button>
                </el-tooltip>
              </div>
              <div v-else-if="scope.row.publishStatus == 'queued'">
                <el-tooltip
                  class="item"
                  effect="dark"
                  content="队列中"
                  placement="top-start"
                >
                  <el-button
                    type="primary"
                    :loading="true"
                    size="mini"
                    circle
                  ></el-button>
                </el-tooltip>
              </div>
              <div v-else-if="scope.row.publishStatus == 'un_publish'">
                <el-tooltip
                  class="item"
                  effect="dark"
                  content="未发布"
                  placement="top-start"
                >
                  <el-button
                    type="info"
                    icon="el-icon-warning-outline"
                    size="mini"
                    circle
                  ></el-button>
                </el-tooltip>
              </div>
              <div v-else>
                <el-tooltip
                  class="item"
                  effect="dark"
                  content="发布中"
                  placement="top-start"
                >
                  <el-button
                    type="primary"
                    :loading="true"
                    size="mini"
                    circle
                  ></el-button>
                </el-tooltip>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="80px">
          <template slot-scope="scope">
            <div class="">
              <a style="color: #13c2c2" @click="handleUpdetail(scope.row)"
                >详情日志</a
              >
            </div>
            <div class="" v-if="scope.row.publishing && scope.row.canCancelPublish">
              <a style="color: #13c2c2" @click="stopProcesse(scope.row)">终止</a>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 日志 -->
    <el-dialog
      title="发布详情日志"
      width="calc(100% - 480px)"
      style="max-height: 98vh"
      :visible.sync="logdetail.show"
    >
      <component
        v-if="logdetail.show"
        :is="logdetail.comp"
        :mode_id="logdetail.id"
      >
      </component>
    </el-dialog>
    <el-dialog title="编辑机器配置" width="900px" :visible.sync="showNode">
      <div class="list-box">
        <div class="editItem" v-for="(item, index) in editData" :key="index">
          <div class="item-node" v-for="(item1, index1) in item" :key="index1">
            <div class="left-text">
              <span v-if="item1.tag" style="color: red">*</span>
              <span>{{ item1.name }}</span>
            </div>
            <div v-if="item1.id == 'CPU'" style="flex: 1">
              <el-input v-model.trim="item1.value" :placeholder="item1.name">
                <template slot="append">核</template>
              </el-input>
            </div>
            <div v-else-if="item1.id == 'ram'" style="flex: 1; flex-shrink: 0">
              <el-input v-model.trim="item1.value" :placeholder="item1.name">
                <template slot="append">GB</template>
              </el-input>
            </div>
            <div v-else-if="item1.id == 'disk'" style="flex: 1">
              <div
                v-for="(disk, num) of item1.disk"
                :key="num"
                class="disk-item"
              >
                <div>
                  <el-input
                    placeholder="请输入磁盘大小"
                    v-model="disk.number"
                    oninput="value=value.replace(/[^\d]/g,'')"
                    style="margin-bottom: 5px"
                  >
                    <el-select
                      v-model="disk.type"
                      slot="prepend"
                      placeholder="请选择"
                      style="width: 80px"
                    >
                      <el-option label="HDD" value="HDD"></el-option>
                      <el-option label="SSD" value="SSD"></el-option>
                    </el-select>
                    <el-select
                      v-model="disk.size"
                      slot="append"
                      placeholder="请选择"
                      style="width: 80px"
                    >
                      <el-option label="G" value="G"></el-option>
                      <el-option label="T" value="T"></el-option>
                    </el-select>
                  </el-input>
                </div>
                <div style="margin-left: 5px">
                  <el-tooltip
                    effect="dark"
                    content="添加一个硬盘"
                    placement="top"
                  >
                    <el-button
                      v-if="disk.add"
                      type="primary"
                      icon="el-icon-circle-plus-outline"
                      @click="handleAddDisk(item1.disk, num)"
                      circle
                    >
                    </el-button>
                  </el-tooltip>

                  <el-tooltip
                    effect="dark"
                    content="删除一个硬盘"
                    placement="top"
                  >
                    <el-button
                      v-if="disk.delete"
                      type="danger"
                      icon="el-icon-delete"
                      @click="handleDeleteDisk(item1.disk, num)"
                      circle
                    ></el-button>
                  </el-tooltip>
                </div>
              </div>
            </div>
            <div v-else-if="item1.id == 'plateform'" style="flex: 1">
              <el-select
                v-model="item1.value"
                :placeholder="item1.name"
                filterable
                allow-create
                default-first-option
                style="width: 100%"
              >
                <el-option
                  v-for="item in plateformOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                >
                </el-option>
              </el-select>
            </div>
            <div v-else-if="item1.id == 'number'" style="flex: 1">
              <el-input v-model.trim="item1.value" :placeholder="item1.name">
                <template slot="append">台</template>
              </el-input>
            </div>
            <div v-else-if="item1.id == 'area'" style="flex: 1">
              <el-select
                v-model="item1.value"
                :placeholder="item1.name"
                filterable
                allow-create
                default-first-option
                style="width: 100%"
              >
                <el-option
                  v-for="item in areaOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                >
                </el-option>
              </el-select>
            </div>
            <div v-else-if="item1.id == 'system'" style="flex: 1">
              <el-select
                v-model="item1.value"
                :placeholder="item1.name"
                filterable
                allow-create
                default-first-option
                style="width: 100%"
              >
                <el-option
                  v-for="item in systemOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                >
                </el-option>
              </el-select>
            </div>
            <div style="flex: 1" v-else>
              <el-input
                v-model.trim="item1.value"
                :placeholder="item1.name"
              ></el-input>
            </div>
          </div>
        </div>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="showNode = false">取 消</el-button>
        <el-button type="primary" @click="editNodeData">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import style from "@/styles/variables.scss";
import E from "wangeditor"; // add 2021-11-19
import { getSocket } from "@/utils/webSocket";
import {
  canEditExpectCompleteTime,
  isExpectCompleteTimeProcess,
  shouldHideDisabledComplete,
  shouldHideApproveExpectComplete,
} from "./expectCompleteTimeRules";
import { EXPECT_BY_PROCESS } from "../../Drawer/commonProcessFields";
import { parseTime } from "@/utils/validate";
const { normalizeAppointmentFieldNames } = require("@/utils/appointmentField");
export default {
  components: {
    detail: () => import("../../Process/detail/detail"),
    dkysForm: () => import("./dkysForm"),
    fwqsxForm: () => import("./fwqsxForm"),
    fwqsxForm2303: () => import("./fwqsxForm2303"),
    publishForm: () => import("./publishForm"),
    ywgdChoice: () => import("./ywgdChoice"),
    ywgdDate: () => import("./ywgdDate"),
    dabaForm: () => import("./dabaForm"),
    dabrForm: () => import("./dabrForm"),
    ymzdgmpzForm: () => import("./ymzdgmpzForm"), // add 2023-04-18
    ymzdgmpzCheckAccept: () => import("./ymzdgmpzCheckAccept"), // add 2023-09-20
    // "ymzdgmpzCeshiForm":()=>import("./ymzdgmpzCeshiForm"), // add 2023-08-14
    ymzdgmpzPlanForm: () => import("./ymzdgmpzPlanForm"), // add 2023-05-26
    dbaGdspForm: () => import("./dba/gdspForm"),
    clrjdForm: () => import("./dba/clrjdForm"),
    nodeForm: () => import("./nodeForm"),
    subSysForm: () => import("./subSysForm"),
    processPublishDetail: () => import("./processPublishDetail"),
  },
  data() {
    return {
      plateformOptions: [
        {
          value: "台湾机房",
          label: "台湾机房",
        },
        {
          value: "日本机房",
          label: "日本机房",
        },
        {
          // add 2024-04-08
          value: "香港机房",
          label: "香港机房",
        },
        {
          value: "小院机房",
          label: "小院机房",
        },
        {
          value: "阿里云",
          label: "阿里云",
        },
        {
          value: "谷歌云",
          label: "谷歌云",
        },
        {
          value: "微软云",
          label: "微软云",
        },
        {
          value: "华为云",
          label: "华为云",
        },
        {
          value: "腾讯云",
          label: "腾讯云",
        },
        {
          value: "亚马逊云",
          label: "亚马逊云",
        },
        {
          // add 2023-03-02
          value: "其他",
          label: "其他",
        },
      ],
      areaOptions: [
        {
          value: "香港",
          label: "香港",
        },
        {
          value: "台湾",
          label: "台湾",
        },
        {
          value: "深圳",
          label: "深圳",
        },
        {
          value: "日本",
          label: "日本",
        },
        {
          value: "新加坡",
          label: "新加坡",
        },
        {
          value: "菲律宾",
          label: "菲律宾",
        },
      ],
      systemOptions: [
        {
          value: "CentOS 8.0",
          label: "CentOS 8.0",
        },
        {
          value: "CentOS 7.8",
          label: "CentOS 7.8",
        },
        {
          value: "CentOS 7.9",
          label: "CentOS 7.9",
        },
        {
          value: "CentOS 7.7",
          label: "CentOS 7.7",
        },
        {
          value: "CentOS 7.6",
          label: "CentOS 7.6",
        },
        {
          value: "CentOS 7.5",
          label: "CentOS 7.5",
        },
        {
          value: "CentOS 7.4",
          label: "CentOS 7.4",
        },
        {
          value: "Rocky 9.6",
          label: "Rocky 9.6",
        },
        {
          value: "Windows Server 2019",
          label: "Windows Server 2019",
        },
        {
          value: "Windows Server 2016",
          label: "Windows Server 2016",
        },
        {
          value: "Windows Server 2012",
          label: "Windows Server 2012",
        },
        {
          value: "Ubuntu 18.04",
          label: "Ubuntu 18.04",
        },
        {
          value: "Ubuntu 16.04",
          label: "Ubuntu 16.04",
        },
      ],
      user_id: "", // add 2023-01-25
      user_name: "", // add 2023-01-25
      logdetail: {
        show: false,
        id: "",
        comp: "",
      },
      page: 1,
      size: 10,
      total: 0,
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      scope: "",
      roles: "",
      buttons: "",
      urltest: "",
      alertimg: "",
      bignContent: [],
      finished: false,
      detailId: null,
      detailName: null,
      cycleId: null,
      cycleName: null,
      domainLoading: true,
      drawerLoading: true,

      detail: [],
      allDetail: {}, // add 2021-10-18
      authority: "Approve",
      undertakeData: [],

      files: [],
      data: {},
      disable: false,
      disabled: false,
      descriptors: {},
      /** 定制化表单 */
      formKey: null,
      modelKey: null,
      myExpectCompleteTime: "",
      nodeExpectTimes: [],
      expectTimeSubmitting: false,

      release: false,
      release_value: "",
      release_List: [],
      offineDomainList: [],
      instanceId: "",

      turn_down_btn: false,
      turn_down_view: false,
      turn_down_list: [],
      ruleForm: {
        taskId: "",
        taskIdAny: "",
        remark: "",
      },
      rules: {
        taskIdAny: [
          {
            required: true,
            message: "请选择驳回到哪一个节点",
            trigger: "blur",
          },
        ],
        remark: [
          { required: true, message: "请输入驳回理由", trigger: "blur" },
        ],
      },
      fulltextObj: {
        // add 2021-11-19
      },
      tips: {
        // add 2021-12-10
        hasRollback: "", // 是否存在非回滚提示信息 add 2021-12-10
      },
      published: {
        // add 2022-07-15
        loading: false,
        show: false,
        datas: [], // 数据列表
      },
      visibleTip: false,
      wsSocket: null,
      category: "",
      nodeNameContent: "",
      showNode: false,
      editData: [],
    };
  },
  // TDODO 页面init初始化操作
  async created() {
    this.initPagedata();
  }, // created
  /**
   * 2021-11-19
   */
  beforeDestroy() {
    // 销毁编辑器
    // this.wsSocket.onclose()
    if (this.wsSocket) {
      this.wsSocket.close();
      this.wsSocket = null;
    }
    if (this.fulltextObj) {
      for (let key in this.fulltextObj) {
        let ft = this.fulltextObj[key];
        if (ft) {
          if (ft.destroy) {
            ft.destroy();
          }
          delete this.fulltextObj[key];
        }
      }
    }
  }, // beforeDestroy
  computed: {
    expectProcessName() {
      return (this.scope && this.scope.type) || "";
    },
    expectModelKey() {
      return (
        (this.scope &&
          this.scope.processApply &&
          this.scope.processApply.type) ||
        this.modelKey ||
        ""
      );
    },
    expectTaskName() {
      return (this.scope && this.scope.name) || "";
    },
    canEditExpectCompleteTime() {
      return canEditExpectCompleteTime(
        this.expectProcessName,
        this.expectModelKey,
        this.expectTaskName
      );
    },
    showExpectCompleteTimeBox() {
      // 仅白名单流程展示
      if (
        !isExpectCompleteTimeProcess(
          this.expectProcessName,
          this.expectModelKey
        )
      ) {
        return false;
      }
      // 运维需求工单等：审批页任意节点都不展示
      if (
        shouldHideApproveExpectComplete({
          processName: this.expectProcessName,
          modelKey: this.expectModelKey,
        })
      ) {
        return false;
      }
      // hideDisabledComplete：非接单节点不展示置灰框（SSO 临时权限等）
      if (
        shouldHideDisabledComplete({
          processName: this.expectProcessName,
          modelKey: this.expectModelKey,
        }) &&
        !this.canEditExpectCompleteTime
      ) {
        return false;
      }
      return true;
    },
    displayUrgency() {
      const apply = this.scope && this.scope.processApply;
      const fromApply = apply && apply.urgency;
      const fromDetail =
        this.startFormField("urgency") || this.startFormFieldByName("紧急度");
      const val = fromApply || fromDetail || "";
      if (val) return val;
      if (
        isExpectCompleteTimeProcess(this.expectProcessName, this.expectModelKey)
      ) {
        return "中";
      }
      return "";
    },
    displayExpectDate() {
      const apply = this.scope && this.scope.processApply;
      const col = this.formatExpectDate(apply && apply.expectDate);
      if (col) return col;
      const fromDetail =
        this.startFormField("expectDate") ||
        this.startFormField("expectTime") ||
        this.startFormFieldByName("期望时间");
      if (fromDetail) {
        if (/^\d{4}-\d{2}-\d{2}/.test(fromDetail)) {
          return this.formatExpectDate(fromDetail);
        }
        return fromDetail;
      }
      if (
        isExpectCompleteTimeProcess(this.expectProcessName, this.expectModelKey)
      ) {
        return EXPECT_BY_PROCESS;
      }
      return "";
    },
    expectCompleteTimePickerOptions() {
      const self = this;
      return {
        disabledDate(time) {
          return self.isExpectCompleteTimeBeforeToday(time);
        },
      };
    },
  },
  // mounted() {
  //  console.log(' process approve mounted ... ', this);
  // },
  methods: {
    async initPagedata() {
      const storageUser = JSON.parse(sessionStorage.getItem("user")).user;
      this.user_id = storageUser.id;
      this.user_name = storageUser.name;
      // ✅ 安全 parse
      const approveStr = sessionStorage.getItem("approve");
      let approve = approveStr ? JSON.parse(approveStr) : null;
      if (!approve) {
        try {
          const res = await this.$get(this.baseURL + this.site.taskCurrent, {
            processInstanceId: this.getCookie("processInstanceId"),
            page: 1,
            size: 10,
          });

          if (res.code === 0) {
            approve = { scope: res.object?.content?.[0], type: "unlock" };
            console.log("这里是processApprove页面 async", approve);
            this.pageInit(approve);
          }
        } catch (err) {
        }
      } else {
        console.log("这里是processApprove页面", approve);
        this.pageInit(approve);
      }
    },
    editNodeData() {
      this.editData.map(function (item, index) {
        item.map((obj) => {
          if (obj.id == "disk") {
            obj.value = [];
            for (let i = 0; i < obj.disk.length; i++) {
              if (obj.disk[i].number != "") {
                obj.value.push(
                  obj.disk[i].number + obj.disk[i].size + "/" + obj.disk[i].type
                );
              }
            }
            obj.value = obj.value.join("\n");
          }
        });
      });
      this.detail.forEach((item) => {
        if (item.children && item.children) {
          item.children = this.editData;
        }
      });
      let obj = {
        proInsId: this.getCookie("processInstanceId") || this.instanceId,
        detail: JSON.stringify(this.detail),
      };
      // return
      this.$putFormData(
        this.baseURL + this.site.zfServerOnlineUpdate,
        obj
      ).then((res) => {
        this.$message.success("编辑成功");
        this.showNode = false;
        this.initPagedata();
      });
    },
    handleAddDisk(list, index) {
      let data = {
        number: "",
        size: "G",
        type: "HDD",
        add: false,
        delete: true,
      };
      list.push(data);
    },

    /** 删除硬盘 */
    handleDeleteDisk(list, index) {
      list.splice(index, 1);
    },
    getCookie(name) {
      const match = document.cookie.match(
        new RegExp("(^| )" + name + "=([^;]+)")
      );
      if (match) return decodeURIComponent(match[2]);
      return null;
    },
    downImg() {
      this.$getdown(this.baseURL + this.site.filedownload, {
        filePath: this.isDownImgInfo.link,
      }).then((res) => {
        this.downloadCode(
          res,
          "application/vnd.ms-excel",
          this.isDownImgInfo.value
        );
      });
    },
    /**
     * 2023-01-25
     */
    pageInit(approve) {
      this.scope = approve.scope;
      this.instanceId = approve.scope.processInstanceId;
      this.unlock = approve.type;
      this.getImg(this.scope); //1
      this.getDlog(this.scope); //1
      this.getdata(this.scope);
      this.taskForm(
        this.scope.id,
        this.scope.name,
        this.scope.processApply.detail
      );
      // bw发布时带入 分组参数category
      this.category = this.scope.processApply.category
        ? this.scope.processApply.category
        : "";
      this.getOfflineDomainDetail(this.scope);
      this.getTurnDownlist();
      if (this.scope.processApply.type === "ipAddWhiteProcess") {
        const arr =
          (this.scope.processApply.detail || []).find(
            (x) => x.id === "upload"
          ) || [];
        const [downImgInfo] = arr.files;
        this.isDownImg = !!(downImgInfo.link && downImgInfo.value);
        this.isDownImgInfo = {
          link: downImgInfo.link,
          value: downImgInfo.value,
        };
      }
      if (this.scope.processApply.type === "byteBaseProcess") {
        const arr =
          (this.scope.processApply.detail || []).find(
            (x) => x.id === "upload"
          ) || [];
        const [downImgInfo] = arr.files;
        this.isDownImg = !!(downImgInfo.link && downImgInfo.value);
        this.isDownImgInfo = {
          link: downImgInfo.link,
          value: downImgInfo.value,
        };
      }
      if (this.scope.processApply.type === "yanFaGongDanShenPi") {
        const arr =
          (this.scope.processApply.detail || []).find(
            (x) => x.id === "uploadImg"
          ) || [];
        const [downImgInfo] = arr.files;
        this.isDownImg = !!(downImgInfo.link && downImgInfo.value);
        this.isDownImgInfo = {
          link: downImgInfo.link,
          value: downImgInfo.value,
        };
      }
      // 显示发布按钮
      // console.log(this.scope,'this.scopethis.scope')
      // if ((this.scope.processApply.type == 'appReleasePublishProcess' || this.scope.processApply.type === 'imReleasePublishProcess') && (this.scope.name == '发布人员操作' || this.scope.name == '运维操作')) {
      if (
        this.scope.processApply.type == "appReleasePublishProcess" &&
        (this.scope.name == "发布人员操作" || this.scope.name == "运维操作")
      ) {
        // 发布相关有些乱，先当前这样了 2024-03-01
        this.release = true;
        this.getRelaseType();
      } else if (
        (this.scope.processApply.type == "payReleaseProcess" ||
          this.scope.processApply.type == "intPayReleaseProcess" ||
          this.scope.processApply.type == "cwReleaseProcess" ||
          this.scope.processApply.type == "syfReleaseProcess" ||
          this.scope.processApply.type == "basReleaseProcess" ||
          this.scope.processApply.type == "dcEbpayReleaseProcess" ||
          this.scope.processApply.type == "jysReleaseProcess" ||
          this.scope.processApply.type == "dcReleaseProcess") &&
        (this.scope.name == "预发运维操作" ||
          this.scope.name == "生产运维操作" ||
          this.scope.name == "" ||
          this.scope.name == "运维操作压测预发" ||
          this.scope.name == "运维操作预发压测" ||
          this.scope.name == "运维操作生产")
      ) {
        this.release = true;
        this.getRelaseType();
      }
      if (this.wsSocket) return;
      this.wsSocket = getSocket(this.publish3execWS, {}, (data, ws) => {
        // let info = data.data
        // console.log(`getSocket`, data);
        if (data && data.data) {
          try {
            let obj = JSON.parse(data.data);
            if (
              obj &&
              obj.bizType === "OA_JENKINS_PUBLISH" &&
              this.user_id == Number(obj.toUser)
            ) {
              // 刷新
              this.getPublishedRelase();
              this.$notify({
                title: "应用已经全部发布提交",
                type: "success",
                duration: 8000,
              });
            }
          } catch (e) {
            console.log(`err getSocket bak ... `, e);
          }
        }
      });
    }, // pageInit
    /**
     * 针对前端写死尝试返回上级
     * 2023-01-25
     */
    tryReturnView() {
      console.log(` tryReturnView ... `);
      const self = this;
      self.tryDlog((tRes) => {
        if (tRes) {
          // 下个审批存在当前用户，进行弹窗选择
          self.showContinueDialog();
        } else {
          // 走默认流程
          self.returnView();
        }
      });
    }, // tryReturnView
    /** 返回上级 */
    returnView() {
      switch (this.unlock) {
        case "unlock":
          this.$router.push({
            name: "myTaskList",
            params: { cache: true },
          });
          break;
        case "aotification":
          this.$router.push({
            name: "aotification",
            params: { cache: true },
          });
          break;
        case "activit":
          this.$router.push({
            name: "activityTask",
            params: { cache: true },
          });
          break;
        case "withdraw":
          this.$router.push({
            name: "myWithdraw",
            params: { cache: true },
          });
          break;
        case "delegate":
          this.$router.push({
            name: "delegateList",
            params: { cache: true },
          });
          break;
        default:
          break;
      }
    },

    /** 撤回审批 */
    turnDownTask() {
      let self = this;
      self
        .$confirm("撤回当前已审批的节点，重新审批。", "提示：", {
          confirmButtonText: "撤回",
          cancelButtonText: "取消",
          type: "info",
        })
        .then(() => {
          self
            .$post(self.baseURL + self.site.cbTaskTo_return, {
              taskId: self.scope.id,
            })
            .then((res) => {
              if (res.code == 0) {
                self.$message.success("成功撤回");
                self.returnView();
              } else {
                self.$message.error(res.msg);
              }
            });
        })
        .catch(() => {});
    },

    /** 打开驳回窗口 */
    turnDownView() {
      this.turn_down_view = true;
    },

    /** 提交驳回 */
    submitTurnDown(formName) {
      let self = this;
      self.ruleForm.taskId = self.scope.id;
      self.$refs[formName].validate((valid) => {
        if (valid) {
          self
            .$post(self.baseURL + self.site.cbtask_to_any, self.ruleForm)
            .then((res) => {
              if (res.code == 0) {
                self.$message.success("成功驳回");
                self.turn_down_view = false;
                self.$refs[formName].resetFields();
                self.returnView();
              } else {
                self.$message.error(res.msg);
              }
            });
        } else {
          return false;
        }
      });
    },

    /** 关闭驳回窗口 */
    resetForm(formName) {
      this.ruleForm = {};
      this.turn_down_view = false;
      this.$refs[formName].resetFields();
    },

    /**获取可驳回的节点列表  */
    getTurnDownlist() {
      this.$get(this.baseURL + this.site.historic_task, {
        processInstanceId: this.scope.processInstanceId,
      }).then((res) => {
        if (res.code == 0) {
          let node_list = [];
          res.object.forEach((elem) => {
            node_list.push(elem.name);
          });
          if (node_list.length > 0) {
            if (
              this.scope.name != "验收" &&
              this.scope.name != "确认" &&
              this.scope.name != "研发验收" &&
              this.scope.name != "测试部验收"
            ) {
              this.turn_down_btn = true;
              this.turn_down_list = res.object;
            } else {
              this.turn_down_btn = false; // 没有驳回列表的时候，不显示驳回信息
            }
          } else {
            this.turn_down_btn = false;
          }
        } else {
          this.$message.error(res.msg);
        }
      });
    },

    /** 获取发布分类按钮 */
    getRelaseType() {
      this.$get(this.baseURL + this.site.applicationJump, {
        processInstanceId: this.scope.processInstanceId,
      })
        .then((res) => {
          if (res.code == 0) {
            this.release_List = res.object
          } else {
            this.$message.error(res.msg);
          }
        })
        .finally(() => {
          this.$nextTick(() => {

          });
        });
    },
    /**
     * 显示发布结果
     * 2022-07-20
     */
    showPublishedRelase() {
      this.published.show = true;
      this.getPublishedRelase();
    }, // showPublishedRelase
    stopProcesse() {
      this.$confirm('是否确认终止该分组发布事件?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        center: true
      }).then(() => {
        this.$post(this.baseURL + this.site.publishCancel + "/" + this.scope.processInstanceId).then((res) => {
          if (res.code == 0) {
            this.getPublishedRelase();
            this.$message({
              type: "success",
              message: "终止成功",
            });
          }else {
            this.$message.warning(res.msg)
          }
        });
      })
    },
    /**
     * 得到发布结果
     * 2022-07-15
     */
    // this.scope.processInstanceId  mock-publish-history
    getPublishedRelase() {
      const url =
        this.baseURL +
        this.site.process.publishedRelase +this.scope.processInstanceId
        ;
      const that = this;
      this.$get(url).then((res) => {
        console.log(` bak [${url}] ... `, res);
        if (res.code === 0 && res.object && res.object.length) {
          let datas = res.object;
          datas.forEach((d) => {
            d.paramObj = JSON.parse(d.buildParam);
            if (d.paramObj["node_list"]) {
              let cbList = d.paramObj["node_list"];
              if (typeof cbList === "string") {
                while (cbList.startsWith('"') || cbList.startsWith("'")) {
                  cbList = cbList.substring(1);
                }
                while (cbList.endsWith('"') || cbList.endsWith("'")) {
                  cbList = cbList.substring(0, cbList.length - 1);
                }
                cbList = cbList.split(",");
              } else {
                if (cbList.forEach) {
                  for (let cbInd in cbList) {
                    let d = cbList[cbInd];
                    while (d.startsWith('"') || d.startsWith("'")) {
                      d = d.substring(1);
                    }
                    while (d.endsWith('"') || d.endsWith("'")) {
                      d = d.substring(0, d.length - 1);
                    }
                    cbList[cbInd] = d;
                  }
                }
              }
              d.cbList = cbList;
            } else if (d.paramObj["hosts"]) {
              let cbList = d.paramObj["hosts"];
              if (typeof cbList === "string") {
                while (cbList.startsWith('"') || cbList.startsWith("'")) {
                  cbList = cbList.substring(1);
                }
                while (cbList.endsWith('"') || cbList.endsWith("'")) {
                  cbList = cbList.substring(0, cbList.length - 1);
                }
                cbList = cbList.split(",");
              } else {
                if (cbList.forEach) {
                  for (let cbInd in cbList) {
                    let d = cbList[cbInd];
                    while (d.startsWith('"') || d.startsWith("'")) {
                      d = d.substring(1);
                    }
                    while (d.endsWith('"') || d.endsWith("'")) {
                      d = d.substring(0, d.length - 1);
                    }
                    cbList[cbInd] = d;
                  }
                }
              }
              d.cbList = cbList;
            }
          });
          that.published.datas = datas;
        } else {
          that.published.datas = [];
        }
        setTimeout(() => {
          if (that.published.show) {
            that.getPublishedRelase();
          }
        }, 12000);
      });
    }, // getPublishedRelase

    // /** 跳转发布系统 */
    // handleJumpRelease(value) {
    //   window.open(this.releaseURL + '/#/publish_flow/publish_flow?processInstanceId=' + this.scope.processInstanceId + '&project_name=' + value)
    // },
    /**
     * 跳转发布3（2022）系统
     * add 2022-02-05
     */
    handleJumpRelease3(value) {
      window.open(
        this["releaseURL3"] +
          "/#/publish_flow/publish_flow?processInstanceId=" +
          this.scope.processInstanceId +
          "&project_name=" +
          value
      );
    },
    /**
     * 跳转到流程发布页
     * 2022-07-18
     */
    jumpDirectRelease(value) {
      window.open(
        `/processPublish?processInstanceId=${this.scope.processInstanceId}&project_name=${value}&category=${this.category}&type=${this.scope.processApply.type}`
      );
      this.release_value = "";
    }, // jumpDirectRelease
    /**
     * 进行直接发布
     * 2022-07-15
     */
    directRelease3(value) {
      const jobList = [];
      const params = {
        procInstId: this.scope.processInstanceId,
        jobList: jobList,
      };
      // // jobId: param.job_id,
      // env: param.env,
      // jobName: param.name,
      // projectName: param.project_name,
      // paramMap: pm,

      // env: 'UAT'
      // job_id: '46252'
      // name: 'uat/uat-new-zyTwTx-TyPayJV2Api'
      // parameters: {buildShell: 'clean install package -U -DskipTests=true', hosts: ['10.8.112.11'], srcPath: 'target',…}
      // project_name: 'ZF'
      let hasNullNode = "";
      this.detail.forEach((d) => {
        if (d.id === "application" && d.children) {
          console.log(` children ... `, d.children);
          d.children.forEach((dc) => {
            if (dc.forEach) {
              dc.forEach((dcc) => {
                console.log(` dcc [${JSON.stringify(dcc)}] ... `, dcc);
                if (!dcc.cbData || !dcc.cbData.length) {
                  hasNullNode += dcc.name + ", ";
                  return;
                }
                let dccp = {
                  env: dcc.env,
                  // job_id: dcc.job_id,
                  jobId: dcc.job_id,
                  jobName: dcc.name,
                  // project_name: dcc.project_name,
                  projectName: dcc.project_name,
                };
                let dccpp = {};
                for (let pkey in dcc.parameters) {
                  if (pkey === "node_list" || pkey === "hosts") {
                    dccpp[pkey] = dcc.cbData.join(",");
                  } else {
                    dccpp[pkey] = dcc.parameters[pkey];
                  }
                }
                // dccp.parameters = dccpp;
                dccp.paramMap = dccpp;
                jobList.push(dccp);
              });
            }
          });
        }
      });
      if (hasNullNode) {
        this.$message.error(`应用：${hasNullNode}还未勾选要发布的节点...`);
        this.release_value = "";
        return;
      }
      const url = this.baseURL + this.site.process.directProcess;
      console.log(` url ${url}] params ... `, params);
      this.$postNoQS(url, params)
        .then((res) => {
          console.log(` bak [${url}] ... `, res);
          this.release_value = "";
        })
        .catch((err) => {
          console.log(` catch `, err);
        });
    }, // directRelease3

    /** 获取详情 */
    getdata(scope) {
      const that = this;
      this.drawerLoading = true;
      //发起人
      this.finished = scope.finished;
      // this.urltest = '请审批我的流程，流程编号为：' + scope.executionid;
      this.$get(this.baseURL + this.site.taskHistory + "/" + scope.id).then(
        (res) => {
          if (res.code == 0) {
            let slefData = res.object;
            res.object.actLog.forEach((e) => {
              if (e.detail) {
                e.detail = JSON.parse(e.detail.replace(/\n/g, "\\\\n"));
                if (e.detail.forEach) {
                  // 容错 add 2021-10-26
                  e.detail.forEach((item, i) => {
                    if (item.id === "supportRollback") {
                      // 针对有回滚选项但是为否的，增加提示信息 add 2021-12-08
                      if (!item.value) {
                        // 不需要回滚的
                        this.tips.hasRollback =
                          "请注意：本次发布有应用不支持回滚！！！";
                      }
                    }
                    if (item.id == "environment") {
                      this.detailId = item.id;
                      this.detailName = item.value;
                    }
                    if (item.type == "hide") {
                      e.detail.splice(i, 1);
                    }
                    if (item.value instanceof Array) {
                      if (item.value[0] && typeof item.value[0] === "object") {
                        // 该种条件不处理 2021-11-17
                      } else {
                        item.value = item.value.join(",");
                      }
                    }
                    // 运维工单「预计完成时间」历史可能存成 ISO，展示时转成 yyyy-MM-dd HH:mm:ss
                    if (
                      (item.id === "dateTime" || item.name === "预计完成时间") &&
                      item.value
                    ) {
                      item.value = that.formatIsoDateTime(item.value);
                    }
                  });

                  let isUAT = false;
                  for (let ind in e.detail) {
                    let deta = e.detail[ind];
                    if (deta.id === "environment") {
                      if (
                        deta.value === "预发环境" ||
                        deta.value === "压测环境" ||
                        deta.value === "预发灰度"
                      ) {
                        isUAT = true;
                      }
                    }
                    if (deta.children) {
                      // console.log(` deta.children ... `, deta.children);
                      for (let cind in deta.children) {
                        // 批次部分
                        let rbbInfo = deta.children[cind];
                        for (let cbind in rbbInfo) {
                          // 具体app
                          let rbInfo = rbbInfo[cbind];
                          let cbList = [];
                          let cbData = [];
                          // debugger
                          // console.log(` cbind [${cbind}] -> [${JSON.stringify(rbInfo.parameters)}] ... `);
                          if (rbInfo.parameters) {
                            let nodes = undefined;
                            if (rbInfo.parameters.node_list) {
                              nodes = rbInfo.parameters.node_list;
                            } else if (rbInfo.parameters.hosts) {
                              nodes = rbInfo.parameters.hosts;
                            }
                            if (nodes) {
                              if (!Array.isArray(nodes)) {
                                nodes = nodes.replace(/\s*/g, "");
                                // while (nodes.startsWith('"') || nodes.startsWith("'")) {
                                //   nodes = nodes.substring(1, nodes.length - 1);
                                // }
                                nodes = nodes.split(",");
                              }
                              for (let nInd in nodes) {
                                let nVal = nodes[nInd];
                                while (
                                  nVal.startsWith('"') ||
                                  nVal.startsWith("'")
                                ) {
                                  nVal = nVal.substring(1);
                                }
                                while (
                                  nVal.endsWith('"') ||
                                  nVal.endsWith("'")
                                ) {
                                  nVal = nVal.substring(0, nVal.length - 1);
                                }
                                cbList.push(nVal);
                                if (isUAT) {
                                  cbData.push(nVal);
                                }
                              }
                            }
                            rbInfo.cbList = cbList;
                            rbInfo.cbData = cbData;
                          }
                        }
                      }
                    }
                  }
                } else {
                  // add 2021-10-26
                }
              }
            });
            let newDetail = {};
            res.object.actLog.forEach((elem) => {
              if (elem.detail && elem.detail.forEach) {
                // 容错 add 2021-10-26
                elem.detail.forEach((item) => {
                  if (item.status) {
                    elem.status = item.status;
                  } else {
                    newDetail[item.id] = item;
                  }
                });
              } else {
              }
            });
            const processKey = this.modelKey || (this.scope.processApply || {}).type;
            this.bignContent = normalizeAppointmentFieldNames(res.object.actLog, processKey);
            this.detail = (this.bignContent[0] || {}).detail || [];
            if (
              this.scope &&
              this.scope.processApply &&
              this.scope.processApply.type === "yanFaGongDanShenPi"
            ) {
              this.detail = this.stripExpectDateFields(this.detail);
            }
            let arr = JSON.parse(JSON.stringify(this.detail));
            arr.forEach((item) => {
              if (item.children && item.children.length) {
                this.editData = item.children;
              }
            });
            this.$set(that, "allDetail", newDetail); // add 2021-10-18
            this.drawerLoading = false;
          } else {
            this.$message.error(res.msg);
          }
        }
      );
    },

    /** 域名下线详情域名详细列表 */
    getOfflineDomainDetail(data) {
      let self = this;
      self.domainLoading = true;
      self.offineDomainList = [];
      self
        .$get(self.baseURL + self.site.domainOfflineDetail, {
          processInstanceId: data.processInstanceId,
          page: self.page,
          size: self.size,
        })
        .then((res) => {
          if (res.code == 0) {
            self.offineDomainList = res.object.content;
            self.total = res.object.totalElements;
            self.domainLoading = false;
          } else {
            this.$message.error(res.msg);
          }
        });
    },

    /** 翻页 */
    handleCurrentChange(val) {
      this.page = val;
      this.getOfflineDomainDetail(this.scope);
    },
    handleSizeChange(val) {
      this.size = val;
      this.getOfflineDomainDetail(this.scope);
    },

    /** 打开终止流程 */
    onterminate() {
      const _this = this;

      _this
        .$prompt("请填写终止原因", "提示", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
        })
        .then(({ value }) => {
          if (!value) {
            _this.$message.warning("终止原因不能为空");
            return;
          }
          let reg = /^\s+/;
          if (!reg.exec(value)) {
            _this
              .$post(
                _this.baseURL +
                  _this.site.delTerminate +
                  "/" +
                  _this.scope.processInstanceId,
                {
                  reason: value,
                }
              )
              .then((res) => {
                if (res.code == 0) {
                  _this.$message({
                    type: "success",
                    message: "终止成功",
                  });
                  this.$router.push({
                    path: "/processAll",
                  });
                } else {
                  _this.$message.error(res.msg);
                }
              });
          } else {
            _this.$message.warning("终止原因不能为空");
          }
        })
        .catch(() => {});
    },

    /** 下载文件 */
    onDownloadfile(link, name) {
      this.$getdown(this.baseURL + this.site.filedownload, {
        filePath: link,
      }).then((res) => {
        this.downloadCode(res, "application/vnd.ms-excel", name);
      });
    },

    /** 处理下载文件 */
    downloadCode(data, type, name) {
      let filename = name;
      let blob = new Blob([data]);
      var eleLink = document.createElement("a");
      eleLink.download = filename;
      eleLink.style.display = "none";
      eleLink.href = window.URL.createObjectURL(blob);
      document.body.appendChild(eleLink);
      eleLink.click();
      document.body.removeChild(eleLink);
    },

    /** 流程图 */
    getImg(row) {
      let self = this;
      self.dialogTableVisible = true;
      self
        .$get(
          self.baseURL + self.site.highlightPng + "/" + row.processInstanceId
        )
        .then((res) => {
          if (res.code == 0) {
            this.alertimg = "data:image/jpeg;base64," + res.object;
          } else {
            this.$message.error(res.msg);
          }
        });
    },

    /** 审批人 */
    getDlog(row) {
      this.undertakeData = [];
      this.dialogVisible = true;
      this.$get(
        this.baseURL + this.site.undertake + "/" + row.processInstanceId
      ).then((res) => {
        if (res.code == 0) {
          this.undertakeData = res.object;
          this.nodeNameContent = this.undertakeData[0].content;
        } else {
          this.$message.error(res.msg);
        }
      });
    },

    urgencyColor(val) {
      if (val === "高") return "#f56c6c";
      if (val === "中") return "#e6a23c";
      return "#909399";
    },
    startFormField(id) {
      const items = this.collectStartFormItems();
      const hit = items.find((x) => x && String(x.id) === String(id));
      return this.pickFormItemValue(hit);
    },
    startFormFieldByName(name) {
      const items = this.collectStartFormItems();
      const hit = items.find((x) => x && String(x.name) === String(name));
      return this.pickFormItemValue(hit);
    },
    pickFormItemValue(hit) {
      return hit && hit.value != null && String(hit.value) !== ""
        ? String(hit.value).trim()
        : "";
    },
    collectStartFormItems() {
      const out = [];
      const pushAll = (raw) => {
        this.flattenFormItems(raw).forEach((item) => {
          if (item && (item.id || item.name)) out.push(item);
        });
      };
      pushAll(this.detail);
      const apply = this.scope && this.scope.processApply;
      if (apply) {
        pushAll(apply.detail);
      }
      const allDetail = this.allDetail;
      if (allDetail && typeof allDetail === "object" && !Array.isArray(allDetail)) {
        Object.keys(allDetail).forEach((key) => pushAll(allDetail[key]));
      }
      return out;
    },
    flattenFormItems(raw) {
      if (raw == null || raw === "") return [];
      if (Array.isArray(raw)) {
        return raw.reduce((acc, x) => acc.concat(this.flattenFormItems(x)), []);
      }
      if (typeof raw === "object") {
        return [raw];
      }
      if (typeof raw !== "string") return [];
      try {
        return this.flattenFormItems(JSON.parse(raw));
      } catch (e) {
        const items = [];
        const blocks = String(raw).match(/\{[^{}]+\}/g) || [];
        blocks.forEach((block) => {
          const id = this.matchLooseField(block, "id");
          const name = this.matchLooseField(block, "name");
          const value = this.matchLooseField(block, "value");
          if (id || name) {
            items.push({ id, name, value });
          }
        });
        return items;
      }
    },
    matchLooseField(block, key) {
      const re = new RegExp(
        "(?:^|[\\s,{])" + key + "\\s*[=:]\\s*[\"']?([^,}\"'\\s]+)"
      );
      const m = re.exec(block);
      return m && m[1] ? String(m[1]).trim() : "";
    },
    formatExpectDate(val) {
      if (!val) return "";
      return String(val).trim();
    },
    /** ISO / Date → yyyy-MM-dd HH:mm:ss（审批时间线展示用） */
    formatIsoDateTime(val) {
      if (val == null || val === "") return val;
      const s = String(val).trim();
      if (/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$/.test(s)) return s;
      if (
        /^\d{4}-\d{2}-\d{2}T/.test(s) ||
        /GMT|UTC|Z$/i.test(s) ||
        val instanceof Date
      ) {
        return parseTime(val, "{y}-{m}-{d} {h}:{i}:{s}") || s;
      }
      return s;
    },
    stripExpectDateFields(detail) {
      const strip = (node) => {
        if (node == null) return node;
        if (Array.isArray(node)) {
          return node.map(strip).filter((x) => x != null);
        }
        if (typeof node === "object") {
          if (node.id === "expectDate") return null;
          if (node.children) {
            node.children = strip(node.children);
          }
          return node;
        }
        return node;
      };
      try {
        return strip(detail);
      } catch (e) {
        return detail;
      }
    },
    /** 是否早于当天（按本地日历日） */
    isExpectCompleteTimeBeforeToday(val) {
      if (val === null || val === undefined || val === "") return false;
      const day = this.$moment(val).startOf("day");
      if (!day.isValid()) return true;
      return day.isBefore(this.$moment().startOf("day"));
    },
    onExpectCompleteTimeChange(val) {
      if (val && this.isExpectCompleteTimeBeforeToday(val)) {
        this.myExpectCompleteTime = "";
        this.$message.warning("预期完成时间不能小于当天");
      }
    },
    /** 单独提交本段预期完成时间（不推进流程） */
    submitExpectCompleteTime() {
      if (!this.canEditExpectCompleteTime) {
        this.$message.warning("当前流程/节点不可填写预期完成时间");
        return;
      }
      if (!this.myExpectCompleteTime) {
        this.$message.warning("请填写预期完成时间后再提交");
        return;
      }
      if (this.isExpectCompleteTimeBeforeToday(this.myExpectCompleteTime)) {
        this.$message.warning("预期完成时间不能小于当天");
        return;
      }
      if (!this.modelId) {
        this.$message.warning("任务不存在");
        return;
      }
      this.expectTimeSubmitting = true;
      this.$post(
        this.baseURL + this.site.expectCompleteTime + "/" + this.modelId,
        {
          uid: this.user_id,
          expectCompleteTime: this.myExpectCompleteTime,
        }
      )
        .then((res) => {
          this.expectTimeSubmitting = false;
          if (res.code == 0) {
            this.$message.success(
              "预期完成时间已提交：" + this.myExpectCompleteTime
            );
            // 刷新列表回显
            this.$get(
              this.baseURL +
                this.site.expectCompleteTimeList +
                "/" +
                this.instanceId
            ).then((r2) => {
              if (r2.code == 0) {
                this.nodeExpectTimes = r2.object || [];
              }
            });
          } else {
            this.$message.error(res.msg || "提交失败");
          }
        })
        .catch(() => {
          this.expectTimeSubmitting = false;
        });
    },

    /** 启动流程，填写表单 */
    taskForm(id, nodeName, detail) {
      let details = detail;
      let self = this;
      self.$get(self.baseURL + self.site.taskForm + "/" + id).then((res) => {
        // /task/form
        if (res.code == 0) {
          this.nodeExpectTimes = res.object.nodeExpectTimes || [];
          if (res.object.myExpectCompleteTime) {
            const t = String(res.object.myExpectCompleteTime);
            this.myExpectCompleteTime = t.length > 10 ? t.substring(0, 10) : t;
          } else {
            this.myExpectCompleteTime = "";
          }
          /** 定制化表单条件 */
          if (res.object.formKey && res.object.modelKey) {
            this.formKey = res.object.formKey;
            this.modelKey = res.object.modelKey;
          } else {
            // 因为直刷页面的容错 2023-01-25
            this.formKey = "";
            this.modelKey = "";
          }

          /** 判断需要显示的动态组件 */
          if (
            this.formKey == "serviceInitForm" &&
            this.modelKey == "serverOnlineProcess"
          ) {
            // 服务器上线——（服务器创建、初始化、网络加白云锁端口）
            this.which_to_show = "fwqsxForm";
          } else if (
            this.formKey == "zfServiceInitForm" &&
            this.modelKey == "zfServerOnlineProcess"
          ) {
            // zf服务器上线——（服务器创建、初始化、网络加白云锁端口）
            this.which_to_show = "fwqsxForm";
          } else if (
            this.formKey == "serviceInitForm" &&
            (this.modelKey == "serverOnlineProcess2" ||
              this.modelKey == "serverOnlineProcess3")
          ) {
            // serverOnlineProcess3 为2023-03测试环境临时用
            // 服务器上线二 2023-03-10
            this.which_to_show = "fwqsxForm2303";
          } else if (
            this.formKey == "manualCreateForm" &&
            (this.modelKey == "serverOnlineProcess2" ||
              this.modelKey == "serverOnlineProcess3")
          ) {
            // serverOnlineProcess3 为2023-03测试环境临时用
            // 服务器上线二 2023-03-10
            this.which_to_show = "fwqsxForm";
          } else if (
            this.formKey == "executeForm" &&
            this.modelKey == "serviceWhiteningProcess"
          ) {
            // 专用出口映射节点自定义审批
            this.which_to_show = "dkysForm";
          } else if (
            this.formKey == "YWxqGongdanCheck" &&
            this.modelKey == "yanFaGongDanShenPi"
          ) {
            // 运维需求工单节点自定义
            this.which_to_show = "ywgdChoice";
          } else if (
            this.formKey == "YWxqGongdanTwoCheck" &&
            this.modelKey == "yanFaGongDanShenPi"
          ) {
            // 运维需求工单节点自定义/二次审批
            this.which_to_show = "ywgdDate";
          } else if (
            this.formKey == "domain_auto_buy_approve" &&
            this.modelKey == "domainAutoBuyProcess"
          ) {
            // 域名自动购买流程审批一
            this.which_to_show = "dabaForm";
          } else if (
            this.formKey == "domainAutoBuyResult" &&
            this.modelKey == "domainAutoBuyProcess"
          ) {
            // 域名自动购买流程审批二
            this.which_to_show = "dabrForm";
          } else if (
            this.formKey == "domain_auto_buy_config_approve" &&
            this.modelKey == "domainAutoBuyConfProcess"
          ) {
            // 域名自动购买及自动配置流程审批一
            this.which_to_show = "ymzdgmpzForm";
            // } else if(this.formKey == 'domain_auto_buy_config_approve' && this.modelKey == 'domainAutoBuyConfProcess4'){
            //   // 域名自动购买及自动配置流程审批一：测试用
            //   this.which_to_show = 'ymzdgmpzCeshiForm';
          } else if (
            this.formKey == "domain_check_accept" &&
            this.modelKey == "domainAutoBuyConfProcess"
          ) {
            // 域名自动购买及自动配置流程：验收 2023-09-20
            this.which_to_show = "ymzdgmpzCheckAccept";
          } else if (
            this.formKey == "planForm" &&
            this.modelKey == "domainAutoBuyConfProcess"
          ) {
            // 域名自动购买及自动配置流程：预案审批 2023-05-26
            this.which_to_show = "ymzdgmpzPlanForm";
          } else if (
            this.formKey == "network_confirm" &&
            (this.modelKey == "appReleasePublishProcess" ||
              this.modelKey === "imReleasePublishProcess" ||
              this.modelKey === "dxReleasePublishProcess" ||
              this.modelKey == "sysDeptAppReleaseProcess" ||
              this.modelKey == "dp2ReleaseProcess" ||
              this.modelKey == "dpzr2ReleaseProcess")
          ) {
            //  发布人员操作节点自定义
            this.which_to_show = "publishForm";
          } else if (
            this.formKey == "dbaGroupConfirmForm" &&
            this.modelKey == "dbaZhuGongDanShenPi"
          ) {
            //  DBA组确认节点:主工单审批（之后考虑从头至尾的通用模型） 2021-10-18
            this.which_to_show = "dbaGdspForm";
          } else if (
            this.formKey == "dbaGroupHandlerForm" &&
            this.modelKey == "dbaZhuGongDanShenPi"
          ) {
            //  DBA组确认节点:处理人节点（之后考虑从头至尾的通用模型） 2021-10-18
            this.which_to_show = "clrjdForm";
          } else if (this.modelKey == "subSystemOperation") {
            //  通用前端定制节点 2021-10-27
            this.which_to_show = "subSysForm";
          } else {
            this.which_to_show = "nodeForm";
          }

          /** reapply判断是否是重新申请 ,再弹框 */
          let descriptors = {};
          let reapplyData = {};
          let properties = [];
          let defaultValue = [];
          if (res.object.form) {
            properties = JSON.parse(res.object.form);
          }
          if (res.object.defaultValue) {
            defaultValue = res.object.defaultValue;
          }
          /** 默认不是重新申请 */
          let flag = false;
          this.modelId = id;
          /** 记录节点名字 */
          this.nodeName = nodeName;
          /** 构建表单类型 */
          properties.forEach((e, i) => {
            if (e.idField == "reapply") {
              // reapply必定在前面
              flag = true;
            }
            if (flag) {
              // 重新渲染，赋值
              let eVal = details.forEach((k) => {
                if (k.id == e.idField) {
                  if (k.children) {
                    let KchildArr = [];
                    k.children.forEach((j) => {
                      let JchildArr = {};
                      j.forEach((g) => {
                        JchildArr[g.id] = g.value;
                      });
                      KchildArr.push(JchildArr);
                    });
                    reapplyData[k.id] = KchildArr;
                  } else {
                    reapplyData[k.id] = k.value;
                    if (e.type == "date") {
                      reapplyData[k.id] = new Date(k.value);
                    }
                  }
                }
              });
            } else {
              defaultValue.forEach((j) => {
                if (e.idField == j.variableName) {
                  reapplyData[j.variableName] = j.variableValue;
                }
              });
            }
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
              message: e.placeholder || `请填写${e.name || ""}`,
              textarea: e.textarea,
              placeholder: e.placeholder,
              hidden: e.hidden,
              defaultValue: e.defaultValue,
            };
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
              // descriptors[e.idField].defaultField = {
              //   type: 'object',
              //   fields: {},
              // };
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
                  message: j.placeholder || `请填写${j.name || ""}`,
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
                  ArrayChildren[j.idField]["enum"] = j.options.map((obj) => {
                    return obj.value;
                  });
                  ArrayChildren[j.idField]["options"] = j.options;
                }
              });
              descriptors[e.idField].defaultField.fields = ArrayChildren;
            }
          });
          this.descriptors = descriptors;
          this.$set(this, "data", reapplyData);
          this.cont = properties;
        }
      });
    },

    /** 接收上传得文件 */
    _drop(obj) {
      if (obj.code == 0) {
        this.disable = false;
        this.$message.success("上传成功");
        this.files = obj.object;
      } else {
        this.disable = true;
        this.$message.error(obj.msg);
      }
    },

    // 提交审核
    async processStart() {
      let that = this;
      const valid = await that.$refs["dynamic-form"].validate();
      this.visibleTip = false;
      if (valid) {
        // 处理提交数据方便前端取出来
        let contValue = [{ status: that.nodeName }];
        for (let j in that.data) {
          //找出对应字段
          let iconData = that.cont.filter((e) => e.idField == j)[0];
          if (!iconData) {
            continue;
          }
          let a = {
            id: iconData.idField,
            name: iconData.name,
            value: that.data[j],
          };
          // 时间戳转换
          if (iconData.type == "date") {
            if (a.value) {
              a.value = that
                .$moment(new Date(that.data[j]))
                .format("YYYY-MM-DD HH:mm:ss");
            }
          } else if (iconData.type == "array") {
            // 嵌套表格数据组合
            a.value = "";
            a["children"] = that._isFordataFliter(
              iconData.children,
              that.data[j]
            );
          } else if (iconData.type == "upload") {
            // 嵌套表格数据组合
            a.files = [];
            a.type = "upload";
            if (that.files.length != 0) {
              that.files.forEach((item) => {
                a.files.push({ value: item.fileName, link: item.filePath });
              });
            } else {
              // 判定，是否必要 2022-04-19
              if (iconData.required) {
                that.$message.error(`还未上传：${iconData.name}`);
                return;
              }
            }
          } else if (iconData.type == "hide") {
            a.type = "hide";
          }
          contValue.push(a);
        }
        let Interceptor = true;
        let idKey = "";
        for (const key in this.descriptors) {
          if (this.descriptors[key]?.type == "boolean") {
            idKey = key;
          }
        }
        if (this.descriptors?.approve?.type == "boolean") {
          let flag = contValue.some((item) => item.name == "是否同意");
          if (!flag) {
            contValue.push({
              id: idKey,
              name: this.descriptors[idKey]?.label,
              value: false,
            });
          }
          contValue.forEach((item) => {
            if (item.name == "是否同意") {
              Interceptor = item.value;
            }
          });
        } else {
          Interceptor = true;
        }
        if (!Interceptor) {
          that
            .$confirm(
              "当前审批节点，您选择不同意，即审批不通过。",
              "请再次确认：",
              {
                confirmButtonText: "不同意",
                cancelButtonText: "再看看",
                type: "warning",
              }
            )
            .then(() => {
              that.submitReview(contValue);
            })
            .catch(() => {});
        } else {
          that.submitReview(contValue);
        }

        // if (that.scope.processApply.type == 'domainOnlineProcess' && that.scope.name == '源站配置') {
        //   if (that.detail[3].value != '') {
        //     that.$confirm('是否与研发确认加白需求？', '加白区域：' + that.detail[3].value, {
        //       confirmButtonText: '已确认',
        //       cancelButtonText: '未确认',
        //       type: 'warning'
        //     }).then(() => {
        //       that.submitReview(contValue);
        //     }).catch(() => {

        //     });
        //   } else {
        //     that.submitReview(contValue);
        //   }
        // } else {
        //   that.submitReview(contValue);
        // }

        // that.submitReview(contValue);
      }
    },
    onConfirm() {
      this.$confirm("应用是否已经全部发布", {
        confirmButtonText: "确认",
        cancelButtonText: "再看看",
        type: "warning",
      })
        .then(() => {
          this.processStart();
        })
        .catch(() => {});
    },
    /**
     * 配置模板相关的提交
     */
    submitReview(data) {
      let self = this;
      self.disabled = true;
      self
        .$post(self.baseURL + self.site.taskExecute + "/" + self.modelId, {
          params: JSON.stringify(data),
          uid: self.user_id,
        })
        .then((res) => {
          if (res.code == 0) {
            self.$message.success(res.msg);
            self.tryDlog((tRes) => {
              if (tRes) {
                // 下个审批存在当前用户，进行弹窗选择
                self.showContinueDialog();
              } else {
                // 走默认流程
                self.$refs["dynamic-form"].clearValidate();
                // self.$message.success(res.msg);
                self.returnView();
              }
            });
          } else {
            self.disabled = false;
            const tip = res && res.msg != null ? String(res.msg).trim() : "";
            self.$message.error(
              !tip || tip.toLowerCase() === "null"
                ? "审批失败，请查看后端日志"
                : tip
            );
          }
        })
        .catch((err) => {
          self.disabled = false;
          const tip =
            err && err.response && err.response.data && err.response.data.msg
              ? String(err.response.data.msg).trim()
              : "";
          self.$message.error(
            !tip || tip.toLowerCase() === "null"
              ? "审批失败，请查看后端日志"
              : tip
          );
        });
    },
    /**
     * 尝试审批人
     * 2023-01-20
     */
    tryDlog(bakFun) {
      const self = this;
      this.$get(
        this.baseURL + this.site.undertake + "/" + self.scope.processInstanceId
      ).then((res) => {
        if (res.code == 0) {
          this.undertakeData = res.object;
          if (res.object && res.object.length) {
            let has = false;
            zz: for (let oInd = 0; oInd < res.object.length; oInd++) {
              let ov = res.object[oInd];
              if (ov.users && ov.users.length) {
                if (ov.users.indexOf(self.user_name) !== -1) {
                  // 存在当前用户
                  has = true;
                  break zz;
                }
              }
            }
            bakFun(has);
            return;
          }
        }
        // 不存在
        bakFun();
      });
    },
    /**
     * 显示是否继续的弹窗
     * 2023-01-20
     */
    showContinueDialog() {
      // console.log(` showContinueDialog log .... `);
      const self = this;
      self
        .$confirm("您已经在下个审批节点，是否继续审批。", "继续审批确认：", {
          confirmButtonText: "继续",
          cancelButtonText: "停止",
          type: "success",
        })
        .then(() => {
          // 继续，进行之后一系列复杂操作
          console.log(` approve continue ... `);
          // debugger
          const rData = {
            processInstanceId: self.scope.processInstanceId,
            page: 1,
            size: 5,
          };
          // 1、得到列表
          self.$get(self.baseURL + self.site.taskList, rData).then((rRes) => {
            // console.log(` [${self.site.taskList}] bak ... `, rRes);
            if (
              rRes.code === 0 &&
              rRes.object &&
              rRes.object.content &&
              rRes.object.content.length
            ) {
              let pData = rRes.object.content[0]; // 认为如果存在数据，则只可能是第一个
              // self.lockProcess(pData, ()=>{
              // 2、根据结果进行页面切换
              let approve = { scope: pData, type: "unlock" };
              sessionStorage.setItem("approve", JSON.stringify(approve));
              self.disabled = false;
              self.release = false; // 同页面直刷下一步骤时bug修正 add 2023-10-13
              self.release_List = []; // 同页面直刷下一步骤时bug修正 add 2023-10-13
              self.pageInit(approve);
              // self.$router.replace({
              //   name: 'processApprove',
              // });
              // window.location.reload();
              // });
              return;
            }
            // 操作失败
            self.$message.warning("新数据获取失败，返回正常流程...");
            if (
              self.$refs &&
              self.$refs["dynamic-form"] &&
              self.$refs["dynamic-form"].clearValidate
            ) {
              self.$refs["dynamic-form"].clearValidate();
            }
            self.returnView();
          });
        })
        .catch(() => {
          console.log(` approve stop ... `);
          // FIXME: 走默认流程
          if (
            self.$refs &&
            self.$refs["dynamic-form"] &&
            self.$refs["dynamic-form"].clearValidate
          ) {
            self.$refs["dynamic-form"].clearValidate();
          }
          self.returnView();
        });
    },
    // /**
    //  * 锁住流程（copy myTaskList 2023-01-25）
    //  */
    // lockProcess(pData, bakFun) {
    //   let that = this;
    //   const processInstanceid = pData.processInstanceId;
    //   const url = that.baseURL + that.site.process.lockProcess + processInstanceid;
    //   this.$get(url).then((res) => {
    //     if (res.code == 0) {
    //       // 操作数据成功
    //       bakFun();
    //     } else {
    //       that.$message.warning(res.msg);
    //       // 因数据处理失败，走默认流程
    //       that.$refs['dynamic-form'].clearValidate();
    //       that.returnView();
    //     }
    //   })
    // }, // lockProcess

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
    }, // _isFordataFliter
    /**
     * 变更子表单显示
     * add 2021-11-19
     */
    changeSubShow(row) {
      this.$set(row, "noShow", !row.noShow);
    }, // changeSubShow
    /**
     * 富文本处理
     * add 2021-11-19
     */
    initFulltext(id) {
      if (this.fulltextObj[id]) {
        console.log(" ... 已存在编辑器实例，无法重复创建编辑器 ... ");
        return;
      }

      let cFtDiv = document.getElementById("ft_cont_" + id);
      let mFtDiv = document.getElementById("ft_menu_" + id);
      if (!mFtDiv || !cFtDiv) {
        const that = this;
        setTimeout(() => {
          that.initFulltext(id);
        }, 300);
        return;
      }
      let fulltext = new E("#ft_menu_" + id, "#ft_cont_" + id);
      fulltext.config.menus = [];
      fulltext.config.height = 800;
      fulltext.create();
      this.fulltextObj[id] = fulltext;
      fulltext.disable();
      return;
    }, // initFulltext
    /**
     * 特殊的改变控制，实际处理部分
     * 2022-06-26
     */
    specialChange(key, val) {
      console.log(` processApprove specialChange ... `, key, val);
      // console.log(this.scope);
      // console.log(this.data);
      if (this.scope.type === "IDC网络对接需求流程") {
        if (this.scope.name === "网络审批") {
          if (key === "consent") {
            if (val === true) {
              if (!this.data.reason) {
                this.data.reason = "operating";
              }
            } else if (val === false) {
              if (this.data.reason === "operating") {
                this.data.reason = "";
              }
            }
          }
        }
      }
    }, // specialChange

    // 发布列表中操作 2022-07-18
    /**
     * 2022-07-18
     */
    handleUpdetail(row) {
      // console.log(` handleUpdetail ... `, row);
      // let routerMyCard = this.$router.resolve({
      //   path: '/processPublishDetail',
      //   query: { id: row.id },
      // });
      // window.open(routerMyCard.href, '_blank');
      this.logdetail.comp = "processPublishDetail";
      this.logdetail.id = row.id;
      this.logdetail.show = true;
    }, // handleUpdetail
    // /**
    //  * 2022-07-18
    //  */
    // handleUpdate(row) {
    //   console.log(row);
    //   const pParams = {
    //     env: row.environment,
    //     // job_id: row.jobId,
    //     jobId: row.jobId,
    //     jobName: row.jobName,
    //     // project_name: row.projectName,
    //     projectName: row.projectName,
    //     // parameters: JSON.parse(buildParam),
    //     paramMap: JSON.parse(row.buildParam),
    //   };
    //   const paramMap = [];
    //   paramMap.push(pParams);
    //   const params = {
    //     procInstId: this.scope.processInstanceId,
    //     jobList: paramMap,
    //   };
    //   const that = this;
    //   const url = this.baseURL + this.site.process.directProcess;
    //   this.$postNoQS(url, params).then(res => {
    //     console.log(` bak buildJenkinsJob ... `, res);
    //     that.btnloading = false;
    //     if (res.code == 0) {
    //       that.$notify({
    //         title: '成功',
    //         dangerouslyUseHTMLString: true,
    //         message: `重新发布:${row.jobName}，成功`,
    //         type: 'success',
    //       });
    //       that.getPublishedRelase();
    //       // if (that.project_name !== 'ZF') { // 不是ZF就移除数据 2022-07-18
    //       //   that.params.splice(i, 1);
    //       // }
    //     } else {
    //       that.$notify({
    //         title: '警告',
    //         message: res.mesg ? res.mesg : `重新发布:${row.jobName}，失败`,
    //         type: 'warning',
    //         duration: 4000
    //       })
    //     }
    //   });
    // }, // handleUpdate
    // handleAborted(row) {
    //   this.$confirm('确定是否要终止发布' + row.jobName, '提示', {
    //     confirmButtonText: '终止',
    //     cancelButtonText: '取消',
    //     type: 'warning',
    //     center: true,
    //   }).then(() => {
    //     const url = this.baseURL + this.site.process.proecssTerminate + row.id;
    //     this.$get(url).then((res) => {
    //       console.log(` bak [${url}] ... `, res);
    //       if (res.code == 0) {
    //         this.$notify({
    //           title: '成功',
    //           message: `终止发布:${row.jobName}，成功`,
    //           type: 'success',
    //           duration: 4000,
    //         });
    //         this.getPublishedRelase();
    //       } else {
    //         this.$notify({
    //           title: '失败',
    //           message: res.mesg ? res.mesg : `终止发布:${row.jobName}，失败`,
    //           type: 'warning',
    //           duration: 4000,
    //         });
    //       }
    //     })
    //   });
    // }, // handleAborted
    jumpDirectRelease2(value) {
      console.log(value);
      window.open(
        `/processPublish?processInstanceId=${this.scope.processInstanceId}&project_name=${value.projectName}&appName=${value.jobName}&category=${this.category}`
      );
    }, // jumpDirectRelease
  }, // methods
  filters: {
    /**
     * 标准时间格式转一版时间格式
     * add 2021-10-15
     */
    gmtToNor(val) {
      // 2021-10-08T15:50:00+08:00
      if (!val || val.length !== 25) {
        return val;
      }
      let bak = val.substring(0, 10) + " " + val.substring(11, 19);
      return bak;
    }, // filters.gmtToNor
  }, // filters
};
</script>

<style lang="css">
.w-e-text-container {
  z-index: 999 !important;
  /** 因为富文本的加入，而增加该部分层次 2021-11-01 */
}

.el-message-box__wrapper {
  z-index: 9999 !important;
  /** 因为富文本的加入，而增加该部分层次 2021-11-01 */
}
</style>
<style lang="scss" scoped>
@import "../../Process/detail/detail.scss";

.release {
  margin-top: 10px;
}
.list-box {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}
.editItem {
  padding: 5px;
  border: 1px solid #ccc;
}
.item-node {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}
.left-text {
  width: 100px;
  background-color: #eef1f6;
  margin-right: 10px;
  text-align: center;
  height: 36px;
  line-height: 36px;
}
.disk-item {
  display: flex;
  align-items: center;
}
.node-expect-box {
  margin-top: 12px;
  padding: 12px 14px;
  border: 1px solid #ebeef5;
  background: #fafafa;
  border-radius: 4px;
}
.node-expect-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}
.node-expect-label {
  font-size: 13px;
  color: #5a6270;
  font-weight: 600;
}
.node-expect-opt {
  color: #909399;
  font-weight: 400;
  font-size: 12px;
}
.node-expect-hint {
  margin-top: 8px;
  font-size: 12px;
  color: #e6a23c;
  line-height: 1.6;
}
.node-expect-list {
  margin-top: 8px;
  font-size: 12px;
  color: #606266;
}
.node-expect-item {
  margin-top: 4px;
}
</style>
