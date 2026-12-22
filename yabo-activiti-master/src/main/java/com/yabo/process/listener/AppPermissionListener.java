package com.yabo.process.listener;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.yabo.process.service.AppPermissionService;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.FormService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.HttpClientUtil;
import com.yabo.util.LocalDemoSupport;
import com.yabo.util.RedisUtils;
import org.activiti.engine.TaskService;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;


public class AppPermissionListener implements TaskListener {

    public static Logger logger = LoggerFactory.getLogger(HttpClientUtil.class);
    AppPermissionService appPermissionService = ApplicationContextUtil.getObject(AppPermissionService.class);

    RedisUtils redisUtils = ApplicationContextUtil.getObject(RedisUtils.class);

    @Override
    public void notify(DelegateTask delegateTask) {
        logger.info("======================外部应用权限申请开始======================");
        String userName = "流程系统";
        String taskDefinitionKey = delegateTask.getTaskDefinitionKey();
        String modelKey = delegateTask.getProcessDefinitionId().split(":")[0];
        boolean localDemoSimulation = LocalDemoSupport.isDemoProcessDefinitionId(delegateTask.getProcessDefinitionId());
        logger.info("App permission local simulation: processDefinitionId={}, enabled={}",
                delegateTask.getProcessDefinitionId(), localDemoSimulation);
        String taskName = delegateTask.getName();
        String taskId = delegateTask.getId();

        String processInstanceId = delegateTask.getProcessInstanceId();

        String result = "";
        // 判断是否需要延时启动
        String preTriggerTime = "";
        try {
            preTriggerTime = delegateTask.getVariable("preTriggerTime").toString();
            logger.info("-----preTriggerTime : " + preTriggerTime);
        }catch (Exception e){
            logger.info("sso应用权限申请流程 - 未获取到preTriggerTime 字段值！！");
        }


        if (localDemoSimulation) {
            result = "本地测试：已模拟完成，未调用 SSO 授权接口";
        } else if (preTriggerTime != null && !preTriggerTime.isEmpty() && !preTriggerTime.equals("null")) {
            logger.info(processInstanceId + " - 流程延迟任务启动，时间为：" + preTriggerTime);
            long time = 0L;
            //  获取时间戳
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            // 解析字符串为 LocalDateTime
            LocalDateTime localDateTime = LocalDateTime.parse(preTriggerTime, formatter);

            // 获取时间戳（毫秒）
            time = localDateTime.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();

            // 输出时间戳
            System.out.println("时间戳（毫秒）: " + time);

            redisUtils.zAdd("app_permission_pre_trigger_key", 0, processInstanceId, time);
            result = "申请平台权限延时启动";
        } else {
            result = appPermissionService.ipAsync(processInstanceId);
        }


        //拼凑act_log详情内容
        List<Map<String, Object>> detail = new ArrayList<Map<String, Object>>();
        Map<String, Object> status = new HashMap<String, Object>();
        status.put("status", taskName);
        detail.add(status);

        if (localDemoSimulation) {
            Map<String, Object> simulatedRemark = new HashMap<String, Object>();
            simulatedRemark.put("id", "remark");
            simulatedRemark.put("name", "备注");
            simulatedRemark.put("value", result);
            detail.add(simulatedRemark);
        } else {
            //获取流程任务节点表单
            FormService formServcie = ApplicationContextUtil.getObject(FormService.class);
            FormEntity formEntity = formServcie.findByModelKeyAndNodeId(modelKey, taskDefinitionKey);
            String configuration = formEntity.getConfiguration();
            JSONArray jsonArray = JSON.parseArray(configuration);

            for (Object obj : jsonArray) {
                Map<String, Object> paramForm = JSON.parseObject(obj.toString(), Map.class);
                Object idField = paramForm.get("idField");
                if (ObjectUtils.isEmpty(idField)) {
                    return;
                }
                Map<String, Object> param = new HashMap<String, Object>();
                param.put("id", idField.toString());
                param.put("name", paramForm.get("name"));
                if (("remark").equals(String.valueOf(idField))) {
                    param.put("value", result);
                } else {
                    param.put("value", null);
                }
                detail.add(param);
            }
        }

        //提交任务日志
        ActLogEntity actLogEntity = new ActLogEntity();
        actLogEntity.setUserName(userName);
        actLogEntity.setProcessInstanceId(processInstanceId);
        actLogEntity.setTaskDefinitionKey(taskDefinitionKey);
        actLogEntity.setDetail(JSON.toJSONString(detail));
        actLogEntity.setOperateTime(new Date());
        ActLogService actLogService = ApplicationContextUtil.getObject(ActLogService.class);
        actLogService.save(actLogEntity);


        //提交任务节点
        TaskService taskServcie = ApplicationContextUtil.getObject(TaskService.class);
        taskServcie.claim(taskId, userName);

        taskServcie.complete(taskId);
        logger.info("======================外部应用权限申请结束======================");
    }
}
