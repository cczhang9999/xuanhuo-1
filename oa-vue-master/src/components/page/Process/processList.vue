<template>
  <div class="content-main process" v-loading="loading">
    <template v-if="readyHis && userConf.procHis.length">
      <div class="row row-cols-1" style="margin: 16px 24px;border: 1px solid #737373;">
        <div class="el-collapse-item__header is-active" style="position: relative;margin-top: 0;">
          访问历史
          <div style="position: absolute;right:64px;padding: 2px 8px;font-size:14px;color:#393e46;font-weight:200;cursor: pointer;" @click="clearHis">清空</div>
          <div style="position: absolute;right:12px;padding: 2px 8px;font-size:14px;color:#393e46;font-weight:200;cursor: pointer;" @click="changeShowHis">{{userConf.showHis ? '隐藏' : '显示'}}</div>
        </div>
        <div v-if="userConf.showHis" class="row row-cols-1 row-cols-md-2 row-cols-xl-5" >
          <div class="item-row">
            <template v-for="(item, i) in userConf.procHis">
              <div v-if="i < 6" class="item-row-box" style="position: relative;" :key="i">
                <div class="item-row-box-name" style="padding-left:32px;padding-right:32px;">
                  {{item.name}}
                </div>
                <div class="item-row-box-bottm">
                  <div class="item-row-box-btn" @click="showImg(item)">
                    <div class="item-row-box-btn-text"><i class="el-icon-picture-outline"></i>模型</div>
                  </div>
                  <div class="item-row-box-btn" v-if="item.serialNumber == 'H001'" @click="JumpPrivate(item)">
                    <div class="item-row-box-btn-text"><i class="el-icon-edit"></i>发布</div>
                  </div>
                  <div class="item-row-box-btn"  v-else @click="processFormData(item)">
                    <div class="item-row-box-btn-text"><i class="el-icon-edit"></i>发布</div>
                  </div>
                </div>
                <div style="position:absolute;top:6px;right:6px;width:20px;height:20px;line-height:20px !important;cursor: pointer;" @click.stop="decHisProc(i)">
                  <i class="el-icon-close" style="font-size:1rem;"></i>
                </div>
              </div>
            </template>
          </div>
        </div>
      </div>
    </template>
    <el-collapse v-model="activeNames" v-for="(value, name, index) in tableData" :key="index">
      <el-collapse-item :title="name" :name="index" v-if="value.length > 0">
        <div class="item-row">
          <div class="item-row-box" v-for="(item, i) in value" :key="i">
            <div class="item-row-box-name">{{item.name}}</div>
            <div class="item-row-box-bottm">
              <div class="item-row-box-btn" @click="showImg(item)">
                <div class="item-row-box-btn-text"><i class="el-icon-picture-outline"></i>模型</div>
              </div>
              <div class="item-row-box-btn" v-if="item.serialNumber == 'H001'" @click="JumpPrivate(item)">
                <div class="item-row-box-btn-text"><i class="el-icon-edit"></i>发布</div>
              </div>
              <div class="item-row-box-btn"  v-else @click="processFormData(item)">
                <div class="item-row-box-btn-text"><i class="el-icon-edit"></i>发布</div>
              </div>
            </div>
          </div>
        </div>
      </el-collapse-item>
    </el-collapse>

    <div class="images" v-viewer>
      <img :src="alertimg">
    </div>

  </div>
</template>

