"use strict";
const path = require("path");

function resolve(dir) {
  return path.join(__dirname, dir);
}

Date.prototype.Format = function (fmt) {
  // author: meizz
  var o = {
    "M+": this.getMonth() + 1, // 月份
    "d+": this.getDate(), // 日
    "h+": this.getHours(), // 小时
    "m+": this.getMinutes(), // 分
    "s+": this.getSeconds(), // 秒
    "q+": Math.floor((this.getMonth() + 3) / 3), // 季度
    S: this.getMilliseconds(), // 毫秒
  };
  if (/(y+)/.test(fmt))
    fmt = fmt.replace(
      RegExp.$1,
      (this.getFullYear() + "").substr(4 - RegExp.$1.length)
    );
  for (var k in o)
    if (new RegExp("(" + k + ")").test(fmt))
      fmt = fmt.replace(
        RegExp.$1,
        RegExp.$1.length == 1 ? o[k] : ("00" + o[k]).substr(("" + o[k]).length)
      );
  return fmt;
};
var myversion = new Date().Format("yyMMddhh");
const localDemoAuthEnabled = process.env.VUE_APP_LOCAL_DEMO_AUTH === "true";

module.exports = {
  publicPath: "/",
  productionSourceMap: false,
  // 配置pc端适配
  css: {
    loaderOptions: {
      postcss: {
        postcssOptions: {
          plugins: [
            require("postcss-pxtorem")({
              rootValue: 16, // 换算的基数
              minPixelValue: 2,
              selectorBlackList: [], // 忽略转换正则匹配项 列入一些ui库, ['.el'] 就是忽略elementUI库
              propList: ["*"],
            }),
          ],
        },
      },
    },
  },
  pages: {
    index: {
      // page 的入口
      entry: "src/main.js",
      // 模板来源
      template: "public/index.html",
      filename: "index.html",
    },
    ver: {
      entry: "src/ver.js",
      template: "public/ver.html",
      filename: "ver.html",
      vers: myversion,
      chunks: [],
    },
  },
  devServer: {
    port: 30104, // 端口号
    host: localDemoAuthEnabled ? "127.0.0.1" : "0.0.0.0",
    https: false, // https:{type:Boolean}
    open: true, //配置自动启动浏览器
    proxy: {
      "/api/sso": { 
        target: "http://172.30.82.26:30021",
        changeOrigin: true,
        ws: false,  
        pathRewrite: {
          "^/api/sso": "",
        },
      },
      "/configuration/api": {
        target: "http://172.31.175.201:8088",
        changeOrigin: true,
        pathRewrite: {
          "": "",
        },
      },
      "/api/domain2/": {
        target: "http://172.31.175.201:18069/",
        changeOrigin: true,
        pathRewrite: {
          "^/api/domain2/": "/",
        },
      },
      "": {
        target: process.env.VUE_APP_BACKEND_PROXY_URL || "http://localhost:8080",
        changeOrigin: true,
        pathRewrite: {
          "": "",
        },
      },
     
    },
    headers: {
      "Access-Control-Allow-Origin": "*",
    },
  },
  configureWebpack: {
    devtool: "cheap-module-source-map",
    resolve: {
      alias: {
        js: "@/assets/js",
        css: "@/assets/css",
        components: "@/components",
        common: "@/components/common",
        echart: "@/components/echarts",
        page: "@/components/page",
      },
    },
  },
  chainWebpack(config) {
    config.plugins.delete("preload"); // TODO: need test
    config.plugins.delete("prefetch"); // TODO: need test
    config.plugin("define").tap((args) => {
      args[0].API_CONFIG = JSON.stringify({
        MY_VERSION: myversion,
      });
      return args;
    });
    // set svg-sprite-loader
    config.module.rule("svg").exclude.add(resolve("src/icons")).end();
    config.module
      .rule("icons")
      .test(/\.svg$/)
      .include.add(resolve("src/icons"))
      .end()
      .use("svg-sprite-loader")
      .loader("svg-sprite-loader")
      .options({
        symbolId: "icon-[name]",
      })
      .end();
    config
      // https://webpack.js.org/configuration/devtool/#development
      .when(
        process.env.NODE_ENV === "development",
        // config => config.devtool('cheap-source-map')
        (config) => config.devtool("cheap-module-source-map")
      );
  },
};
