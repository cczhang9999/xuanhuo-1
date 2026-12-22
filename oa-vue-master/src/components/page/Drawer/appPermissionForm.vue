<template>
  <div class="drawer-body">
    <!-- 域名下线流程 -->
    <div class="button-header">
      <el-button size="small" type="info" icon="el-icon-back" :disabled="disabled" @click="close">返 回</el-button>
      <el-button size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled"
        @click="release">发 布</el-button>

      <el-button v-if="!detail" size="small" type="primary" icon="el-icon-paperclip" @click="handleSaveDraft">保存草稿
      </el-button>
    </div>

    <div class="table-main">
      <el-row :gutter="10">
        <el-col :span="12">
          <div class="table-main-left">
            <div class="table-main-header-title">{{ header }}</div>
            <table class="table table-width">
              <tbody>

                <tr>
                  <td class="td"><span class="tag">*</span>流程标题</td>
                  <td colspan="3">
                    <el-input placeholder="请输入流程标题" v-model="title" size="small" suffix-icon="el-icon-edit">
                    </el-input>
                  </td>
                </tr>

                <!-- <tr class="tr">
              <td class="td"><span class="tag">*</span>平台类别</td>
              <td colspan="3">
                <el-input :placeholder="'请输入'" size="small" suffix-icon="el-icon-edit"
                  v-model="form.appType.value">
                </el-input>
              </td>
            </tr> -->
                <tr class="tr">
                  <td class="td"><span class="tag">*</span>所属部门</td>
                  <td>
                    <el-input type="text" :value="form.department.value" disabled />
                    <!-- <input type="hidden"  v-model="form.department.value"> -->
                    <!-- <el-select v-model="form.department.value" filterable class="select-width" multiple 
                placeholder="请选择">
                  <el-option
                    v-for="item in typeOptions"
                    :key="item.id"
                    :label="item.departmentName"
                    :value="item.departmentId">
                  </el-option>
                </el-select> -->
                  </td>
                </tr>
                <tr class="tr">
                  <td class="td"><span class="tag">*</span>分类</td>
                  <td>
                    <el-select @change="changeCategory" multiple v-model="form.category.value" filterable
                      class="select-width" placeholder="请选择分类">
                      <el-option v-for="item in categoryList" :key="item.categoryId"
                        :label="item.category_alias || item.categoryName"
                        :value="item.category_alias || item.categoryName">
                      </el-option>
                    </el-select>
                  </td>
                </tr>
                <tr class="tr">
                  <td class="td"><span class="tag">*</span>环境</td>
                  <td>
                    <el-select @change="changeEnv" multiple v-model="form.env.value" filterable class="select-width"
                      placeholder="请选择环境">
                      <el-option v-for="item in envList" :key="item.envName" :label="item.envName"
                        :value="item.envName">
                      </el-option>
                    </el-select>
                  </td>
                </tr>
                <tr class="tr common-start-fields-row">
                  <td class="td"><span class="tag">*</span>紧急度</td>
                  <td>
                    <el-radio-group v-model="commonUrgency" size="small">
                      <el-radio label="高">高</el-radio>
                      <el-radio label="中">中</el-radio>
                      <el-radio label="低">低</el-radio>
                    </el-radio-group>
                  </td>
                </tr>
                <tr class="tr common-start-fields-row">
                  <td class="td"><span class="tag">*</span>期望时间</td>
                  <td>
                    <el-date-picker
                      v-model="commonExpectDate"
                      type="date"
                      size="small"
                      value-format="yyyy-MM-dd"
                      placeholder="选择期望时间"
                      class="select-width"
                      :clearable="false"
                      :editable="false"
                    />
                  </td>
                </tr>
                <!-- 发起页不展示「预期完成时间」，接单人在审批页填写 -->
                <tr class="tr">
                  <td class="td"><span class="tag">*</span>应用名称</td>
                  <td>
                    <el-select @change="changeProject" v-model="form.appName.value" multiple filterable
                      class="select-width" placeholder="请选择应用名称">
                      <el-option v-for="item in projectList" :key="item.id" :label="item.alias || item.name"
                        :value="item.alias || item.name">
                      </el-option>
                    </el-select>
                  </td>
                </tr>
                <tr class="tr">
                  <td class="td"><span class="tag"></span>是否预约</td>
                  <td>
                    <el-switch @change="changeTime" v-model="preTriggerTime">
                    </el-switch>
                  </td>
                </tr>
                <tr class="tr" v-if="preTriggerTime">
                  <td class="td"><span class="tag"></span>预约生效日期</td>
                  <td>
                    <el-date-picker :picker-options="pickerOptions" style="width: 100%;"
                      v-model="form.preTriggerTime.value" type="datetime" value-format="yyyy-MM-dd HH:mm:ss"
                      placeholder="请选择日期" />
                  </td>
                </tr>
                <!-- <tr class="tr" v-if="form.project.value==='CW'">
              <td class="td" ><span class="tag">*</span>{{form.domainTagBelong.name}}</td>
              <td colspan="3">
                 <el-select  v-model="form.domainTagBelong.value"  class="select-width" size="small"
                 :placeholder="'请选择' + form.domainTagBelong.name">
                  <el-option v-for="item in domainTagBelongOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </td>
            </tr> -->
                <tr class="tr">
                  <td class="td"><span class="tag">*</span>申请使用时长</td>
                  <td colspan="3">
                    <el-radio v-model="form.expiredAt.value" :label="3"></el-radio>
                    <el-radio v-model="form.expiredAt.value" :label="5"></el-radio>
                  </td>
                </tr>
                <!-- <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.sourceRemark.name}}</td>
              <td colspan="3">
                 <el-select  v-model="form.sourceRemark.value"  class="select-width" size="small"
                  placeholder="下线原因（确保业务部门知晓此域名不再使用）">
                  <el-option v-for="item in sourceOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </td>
            </tr> -->

                <tr class="tr">
                  <td class="td">备注</td>
                  <td colspan="3">
                    <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入备注'"
                      v-model="form.remark.value">
                    </el-input>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </el-col>
      </el-row>
    </div>

  </div>
