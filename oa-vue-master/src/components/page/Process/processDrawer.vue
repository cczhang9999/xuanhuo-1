<template>

  <div class="detail content-main" v-loading="drawerLoading" element-loading-text="加载中"
    element-loading-spinner="el-icon-loading">
    <div class="detail-header">
      <div class="detail-header-left">
        <div class="buttom-header">
          <el-button size="small" type="info" icon="el-icon-back" @click="returnView">返 回</el-button>

          <el-button v-if="roles == 'my' || roles == 'aotification' && finished == false && roles != 'backList'"
            size="small" type="primary" icon="el-icon-switch-button" @click="onterminate">终止流程
          </el-button>

          <!-- <el-button v-if="roles == 'my' && finished == false" size="small" type="success" icon="el-icon-check"
            @click="voluntarilyEnd">结束流程
          </el-button> -->

          <el-button v-else-if="roles == 'my_delegate' && finished == false" size="small" type="primary"
            icon="el-icon-switch-button" @click="onterminate">终止流程
          </el-button>

          <el-button v-else-if="buttons.termination_btn && finished == false && roles != 'backList'" size="small"
            type="primary" icon="el-icon-switch-button" @click="onterminate">终止流程
          </el-button>

          <el-button size="small" type="primary" icon="el-icon-refresh" @click="refreshPage">刷新流程</el-button>

          <template v-if="!finished && roles != 'backList'">
            <!-- 2022-08-09 -->
            <el-button size="small" type="primary" icon="el-icon-error" @click="overProcess">结束流程</el-button>
          </template>
          <!-- TODO: -->
          <template v-if="release">
            <el-tooltip effect="dark" placement="left">
              <!-- add 2022-07-29 -->
              <div slot="content">发布后点这里查看详情</div>
              <el-button style="float:right;margin-right:32px;" size="small" type="primary" :loading="published.loading"
                @click="showPublishedRelase">发布详情</el-button>
            </el-tooltip>
          </template>
          <template v-if="release">
            <el-tooltip effect="dark" placement="left">
              <!-- add 2022-07-29 -->
              <div slot="content">回滚后点这里查看详情</div>
              <el-button style="float:right;margin-right:32px;" size="small" type="primary" :loading="rollback.loading"
                @click="showRollbackDetailList">回滚详情</el-button>
            </el-tooltip>
          </template>
        </div>
        <table class="table">
          <tbody>
            <tr>
              <td class="td-name">流程标题</td>
              <td class="td-title" colspan="5" style="max-width:800px;">
                <span style="font-weight:700;">{{ scope.processTitle }}</span>
              </td>
            </tr>
            <tr>
              <td class="td-name">流程编号</td>
              <td>
                <span class="text">{{ scope.executionid }}</span>
                <el-button v-if="!finished" class="tag-read" size="small" type="text" icon="el-icon-document-copy"
                  :data-clipboard-text="urltest" @click="copy">复制编号
                </el-button>
              </td>
              <td class="td-name">申请人</td>
              <td>
                <el-tag type="info" size="">{{ scope.processApplyEntity.userName }}</el-tag>
              </td>
              <td class="td-name">申请类型</td>
              <td>
                {{ scope.applyEntity }}
                <el-tag type="info" size="">{{ scope.processDefinitionName }}</el-tag>
              </td>
              <!-- <td class="td-name">申请时间</td>
            <td>
              {{scope.processApplyEntity.applyTime}}
            </td> -->
            </tr>
            <tr>
              <td class="td-name">当前审批人</td>
              <td>
                <div v-for="item in undertakeData" class="detail-header-user" style="max-width:800px;">
                  <el-tag type="primary" v-for="key in item.users" :key="key">{{ key }}</el-tag>
                </div>
              </td>
              <td class="td-name">当前审批节点</td>
              <td>
                <el-tag type="primary" size="" v-if="scope.currentTaskName" effect="dark">{{ scope.currentTaskName }}
                </el-tag>
              </td>
              <td class="td-name">申请时间</td>
              <td>
                {{ scope.processApplyEntity.applyTime }}
              </td>
              <!-- <td class="td-name">当前审批状态</td>
            <td>
              <el-tag v-if="scope.finished" type="info" size="" effect="dark">已结束</el-tag>
              <el-tag v-else type="primary" size="" >审批中...</el-tag>
            </td> -->
            </tr>
          </tbody>
        </table>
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
    <div v-if="scope.processDefinitionKey !== 'subSystemOperation'" class="detail-content">
      <el-row :gutter="10">
        <el-col :span="13">
          <div class="detail-main relative">
            <div v-if="detailId == 'environment'" class="environment_img">
              <img v-if="detailName == '生产灰度'" src="../../../assets/img/PRODGAY.png" />
              <img v-else-if="detailName == '预发灰度'" src="../../../assets/img/UATGAY.png" />
              <img v-else-if="detailName == '生产环境' || detailName == '生产'" src="../../../assets/img/PRO.png" />
              <img v-else-if="detailName == '预发环境' || detailName == '预发'" src="../../../assets/img/UAT.png" />
              <img v-else-if="detailName == '压测环境' || detailName == '压测'" src="../../../assets/img/UAT02.png" />
            </div>
            <detail :detail="detail" :process-key="scope.processDefinitionKey">
              <template v-if="scope.processDefinitionName === 'ip加白审批流程'" slot="extraHtml">
                <div class="ip_result">
                  <el-button @click="downImg" v-if="isDownImg" type="primary" size="mini">下载图片</el-button>
                  <el-table :data="resdata" style="width: 100%">
                    <el-table-column prop="action" label="动作">
                    </el-table-column>
                    <el-table-column prop="status" label="状态">
                      <template slot-scope="scope">
                        <el-tag effect="dark"
                          :type="{ SUCCESS: 'success', FAILURE: 'danger', BUILDING: 'info' }[scope.row.status]">
                          {{ { FAILURE: '失败', SUCCESS: '成功', BUILDING: '构建中' }[scope.row.status] }}
                        </el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column prop="exception" label="原因">
                    </el-table-column>
                  </el-table>
                </div>
              </template>
              <template v-if="scope.processDefinitionKey == 'appPermissionProcess' && findAppPerStatusList.length"
                slot="extraHtml">
                <div class="ip_result">
                  <el-table :data="findAppPerStatusList" style="width: 100%">
                    <el-table-column prop="name" label="应用名称">
                      <template slot-scope="scope">
                        <div v-for="(item, index) in scope.row.name">{{ item }}</div>
                      </template>
                    </el-table-column>
                    <el-table-column prop="time" label="有效时间">
                    </el-table-column>
                    <el-table-column width="100px" prop="status" label="权限状态">
                      <template slot-scope="scope">
                        <el-tag v-if="scope.row.status == 0" effect="dark" type="warning">未生效</el-tag>
                        <el-tag v-if="scope.row.status == 1" effect="dark" type="success">有效中</el-tag>
                        <el-tag v-if="scope.row.status == 2" effect="dark" type="danger">已失效</el-tag>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>
              </template>
              <template v-if="scope.processApplyEntity.type === 'yanFaGongDanShenPi'" slot="extraHtml">
                <div class="ip_result">
                  <el-button @click="downImg" v-if="isDownImg" type="primary" size="mini">下载图片</el-button>
                </div>
              </template>
              <template v-if="scope.processApplyEntity.type === 'byteBaseProcess'" slot="extraHtml">
                <div class="ip_result">
                  <el-button @click="downImg" v-if="isDownImg" type="primary" size="mini">下载图片</el-button>
                </div>
              </template>
            </detail>
          </div>

          <template v-if="scope.processDefinitionName === '项目需求评审对接流程'">
            <!-- 当前这个判定方式有点二，但一时没想到更适合方式 2021-11-20 -->
            <el-row :gutter="10" :style="{ margin: '12px' }">
              <el-col :style="{ color: '#DA1D21', fontSize: '24px', fontWeight: 'bold', textAlign: 'center' }">
                运维价值观<br /><br />保障业务稳定&nbsp;注重运维安全&nbsp;提高工作效率&nbsp;优化运维成本<br /><br />
              </el-col>
            </el-row>
          </template>

        </el-col>
        <el-col :span="11">
          <!-- 流程节点 -->
          <div class="detail-main" v-if="bignContent.length > 1">
            <!-- 回滚按钮 -->
            <div v-if="release_List.length > 0" style="padding: 30px;text-align: center;">

              <el-button type="primary" v-for="item in release_List" :label="item.name" :key="item.name"
                @click="jumpDirectRelease(item.name)">
                {{ item.name }} 回滚
              </el-button>

            </div>

            <el-timeline :reverse="true">
              <el-timeline-item v-for="item in bignContent.slice(1)" :timestamp="item.status" placement="top">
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
                      <div v-if="row.children" class="card-children" :key="index">
                        <div class="card-item-children"
                          :class="row.children.length === 1 ? 'card-item-children-one' : ''"
                          v-for="oneFloorItem in row.children">
                          <div class="card-item-children-row" v-for="twoFloorItem in oneFloorItem">
                            <div class="card-item-children-info">{{ twoFloorItem.name }}</div>
                            <div class="card-item-children-info">
                              <div v-if="typeof twoFloorItem.value == 'boolean'">
                                <el-tag v-if="twoFloorItem.value" type="success" size="mini">是</el-tag>
                                <el-tag v-else type="danger" size="mini">否</el-tag>
                                <span v-if="twoFloorItem.addi" style="margin-left: 18px;">
                                  <!-- 是否存在附加信息 2021-12-08 -->
                                  {{ twoFloorItem.addi }}
                                </span>
                              </div>
                              <div v-else-if="twoFloorItem.label">{{ twoFloorItem.label }}</div>
                              <div v-else class="row-html" v-html="twoFloorItem.value"></div>
                            </div>
                          </div>
                        </div>
                      </div>
                      <!-- 是fulltext 2021-11-19 -->
                      <div v-else-if="row.fulltext" class="card-single-row" :key="index">
                        <div class="single-row-name">{{ row.name }}</div>
                        <div class="card-row-border"></div>
                        <div class="single-fulltext">
                          <div :id="'ft_menu_' + row.id" style="height:0 !important;display:hidden;"></div>
                          <div :id="'ft_cont_' + row.id" v-html="row.value"></div>
                          <!-- 下为主动出发富文本生成 -->
                          {{ initFulltext(row.id) }}
                        </div>
                      </div>

                      <!-- 是子表单，当前先处理为简单的复制代码 2021-11-19 -->
                      <template v-else-if="row.tp === 'subForm' || row.tp === 'subFormStart'">
                        <div class="card-single-row single-row-tit" :key="'sft_' + index">{{ row.name }} - 改 <i
                            :class="row.noShow ? 'el-icon-arrow-up' : 'el-icon-arrow-down'" style="margin-left: 24px;"
                            @click="changeSubShow(row)"></i></div><!-- 子表单标题 -->
                        <div class="card-row" :style="{ display: (row.noShow ? '' : 'none') }" :key="'sfc_' + index">
                          <template v-for="(subRow, subInd) in row.value">
                            <!-- 当前先处理为简单的复制代码，之后在考虑使用qian 2021-11-19 -->

                            <!-- 有 children -->
                            <div v-if="subRow.children" class="card-children" :key="subInd">
                              <div class="card-item-children"
                                :class="subRow.children.length === 1 ? 'card-item-children-one' : ''"
                                v-for="oneFloorItem in subRow.children">
                                <div class="card-item-children-row" v-for="twoFloorItem in oneFloorItem">
                                  <div class="card-item-children-info">{{ twoFloorItem.name }}</div>
                                  <div class="card-item-children-info">
                                    <div v-if="typeof twoFloorItem.value == 'boolean'">
                                      <el-tag v-if="twoFloorItem.value" type="success" size="mini">是</el-tag>
                                      <el-tag v-else type="danger" size="mini">否</el-tag>
                                      <span v-if="twoFloorItem.addi" style="margin-left: 18px;">
                                        <!-- 是否存在附加信息 2021-12-08 -->
                                        {{ twoFloorItem.addi }}
                                      </span>
                                    </div>
                                    <div v-else-if="twoFloorItem.label">{{ twoFloorItem.label }}</div>
                                    <div v-else class="row-html"
                                      v-html="((twoFloorItem.value === true || twoFloorItem.value === false) && twoFloorItem.vid) ? twoFloorItem.vid : twoFloorItem.value">
                                    </div>
                                  </div>
                                </div>
                              </div>
                            </div>
                            <!-- 是fulltext 2021-11-19 -->
                            <div v-else-if="subRow.fulltext" class="card-single-row" :key="subInd">
                              <div class="single-row-name">{{ subRow.name }}3344</div>
                              <div class="card-row-border"></div>
                              <div class="single-fulltext">
                                <div :id="'ft_menu_' + subRow.id" style="height:0 !important;display:hidden;"></div>
                                <div :id="'ft_cont_' + subRow.id" v-html="subRow.value"></div>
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
                                  <el-tag v-if="subRow.value" type="success" size="small">是</el-tag>
                                  <el-tag v-else type="info" size="small">否</el-tag>
                                  <span v-if="subRow.addi" style="margin-left: 18px;">
                                    <!-- 是否存在附加信息 2021-12-08 -->
                                    {{ subRow.addi }}
                                  </span>
                                </div>
                                <div
                                  v-else-if="subRow.id == 'upload' || subRow.type == 'upload' || subRow.tp === 'upload' || (subRow.files && subRow.files.length)">
                                  <div v-if="!subRow.files">
                                    <el-tooltip effect="dark" content="点击下载" placement="right-end">
                                      <el-link @click="onDownloadfile(subRow.link, subRow.value)" type="primary">
                                        {{ subRow.value }}
                                      </el-link>
                                    </el-tooltip>
                                  </div>
                                  <div v-else v-for="file in subRow.files">
                                    <el-tooltip effect="dark" content="点击下载" placement="right-end">
                                      <el-link @click="onDownloadfile(file.link, file.value)" type="primary">
                                        {{ file.value }}
                                      </el-link>
                                    </el-tooltip>
                                  </div>
                                </div>
                                <div
                                  v-else-if="subRow.value && typeof (subRow.value) === 'string' && ((subRow.value.indexOf('T') !== -1) && (subRow.value.indexOf('+') !== -1) && (subRow.value.indexOf('-') !== -1) && (subRow.value.indexOf(':') !== -1))"
                                  class="row-html">{{ subRow.value | gmtToNor }}
                                </div><!-- 暂定认为标准时间处理 add 2021-10-15 -->
                                <div v-else class="row-html">{{ subRow.show ? subRow.show : subRow.value }}</div>
                              </div>
                            </div>

                          </template>
                        </div>
                      </template>
                      <div class="drawer-body"
                        v-else-if="scope.processDefinitionKey == 'domainConfigurationResolveProccess' && detailTable.includes(row.id)"
                        :key="row.id">
                        <el-row :gutter="10">
                          <el-form ref="dynamic-form" :model="form">
                            <el-col :span="24" class="release">
                              <el-form-item v-if="row.id == 'domainsNotAdd'">
                                <p>
                                  <span class="name">未添加托管商的域名(当发起流程时未添加托管商账号时生效):</span>
                                  <span class="result su"></span>
                                  <span class="result"></span>
                                </p>
                                <el-input v-model="form.domainsNotAdd.value" type="textarea" disabled
                                  :autosize="{ minRows: 3 }" placeholder="" clearable></el-input>
                              </el-form-item>
                              <!-- && form.domainsOk.num >0 -->
                              <el-form-item v-if="row.id == 'domainsOk'">
                                <p>
                                  <span class="name">已经处理的域名中处理完成且成功的域名:</span>
                                  <span class="result su"></span>
                                  <span class="result"></span>
                                </p>
                                <el-input v-model="form.domainsOk.value" type="textarea" disabled
                                  :autosize="{ minRows: 3 }" placeholder="" clearable></el-input>
                              </el-form-item>
                              <!-- && form.domainsFail.num >0-->
                              <el-form-item v-if="row.id == 'domainsFail'">
                                <p>
                                  <span class="name">已经处理的域名中处理失败的域名:</span>
                                  <span class="result su"></span>
                                  <span class="result"></span>
                                </p>
                                <el-input v-model="form.domainsFail.value" type="textarea" disabled
                                  :autosize="{ minRows: 3 }" placeholder="" clearable></el-input>
                              </el-form-item>
                              <!-- && form.domainsNotIn.num >0 -->
                              <el-form-item v-if="row.id == 'domainsNotIn'">
                                <p>
                                  <span class="name">已经处理的域名中不在我们系统中的域名:</span>
                                  <span class="result su"></span>
                                  <span class="result"></span>
                                </p>
                                <el-input v-model="form.domainsNotIn.value" type="textarea" disabled
                                  :autosize="{ minRows: 3 }" placeholder="" clearable></el-input>
                              </el-form-item>
                              <!-- && form.domainsAdd.num >0 -->
                              <el-form-item v-if="row.id == 'domainsAdd'">
                                <p>
                                  <span class="name">已经处理的域名中已经绑定过托管商的域名:</span>
                                  <span class="result su"></span>
                                  <span class="result"></span>
                                </p>
                                <el-input v-model="form.domainsAdd.value" type="textarea" disabled
                                  :autosize="{ minRows: 3 }" placeholder="" clearable></el-input>
                              </el-form-item>
                              <!-- && (form.domainsAddOk.num >0 || form.domainsAddFail.num > 0) -->
                              <el-form-item v-if="row.id == 'domainsAddOk'">
                                <p>
                                  <span class="name">添加托管商</span><span class="result su">成功：{{ form.domainsAddOk.num ||
                                    0
                                  }}个</span><span class="result">失败：{{ form.domainsAddFail.num || 0
                                    }}个</span><span>失败域名如下：</span>
                                </p>
                                <el-input v-model="form.domainsAddFail.value" type="textarea" disabled
                                  :autosize="{ minRows: 3 }" placeholder="" clearable></el-input>
                              </el-form-item>
                              <!-- && (form.domainsNSOk.num >0 || form.domainsNSFail.num > 0)-->
                              <el-form-item v-if="row.id == 'domainsNSOk'">
                                <p>
                                  <span class="name">添加NS</span><span class="result su">成功：{{ form.domainsNSOk.num || 0
                                  }}个</span><span class="result">失败：{{ form.domainsNSFail.num || 0
                                    }}个</span><span>失败域名如下：</span>
                                </p>
                                <el-input v-model="form.domainsNSFail.value" type="textarea" :autosize="{ minRows: 3 }"
                                  disabled placeholder="" clearable></el-input>
                              </el-form-item>
                              <!-- && (form.domainsTSOk.num >0 || form.domainsTSFail.num > 0)-->
                              <el-form-item v-if="row.id == 'domainsTSOk'">
                                <p>
                                  <span class="name">添加代理TS</span><span class="result su">成功：{{ form.domainsTSOk.num ||
                                    0
                                  }}个</span><span class="result">失败：{{ form.domainsTSFail.num || 0
                                    }}个</span><span>失败域名如下：</span>
                                </p>
                                <el-input v-model="form.domainsTSFail.value" type="textarea" :autosize="{ minRows: 3 }"
                                  disabled placeholder="" clearable>
                                </el-input>
                              </el-form-item>
                            </el-col>
                          </el-form>
                        </el-row>
                      </div>
                      <!-- 其他 -->
                      <div v-else class="card-row-list" :key="index">
                        <div class="card-row-name">{{ row.name }}</div>
                        <div class="card-row-border"></div>
                        <div class="card-row-text">
                          <div v-if="typeof row.value == 'boolean'">
                            <el-tag v-if="row.value" type="success" size="small">是</el-tag>
                            <el-tag v-else type="info" size="small">否</el-tag>
                            <span v-if="row.addi" style="margin-left: 18px;">
                              <!-- 是否存在附加信息 2021-12-08 -->
                              {{ row.addi }}
                            </span>
                          </div>
                          <div
                            v-else-if="row.id == 'upload' || row.type == 'upload' || row.tp === 'upload' || (row.files && row.files.length)">
                            <div v-if="!row.files">
                              <el-tooltip effect="dark" content="点击下载" placement="right-end">
                                <el-link @click="onDownloadfile(row.link, row.value)" type="primary">{{ row.value }}
                                </el-link>
                              </el-tooltip>
                            </div>
                            <div v-else v-for="file in row.files">
                              <el-tooltip effect="dark" content="点击下载" placement="right-end">
                                <el-link @click="onDownloadfile(file.link, file.value)" type="primary">{{ file.value }}
                                </el-link>
                              </el-tooltip>
                            </div>
                          </div>
                          <div
                            v-else-if="row.value && typeof (row.value) === 'string' && ((row.value.indexOf('T') !== -1) && (row.value.indexOf('+') !== -1) && (row.value.indexOf('-') !== -1) && (row.value.indexOf(':') !== -1))"
                            class="row-html">{{ row.value | gmtToNor }}
                          </div><!-- 暂定认为标准时间处理 add 2021-10-15 -->
                          <div v-else class="row-html">{{ row.show ? row.show : row.value }}</div>
                        </div>
                      </div>

                    </template>
                  </div><!-- card-row -->

                </el-card>
              </el-timeline-item>
            </el-timeline>

          </div>
        </el-col>
      </el-row>
    </div>
    <div v-else class="detail-content">
      <section>
        <subSysDetail :detail="detail" :instanceId="scope.processInstanceid" :processInfo="scope"></subSysDetail>
      </section>
    </div>

    <el-dialog title="发布详情" width="calc(100% - 480px)" style="max-height:98vh;" :visible.sync="published.show">
      <el-table :data="published.datas" height="66vh">
        <!-- <el-table-column type="selection" align="center" width="55"></el-table-column> -->
        <el-table-column prop="projectName" label="项目" width="80px">
        </el-table-column>
        <el-table-column prop="environment" label="发布环境" align="center" width="80px">
        </el-table-column>
        <el-table-column prop="jobName" label="应用名"></el-table-column>
        <el-table-column label="分组" width="160px">
          <template slot-scope="scope">
            <template v-if="scope.row.groupName">
              {{ scope.row.groupName }}
            </template>
            <template v-else-if="scope.row.groupVO">
              <template v-for="(group, gind) in scope.row.groupVO">{{ group.groupName }}{{ (scope.row.groupVO.length -
                1) >
                gind ? ',' : '' }}</template>
            </template>
          </template>
        </el-table-column>
        <el-table-column label="发布节点" align="center" width="240px">
          <template slot-scope="scope">
            <template v-if="!scope.row.cbList">
              ---
            </template>
            <template v-else-if="scope.row.cbList.length < 5">
              <template v-for="(cb, cbInd) in scope.row.cbList">
                <el-tag :key="'cb_' + cbInd" type="info" effect="plain" size="mini">{{ cb }}</el-tag>{{ cbInd >=
                  (scope.row.cbList.length - 1) ? '' : ' , ' }}
              </template>
            </template>
            <template v-else>
              <el-popover placement="right" width="400" trigger="hover">
                <template v-for="(cb, cbInd) in scope.row.cbList">
                  <el-tag :key="'cb_' + cbInd" type="info" effect="plain" size="mini">{{ cb }}</el-tag>{{ cbInd >=
                    (scope.row.cbList.length - 1) ? '' : ' , ' }}
                </template>
                <template v-for="(cb, cbInd) in scope.row.cbList" slot="reference">
                  <el-tag v-if="cbInd < 4" :key="'cb_' + cbInd" type="info" effect="plain" size="mini">{{ cb
                  }}</el-tag>{{ cbInd >= 3 ? '' : ' , ' }}
                </template>
              </el-popover>
            </template>
          </template>
        </el-table-column>
        <el-table-column align="center" label="节点数量" width="120px">
          <template slot-scope="scope">
            <span v-if="scope.row.cbList && scope.row.cbList.length">{{ scope.row.cbList.length }}</span>
            <span v-else>--</span>
          </template>
        </el-table-column>
        <el-table-column prop="operator" label="操作人" width="120px"></el-table-column>
        <el-table-column prop="startTime" align="center" label="发布时间" width="140px"></el-table-column>
        <el-table-column prop="useTime" label="耗时" align="center" width="100px">
          <template slot-scope="scope">
            <div style="width:100%;text-align:right;">{{ (scope.row.useTime || scope.row.useTime === 0) ?
              (scope.row.useTime + '秒') : '执行中' }}</div>
          </template>
        </el-table-column>
        <!-- 2022-10-15，流程详情页取消显示重新按钮 -->
        <!-- <el-table-column align="center" label="重新发布" width="120" v-if="canrollbakBet">
          <template slot-scope="scope">
            <el-button type="primary" size="mini" @click="jumpDirectRelease2(scope.row)">
              重新发布
            </el-button>
          </template>
        </el-table-column> -->
        <el-table-column prop="publishStatus" label="状态" align="center" width="80px">
          <template slot-scope="scope">
            <div>
              <div v-if="scope.row.publishStatus == 'SUCCESS'">
                <el-tooltip class="item" effect="dark" content="成功" placement="top-start">
                  <el-button type="success" size="mini" icon="el-icon-check" circle></el-button>
                </el-tooltip>
              </div>
              <div v-else-if="scope.row.publishStatus == 'ABORTED'">
                <el-tooltip class="item" effect="dark" content="终止" placement="top-start">
                  <el-button type="warning" size="mini" icon="el-icon-minus" circle></el-button>
                </el-tooltip>
              </div>
              <div v-else-if="scope.row.publishStatus == 'FAILURE'">
                <el-tooltip class="item" effect="dark" content="失败" placement="top-start">
                  <el-button type="danger" size="mini" icon="el-icon-close" circle></el-button>
                </el-tooltip>
              </div>
              <div v-else-if="scope.row.publishStatus == 'queued'">
                <el-tooltip class="item" effect="dark" content="队列中" placement="top-start">
                  <el-button type="primary" :loading="true" size="mini" circle></el-button>
                </el-tooltip>
              </div>
              <div v-else-if="scope.row.publishStatus == 'un_publish'">
                <el-tooltip class="item" effect="dark" content="未发布" placement="top-start">
                  <el-button type="info" icon="el-icon-warning-outline" size="mini" circle></el-button>
                </el-tooltip>
              </div>
              <div v-else>
                <el-tooltip class="item" effect="dark" content="发布中" placement="top-start">
                  <el-button type="primary" :loading="true" size="mini" circle></el-button>
                </el-tooltip>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="80px">
          <template slot-scope="scope">
            <div class="">
              <a style="color: #13c2c2" @click="handleUpdetail(scope.row)">详情日志</a>
            </div>
            <div class="" v-if="scope.row.publishing && scope.row.canCancelPublish">
              <a style="color: #13c2c2" @click="stopProcesse(scope.row)">终止</a>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 回滚详情 -->
    <el-dialog title="回滚详情" width="calc(100% - 480px)" style="max-height:98vh;" :visible.sync="rollback.show">
      <el-table :data="rollback.datas" height="66vh">
        <el-table-column prop="appName" align="center" label="应用名"></el-table-column>
        <el-table-column prop="project" align="center" label="项目"></el-table-column>
        <el-table-column align="center" label="发布环境">
          <template slot-scope="scope">
            {{
              scope.row.env === "UAT"
                ? "预发环境"
                : (scope.row.env === "PRD"
                  ? "生产环境"
                  : (scope.row.env === "UAT02"
                    ? "压测环境"
                    : "-"))
            }}
          </template>
        </el-table-column>
        <el-table-column prop="groupName" align="center" label="分组"></el-table-column>
        <el-table-column prop="version" align="center" label="回滚版本号"></el-table-column>
        <el-table-column prop="userName" align="center" label="操作人"></el-table-column>
        <el-table-column prop="createTime" align="center" label="回滚时间">
          <template slot-scope="scope">
            {{ scope.row.createTime }}
          </template>
        </el-table-column>
        <el-table-column prop="batch" align="center" label="发布批次"></el-table-column>
        <el-table-column align="center" label="应用分类">
          <template slot-scope="scope">
            {{
              scope.row.appType + "" === "1"
                ? "前端组"
                : scope.row.appType + "" === "2"
                  ? "后端组"
                  : "-"
            }}
          </template>
        </el-table-column>
        <el-table-column align="center" label="回滚状态">
          <template slot-scope="scope">
            <template v-if="scope.row.status + '' === '0'">
              <el-tooltip class="item" effect="dark" content="待处理" placement="top-start">
                <el-button type="primary" size="mini" :loading="true" circle></el-button>
              </el-tooltip>
            </template>
            <template v-else-if="scope.row.status + '' === '1'">
              <el-tooltip class="item" effect="dark" content="正在回滚" placement="top-start">
                <el-button type="primary" size="mini" :loading="true" circle></el-button>
              </el-tooltip>
            </template>
            <template v-else-if="scope.row.status + '' === '2'">
              <el-tooltip class="item" effect="dark" content="成功" placement="top-start">
                <el-button type="success" size="mini" icon="el-icon-check" circle></el-button>
              </el-tooltip>
            </template>
            <template v-else-if="scope.row.status + '' === '3'">
              <el-tooltip class="item" effect="dark" content="失败" placement="top-start">
                <el-button type="danger" size="mini" icon="el-icon-close" circle></el-button>
              </el-tooltip>
            </template>
          </template>
        </el-table-column>
        <!-- 2022-10-15，流程详情页取消显示重新按钮 -->
        <!-- <el-table-column align="center" label="重新回滚" width="120" v-if="canrollbakBet">
          <template slot-scope="scope">
            <el-button type="primary" size="mini" @click="jumpDirectRelease1(scope.row)">
              重新回滚
            </el-button>
          </template>
        </el-table-column> -->
        <el-table-column label="操作" align="center" width="80px">
          <template slot-scope="scope">
            <div class="">
              <a style="color: #13c2c2" @click="handleUpdetail1(scope.row)">详情日志</a>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 日志 -->
    <el-dialog :title="logdetail.title" width="calc(100% - 480px)" style="max-height:98vh;"
      :visible.sync="logdetail.show">
      <component v-if="logdetail.show" :is="which_to_show" :mode_id="logdetail.id">
      </component>
    </el-dialog>
  </div>
