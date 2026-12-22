<template>
  <div>
    <div class="card-row" v-if="data && data.length">
      <template v-for="(row, index) in data">
        <template v-if="row.tp === 'subForm' || row.tp === 'subFormStart'">
          <!-- 以下子表单临时处理方式 -->
          <div class="card-single-row card-row-name" style="flex: 100% !important;" :key="row.id">
            {{ row.name }}
          </div>
          <template v-for="(subRow, subInd) in row.value">
            <!-- 一般简单内容 -->
            <!-- {{ subRow }} -->
            <div
              v-if="many_colum.includes(subRow.name) || (subRow.tp && (['textarea', 'fulltext', 'upload', 'subForm', 'subFormStart'].indexOf(subRow.tp) === -1))"
              class="card-row-list" :key="row.id + '_' + subInd">
              <div class="card-row-name">{{ subRow.name }}</div>
              <div class="card-row-border"></div>
              <div class="card-row-text">
                <div v-if="typeof subRow.value == 'boolean'">
                  <el-tag v-if="subRow.value" type="success" size="small">是</el-tag>
                  <el-tag v-else type="info" size="small">否</el-tag>
                  <span v-if="subRow.addi" style="margin-left: 18px;"><!-- 是否存在附加信息 2021-12-08 -->
                    {{ subRow.addi }}
                  </span>
                </div>
                <div v-else-if="subRow.label">{{ subRow.label }}</div>
                <div v-else-if="subRow.other">{{ subRow.other }}</div>
                <div v-else-if="subRow.password">******</div>
                <!-- <div v-else-if="subRow.ip_list && ip_Switch" class="row-html">{{handleAnalyzeIP(subRow.value, subRow.ip_list)}}</div> -->
                <template v-else>
                  <div v-if="subRow.name == '发布系统'"><!-- add 2022-02-08 -->
                    {{ subRow.value === '1' ? '2022新版' : '老版本' }}
                  </div>
                  <div v-else-if="subRow.value == '生产环境' || subRow.value == '生产'">
                    <el-tag type="success" effect="dark">{{ subRow.value }}</el-tag>
                  </div>
                  <div v-else-if="subRow.value == '预发环境' || subRow.value == '预发'">
                    <el-tag type="primary" effect="dark">{{ subRow.value }}</el-tag>
                  </div>
                  <div v-else-if="subRow.name == '申请人'">
                    <el-tag type="info">{{ subRow.value }}</el-tag>
                  </div>
                  <div v-else-if="Array.isArray(subRow.value)" class="row-html">{{ subRow.value.join(',') }}</div>
                  <div v-else class="row-html">{{ ((subRow.value === true || subRow.value === false) && subRow.vid) ?
                    subRow.vid : subRow.value }}</div>
                </template>
              </div>
            </div>

            <!-- 暂定认为是一般大文本 -->
            <div
              v-else-if="(single_row.includes(subRow.name) && (subRow.value || subRow.link || subRow.files)) || (subRow.tp && (['textarea', 'upload'].indexOf(subRow.tp) !== -1))"
              class="card-single-row" :key="row.id + '_' + subInd">
              <div class="single-row-name">{{ subRow.name }}<div class="domain-total" v-if="subRow.id == 'domain'">
                  下线数量：{{
                    handleDomainTotalNumber(subRow.value) }}</div>
              </div>
              <div class="card-row-border"></div>
              <div class="single-row-text">
                <div v-if="subRow.id == 'upload' || subRow.id == 'attachFile' || subRow.tp == 'upload'">
                  <div v-if="!subRow.files">
                    <el-tooltip effect="dark" content="点击下载" placement="right-end">
                      <el-link @click="onDownloadfile(subRow.link, subRow.value)" type="success">{{ subRow.value }}
                      </el-link>
                    </el-tooltip>
                  </div>
                  <!-- <div v-else v-for="file in subRow.files">
                  <el-tooltip effect="dark" content="点击下载" placement="right-end">
                    <el-link @click="onDownloadfile(file.link, file.value)" type="success">{{ file.value }}
                    </el-link>
                  </el-tooltip>
                </div> -->
                  <template v-else>
                    <div v-for="(file, find) in subRow.files" :key="'f_' + find">
                      <el-tooltip effect="dark" content="点击下载" placement="right-end">
                        <el-link @click="onDownloadfile(file.link, file.value)" type="success">{{ file.value }}
                        </el-link>
                      </el-tooltip>
                    </div>
                  </template>
                </div>
                <div v-else-if="subRow.id == 'domain'" class="row-html domain-list">{{ subRow.value }}</div>
                <div v-else-if="Array.isArray(subRow.value)" class="row-html">{{ subRow.value.join(',') }}</div>
                <div v-else class="row-html">{{ ((subRow.value === true || subRow.value === false) && subRow.vid) ?
                  subRow.vid :
                  subRow.value }}</div>
              </div>
            </div>

            <!-- 富文本相关 -->
            <div v-else-if="fulltext.includes(subRow.name) || (subRow.tp && (['fulltext'].indexOf(subRow.tp) !== -1))"
              class="card-single-row" :key="row.id + '_' + subInd">
              <div class="single-row-name">{{ subRow.name }}</div>
              <div class="card-row-border"></div>
              <div class="single-fulltext">
                <div :id="'ft_menu_' + subRow.id" style="height:0 !important;display:hidden;"></div>
                <div :id="'ft_cont_' + subRow.id" v-html="subRow.value"></div>
                <!-- 下为主动出发富文本生成 -->
                {{ initFulltext(subRow.id) }}
              </div>
            </div>
          </template><!--  -->
        </template><!-- 以上为子表单临时处理方式 -->
        <!-- 子表单分界 -->
        <!-- 一般简单内容 -->
        <div
          v-if="!row.children && (many_colum.includes(row.name) || (row.tp && (['textarea', 'fulltext', 'upload', 'subForm', 'subFormStart'].indexOf(row.tp) === -1))) && row.tp != 'table'"
          class="card-row-list" :key="index">
          <div class="card-row-name">{{ row.name }}</div>
          <div class="card-row-border"></div>
          <div class="card-row-text">
            <div v-if="typeof row.value == 'boolean'">
              <el-tag v-if="row.value" type="success" size="small">是</el-tag>
              <el-tag v-else type="info" size="small">否</el-tag>
              <span v-if="row.addi" style="margin-left: 18px;"><!-- 是否存在附加信息 2021-12-08 -->
                {{ row.addi }}
              </span>
            </div>
            <!-- <div v-else-if="row.id == 'upload' || row.id == 'attachFile' || row.type == 'upload'">
              <div v-if="!row.files">
                <el-tooltip effect="dark" content="点击下载" placement="right-end">
                  <el-link @click="onDownloadfile(row.link, row.value)" type="success">{{ row.value }}
                  </el-link>
                </el-tooltip>
              </div>
              <div v-else v-for="file in row.files">
                <el-tooltip effect="dark" content="点击下载" placement="right-end">
                  <el-link @click="onDownloadfile(file.link, file.value)" type="success">{{ file.value }}
                  </el-link>
                </el-tooltip>
              </div>
            </div> -->
            <div v-else-if="row.label">{{ row.label }}</div>
            <div v-else-if="row.other">{{ row.other }}</div>
            <div v-else-if="row.password">******</div>
            <!-- <div v-else-if="row.ip_list && ip_Switch" class="row-html">{{handleAnalyzeIP(row.value, row.ip_list)}}</div> -->
            <template v-else>
              <div v-if="row.name == '发布系统'"><!-- add 2022-02-08 -->
                {{ row.value === '1' ? '2022新版' : '老版本' }}
              </div>
              <div v-else-if="row.value == '生产环境' || row.value == '生产'">
                <el-tag type="success" effect="dark">{{ row.value }}</el-tag>
              </div>
              <div v-else-if="row.value == '预发环境' || row.value == '预发'">
                <el-tag type="primary" effect="dark">{{ row.value }}</el-tag>
              </div>
              <div v-else-if="row.name == '申请人'">
                <el-tag type="info">{{ row.value }}</el-tag>
              </div>
              <div v-else-if="Array.isArray(row.value)" class="row-html">{{ row.value.join(',') }}</div>
              <div v-else class="row-html">{{ ((row.value === true || row.value === false) && row.vid) ? row.vid :
                row.value }}</div>
            </template>
          </div>
        </div>

        <!-- 暂定认为是一般大文本 -->
        <div
          v-else-if="(single_row.includes(row.name) && (row.value || row.link || row.files)) || (row.tp && (['textarea', 'upload', 'table'].indexOf(row.tp) !== -1))"
          class="card-single-row" :key="index">
          <!-- {{ single_row }} {{  }} -->
          <!-- {{ row }} -->
          <div class="single-row-name">{{ row.name }}<div class="domain-total" v-if="row.id == 'domain'">下线数量：{{
            handleDomainTotalNumber(row.value) }}</div>
          </div>
          <div class="card-row-border"></div>
          <div class="single-row-text">
            <div v-if="row.id == 'upload' || row.id == 'attachFile' || row.type == 'upload' || row.tp == 'upload'">
              <div v-if="!row.files">
                <el-tooltip effect="dark" content="点击下载" placement="right-end">
                  <el-link @click="onDownloadfile(row.link, row.value)" type="success">{{ row.value }}
                  </el-link>
                </el-tooltip>
              </div>
              <!-- <div v-else v-for="file in row.files">
                <el-tooltip effect="dark" content="点击下载" placement="right-end">
                  <el-link @click="onDownloadfile(file.link, file.value)" type="success">{{ file.value }}
                  </el-link>
                </el-tooltip>
              </div> -->
              <template v-else>
                <div v-for="(file, find) in row.files" :key="'f_' + find">
                  <el-tooltip effect="dark" content="点击下载" placement="right-end">
                    <el-link @click="onDownloadfile(file.link, file.value)" type="success">{{ file.value }}
                    </el-link>
                  </el-tooltip>
                </div>
              </template>
            </div>
            <div v-else-if="row.id == 'domain'" class="row-html domain-list">{{ row.value }}</div>
            <div v-else-if="row.tp == 'table'" class="row-html">
              <!-- bib回滚表格单独判断展示 2022/7/16 -->
              <!-- <el-table :data="row.value" size="mini" stripe border row-key="id" default-expand-all
                 highlight-current-row>
                   <el-table-column prop="nub" label="编号" ></el-table-column>
                   <el-table-colu9mn prop="intName" label="jenkins任务名称" ></el-table-colu9mn>
                   <el-table-column prop="name" label="申请发版开发" ></el-table-column>
                   <el-table-column prop="bagname" label="部署包名" ></el-table-column>
              </el-table> -->
            </div>
            <div v-else-if="Array.isArray(row.value)" class="row-html">{{ row.value.join(',') }}</div>
            <div v-else class="row-html">{{ ((row.value === true || row.value === false) && row.vid) ? row.vid :
              row.value }}
            </div>
          </div>
        </div>
        <!-- 富文本相关 -->
        <div v-else-if="fulltext.includes(row.name) || (row.tp && (['fulltext'].indexOf(row.tp) !== -1))"
          class="card-single-row" :key="index">
          <div class="single-row-name">{{ row.name }}</div>
          <div class="card-row-border"></div>
          <div class="single-fulltext">
            <div :id="'ft_menu_' + row.id" style="height:0 !important;display:hidden;"></div>
            <div :id="'ft_cont_' + row.id" v-html="row.value"></div>
            <!-- 下为主动出发富文本生成 -->
            {{ initFulltext(row.id) }}
          </div>
        </div>

        <div v-else-if="row.children && row.id != 'application'" class="card-children" :key="index">
          <div class="card-item-children" :class="row.children.length === 1 ? 'card-item-children-one' : ''"
            v-for="(oneFloorItem, oneInd) in row.children" :key="'one_' + oneInd">
            <template v-for="(twoFloorItem, twoInd) in oneFloorItem">
              <template v-if="twoFloorItem.name.startsWith('----')">
              </template>
              <template v-else>
                <div class="card-item-children-row" :key="'two_' + oneInd + '_' + twoInd">
                  <div class="card-item-children-info">{{ twoFloorItem.name }}</div>
                  <div class="card-item-children-info">
                    <div v-if="typeof twoFloorItem.value == 'boolean'">
                      <el-tag v-if="twoFloorItem.value" type="success" size="mini">是</el-tag>
                      <el-tag v-else type="info" size="mini">否</el-tag>
                      <span v-if="twoFloorItem.addi" style="margin-left: 18px;"><!-- 是否存在附加信息 2021-12-08 -->
                        {{ twoFloorItem.addi }}
                      </span>
                    </div>
                    <div v-else-if="twoFloorItem.label">{{ twoFloorItem.label }}</div>
                    <div v-else-if="twoFloorItem.ip_list && ip_Switch" class="row-html">
                      {{ handleAnalyzeIP(twoFloorItem.value, twoFloorItem.ip_list) }}</div>
                    <div v-else-if="twoFloorItem.id == 'domainKey'" class="row-html domain-list">{{ twoFloorItem.value
                      }}
                    </div>
                    <div v-else class="row-html"
                      v-html="((twoFloorItem.value === true || twoFloorItem.value === false) && twoFloorItem.vid) ? twoFloorItem.vid : twoFloorItem.value">
                    </div>
                  </div>
                </div>
              </template>
            </template>

          </div>
        </div>

        <div v-else-if="row.children && row.id == 'application'" class="card-children card-children-box" :key="index">
          <div class="card-children application" v-for="(children, num) of row.children" :key="num">
            <table class="table table-item" v-for="(obj, index) of children" :key="index">
              <tbody>
                <tr class="tr">
                  <td class="td-w">
                    <el-tag v-if="obj.project_name" type="primary" effect="dark">{{ obj.project_name }}</el-tag>
                    <span style="margin-left:10px;">应用</span>
                  </td>
                  <td colspan="3" class="app-info">
                    <span class="job-name">{{ obj.name }}</span>
                    <!-- <span class="tag-group"><el-tag type="primary" effect="dark">发布批次-{{ num + 1 }}</el-tag></span> -->
                  </td>
                  <td class="td-w">
                    <el-tag v-if="obj.pici" type="primary" effect="dark">发布批次-{{ obj.pici }}</el-tag>
                  </td>
                </tr>
                <tr class="tr" v-if="obj.parameters.hasOwnProperty('file_path')">
                  <td class="td-w">更新文件</td>
                  <td colspan="3" class="app-info">{{ obj.parameters.file_path }}</td>
                </tr>
                <!-- 2023-03-30 -->
                <tr class="tr" v-if="obj.parameters.hasOwnProperty('image_name')">
                  <td class="td-w">image_name</td>
                  <td colspan="3" class="app-info">{{ obj.parameters.image_name }}</td>
                </tr>
                <!-- 2022-01-09 -->
                <tr class="tr" v-if="obj.parameters.hasOwnProperty('rollback_ver')">
                  <td class="td-w">版本号</td>
                  <td colspan="3" class="app-info">{{  `${obj.parameters.rollback_ver}`}}</td>
                </tr>
                <!-- 2022-01-08 -->
                <tr class="tr" v-if="obj.parameters.hasOwnProperty('commitid')">
                  <td class="td-w">commitid</td>
                  <td colspan="3" class="app-info">{{ obj.parameters.commitid }}</td>
                </tr>
                <tr class="tr" v-if="obj.parameters.hasOwnProperty('check_commitID')">
                  <td class="td-w">check_commitID</td>
                  <td colspan="3" class="app-info">{{ obj.parameters.check_commitID }}</td>
                </tr>
                <tr class="tr" v-if="obj.parameters.hasOwnProperty('gitBranch')">
                  <td class="td-w">git分支</td>
                  <td colspan="3" class="app-info">{{ obj.parameters.gitBranch }}</td>
                </tr>
                <!-- <tr class="tr" v-if="obj.parameters.hasOwnProperty('gitBranch')">
                  <td class="td-w">发布分支</td>
                  <td colspan="3" class="app-info">{{ obj.parameters.gitBranch }}</td>
                </tr> -->
                <tr class="tr" v-if="obj.parameters.hasOwnProperty('check_commit')">
                  <td v-if="obj.parameters.hasOwnProperty('check_commit')" class="td-w">是否关闭检测</td>
                  <td v-if="obj.parameters.hasOwnProperty('check_commit')" class="app-info">
                    {{ obj.parameters.check_commit == 'no' ? '否' : '是' }}
                  </td>
                </tr>
                <tr class="tr" v-if="obj.parameters.hasOwnProperty('isssr')">
                  <td v-if="obj.parameters.hasOwnProperty('isssr')" class="td-w">是否部署(ssr)</td>
                  <td v-if="obj.parameters.hasOwnProperty('isssr')" class="app-info">
                    <el-tag v-if="obj.parameters.isssr == 'yes'" type="success" size="small">是</el-tag>
                    <el-tag v-if="obj.parameters.isssr == 'no'" type="info" size="small">否</el-tag>
                  </td>
                </tr>
                <tr class="tr" v-if="obj.parameters.hasOwnProperty('remark')">
                  <td class="td-w">备注</td>
                  <td colspan="3" class="app-info">{{ obj.parameters.remark }}</td>
                </tr>
                <!-- <tr class="tr" v-if="obj.hasOwnProperty('cbList')">
                <td class="td-w">选择发布节点</td>
                <td class="app-info">
                  <el-checkbox-group v-model="obj.cbData">
                    <el-checkbox v-for="(cb, cbInd) in obj.cbList" :label="cb" :key="cbInd"></el-checkbox>
                  </el-checkbox-group>
                </td>
              </tr> -->
              </tbody>
            </table>
          </div>
        </div>
        <div class="card-single-row" v-else>
          <template v-if="row.name">
            <div class="single-row-name">{{ row.name }}</div>
            <div class="card-row-border"></div>
            <div class="single-row-text">
              <div v-if="row.realData" v-html="row.realData"></div>
              <div v-else class="row-html">
                <span v-if="typeof row.value == 'boolean'">{{row.value?'是':'否'}}</span>
                <span v-else>{{ row.value }}</span>
              </div>
            </div>
          </template>
        </div>
      </template>
      <slot name="extraHtml"></slot>
    </div>

  </div>