</template>

<script>
import { parseTime } from "@/utils/validate";
import commonStartFieldsMixin from './commonStartFieldsMixin';
const { appendAppointmentDraftState, getAppointmentDraftState } = require('@/utils/appointmentField');
export default {
  mixins: [commonStartFieldsMixin],
  props: {
    reboot: Boolean,
    theTitle: String,
    modelKey: String,
    modelId: String,
    draftId: String,
    formKey: String,
    detail: [String, Array, Object],
    userId: String,
    header: String
  },
  data() {
    return {
      domainTagBelongOptions: [
        {
          value: 'ZF',
          label: 'ZF'
        }, {
          value: 'DC',
          label: 'DC'
        }, {
          value: 'BIB',
          label: 'BIB'
        },
        {
          value: 'CW',
          label: 'CW'
        }
      ],
      typeOptions: [
      ],
      platformOptions: [
        // {
        //   value: 'KST',
        //   label: 'KST'
        // }, {
        //   value: 'BFW',
        //   label: 'BFW'
        // },
        // {
        //   value: 'CW',
        //   label: 'CW'
        // }, {
        //   value: '公共',
        //   label: '公共'
        // },
      ],
      sourceOptions: [
        {
          value: '被墙',
          label: '被墙'
        }, {
          value: '多地区被墙',
          label: '多地区被墙'
        },
        {
          value: '移动被墙',
          label: '移动被墙'
        }, {
          value: '联通被墙',
          label: '联通被墙'
        },
        {
          value: '电信被墙',
          label: '电信被墙'
        }, {
          value: '被污染',
          label: '被污染'
        },
        {
          value: '其他',
          label: '其他'
        },
      ],
      radio: 1,
      title: '',
      disabled: false,
      departmentObj: {},
      formDataObj: {
        appType: '',
        appName: '',
        expiredAt: 2,
        remark: '',
      },
      pickerOptions: {
        disabledDate(time) {
          return time.getTime() < Date.now() - 8.64e7
        },
      },
      form: {
        // appType: { id: 'appType', name: '平台类别', value: '' },
        category: { id: "category", name: "分类", value: [] },
        env: { id: "env", name: "环境", value: [] },
        appName: { id: 'appName', name: '应用名称', value: [] },
        appId: { id: 'appId', name: '应用ID', value: '' },
        expiredAt: { id: 'expiredAt', name: '申请使用时长', value: 3 },
        preTriggerTime: { id: 'preTriggerTime', name: '预约生效日期', value: '' },
        remark: { id: 'remark', name: '备注', value: '' },
        department: { id: 'department', name: '所属部门', value: '' }
      },
      activeNames: ['1'],
      expireTimeOption: {
        disabledDate(date) {
          return date.getTime() < Date.now() - 24 * 60 * 60 * 1000;
        }
      },
      check: [],
      notify: null,
      projectList: [],
      envList: [],
      categoryList: [],
      env: [],
      category: [],
      preTriggerTime: false
    }
  },
  created() {
    /** 从草稿箱进入 */
    if (this.detail) {
      this.handleEditDraft(JSON.parse(this.detail));
    }
  },
  mounted() {
    this.initConfData();
  }, // mounted

  methods: {
    uniqueBy(arr, key) {
      return [...new Map(arr.map(item => [item[key], item])).values()];
    },
    changeTime() {
      this.form.preTriggerTime.value = ''
    },
    changeCategory(val) {
      if (val) {
        this.form.env.value = []
        this.form.appName.value = []
        this.projectList = []
        let arr = this.typeOptions.filter(item => val.includes(item.category_alias || item.categoryName))
        this.envList = this.uniqueBy(arr, 'envEnum')

      } else {
        this.form.env.value = []
        this.form.appName.value = []
        this.envList = []
        this.projectList = []
      }
    },
    changeEnv(val) {
      if (val) {
        this.form.appName.value = []
        this.projectList = this.typeOptions.filter(item => val.includes(item.envName) && this.form.category.value.includes(item.category_alias || item.categoryName))
      } else {
        this.form.appName.value = []
        this.projectList = []
      }
    },
    changeProject(val) {
      if (val) {
        this.form.appId.value = this.projectList.filter(item => val.includes(item.alias || item.name)).map(item => item.id)
      } else {
        this.form.appId.value = []
      }
    },
    /**
     * 得到配置相关数据
     * 2024-03-20
     */
    initConfData() {
      try {
        const that = this
        this
          .$get(that.baseURL + that.site.getParamsData)
          .then((res) => {
            this.typeOptions = res.object.projectInfoList
            this.departmentObj = {
              departmentName: res.object.departmentName,
              departmentId: res.object.departmentId
            }
            this.form.department.value = res.object.departmentName
            this.categoryList = this.uniqueBy(JSON.parse(JSON.stringify(this.typeOptions)), 'categoryId')
          })
      } catch (error) {
        console.log(error)
      }
    }, // initConfData
    /** 回显草稿箱内容 */
    handleEditDraft(data) {
      let that = this;
      that.title = that.theTitle;
      data.forEach(item => {
        for (let key in that.form) {
          if (that.form[key].id == item.id) {
            that.form[key].value = item.value;
            // if (that.form[key].arr && item.arr) {
            //   that.form[key].arr = item.arr;
            // }
          }
        }
      });
      that.preTriggerTime = getAppointmentDraftState(data);
    },
    /** 是否永久开通 */
    handlePermanent(value) {
      if (value) {
        this.form.closeTime.value = '';
      }
    },

    /** 保存草稿 */
    handleSaveDraft() {
      let that = this;
      let contValue = [];
      for (let value in that.form) {
        contValue.push(that.form[value]);
      }
      contValue = appendAppointmentDraftState(contValue, that.preTriggerTime);
      let formData = new FormData();
      formData.append('title', that.title);
      formData.append('processDefinitionId', that.modelId);
      formData.append('formKey', that.formKey);
      formData.append('modelKey', that.modelKey);
      formData.append('userId', that.userId);
      formData.append('detail', JSON.stringify(contValue));
      that.$putFormData(that.baseURL + that.site.addDraftProcess, formData).then((res) => {
        if (res.code == 0) {
          that.$message.success('保存草稿成功! 请稍后在草稿箱查看编辑。');
        } else {
          that.$message.error(res.msg);
        }
      }).catch((err) => {
        that.$message.error(err);
      });
    },

    /** 发布 */
    release() {
      let that = this;
      if (!that.title) return that.$message.warning('请输入流程标题');
      if(!this.form.category.value.length || !this.form.category.value) return that.$message.warning('请选择分类');
      if(!this.form.env.value.length || !this.form.env.value) return that.$message.warning('请选择环境');
      if(!this.form.appName.value || !this.form.appName.value.length) return that.$message.warning('请输入应用名称');
      if(this.preTriggerTime) {
        if(!this.form.preTriggerTime.value) return that.$message.warning('请选择预约生效日期');
      }
      that.check = [];
      that.realRelease();
    }, // release

    /**
     * 真正提交 2024-01-10
     */
    realRelease() {
      let that = this;
      let contValue = [{ status: "申请详情" }];
      for (let value in that.form) {
        const data = that.form[value]
        // if ('appName' === value) {
        //   data.value = data.value.map(v => {
        //     return that.typeOptions.find(n => n.id === v).name
        //   })
        // }
        contValue.push(data);
      }
      that.disabled = true;
      that.$post(that.baseURL + that.site.taskStart + "/" + that.modelId, {
        detail: JSON.stringify([contValue]),
        type: that.modelKey,
        userId: that.userId,
        title: that.title,
        draftId: that.draftId,
      }).then((res) => {
        if (res.code == 0) {
          that.$message.success(res.msg);
          that.disabled = false;
          that.$emit('jump');
        } else {
          that.disabled = false;
          that.$message.error(res.msg);
        }
      }).catch((err) => {
        that.$message.error(err);
      });
    }, // realRelease

    /** 关闭窗口 */
    close() {
      this.$emit('refresh');
    },

  }
}
</script>

<style lang="scss" scoped>
@import "./drawer.scss";

.messagetext {
  word-wrap: break-word;
  word-break: break-all;
}
</style>