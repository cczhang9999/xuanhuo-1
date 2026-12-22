package com.yabo.process.service.impl;

import com.alibaba.fastjson.JSON;

import com.alibaba.fastjson.TypeReference;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.forest.AppPermissionClient;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.AppPermissionService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.system.service.ConfigurationService;
import com.yabo.util.RedisUtils;
import com.yabo.util.LocalDemoSupport;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.HistoryService;
import org.activiti.engine.TaskService;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;


@Slf4j
@Service
public class AppPermissionServiceImpl implements AppPermissionService {

    @Resource
    private AppPermissionClient appPermissionClient;

    @Autowired
    private ConfigurationService configurationService;
    @Autowired
    private ProcessApplyService processApplyService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private HistoryService historyService;

    @Autowired
    private ActLogService actLogService;

    /**
     * 查询所有外部应用平台
     *
     * @return
     */
    @Override
    public List findApp(String userId) {
        if (LocalDemoSupport.isDemoUser(userId)) {
            List<Map<String, Object>> demoApps = new ArrayList<Map<String, Object>>();
            demoApps.add(demoApp("test-app-001", "测试应用", "test-app", "测试系统", "test-system", "测试环境"));
            demoApps.add(demoApp("test-app-002", "测试门户", "test-portal", "测试系统", "test-system", "预发环境"));
            return demoApps;
        }
        String token = configurationService.getValueByCode("cmdb.fetch.token");
        String url = configurationService.getValueByCode("sso.url.new");
        Map<String, Object> appList = appPermissionClient.getAppList(url, token, userId);
//        log.info("外部应用流程：用户{},查询结果返回值：{}", userId, appList);
        int code = Integer.parseInt(String.valueOf(appList.get("code")));

        List projectInfoList = new ArrayList();

        if (code == 0) {
            projectInfoList = (List) appList.get("projectInfoList");

        } else {
            throw new RuntimeException("该用户查询外部平台信息失败！");
        }
        return projectInfoList;
    }


    private Map<String, Object> demoApp(String id, String name, String alias, String categoryName, String categoryAlias, String envName) {
        Map<String, Object> app = new LinkedHashMap<String, Object>();
        app.put("id", id);
        app.put("name", name);
        app.put("alias", alias);
        app.put("categoryId", "test-category");
        app.put("categoryName", categoryName);
        app.put("category_alias", categoryAlias);
        app.put("envName", envName);
        app.put("envEnum", envName);
        return app;
    }

    /**
     * 修改外部应用临时权限
     *
     * @param processInstanceId
     */
    @Override
//    @Async("oaActivityThreadPoolTaskExecutor")
    public String ipAsync(String processInstanceId) {
        String token = configurationService.getValueByCode("cmdb.fetch.token");
        String url = configurationService.getValueByCode("sso.url.new");

        ProcessApplyEntity processApplyEntity = processApplyService.findByProcessInstanceId(processInstanceId);

        String detail = processApplyEntity.getDetail();  // 申请内容
        String userId = processApplyEntity.getUserId();  // 申请人id

        List jsonList = JSON.parseObject(detail, List.class);
        List<Map<String, Object>> jsonList2 = (List<Map<String, Object>>) jsonList.get(0);

        List<Integer> appIdList = new ArrayList<>();
        long timestamp = 0L;

        for (Map<String, Object> map : jsonList2) {

            String id = String.valueOf(map.get("id"));

            if ("appId".equals(id)) {
                List<Integer> appId = (List<Integer>) map.get("value");
                appIdList = appId;
                log.info("appIds:{}", appIdList);
            }

            if ("expiredAt".equals(id)) {

                String expireStr = map.get("value").toString();
                int time = Integer.parseInt(expireStr);

                //  获取当前时间
                Date now = new Date();
//                long nowTime = now.getTime();
                long nowTime = now.getTime() / 1000;

                // 两小时对应的毫秒数（2 * 60 * 60 * 1000）
                long twoHoursInMillis = (time) * 60 * 60; // 北京时间 + 8个小时
                // 两小时后的时间戳
                timestamp = nowTime + twoHoursInMillis;

                log.info("Timestamp after 2 hours: " + timestamp);

            }
        }

        Map<String, Object> param = new HashMap<>();
        param.put("userId", Integer.parseInt(userId));
        param.put("externalProjectIdList", appIdList);
        param.put("expiredAt", timestamp + "");
        log.info("param:" + JSON.toJSONString(param));
        String result = "";
        try {
            result = appPermissionClient.addAutoExternalProject(url, token, param);
            if (result.equals("{}")) {
                result = "申请平台权限成功";
            }
            log.info(" -----外部应用权限审批结果 ：" + result);
        } catch (Exception e) {
            result = "申请平台权限失败";
            // 作缓存
            e.printStackTrace();
        }

        return result;
    }