</template>

<script>
import E from "wangeditor";
const { normalizeAppointmentFieldNames } = require("@/utils/appointmentField");
export default {
  props: {
    detail: Array,
    processKey: String,
    // domain_list: Array,
    entrance: String
  },
  data() {
    return {
      data: [],
      domainList: [],
      ip_Switch: false,
      many_colum: [
        '是否预约',
        'IDC审批',
        '文件路径',
        '实例项目',
        '项目分组',
        '项目环境',
        '加白标签',
        '加白文件路径',
        '权限需求',
        '环境',
        '应用',
        // 'gitLab用户名',
        // 'gitLab分支',
        '发布项目',
        // '发布分组',
        'IP注释',

        '需求类别',
        '期望完成时间',
        '场馆名称',
        '前台加白',
        '后台加白',
        '邮件通知',
        '发布系统', // add 2022-02-08
        '平台',
        '项目',
        '平台/项目',// add 2021-10-31
        '类型',
        '是否永久映射',
        '取消映射时间',
        '项目组',
        '发布环境',
        '是否上传审批截图',
        '截图审批',
        '应用分类',
        '上线环境',
        '发布类型',
        '操作类型',// add 2021-10-31
        '上线时间',
        '涉及平台标准名称',
        '是否需要DBA支持',
        '配置文件更改',
        '是否支持回滚',
        '研发主管是否已评估风险',
        '是否需要指定DBA操作',
        '是否是应用首次上线',
        '是否主线业务',
        '是否是重大更新',
        '是否需要指定运维操作	',
        '是否是紧急更新',
        '是否需要测试',
        '下线时间',
        '项目名称',
        '依赖业务',
        '上线版本',
        'MD5',
        '回滚版本',
        'SQL更新',
        '配置文件更新',
        '域名类型',
        '开启强制https',
        '审批组',
        '域名项目',
        '域名标签',
        '是否跨域', // 2022-02-10
        '是否开启WebSocket', // 2022-02-10
        '配置解析',
        '需要证书',
        '证书类别',
        'CDN厂商',
        '是否接入/移除 WAF',
        '是否接入WAF',
        '回源协议',
        '通讯工具',
        '开通平台',
        '是否永久开通',
        '开通后关闭时间',
        '关闭时长',
        '邮件地址',
        '目标邮件',
        '外发原因',
        '使用周期',
        '开始使用时间',
        '结束使用时间',
        '预计完成时间',// add 2021-10-31
        '员工名称',
        '入职日期',
        '职能部门',
        '离职日期',
        '员工名字',
        '申请人归属',
        '姓名',
        '账号',
        '角色',
        '部门',
        '密码',
        '密码类型',
        '确认密码',
        '用户类型',
        '下次登录时必须修改密码',
        '手机号码',
        '邮箱',
        '用户组',
        '身份验证',
        '账号生效时间',
        '账号失效时间',
        '小组',
        '申请原因',
        '申请人',
        '所在部门',
        '所属项目',
        'ZF子分组',//服务器下线流程ZF子分组
        '所在分组',
        '部署环境',
        '关联应用',
        '资源类型',
        '检测接口',
        '申请域名',
        '配置证书',
        '集群部署',
        '配置一致',
        '是否走外部审批',
        '服务器下线时间',
        '是否是机房机器',
        '申请时间',
        '服务器配置变更',
        '加白区域',
        '回源端口port',
        '域名用途',
        '添加NS和托管商',
        '选择托管商及账号',
        '添加NS',
        '添加代理TS',
        '添加域名标签',
        '选择托管商及账号',
        '托管商账号',
        '添加NS列表',
        '模板选择',

        '是否GCP专线',
      ],
      single_row: [
        'sql语句',
        '是否远程',
        '账号信息',
        '加白IP',
        'git路径',
        '所属流程',
        '说明描述',
        '子账号',
        '所属业务',
        '附件',
        'SQL脚本',
        '附件上传',
        '映射类型',
        '需求内容',
        '加白原因',
        '备注',
        '涉及应用标准名称',
        '上线tag',
        '回滚tag',
        '更新顺序',
        '更新内容',
        '更新发布说明',
        '回滚步骤说明',
        '仓库地址和分支',
        '更新发布影响范围',
        'DB修改',
        '更新步骤说明',
        '上线commit_id',
        '回滚commit_id',
        '下线说明',
        '上线说明',
        '需求描述',
        '重点说明',
        '涉及调整',
        '相关影响',
        '开发周期',
        '仓库地址',
        '代码分支',
        '影响范围',
        '回滚说明',
        '发布流程',
        '域名',
        '下线原因',
        '域名列表',
        '跳转目标域名',
        '回源地址(主)',
        '回源地址(备)',
        '回源地址',
        '其他回源地址',
        '回源端口',
        '域名配置变更',
        '域名配置变更原因',
        'IP地址',
        'IP/主机名',
        '关闭原因',
        '其他需求',
        '关闭/修改原因',
        '配置变更原因',
        '原因说明', // add 2021-10-31
        '回滚版本',
        '发布的应用', // 2023-03-02
      ],
      fulltext: [ // 富文本类 add 2021-10-31
        '具体操作说明',
        '处理人完成反馈',
      ],
      fulltextObj: { // add 2021-10-31
      },
    }
  },
  watch: {
    detail() {
      this.syncDetail()
    },
    processKey() {
      this.syncDetail()
    }
  },
  created() {
    if (this.entrance == 'Approve') {
      this.ip_Switch = true
    }
    this.syncDetail()
  },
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
  }, // beforeDestroy
  methods: {
    syncDetail() {
      this.data = normalizeAppointmentFieldNames(this.normalizeDetail(this.detail), this.processKey)
      this.data.forEach(item => {
        if (item.value && String(item.value).includes(',')) {
          item.value = String(item.value).replace(/,/g, "\n");
        }
      })
    },
    normalizeDetail(val) {
      if (!Array.isArray(val)) {
        return val || [];
      }
      const hasReleaseTime = val.some(item => item && item.id === 'releaseTime');
      const hasExpectDate = val.some(item => item && item.id === 'expectDate');
      // 运维需求工单详情：同时存在“期望完成时间(releaseTime)”和“期望时间(expectDate)”时，隐藏后者
      if (hasReleaseTime && hasExpectDate) {
        return val.filter(item => !(item && item.id === 'expectDate'));
      }
      return val;
    },
    /** 审批拥有查看加白区域IP列表 */
    handleAnalyzeIP(name, ip) {
      let ip_list = name + "\n" + ip.join("\n");
      return ip_list
    },

    /** 统计域名列表总数 */
    handleDomainTotalNumber(list) {
      let list_total = list.split("\n");
      return list_total.length;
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
      let cFtDiv = document.getElementById('ft_cont_' + id);
      let mFtDiv = document.getElementById('ft_menu_' + id);
      if (!mFtDiv || !cFtDiv) {
        const that = this;
        setTimeout(() => {
          that.initFulltext(id);
        }, 300);
        return;
      }
      let fulltext = new E('#ft_menu_' + id, '#ft_cont_' + id);
      fulltext.config.menus = [];
      fulltext.config.height = 800;
      fulltext.create();
      this.fulltextObj[id] = fulltext;
      fulltext.disable();
      return;
    }, // initFulltext
  }
}
</script>

<style lang="scss" scoped>
@import './detail.scss';
@import './../../Drawer/drawer.scss';

.card-children-box {
  padding: 10px 0;
}

.application+.application {
  margin-top: 10px;
}

.table td {
  border: 1px solid #f6f6f6;
}

.app-info,
.domain-total {
  color: #00adb5;
}

.table {
  background: rgba(88, 115, 254, 0.04);
}

.td-w {
  width: 120px;
}

.domain-list {
  height: 200px;
  overflow: hidden;
  overflow-y: scroll;
}
</style>