</template>

<script>
import Clipboard from "clipboard";
import detail from "./detail/detail";
import subSysDetail from "./detail/subSysDetail";

import { resultAnalysis } from '@/utils/resultReduction'
import style from "@/styles/variables.scss";
import E from "wangeditor";
import { getSocket } from '@/utils/webSocket'
import { parseTime } from "@/utils/validate"
const { normalizeAppointmentFieldNames } = require("@/utils/appointmentField")

export default {
  components: {
    detail, subSysDetail,
    "logDetail": () => import("../Rollback/log_detail"),
    "processPublishDetail": () => import("../Approval/Renew/processPublishDetail"),
  },
  data() {
    return {
      isDownImg: false,
      resdata: [],
      pushStatUs: { 发布构建中: 'info', 程序异常: 'danger', 发布成功: 'success', 发布失败: 'danger' },
      ipStatus: 0,
      pushStatus: '',
      logdetail: {
        show: false,
        id: '',
        title: ''
      },
      which_to_show: '',
      tableBgColor: { // add 2021-12-17
        background: style.black,
        color: style.white,
        fontWeight: 700
      },
      detailTable: [
        'domainsFail',
        'domainsNotIn',
        'domainsAdd',
        'domainsOk',
        'domainsNSOk',
        'domainsNSFail',
        'domainsAddOk',
        'domainsAddFail',
        'domainsTSOk',
        'domainsTSFail',
        'domainsNotAdd'],
      form: {},
      scope: {
        processApplyEntity: {}
      },
      release: false,
      roles: '',
      buttons: '',
      urltest: '',
      alertimg: '',
      bignContent: [],
      finished: false,
      detailId: null,
      detailName: null,
      drawerLoading: true,
      // search_data: {},
      detail: [],
      undertakeData: [],
      fulltextObj: { // add 2021-11-01
      },
      canRollbak: false, // 是否显示回滚按钮 add 2021-12-13
      rollBakDatas: [], // 回滚数据列表 add  2021-12-17
      rollBakConf: { // 回滚配置 2022-02-08
        vero: {
          code: 'publish-sdyw',
          list: '/publish/queryRollbackByProInstId',
          sub: '/publish/addRollback',
          pubUrl: 'releaseURL',
        },
        ver3: {
          code: 'publish-new-java',
          list: '/publish/rollback/queryRollbackByProInstId',
          sub: '/publish/rollback/addRollback',
          pubUrl: 'releaseURL3',
        },
      },
      curRollBak: { // 当前回滚配置 2022-02-08
      },
      published: { // add 2022-07-20
        loading: false,
        show: false,
        datas: [], // 数据列表
      },
      rollback: { // add 2022-07-20
        loading: false,
        show: false,
        datas: [], // 数据列表
      },
      release_List: [],
      release_value: '',
      wsSocket: null,
      canrollbakBet: true,
      user_id: 0,
      category: '',
      findAppPerStatusList: []
    }
  },
  created() {
    const that = this
    setTimeout(() => {
      that.getDetail()
      let userData = JSON.parse(sessionStorage.getItem('user'));
      that.user_id = userData.user.id;
    }, 500)
    // this.getOfflineDomainDetail(this.scope);
  }, // created
  beforeDestroy() {
    // 销毁编辑器
    for (let key in this.fulltextObj) {
      let ft = this.fulltextObj[key];
      if (ft) {
        if (ft.destroy) {
          ft.destroy();
        }
        delete this.fulltextObj[key];
      }
    }
    // 关闭ws
    if (this.wsSocket) {
      // this.wsSocket.onclose()
      this.wsSocket.close()
      this.wsSocket = null
    }
  }, // beforeDestroy

  methods: {
    formatIsoDateTime(val) {
      if (val == null || val === '') return val;
      const s = String(val).trim();
      if (/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$/.test(s)) return s;
      if (/^\d{4}-\d{2}-\d{2}T/.test(s) || /GMT|UTC|Z$/i.test(s) || val instanceof Date) {
        return parseTime(val, '{y}-{m}-{d} {h}:{i}:{s}') || s;
      }
      return s;
    },
    downImg() {
      this.$getdown(this.baseURL + this.site.filedownload, {
        filePath: this.isDownImgInfo.link,
      }).then((res) => {
        this.downloadCode(res, "application/vnd.ms-excel", this.isDownImgInfo.value);
      });
    },
    init() {
      let details = JSON.parse(sessionStorage.getItem("details"));
      // console.log("details", details)
      this.scope = details.scope;
      this.getImg(this.scope);
      this.getDlog(this.scope);
      this.buttons = details.buttons || "";
      this.roles = details.type || "";
      this.search_data = details.search_data || "";
      this.getdata(this.scope);
      this.category = this.scope.processApplyEntity.category ? this.scope.processApplyEntity.category : ''
      // 发布按钮展示 BAS ZF BW dc BIB
      // if (this.scope.processDefinitionKey == "appReleasePublishProcess" || this.scope.processDefinitionKey == "imReleasePublishProcess" || this.scope.processDefinitionKey == "basReleaseProcess" || this.scope.processDefinitionKey == "payReleaseProcess" || this.scope.processDefinitionKey == "dcEbpayReleaseProcess" || this.scope.processDefinitionKey == "jysReleaseProcess"|| this.scope.processDefinitionKey == "dcReleaseProcess") {
      if (this.scope.processDefinitionKey == "appReleasePublishProcess" || this.scope.processDefinitionKey == "intPayReleaseProcess" || this.scope.processDefinitionKey == "basReleaseProcess" || this.scope.processDefinitionKey == "payReleaseProcess" || this.scope.processDefinitionKey == "dcEbpayReleaseProcess" || this.scope.processDefinitionKey == "jysReleaseProcess" || this.scope.processDefinitionKey == "dcReleaseProcess") {
        this.release = true;
      }
      if (this.roles == 'backList') {
        this.getRelaseType()
      }
      if (this.scope.processDefinitionKey === 'ipAddWhiteProcess') {
        const uploadImg = details.scope.processApplyEntity.detail.find(x => x.id === "upload") || {}
        const files = uploadImg.files || []
        const [{ link = '', value = '' }] = files
        this.isDownImg = !!link;
        this.isDownImgInfo = {
          link, value
        }
      }
      if (this.scope.processDefinitionKey === 'yanFaGongDanShenPi') {
        const uploadImg = details.scope.processApplyEntity.detail.find(x => x.id === "uploadImg") || {}
        const files = uploadImg.files || []
        const [{ link = '', value = '' }] = files
        this.isDownImg = !!link;
        this.isDownImgInfo = {
          link, value
        }
      }
      if (this.scope.processDefinitionKey === 'byteBaseProcess') {
        const uploadImg = details.scope.processApplyEntity.detail.find(x => x.id === "upload") || {}
        const files = uploadImg.files || []
        const [{ link = '', value = '' }] = files
        this.isDownImg = !!link;
        this.isDownImgInfo = {
          link, value
        }
      }
      if (this.wsSocket) return;
      this.wsSocket = getSocket(this.publish3execWS, {}, (data, ws) => {
        // let info = data.data
        // console.log(`getSocket`, data);
        if (data && data.data) {
          try {
            let obj = JSON.parse(data.data);
            if (obj && obj.bizType === 'OA_JENKINS_PUBLISH' && this.user_id == Number(obj.toUser)) {
              this.getPublishedRelase()
              this.$notify({
                title: "应用已经全部发布提交",
                message: obj.message,
                duration: 8000
              });
            }
            if (obj && obj.bizType === 'OA_JENKINS_ROLLBACK' && this.user_id == Number(obj.toUser)) {
              this.getrollbackDetailList()
              this.$notify({
                message: `应用已经全部回滚提交`,
                type: 'success',
                duration: 8000
              });
            }

            // if(obj && obj.bizType === 'JENKINS_PUBLISH'&&!obj.data){
            //   // 刷新
            //   this.getPublishedRelase()
            //   	this.$notify({
            //       title: "应用已经全部发布提交",
            //       message: obj.message,
            //       type: 'success',
            //       duration: 8000
            //     });
            // }
            //  if(obj && obj.bizType === 'JENKINS_ROLLBACK_ADD'){
            //   // 刷新
            //   this.getrollbackDetailList()
            //   	this.$notify({
            //       message: `应用已经全部回滚提交`,
            //       type: 'success',
            //       duration: 8000
            //     });
            // }
            if (obj && obj.bizType === 'JENKINS_ROLLBACK' && obj.data) {
              let pld = obj.data;
              let id = pld.id + '';
              this.rollback.datas.forEach((log) => {
                if (log.id + '' === id) {
                  // console.log(`has change ... [${JSON.stringify(pld)}] ...`);
                  log.status = pld.status;
                  log.doneTime = pld.doneTime;
                  return true;
                }
              });
            }


          } catch (e) {
            console.log(`err getSocket bak ... `, e);
          }
        }
      });
      // console.log(` init scope ... `, this.scope);
    },
    // 更新状态
    async getDetail() {
      let self = this;

      // 1. 安全读取并解析 sessionStorage
      let details = null;
      try {
        const detailsStr = sessionStorage.getItem("details");
        details = detailsStr ? JSON.parse(detailsStr) : null;
      } catch (e) {
        console.error("解析 sessionStorage 失败:", e);
      }

      // 2. 前置安全检查（洋葱式校验）
      // 确保 details 存在，且 scope 存在，且 executionid 存在
      const hasValidData = details && details.scope && details.scope.executionid;
      console.error(hasValidData, "数据缺失：无法获取 hasValidData");
      if (!hasValidData) {
        console.error("数据缺失：无法获取 executionid");
        // 如果有缓存但已完成，尝试初始化；否则直接返回防止后面 self.$get 崩溃
        if (details?.scope?.finished) {
          return self.init();
        }
        // 可选：给用户一个提示
        // if (self.$message) self.$message.error("会话已过期，请重新进入");
      }

      // 3. 逻辑分流：如果已完成，直接初始化
      if (details.scope.finished) {
        return self.init();
      }

      // 4. 开始异步请求流程
      self.drawerLoading = true;

      try {
        // 此时 details.scope.executionid 已通过上方校验，绝对安全
        const res = await self.$get(self.baseURL + self.site.processlistPage, {
          page: 1,
          size: 10,
          processInstanceId: details.scope.executionid
        });

        if (res && res.code == 0 && res.object && res.object.content) {
          const content = res.object.content;

          // --- 以下为你原始的业务逻辑处理，未做变动 ---
          content.forEach((e) => {
            if (e.processApplyEntity && e.processApplyEntity.detail) {
              try {
                // 解析详情 JSON
                const detailObj = JSON.parse(e.processApplyEntity.detail);
                e.processApplyEntity.detail = Array.isArray(detailObj) ? detailObj[0] : detailObj;
              } catch (jsonErr) {
                console.error("解析 processApplyEntity.detail 失败:", jsonErr);
              }
            }
          });

          content.forEach(item => {
            const detail = item.processApplyEntity.detail;
            if (detail && typeof detail.forEach === 'function') {
              detail.forEach(elem => {
                // 执行你原有的结果解析函数
                item = resultAnalysis(elem, item);
              });
            }
          });
          // --- 以上逻辑结束 ---

          self.drawerLoading = false;

          // 5. 重新构造 details 对象并存入缓存
          // 保持原有的 type 和 buttons，如果没有则给默认值
          let detailsReset = {
            scope: content[0],
            buttons: details.buttons || [],
            type: details.type || 'all'
          };

          // 兼容原有特殊类型逻辑
          if (details.type === "aotification" || details.type === "backList") {
            detailsReset.type = details.type;
          }

          sessionStorage.setItem('details', JSON.stringify(detailsReset));

          // 6. 执行初始化
          self.init();

        } else {
          console.warn("后端返回数据格式不正确或 code 非 0");
        }
      } catch (err) {
        console.error("网络请求或业务处理异常:", err);
      } finally {
        // 确保无论如何都会关闭 loading
        self.drawerLoading = false;
      }
    },
    /** 返回上级 */
    returnView() {
      switch (this.roles) {
        case 'my':
          this.$router.push({
            name: "processMy",
            params: { cache: true }
          });
          break;
        case 'aotification':
          this.$router.push({
            name: "aotification",
            params: { cache: true }
          });
          break;
        case 'join':
          this.$router.push({
            name: "processParticipate",
            params: { cache: true }
          });
          break;
        case 'all':
          this.$router.push({
            name: "processAll",
            params: { cache: true }
          });
          break;
        case 'my_delegate':
          this.$router.push({
            name: "Mydelegate",
            params: { cache: true }
          });
          break;
        case 'proxyAll':
          this.$router.push({
            name: "proxyAll",
            params: { cache: true }
          });
          break;
        case 'carbon_copy':
          this.$router.push({
            name: "carbonCopy",
            params: { cache: true }
          });
          break;
        case 'backList':
          this.$router.push({
            name: "backList",
            params: { cache: true }
          });
          break;

        default:
          break;
      }
    }
    ,

    /** 刷新流程详情 */
    refreshPage() {
      this.getImg(this.scope);
      this.getDlog(this.scope);
      this.getdata(this.scope);
    }
    ,

    /**
     * 得到回滚列表
     * add 2021-12-13
     */
    getRollbakList() {
      // console.log(' getRollbakList ... ', this);
      const processInstanceId = this.scope.processInstanceid;
      // console.log(` get url [${url}]`);
      const that = this;
      // code=publish-new-java&url=/publish/rollback/queryRollbackByProInstId?
      this.$get(
        this.baseURL + this.site.getConfiguration, {
        // code: 'publish-sdyw',
        // url: '/publish/queryRollbackByProInstId?processInstanceId=' + processInstanceId,
        // code: 'publish-new-java',
        // url: `/publish/rollback/queryRollbackByProInstId?processInstanceId=${processInstanceId}`,
        code: this.curRollBak.code,
        url: `${this.curRollBak.list}?processInstanceId=${processInstanceId}`,
      }).then((res) => {
        // console.log(res);
        // if (res && res.data && res.data.length) {
        //   that.rollBakDatas = res.data;
        // }
        if (res && res.code === 0 && res.object) {
          const objStr = res.object;
          const obj = JSON.parse(objStr);
          if (obj.data && obj.data.length) {
            that.rollBakDatas = obj.data;
          }
        }
      });

    }
    , // getRollbakList

    /**
     * 进行应用回滚
     * add 2021-12-13
     */
    appRollBak() {
      // console.log(` appRollBak ... `);
      if (this.rollBakDatas && this.rollBakDatas.length) {
        this.$message.success({
          duration: 10000,
          showClose: true,
          message: '该流程，已经成功提交过回滚请求，请自行登录发布系统->回滚管理，进行操作',
        });
        return;
      }
      const that = this;
      that.$confirm('确认同步应用信息到发布系统进行回滚\n实际回滚操作需到发布系统进行回滚操作', '回滚二次确认：', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }).then(() => {
        // 这里之后进行混滚请求
        // console.log(`ready to appRollBak ... `);
        that.execRollBak();
      });
    }, // appRollBak
    /**
     * 进行实际的回滚请求
     * add 2021-12-18
     */
    execRollBak() {
      const scope = this.scope;
      const detail = this.detail;
      let params = {
        processInstanceId: this.scope?.processInstanceid,
        title: scope.processTitle || "",
        userName: sessionStorage.getItem("ms_username"),
      };
      let paramArr = [];
      let rollData = undefined;
      // let appType = 2;
      for (let ind in detail) {
        const data = detail[ind];
        if (data.id === 'application' && data.children && data.children.length) {
          rollData = data.children;
          // console.log(`application >>> ` + JSON.stringify(data.children));
          // debugger
        } else if (data.id === 'category') {
          params.appType = (data.value === '前端组') ? 1 : 2;
        }
      }
      if (rollData) {
        let batch = 0;
        for (let bInd in rollData) {
          const batchs = rollData[bInd];
          batch++;
          for (let cInd in batchs) {
            let child = batchs[cInd];
            if (!child || !child.parameters || child.parameters.canRollback !== '支持') {
              continue;
            }
            let dp = {
              ...params,
              batch: batch,
              appName: child.name,
              env: child.env,
              project: child.project_name,
              version: child.parameters.rollback_ver,
              filePath: child.parameters.file_path,
            };
            paramArr.push(dp);
          }
        }
      }
      let times = 0;
      for (let pInd in paramArr) {
        let prm = paramArr[pInd];
        times++;
        // code=publish-new-java&url=/publish/rollback/addRollback?
        this.$get(
          this.baseURL + this.site.getConfiguration, {
          // code: 'publish-sdyw',
          // url: `/publish/addRollback?appName=${prm.appName}&appType=${prm.appType}&batch=${prm.batch}&env=${prm.env}&processInstanceId=${prm.processInstanceId}&project=${prm.project}&title=${prm.title}&userName=${prm.userName}&version=${prm.version}&filePath=${prm.filePath}`,
          // code: 'publish-new-java',
          // url: `/publish/rollback/addRollback?appName=${prm.appName}&appType=${prm.appType}&batch=${prm.batch}&env=${prm.env}&processInstanceId=${prm.processInstanceId}&project=${prm.project}&title=${prm.title}&userName=${prm.userName}&version=${prm.version}&filePath=${prm.filePath}`,
          code: this.curRollBak.code,
          url: `${this.curRollBak.sub}?appName=${prm.appName}&appType=${prm.appType}&batch=${prm.batch}&env=${prm.env}&processInstanceId=${prm.processInstanceId}&project=${prm.project}&title=${prm.title}&userName=${prm.userName}&version=${prm.version}&filePath=${prm.filePath}`,
        }).then((res) => {
          // console.log('publish/rollback bak >> ', res);
          times--;
          if (times === 0) {
            // 进行消息提示弹出
            this.$message.success({
              duration: 10000,
              showClose: true,
              message: '回滚消息推送成功，请自行进入发布系统->回滚管理，进行操作',
            });
            this.getRollbakList();
            // 打开新窗体到目标发布系统 2022-02-16
            this.openPublish();
          }
        });
      }

    }
    , // execRollBak

    /**
     * 去到发布系统的回滚
     * add 2022-02-16
     */
    openPublish() {
      let url = `${this[this.curRollBak.pubUrl]}/#/rollback/app_list?processInstanceId=${this.scope.processInstanceid}`;
      console.log(` openPublish open [${url}] ... `);
      window.open(url);
    }, // openPublish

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
        this.$post(this.baseURL + this.site.publishCancel + "/" + this.scope.processInstanceid).then((res) => {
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
     // mock-publish-history  this.scope.executionid
    getPublishedRelase() {
      const url = this.baseURL + this.site.process.publishedRelase + this.scope.executionid
      const that = this;
      this.$get(url).then((res) => {
        console.log(` bak [${url}] ... `, res);
        if (res.code === 0 && res.object && res.object.length) {
          let datas = res.object;
          datas.forEach((d) => {
            d.paramObj = JSON.parse(d.buildParam);
            if (d.paramObj['node_list']) {
              let cbList = d.paramObj['node_list'];
              if (typeof (cbList) === 'string') {
                while (cbList.startsWith('"') || cbList.startsWith("'")) {
                  cbList = cbList.substring(1);
                }
                while (cbList.endsWith('"') || cbList.endsWith("'")) {
                  cbList = cbList.substring(0, cbList.length - 1);
                }
                cbList = cbList.split(',');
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
            } else if (d.paramObj['hosts']) {
              let cbList = d.paramObj['hosts'];
              if (typeof (cbList) === 'string') {
                while (cbList.startsWith('"') || cbList.startsWith("'")) {
                  cbList = cbList.substring(1);
                }
                while (cbList.endsWith('"') || cbList.endsWith("'")) {
                  cbList = cbList.substring(0, cbList.length - 1);
                }
                cbList = cbList.split(',');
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
      })
    }, // getPublishedRelase

    /** 获取详情 */
    getdata(scope) {
      const that = this;
      this.drawerLoading = true;
      //发起人
      this.finished = scope.finished;
      this.urltest = "请审批我的流程，流程编号为：" + scope.executionid;
      if (scope.processDefinitionName === "ip加白审批流程") {
        this.$get(this.baseURL + this.site.ipAddWhiteGetResult + '?proInsId=' + scope.executionid).then(res => {
          let additem = {}
          let pushitem = {}
          if (res.object?.hasOwnProperty('add')) {
            additem = {
              action: '加白',
              status: res.object.add.add,
              exception: res.object.add.exception,
            }
          }
          if (res.object?.hasOwnProperty('push')) {
            pushitem = {
              action: '发布',
              status: res.object.push.push,
              exception: res.object.push.exception,
            }
          }
          if (JSON.stringify(res.object) === '{}') {
            this.resdata = [additem, pushitem]
          } else {
            this.resdata = [additem, pushitem]
          }
          this.resdata = [additem, pushitem].filter(arr => JSON.stringify(arr) !== '{}')
          const { add = '', push } = res.object;
          const addStatus = {
            null: '加白失败',
            SUCCESS: '加白成功',
            FAILURE: '加白失败',
          }
          this.ipStatus = addStatus[add]
          const status = {
            BUILDING: '发布构建中',
            FAILURE: '发布失败',
            SUCCESS: '发布成功',
            null: '程序异常',
          }
          this.pushStatus = status[push]
        })
      }
      if (scope.processDefinitionKey === "appPermissionProcess") {
        this.$get(this.baseURL + this.site.findAppPerStatus, { processInstanceId: scope.processInstanceid }).then(res => {
          this.findAppPerStatusList = []
          if (res.code == 0 && res.object) {
            this.findAppPerStatusList.push({
              status: res.object.flag,
              time: res.object.time,
              name: res.object.appNameList
            })
          }
        })
      }
      this.$get(
        this.baseURL + this.site.processDetail + "/" + scope.processInstanceid
      ).then((res) => {
        if (res.code == 0) {
          let slefData = res.object;
          let rbVer = 'vero';
          slefData.forEach((e) => {
            try {
              if (e.detail) {
                // add 2021-12-13
                // console.log(` slefData.detail ... `, e.detail);
                if (!that.canRollbak) {
                  if (e.detail.indexOf('canRollback') !== -1) {
                    let detals = JSON.parse(e.detail.replace(/\n/g, '\\\\n'));
                    for (let ind in detals) {
                      if (that.canRollbak) {
                        break;
                      }
                      let deta = detals[ind];
                      if (deta.children) {
                        // console.log(` deta.children ... `, deta.children);
                        for (let cind in deta.children) { // 批次部分
                          if (that.canRollbak) {
                            break;
                          }
                          let rbbInfo = deta.children[cind];
                          for (let cbind in rbbInfo) { // 具体app
                            let rbInfo = rbbInfo[cbind];
                            if (rbInfo.parameters && rbInfo.parameters.canRollback === '支持') {
                              that.canRollbak = true;
                              break;
                            }
                          }
                        }
                        break;
                      }
                    }
                  }
                  // console.log(` that.canRollbak --> [${that.canRollbak}] ... `);
                }
                e.detail = JSON.parse(e.detail.replace(/\n/g, '\\\\n'));
                let oneArr = e.detail.filter((a) => a.hasOwnProperty("status"));
                if (oneArr.length > 0) {
                  e["status"] = oneArr[0].status;
                }
                if (e.detail.forEach) {
                  e.detail.forEach((item, i) => {
                    if (item.id == 'environment') {
                      this.detailId = item.id;
                      this.detailName = item.value;
                    }
                    if (item.id == 'publish_version') { // add 2022-02-08
                      if (item.value === '1') {
                        // 是新版发布
                        rbVer = 'ver3';
                      }
                    }
                    if (scope.processDefinitionKey == 'domainConfigurationResolveProccess' && this.detailTable.includes(item.id)) {
                      this.form[item.id] = {
                        value: item.value ? item.value.toString() : '',
                        num: item.value ? item.value.length : 0
                      }
                    }
                    if (item.type == 'hide') {
                      e.detail.splice(i, 1)
                    }
                    if (item.value instanceof Array) {
                      if (item.value[0] && typeof (item.value[0]) === 'object') {
                        // 该种条件不处理 2021-11-20
                      } else {
                        item.value = item.value.join(",");
                      }
                    }
                    // 运维工单「预计完成时间」历史可能存成 ISO，展示时转成 yyyy-MM-dd HH:mm:ss
                    if ((item.id === 'dateTime' || item.name === '预计完成时间') && item.value) {
                      item.value = that.formatIsoDateTime(item.value);
                    }
                  });
                } else { // add 2021-10-26
                }
              }
            } catch (e) {
            }
          });
          if (that.canRollbak) {
            // 第一次确认，进行请求
            // 判定版本 2022-02-08
            that.curRollBak = that.rollBakConf[rbVer];
            // that.getRollbakList();
          }
          this.bignContent = normalizeAppointmentFieldNames(slefData, scope.processDefinitionKey);
          this.detail = (this.bignContent[0] || {}).detail;
          this.drawerLoading = false;
        } else {
          this.$message.error(res.msg);
        }
      });
    },

    /** 复制 */
    copy() {
      let clipboard = new Clipboard(".tag-read");
      clipboard.on("success", (e) => {
        this.$message.success("复制成功");
        clipboard.destroy();
      });

      clipboard.on("error", (e) => {
        this.$message.warning("该浏览器不支持自动复制");
        clipboard.destroy();
      });
    },

    /** 结束流程 */
    voluntarilyEnd() {
      let _this = this;
      _this.$confirm('请确认流程任务是否已经处理完成！？', '警告！', {
        confirmButtonText: '确认',
        cancelButtonText: '返回',
        type: 'warning',
      }).then(() => {
        _this.$post(_this.baseURL + _this.site.voluntarily_end, {
          processInstanceId: _this.scope.processInstanceid,
        }).then((res) => {
          if (res.code == 0) {
            _this.$message({
              type: "success",
              message: "该流程已结束",
            });
            _this.returnView();
          } else {
            _this.$message.error(res.msg);
          }
        })
      }).catch(() => {
      });
    },

    /** 打开终止流程 */
    onterminate() {
      const _this = this;
      _this.$prompt('请填写终止原因', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
      }).then(({ value }) => {
        if (!value) {
          _this.$message.warning('终止原因不能为空');
          return
        }
        let reg = /^\s+/;
        if (!reg.exec(value)) {
          _this.$post(_this.baseURL + _this.site.terminate + "/" + _this.scope.processInstanceid, {
            reason: value,
          }).then((res) => {
            if (res.code == 0) {
              _this.$message({
                type: "success",
                message: "终止成功",
              });
              _this.returnView();
            } else {
              _this.$message.error(res.msg);
            }
          });
        } else {
          _this.$message.warning('终止原因不能为空');
        }
      }).catch(() => {
      });
    },
    /**
     * 结束流程
     * 2022-08-09
     */
    overProcess() {
      const that = this;
      that.$post(that.baseURL + that.site.process.overProcess, {
        processInstanceId: that.scope.processInstanceid,
      }).then((res) => {
        if (res.code === 0) {
          that.$message({
            type: "success",
            message: "流程结束成功",
          });
          that.getDetail();
        } else {
          that.$message.error(res.msg);
        }
      }).catch(() => {
        that.$message.error({
          type: "success",
          message: "流程结束，请求出现问题",
        });
      });
    }, // overProcess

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
      self.$get(
        self.baseURL + self.site.highlightPng + "/" + row.processInstanceid
      ).then((res) => {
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
        this.baseURL + this.site.undertake + "/" + row.processInstanceid
      ).then((res) => {
        if (res.code == 0) {
          this.undertakeData = res.object;
        } else {
          this.$message.error(res.msg);
        }
      });
    },
    /**
     * 变更子表单显示
     * add 2021-11-20
     */
    changeSubShow(row) {
      this.$set(row, 'noShow', !row.noShow);
    }, // changeSubShow
    /**
     * 富文本处理
     * add 2021-11-01
     */
    initFulltext(id) {
      if (this.fulltextObj[id]) {
        console.log(' ... 已存在编辑器实例，无法重复创建编辑器 ... ');
        return;
      }
      // console.log('initFulltext ...', id );
      let cFtDiv = document.getElementById('ft_p_cont_' + id);
      let mFtDiv = document.getElementById('ft_p_menu_' + id);
      if (!mFtDiv || !cFtDiv) {
        const that = this;
        setTimeout(() => {
          that.initFulltext(id);
        }, 300);
        return;
      }
      let fulltext = new E('#ft_p_menu_' + id, '#ft_p_cont_' + id);
      fulltext.config.menus = [];
      fulltext.config.height = 800;
      fulltext.create();
      this.fulltextObj[id] = fulltext;
      fulltext.disable();
      return;
    }, // initFulltext

    // 发布列表中操作 2022-07-18
    /**
     * 2022-07-18
     */
    handleUpdetail(row) {
      console.log(` handleUpdetail ... `, row);
      // let routerMyCard = this.$router.resolve({
      //   path: "/processPublishDetail",
      //   query: { id: row.id },
      // });
      // window.open(routerMyCard.href, "_blank");
      this.logdetail.title = '发布详情日志'
      this.logdetail.id = row.id
      this.which_to_show = 'processPublishDetail'
      this.logdetail.show = true
    },
  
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
    //     procInstId: this.scope.executionid,
    //     jobList: paramMap,
    //   };
    //   const that = this;
    //   const url = this.baseURL + this.site.process.directProcess;
    //   this.$postNoQS(url, params).then(res => {
    //     console.log(` bak buildJenkinsJob ... `, res);
    //     that.btnloading = false;
    //     if (res.code == 0) {
    //       that.$notify({
    //         title: "成功",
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
    //   this.$confirm("确定是否要终止发布" + row.jobName, "提示", {
    //     confirmButtonText: '终止',
    //     cancelButtonText: '取消',
    //     type: "warning",
    //     center: true,
    //   }).then(() => {
    //     const url = this.baseURL + this.site.process.proecssTerminate + row.id;
    //     this.$get(url).then((res) => {
    //       console.log(` bak [${url}] ... `, res);
    //       if (res.code == 0) {
    //         this.$notify({
    //           title: "成功",
    //           message: `终止发布:${row.jobName}，成功`,
    //           type: "success",
    //           duration: 4000,
    //         });
    //         this.getPublishedRelase();
    //       } else {
    //         this.$notify({
    //           title: '失败',
    //           message: res.mesg ? res.mesg : `终止发布:${row.jobName}，失败`,
    //           type: "warning",
    //           duration: 4000,
    //         });
    //       }
    //     })
    //   });
    // }, // handleAborted
    /** 获取回滚分类按钮 */
    getRelaseType() {
      this.$get(
        this.baseURL + this.site.rollbackProjectName, {
        processInstanceId: this.scope.executionid
      }
      ).then((res) => {
        if (res.code == 0) {
          this.release_List = res.object;
        } else {
          this.$message.error(res.msg);
        }
      })
    },
    /**
        * 显示回滚结果
        * 2022-08-8
        */
    showRollbackDetailList() {
      this.rollback.show = true;
      this.getrollbackDetailList();

    }, // showPublishedRelase
    getrollbackDetailList() {
      const url = this.baseURL + this.site.rollbackDetailList;
      const that = this;
      this.$get(url, { processInstanceId: this.scope.executionid }).then((res) => {
        if (res.code === 0) {
          let data = JSON.parse(res.object).data.records;
          this.rollback.datas = data
        }
      })

    },
    handleUpdetail1(row) {
      // let surl =
      //       window.location.protocol +
      //       "//" +
      //       window.location.host +
      //       "/log_detail?id=" +
      //       row.id;
      //     window.open(surl);

      this.logdetail.title = '回滚详情日志'
      this.logdetail.id = row.id
      this.which_to_show = 'logDetail'
      this.logdetail.show = true
    },
    /**
     * 跳转到流程回滚页
     * 2022-08-8
     */
    jumpDirectRelease(value) {
      console.log(value)
      let category = this.category == '前端组' ? 1 : this.category == '后端组' ? 2 : ''
      window.open(`/processRollBack?processInstanceId=${this.scope.executionid}&projectName=${value}&category=${category}`);
      this.release_value = '';
    }, // jumpDirectRelease 
    // // 重新回滚
    // jumpDirectRelease1(value) {
    //   console.log(value)
    //   let category = this.category == '前端组' ? 1 : this.category == '后端组' ? 2 : ''
    //   window.open(`/processRollBack?processInstanceId=${value.processInstanceId}&projectName=${value.project}&appName=${value.appName}&category=${category}`);
    //   this.release_value = '';
    // }, // jumpDirectRelease 
    // jumpDirectRelease2(value) {
    //   console.log(value)
    //   window.open(`/processPublish?processInstanceId=${this.scope.executionid}&project_name=${value.projectName}&appName=${value.jobName}&category=${this.category}`);
    //   this.release_value = '';
    // }, // jumpDirectRelease 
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
      let bak = val.substring(0, 10) + ' ' + val.substring(11, 19);
      return bak;
    }, // filters.gmtToNor
  }, // filters
}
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
@import "./detail/detail.scss";
@import '../Drawer/drawer.scss';

.ipStatus {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-bottom: 5px;
}

.drawer-body {
  width: 100%;

  .release {
    text-align: center;
  }

  .head {
    margin-left: 138px;
  }

  .name {
    position: absolute;
    left: 0;
  }

  .result {
    margin-right: 50px;
  }

  .su {
    margin-left: 80px;
  }

  .el-form-item {
    margin-bottom: 5px;
  }
}

.el-button--primary {
  border-radius: 0;
}




.ip_result {
  width: 100%;
  margin-top: 10px;
}
</style>