    /**
     * 按照部门 查询申请次数
     *
     * @return
     */
    @Override
    public Map getAppCountStatistics(String startTime, String endTime) {

        //  查询所有数据
        List<ProcessApplyEntity> detailList = processApplyService.findByTypeAndTime("appPermissionProcess", startTime, endTime);

        Map<String, List> param = new HashMap<>();
        detailList.stream().forEach(x -> {
            String detail = x.getDetail();
            String processInstanceId = x.getProcessInstanceId();
            List<List<Map<String, Object>>> list = JSON.parseObject(detail, List.class);
            List<Map<String, Object>> mapList = list.get(0);
            for (Map<String, Object> map : mapList) {
                String id = (String) map.get("id");
                if ("department".equals(id)) {
                    String value = (String) map.get("value");
                    if (param.get(value) != null && param.get(value).size() > 0) {
                        List proIdList = param.get(value);
                        proIdList.add(processInstanceId);
                    } else {
                        List<String> arrayList = new ArrayList<>();
                        arrayList.add(processInstanceId);
                        param.put(value, arrayList);
                    }

                }
                continue;
            }
        });

        Map<String, Object> map = new HashMap<>();
        for (Map.Entry<String, List> entry : param.entrySet()) {
            String key = entry.getKey();
            List list = entry.getValue();
            int size = list.size();
            map.put(key, size);
        }
        return map;


    }

    @Override
    public Map getStatus(String processInstanceId) {


        ProcessApplyEntity entity = processApplyService.findByProcessInstanceId(processInstanceId);

        String detail = entity.getDetail();
        List jsonList = JSON.parseObject(detail, List.class);
        List<Map<String, Object>> jsonList2 = (List<Map<String, Object>>) jsonList.get(0);

        String preTriggerTimeStr = "";
        String expireStr = "";
        List<String> appNameList = new ArrayList<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        for (Map<String, Object> map : jsonList2) {

            String id = (String) map.get("id");

            if ("preTriggerTime".equals(id)) {
                preTriggerTimeStr = map.get("value").toString();
            }

            if ("expiredAt".equals(id)) {

                expireStr = map.get("value").toString();

            }

            if ("appName".equals(id)) {

                appNameList = (List<String>)map.get("value");

            }
        }
        int time = Integer.parseInt(expireStr);

        /* 从task表中查询是否审批结束 */
        Task task = taskService.createTaskQuery().processInstanceId(processInstanceId).singleResult();
        if (task != null) {
            Map<String, Object> result = new HashMap<>();
            result.put("appNameList", appNameList);
            result.put("flag", 0);
            result.put("time", "");
            return result;
        }

        // 审批之后
        LocalDateTime perTime = null;
        // 开始时间
        if (preTriggerTimeStr.isEmpty() || preTriggerTimeStr == null){
            //  审批时间为开始时间
//            perTime = entity.getApplyTime();
            HistoricTaskInstance node2 = historyService.createHistoricTaskInstanceQuery().taskDefinitionKey("node2").processInstanceId(processInstanceId).singleResult();
            if (node2 == null){
                return null;
            }
            Date endTime = node2.getEndTime();
            //  有效时间
            // 将 Date 转换为 LocalDateTime
            perTime = endTime.toInstant()  // 转换为 Instant
                    .atZone(ZoneId.systemDefault())        // 转换为系统默认时区的 ZonedDateTime
                    .toLocalDateTime();                    // 转换为 LocalDateTime


        }else {
            //  有效时间
            perTime = LocalDateTime.parse(preTriggerTimeStr, formatter); //开始时间
        }


        LocalDateTime perAfterTime = perTime.plusHours(time);  //结束时间

        int flag = 0;
        // 判断是否申请成功
        ActLogEntity actLogEntity = actLogService.findByProcessInstanceIdAndTaskDefinitionKey(processInstanceId, "node2");
        String message = actLogEntity.getDetail();
        List<Map<String, Object>> messList = JSON.parseObject(message, List.class);
        for (Map<String, Object> map : messList) {
            String id = (String) map.get("id");
            if ("remark".equals(id)) {
                String remark = map.get("value").toString();
                if ("申请平台权限成功".equals(remark)){
                    LocalDateTime now = LocalDateTime.now();
                    boolean before = now.isBefore(perTime);
                    if (before){
                        flag = 0; // 未生效
                    }else if ((now.isEqual(perTime) || now.isAfter(perTime)) && (now.isEqual(perAfterTime) || now.isBefore(perAfterTime))){
                        flag = 1; // 有效中
                    }else {
                        flag = 2; // 以无效
                    }
                }else {
                    flag = 0;
                }
            }
        }



        //  有效时间区间
        String timeStr = perTime.format(formatter) + " - " + perAfterTime.format(formatter);

        Map<String, Object> result = new HashMap<>();
        result.put("appNameList", appNameList);
        result.put("flag", flag);
        result.put("time", timeStr);

        return result;

    }