<script>
import { multiBar } from "echart";
export default {
  components: {
    multiBar
  },
  data: function () {
    return {
      userId: '',
      tableData: [],
      loading: true,
      alertimg: "",
      activeNames: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16], // 默认都展开 2022-05-20
      userConf: { // add 2022-06-16
        procHis: [], // 进入过的系统记录 2022-06-07
        showHis: true, // 是否显示历史 2022-06-09
      },
      overConf: false, // 用户数据加载完 2022-06-27
      overData: false, // 列表数据加载完 2022-06-27
      readyHis: false, // 历史是否准好 2022-06-27
    };
  },

  watch: {
    dialogFormVisible(val) {
      if (!val) {
        this.rule = [];
      }
    },
  },
  created() {
    let userData = JSON.parse(sessionStorage.getItem('user'));
    this.userId = userData.user.id;
  }, // 

  mounted() {
    this.getData();
    this.getUserConf();
    // this.getStatistics();
  },

  methods: {
    /**
     * 得到用户数据
     * 2022-06-16
     */
    getUserConf() {
      const self = this;
      const url = self.baseURL + self.site.getUserConf + this.userId;
      self.$get(url).then(res => {
        // console.log(` getUserConf [${url}] ... `, res);
        if (res.code === 0 && res.object && res.object.configParam) {
          self.readUserConf(res.object.configParam);
        } else {
          self.initUserConf();
        }
        if (!self.overConf) {
          self.overConf = true;
          self.matchingHis();
        }
      });
    }, // getUserConf
    initUserConf() {
      // console.log(` initUserConf ... `);
      // 当前无操作 2022-06-16
    }, // initUserConf
    /**
     * 读取用户数据
     * 2022-06-16
     */
    readUserConf(cont) {
      if (cont && cont.startsWith('{') && cont.endsWith('}')) {
        let contObj = JSON.parse(cont);
        if (contObj) {
          if (!contObj.procHis) {
            contObj.procHis = [];
          }
          if (contObj.showHis === undefined) {
            contObj.showHis = true;
          }
          this.userConf = contObj;
        }
      }
    }, // readUserConf

    /**
     * TODO: 进行历史数据匹配
     * 2022-06-27
     */
    matchingHis() {
      if (!this.overConf || !this.overData) {
        return;
      }
      if (this.userConf && this.userConf.procHis && this.userConf.procHis.length) {
      } else {
        this.readyHis = true;
        return;
      }
      let objs = {};
      for (let key in this.tableData) {
        let tVal = this.tableData[key];
        for (let ind in tVal) {
          let val = tVal[ind];
          objs[val.name] = val;
        }
      }
      let exists = {};
      let procHis = [];
      for (let ind in this.userConf.procHis) {
        let ph = this.userConf.procHis[ind];
        if (exists[ph.name]) {
          // 已经存在的跳过
          continue;
        }
        let td = objs[ph.name];
        if (!td) {
          continue;
        }
        ph = Object.assign(ph, td);
        exists[ph.name] = true;
        procHis.push(ph);
      }
      this.userConf.procHis = procHis;
      this.readyHis = true;
    }, // matchingHis
    
    /**
     * 保存用户数据
     * 2022-06-16
     */
    postUserConf() {
      const self = this;
      const params = {
        userId: self.userId,
        configParam: JSON.stringify(this.userConf),
      };
      const url = self.baseURL + self.site.putUserConf;
      self.$post(url, params).then(res => {
        // console.log(` putUserConf [${url}] ... `, res);
      });
    }, // putUserConf
    /**
     * 增加访问历史
     * 2022-06-16
     */
    addHisProc(data) {
      // console.log(` addHisProc ... `, data);
      let ph = undefined;
      this.userConf.procHis.forEach((d)=>{
        if (d.name === data.name) {
          ph = d;
        }
      });
      const max = 10; // 最大缓存数量
      if (ph) {
        ph.tot++;
      } else {
        ph = JSON.parse(JSON.stringify(data));
        ph.tot = (this.userConf.procHis.length < max) ? 1 : (this.userConf.procHis[max - 1].tot + 1);
        this.userConf.procHis.push(ph);
      }
      this.userConf.procHis.sort((a, b)=>{
        return b.tot - a.tot;
      });
      if (this.userConf.procHis.length > max) {
        this.userConf.procHis.splice(max, 1);
      }
      this.postUserConf();
    }, // addHisProc
    /**
     * 移除历史访问
     * 2022-06-16
     */
    decHisProc(ind) {
      if (ind < this.userConf.procHis.length) {
        this.userConf.procHis.splice(ind, 1);
      }
      this.postUserConf();
    }, // decHisProc
    /**
     * 清空历史
     * 2022-06-16
     */
    clearHis() {
      this.userConf.procHis = [];
      this.postUserConf();
    }, // clearHis
    /**
     * 是否显示历史
     * 2022-06-16
     */
    changeShowHis() {
      this.userConf.showHis = !this.userConf.showHis;
      this.postUserConf();
    }, // changeShowHis

    /** 获取流程统计图表 */
    getStatistics() {
      let self = this;
      self.$get(self.baseURL + self.site.multiStatistics).then(
        (res) => {
          if (res.code == 0) {
            this.multiData = res.object;
          } else {
            this.$message({
              message: res.msg,
              type: "erro",
            });
          }
        }
      );
    },

    /** 获取流程列表 */
    getData(data) {
      let self = this;
      self.loading = false;
      self
        .$get(self.baseURL + self.site.processList + "/" + this.userId)
        .then((res) => {
          if (res.code == 0) {
            self.tableData = res.object;
            self.loading = false;
            if (!self.overData) {
              self.overData = true;
              self.matchingHis();
            }
          }
        });
    },

    /** 查看流程图 */
    showImg(scope) {
      let self = this;
      self
        .$get(self.baseURL + self.site.processPng + "/" + scope.id)
        .then((res) => {
          if (res.code == 0) {
            this.dialogimgVisible = true;
            this.alertimg = "data:image/jpeg;base64," + res.object.png;
            setTimeout(() => {
              const viewer = this.$el.querySelector('.images').$viewer
              viewer.show()
            }, 100);
          } else {
            this.$message.error("打开流程模型失败");
          }
        });
    },

    /** 弹框启动流程，填写表单 */
    processFormData(scope) {
      let params = { data: scope, type: 'issue' };
      this.addHisProc(scope);
      sessionStorage.setItem('params', JSON.stringify(params))
      this.$router.push({
        name: "drawer",
        // params: { data: scope, type: 'issue' },
      });
    },

    JumpPrivate(scope) {
      this.processFormData(scope);
    }
  }
};
</script>

<style lang="scss" scoped>
.process {
  min-height: 100%;
}
.images {
  display: none;
}
.item-row {
  padding: 10px;
  display: flex;
  flex-flow: wrap;
  align-items: center;
}
.item-row-box {
  min-width: 215px;
  margin: 10px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  .item-row-box-name {
    padding: 10px;
    font-size: 16px;
    font-weight: 700;
    text-align: center;
    border-bottom: 1px solid #f6f6f6;
  }
  .item-row-box-bottm {
    display: flex;
    align-items: center;
    .item-row-box-btn {
      color: #00adb5;
      cursor: pointer;
      padding: 10px;
      text-align: center;
      flex: 0 0 50%;
    }
    .item-row-box-btn:hover {
      transform: scale(1.1, 1.1);
      -moz-transform: scale(1.1, 1.1);
      -webkit-transform: scale(1.1, 1.1);
      -webkit-transition: all 0.06s ease-in;
      -moz-transition: all 0.06s ease-in;
      transition: all 0.06s ease-in;
      border-radius: 4px;
    }
    .item-row-box-btn + .item-row-box-btn {
      border-left: 1px solid #f6f6f6;
    }
    .item-row-box-btn-text {
      i {margin-right: 5px;}
    }
    .item-row-box-btn:hover {
      color: #ffffff;
      background-color:  #00adb5;
    }
  }
}
</style>