    /**
     *  校验数据
     * @param processInstanceId
     * @return
     */
    @Override
    public String checkMessage(String processInstanceId, String userId) {
        ProcessApplyEntity entity = processApplyService.findByProcessInstanceId(processInstanceId);
        String detail = entity.getDetail();
        List jsonList = JSON.parseObject(detail, List.class);
        List<Map<String, Object>> jsonList2 = (List<Map<String, Object>>) jsonList.get(0); //  123456


        //  获取当前用户所有的权限应用
        List<Map<String, Object>> app = this.findApp(userId);

        //  抽取出对应名称
//        Map<String, Integer> nameAndIdList = app.stream().collect(Collectors.toMap(x -> x.get("name").toString(), x -> Integer.parseInt(x.get("id").toString())));
        // 抽取对应名称及其所有的属性
        Map<String, Map<String, Object>> nameAndInfoMap = app.stream()
                .collect(Collectors.toMap(
                        x -> x.get("name").toString(),
                        x -> x
                ));


        //  判断原申请单应用是否在现在的权限应用中，没有的剔除
        List<String> newAppNameList = new ArrayList<>();
        List<Integer> newAppIdList = new ArrayList<>();
        // 用来存放 categoryName 和 envName 的集合
        Set<String> newCategoryNameList = new LinkedHashSet<>();
        Set<String> newEnvNameList = new LinkedHashSet<>();
        Map<String, Object> appIdMap = null;
        Map<String, Object> categoryNameMap = null; // 顺便把可能存在的其他 map 引用存起来
        Map<String, Object> envNameMap = null;

        for (Map<String, Object> map : jsonList2) {
            String id = (String) map.get("id");
            if ("appName".equals(id)) {

                List<String> appNameList = (List<String>)map.get("value");  //  123456

                for (String appName : appNameList) {
                    if (nameAndInfoMap.containsKey(appName)) {
                        Map<String, Object> info = nameAndInfoMap.get(appName);

                        newAppNameList.add(appName);
                        // 从 info 中取出对应的属性，注意类型转换
                        newAppIdList.add(Integer.parseInt(info.get("id").toString()));
                        newCategoryNameList.add(String.valueOf(info.get("categoryName")));
                        newEnvNameList.add(String.valueOf(info.get("envName")));
                    }
                }

                map.put("value", newAppNameList);
            }else if ("appId".equals(id)) {
                // 先把 appId 的 map 引用存起来，等 appName 过滤完后统一赋值
                appIdMap = map;
            }else if ("category".equals(id)) {
                categoryNameMap = map;
            } else if ("env".equals(id)) {
                envNameMap = map;
            }
        }

        // 统一给 appId 赋值
        if (appIdMap != null) {
            appIdMap.put("value", newAppIdList);
        }
        if (categoryNameMap != null) {
            categoryNameMap.put("value", new ArrayList<>(newCategoryNameList));
        }
        if (envNameMap != null) {
            envNameMap.put("value", new ArrayList<>(newEnvNameList));
        }
        //  重新赋值给detail
        detail = JSON.toJSONString(jsonList);
        return detail;
    }
}
