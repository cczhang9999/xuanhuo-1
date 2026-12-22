package com.yabo.process.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.yabo.base.controller.BaseController;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.constant.ProcessStatusEnum;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.exception.BusinessException;
import com.yabo.interceptor.OperLog;
import com.yabo.process.constant.ProcessConstant;
import com.yabo.process.entity.*;
import com.yabo.process.pagemodel.AllcateHistoryReprotModel;
import com.yabo.process.pagemodel.ProcessApplyModel;
import com.yabo.process.pagemodel.ProcessModel;
import com.yabo.process.pagemodel.ProcessPageModel;
import com.yabo.process.service.*;
import com.yabo.system.constant.RoleEnum;
import com.yabo.system.entity.RoleEntity;
import com.yabo.system.entity.RoleProcessRelationEntity;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.entity.UserRoleRelationEntity;
import com.yabo.system.service.RoleProcessRelationService;
import com.yabo.system.service.RoleService;
import com.yabo.system.service.UserRoleRelationService;
import com.yabo.system.service.UserService;
import com.yabo.util.*;
import com.yabo.vo.AllocateModelExportInfo;
import com.yabo.vo.ProcessModelExportInfo;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import jline.internal.Log;

import org.activiti.bpmn.model.*;
import org.activiti.editor.language.json.converter.BpmnJsonConverter;
import org.activiti.engine.HistoryService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.history.NativeHistoricProcessInstanceQuery;
import org.activiti.engine.impl.form.DefaultStartFormHandler;
import org.activiti.engine.impl.persistence.entity.ProcessDefinitionEntity;
import org.activiti.engine.repository.Model;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.repository.ProcessDefinitionQuery;
import org.activiti.engine.task.Task;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.*;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;

import javax.persistence.criteria.Predicate;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.transaction.Transactional;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;


@Api(value = "activiti API", tags = "流程定义接口")
@RestController
@RequestMapping("/process")
public class ProcessController extends BaseController {

    Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private HistoryService historyService;

    @Autowired
    private ProcessApplyService processApplyService;

    @Autowired
    private GroupService groupService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private ActLogService actLogService;

    @Autowired
    private FormService formService;

    @Autowired
    private UserService userService;

    @Autowired
    private ProcessDelegateUserService processDelegateUserService;

    @Autowired
    private UserGroupRelationService userGroupRelationService;

    @Autowired
    private RoleProcessRelationService roleProcessRelationService;

    @Autowired
    private UserRoleRelationService userRoleRelationService;

    @Autowired
    private ModelCategoryService modelCategoryService;

    @Autowired
    private ModelCategoryRelationService modelCategoryRelationService;

    @Autowired
    private DelegateUserService delegateUserService;

    @Autowired
    private RoleService roleService;
    @Autowired
    ProcessAllocationHistoryService processAllocationHistoryService;

    @Autowired
    private ProcessNodeExpectTimeService processNodeExpectTimeService;
    /**
     * 获取用户拥有权限的所有流程
     *
     * @return
     */
    private Set<String> getUserProcessPermissions(UserEntity user) {

        if (LocalDemoSupport.isDemoUser(user.getId())) {
            Set<String> localProcessKeys = new HashSet<String>();
            String localProcessKey = ApplicationContextUtil.getObject(org.springframework.core.env.Environment.class)
                    .getProperty("auth.local-demo.process-key", "");
            if (!localProcessKey.isEmpty()) {
                localProcessKeys.add(localProcessKey);
            }
            return localProcessKeys;
        }

        // 获取用户所有角色
        Set<UserRoleRelationEntity> urs = userRoleRelationService.findByUserId(user.getId());
        Set<String> roleIDS = urs.parallelStream().map(UserRoleRelationEntity::getRoleId).collect(Collectors.toSet());

        //添加默认角色
        List<RoleEntity> allRole = roleService.getAll();
        allRole.parallelStream().forEach(role -> {
            if (role.getIsDefault().equals(RoleEnum.IS_DEFAULT.getCode())) {
                roleIDS.add(role.getId());
            }
        });

        // 遍历每个角色，查找对应流程KEY
        Set<String> processKeys = new HashSet<String>();
        for (String roleID : roleIDS) {
            List<String> processKeysPerRole = roleProcessRelationService.getByRoleId(roleID)
                    .parallelStream()
                    .map(relationEntity -> relationEntity.getProcessId())
                    .collect(Collectors.toList());

            processKeysPerRole.forEach(prcessID -> {
                processKeys.add(prcessID);
            });
        }

        return processKeys;
    }

    /**
     * 查询用户拥有哪些流程的参与权限
     * 查询流程列表
     */
    @SuppressWarnings("rawtypes")
	@OperLog(operModul = "根据用户ID，获取流程列表", operType = "根据用户ID，获取流程列表", operDesc = "根据用户ID，获取流程列表", operFlag = false)
    @ApiOperation(value = "根据用户ID，获取流程列表")
    @GetMapping(value = "/listPage/{userID}")
    public Result getListPage(@PathVariable(name = "userID", required = true) String userID) {
        Optional<UserEntity> user = getUser();
        // 获取用户拥有的所有流程
        Set<String> processKeys = getUserProcessPermissions(user.get());

        if (processKeys.isEmpty()) {
            return ResultUtil.success(ResponseCodeEnum.MODEL_PERMISSION_NONE);
        }

        if (LocalDemoSupport.isDemoUser(user.get().getId())) {
            String localProcessKey = ApplicationContextUtil.getObject(org.springframework.core.env.Environment.class)
                    .getProperty("auth.local-demo.process-key", "");
            List<ProcessDefinition> localDefinitions = repositoryService.createProcessDefinitionQuery()
                    .processDefinitionKey(localProcessKey).latestVersion().list();
            List<ProcessPageModel> localModels = new ArrayList<ProcessPageModel>();
            for (ProcessDefinition definition : localDefinitions) {
                localModels.add(new ProcessPageModel(definition.getId(), definition.getDeploymentId(), definition.getName(),
                        definition.getDescription(), "本地测试", "LOCAL001", definition.getResourceName(),
                        definition.getKey(), definition.getDiagramResourceName(), definition.getVersion()));
            }
            Map<String, List<ProcessPageModel>> localData = new LinkedHashMap<String, List<ProcessPageModel>>();
            if (!localModels.isEmpty()) {
                localData.put("本地测试", localModels);
            }
            return ResultUtil.success(localData, ResponseCodeEnum.SUCCESS);
        }

        String processKeysString = "";
        for (String processKey : processKeys) {
            processKeysString = processKeysString + "\"" + processKey + "\"" + ",";
        }
        processKeysString = processKeysString.substring(0, processKeysString.length() - 1);

        // 去重、排序SQL
        String SQL = "select A.* from ACT_RE_PROCDEF A "
                + "inner join (select KEY_,max(VERSION_) VERSION_ from ACT_RE_PROCDEF where KEY_ in(" + processKeysString + ") group by KEY_) B "
                + "on A.KEY_=B.KEY_ and A.VERSION_=B.VERSION_ order by A.CATEGORY_";
        List<ProcessDefinition> processDefinitionList = repositoryService.createNativeProcessDefinitionQuery().sql(SQL).list();

        List<ModelCategoryEntity> modelCategoryEntities = modelCategoryService.findAll();
        Map<String, List<ProcessPageModel>> dataLists = new LinkedHashMap<String, List<ProcessPageModel>>();

        List<Model> models = repositoryService.createModelQuery().list();
        //List<ModelCategoryRelationEntity> modelCategoryRelationEntitys = modelCategoryRelationService.getAll();
        //修改成只查看显示的，禁用的不显示      50个流程
        List<ModelCategoryRelationEntity> modelCategoryRelationEntitys = modelCategoryRelationService.getByDisplay(ProcessStatusConstant.MODEL_CATEGORY_RELATION_DISPLAY);


        for (ModelCategoryEntity modelCategoryEntity : modelCategoryEntities) {
            // 每个分类一个List
            dataLists.put(modelCategoryEntity.getCategoryName(), new ArrayList<ProcessPageModel>());

            for (ProcessDefinition processDefinition : processDefinitionList) {

                Optional<Model> model = models.stream().filter(mod -> mod.getKey().equals(processDefinition.getKey())).findFirst();
                if (!model.isPresent()) continue;
                Optional<ModelCategoryRelationEntity> modelCategoryRelationEntity = modelCategoryRelationEntitys.stream().filter(modelCategoryRelation -> modelCategoryRelation.getModelId().equals(model.get().getId())).findFirst();
                if (!modelCategoryRelationEntity.isPresent()) continue;
                // 判断该流程属于哪个分类，填充到对应List
                if (null != modelCategoryRelationEntity && modelCategoryRelationEntity.get().getModelCategoryId().equals(modelCategoryEntity.getId())) {
                	String serialNumber = String.format("%03d", modelCategoryRelationEntity.get().getModelSerialNumber());
                    String serialNumberString = modelCategoryEntity.getCategoryKey().substring(0, 1).toUpperCase() + serialNumber;

                    ProcessPageModel processPageModel = new ProcessPageModel(processDefinition.getId(), processDefinition.getDeploymentId(), processDefinition.getName(),
                            processDefinition.getDescription(), processDefinition.getCategory(), serialNumberString, processDefinition.getResourceName(),
                            processDefinition.getKey(), processDefinition.getDiagramResourceName(), processDefinition.getVersion()
                    );

                    dataLists.get(modelCategoryEntity.getCategoryName()).add(processPageModel);
                    //根据汉字多少排序
                    Collections.sort(dataLists.get(modelCategoryEntity.getCategoryName()), new SortByLengthComparator());
                }

            }
        }
        dataLists.entrySet().removeIf(entry -> entry.getValue().size() == 0);
        
        return ResultUtil.success(dataLists, ResponseCodeEnum.SUCCESS);
    }
    
  
    
    @ApiOperation(value = "流程定义列表接口")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public Result getlist() {
        List<ProcessDefinition> processDefinitionList = repositoryService.createProcessDefinitionQuery().latestVersion().list();
        List<ProcessPageModel> processList = processDefinitionList.parallelStream().map(processDefinition -> {
            String category = "";       // 分类编号
            String serialNumber = "";   // 流程编号

            if (processDefinition.getCategory().contains("-")) {
                category = processDefinition.getCategory().split("-")[0].trim();
                serialNumber = processDefinition.getCategory().split("-")[1].trim();
            }

            return new ProcessPageModel(processDefinition.getId(), processDefinition.getDeploymentId(), processDefinition.getName(),
                    processDefinition.getDescription(), category, serialNumber, processDefinition.getResourceName(),
                    processDefinition.getKey(), processDefinition.getDiagramResourceName(), processDefinition.getVersion()
            );
        }).collect(Collectors.toList());
        //增加排序
        Collections.sort(processList, new SortByLengthComparator());
        return ResultUtil.success(processList, ResponseCodeEnum.SUCCESS);
    }

    /**
     * 根据角色ID查询流程
     */
    @ApiOperation(value = "根据角色ID获取流程定义列表")
    @RequestMapping(value = "/list/{rid}", method = RequestMethod.GET)
    public Result getListByRoleID(@PathVariable(name = "rid", required = true) String rid) {

        // 根据角色ID获取流程key集合
        Set<String> processKeys = new HashSet<String>();
        roleProcessRelationService.getByRoleId(rid).forEach(entity -> {
            processKeys.add(entity.getProcessId());
        });

        // 根据流程key集合，获取流程定义集合
        List<ProcessDefinition> processDefinitionList = new ArrayList<ProcessDefinition>();
        for (String processKey : processKeys) {
            ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
                    .latestVersion().processDefinitionKey(processKey).singleResult();
            processDefinitionList.add(processDefinition);
        }
        // 封装Model集合
        List<ProcessPageModel> processList = processDefinitionList.parallelStream().filter(processDefinition -> !ObjectUtils.isEmpty(processDefinition)).map(processDefinition -> {
            String category = "";       // 分类编号
            String serialNumber = "";   // 流程编号

            if (processDefinition.getCategory().contains("-")) {
                category = processDefinition.getCategory().split("-")[0].trim();
                serialNumber = processDefinition.getCategory().split("-")[1].trim();
            }

            return new ProcessPageModel(processDefinition.getId(), processDefinition.getDeploymentId(), processDefinition.getName(),
                    processDefinition.getDescription(), category, serialNumber, processDefinition.getResourceName(),
                    processDefinition.getKey(), processDefinition.getDiagramResourceName(), processDefinition.getVersion()
            );
        }).collect(Collectors.toList());

        return ResultUtil.success(processList, ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation(value = "查询子流程流程最新ID")
    @GetMapping(value = "/getSubSysLatestId")
    public Result getSubSysLatestId() {
        //查询子流程流程最新ID
        ProcessDefinition subSysProcess = repositoryService.createProcessDefinitionQuery().processDefinitionKey("subSystemOperation").latestVersion().singleResult();
        return ResultUtil.success(subSysProcess.getId(), ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation(value = "获取启动表单属性")
    @GetMapping(value = "/formData/{id}")
    public Result getFormData(@PathVariable(required = true) String id, @RequestParam(name = "processInstanceId", required = false) String processInstanceId) {
        Map<String, Object> map = new HashMap<String, Object>();
        //获取流程定义
        ProcessDefinitionEntity processDefinition = (ProcessDefinitionEntity) repositoryService.getProcessDefinition(id);
        if(ObjectUtils.isEmpty(processDefinition)){
            return ResultUtil.error(ResponseCodeEnum.PRECCESS_TASK_IS_NULL);
        }
        //如果版本号不一致，不让复制
        ProcessDefinition processDefinitionlatest = repositoryService.createProcessDefinitionQuery().processDefinitionKey(processDefinition.getKey())
                .latestVersion().singleResult();
        //判断两次流程定义是否一样
        if (processDefinition.getVersion() != processDefinitionlatest.getVersion()) {
            return ResultUtil.success(map, ResponseCodeEnum.TASK_VERSION);
        }
        /** 返回的map集合添加modelkey 流程定义key **/
        map.put("modelKey", processDefinition.getKey());

        //流程申请单
        if (!StringUtils.isEmpty(processInstanceId)) {
            ProcessApplyEntity processApplyEntity = processApplyService.findByProcessInstanceId(processInstanceId);
            map.put("formValue", processApplyEntity.getDetail());
        }

        if (processDefinition.hasStartFormKey()) {
            DefaultStartFormHandler startFormHandler = (DefaultStartFormHandler) processDefinition.getStartFormHandler();
            String formKey = startFormHandler.getFormKey().getExpressionText();
            map.put("formKey", formKey);
        }
        else {
            BpmnModel bpmnModel = repositoryService.getBpmnModel(id);
            String taskKey = null;
            if (bpmnModel != null) {
                Collection<FlowElement> flowElements = bpmnModel.getMainProcess().getFlowElements();
                for (FlowElement e : flowElements) {
                    if (e instanceof StartEvent) {
                        taskKey = e.getId();
                    }
                }
            }
            String pkey = processDefinition.getKey();
            FormEntity form = formService.findByModelKeyAndNodeId(pkey, taskKey);

            map.put("properties", form == null ? "" : form.getConfiguration());
        }

        return ResultUtil.success(map, ResponseCodeEnum.GET_SUCCESS);
    }

    @ApiOperation("获取所有审批流程")
    @GetMapping("/list/page")
	public Result getAllProcess(@RequestParam(required = false) String finished,
			@RequestParam(required = false) String processInstanceId,
			@RequestParam(required = false) String processDefinitionKey,
			@RequestParam(required = false) String title,
			@RequestParam(required = false) String text,
			@RequestParam(required = false) String userName,
			@RequestParam(required = false) String involveUserName,
			@RequestParam(required = false) String startTime,
			@RequestParam(required = false) String endTime,
			@RequestParam(required = false) String detail,
			@RequestParam(required = false) String releaseType,
			@RequestParam(required = false) String operationType,
			@RequestParam(required = false) String environment,
			@RequestParam(required = false) String expectTimeFrom,
			@RequestParam(required = false) String expectTimeTo,
			@RequestParam(required = false) String isOverTime,
			@RequestParam(required = false) String keyWord,
			@PageableDefault(sort = {"startTime"}, size = 10, direction = Direction.DESC) Pageable pageable) {
		StringBuffer sb = new StringBuffer();
		StringBuffer sbtotal = new StringBuffer();
        Map<String,Object> parameters = new HashMap<>();
		sb.append("select a.* from ACT_HI_PROCINST a inner join process_apply b on a.PROC_INST_ID_=b.process_instance_id where 1=1");
		sbtotal.append("select count(1) from ACT_HI_PROCINST a inner join process_apply b on a.PROC_INST_ID_=b.process_instance_id where 1=1");
		if (StringUtils.isNotBlank(finished)) {
			//露出进行中 "-1"
			if (ProcessStatusConstant.FINISH_PROCESS_DOING.equals(finished)) {
				sb.append(" and a.END_TIME_ is null");
				sbtotal.append(" and a.END_TIME_ is null");
			}
			//其他状态。-1-审批中,0-人工结束、1-自动结束、2-强制结束
			else {
				sb.append(" and a.END_TIME_ is not null and b.end_type = #{finished}");
				sbtotal.append(" and a.END_TIME_ is not null and b.end_type = #{finished}");
                parameters.put("finished",finished);
			}
		}
		if (StringUtils.isNotBlank(processInstanceId)) {
			sb.append(" and a.PROC_INST_ID_ like #{processInstanceId}");
			sbtotal.append(" and a.PROC_INST_ID_ like #{processInstanceId}");
            parameters.put("processInstanceId", "%"+processInstanceId+"%");
		}
		//TODO
		if (StringUtils.isNotBlank(processDefinitionKey)) {
			sb.append(" and substring_index(a.PROC_DEF_ID_, \":\", 1) = #{processDefinitionKey}");
			sbtotal.append(" and substring_index(a.PROC_DEF_ID_, \":\", 1) = #{processDefinitionKey}");
            parameters.put("processDefinitionKey", processDefinitionKey);
		}
		if (!ObjectUtils.isEmpty(startTime) && !ObjectUtils.isEmpty(endTime)) {
			sb.append(" and a.START_TIME_ >= #{startTime} and a.START_TIME_ < #{endTime}");
			sbtotal.append(" and a.START_TIME_ >= #{startTime} and a.START_TIME_ < #{endTime}");
            parameters.put("startTime", startTime);
            parameters.put("endTime", endTime);
		}else if(StringUtils.isNotBlank(text)){
            LocalDateTime localDateTime = LocalDateTime.now();
            DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            endTime = df.format(localDateTime);
            startTime = df.format(localDateTime.minusMonths(3));
            sb.append(" and a.START_TIME_ >= #{startTime} and a.START_TIME_ < #{endTime}");
            sbtotal.append(" and a.START_TIME_ >= #{startTime} and a.START_TIME_ < #{endTime}");
            parameters.put("startTime", startTime);
            parameters.put("endTime", endTime);
        }
		if (StringUtils.isNotBlank(title)) {
			sb.append(" and b.title like #{title}");
			sbtotal.append(" and b.title like #{title}");
            parameters.put("title", "%"+title+"%");
		}
		//按表单内容查询流程
		if (StringUtils.isNotBlank(text)) {
			sb.append(" and b.detail like #{text}");
			sbtotal.append(" and b.detail like #{text}");
            parameters.put("text", "%"+text+"%");
		}

		if (StringUtils.isNotBlank(userName)) {
			sb.append(" and b.user_name like #{userName}");
			sbtotal.append(" and b.user_name like #{userName}");
            parameters.put("userName", "%"+userName+"%");
		}
		if (StringUtils.isNotBlank(operationType)) {
			sb.append(" and b.operation_type like #{operationType}");
			sbtotal.append(" and b.operation_type like #{operationType}");
            parameters.put("operationType", "%"+operationType+"%");
		}

		if (StringUtils.isNotBlank(releaseType)) {
			sb.append(" and b.release_type like #{releaseType}");
			sbtotal.append(" and b.release_type like #{releaseType}");
            parameters.put("releaseType", "%"+releaseType+"%");
		}
		if (StringUtils.isNotBlank(environment)) {
			sb.append(" and b.environment like #{environment}");
			sbtotal.append(" and b.environment like #{environment}");
            parameters.put("environment", "%"+environment+"%");
		}
		if (StringUtils.isNotBlank(keyWord)) {
//			Log.info("---------------->keyWord:"+keyWord);
			sb.append(" and b.key_word like #{keyWord}");
			sbtotal.append(" and b.key_word like #{keyWord}");
            parameters.put("keyWord", "%"+keyWord+"%");
		}
		if (!ObjectUtils.isEmpty(expectTimeFrom) && !ObjectUtils.isEmpty(expectTimeTo)) {
			sb.append(" and b.expect_date >= #{expectTimeFrom} and b" +
					".expect_date < #{expectTimeTo}");
			sbtotal.append(" and b.expect_date >= #{expectTimeFrom} and " +
					"b.expect_date < #{expectTimeTo}");
            parameters.put("expectTimeFrom", expectTimeFrom);
            parameters.put("expectTimeTo", expectTimeTo);
		}

		if (StringUtils.isNotBlank(isOverTime)) {

			if (ProcessConstant.OVERTIME.equals(isOverTime)) {
				sb.append(" and ((b.expect_date < now() and a.END_TIME_ " +
						"is null)  or (b.expect_date > a.END_TIME_ and a.END_TIME_ is not null))");
				sbtotal.append(" and ((b.expect_date < now() and a.END_TIME_ " +
						"is null)  or (b.expect_date > a.END_TIME_ and a.END_TIME_ is not null))");
			}
			else {
				sb.append(" and ((b.expect_date > now() and a.END_TIME_ is null)" +
						" or (b.expect_date < a.END_TIME_ and a.END_TIME_ is not null) OR (b.expect_date IS null))");
				sbtotal.append(" and ((b.expect_date > now() and a.END_TIME_ is null)" +
						" or (b.expect_date < a.END_TIME_ and a.END_TIME_ is not null) OR (b.expect_date IS null))");
			}

		}
		if (StringUtils.isNotBlank(detail)) {

			sb.append("  and (");
			sbtotal.append("  and (");
			String[] detailArr = detail.split(",");

			for (int i = 0; i < detailArr.length; i++) {
				if (i == 0) {
                    sb.append(" b.key_word like #{detail"+i+"} ");
                    sbtotal.append(" b.key_word like #{detail"+i+"} ");
                    parameters.put("detail"+i,"%"+detailArr[i]+"%");
				}
				else {
                    sb.append(" or b.key_word like #{detail"+i+"} ");
                    sbtotal.append(" or b.key_word like #{detail"+i+"} ");
                    parameters.put("detail"+i,"%"+detailArr[i]+"%");
				}

			}
			sb.append(" ) ");
			sbtotal.append(" ) ");
		}
		sb.append(" order by a.START_TIME_ desc");
		String sql = sb.toString();
		String sql2 = sbtotal.toString();
//        String sql3 = SqlReplaceUtil.getSql(sb.toString());
//        String sql2 = SqlReplaceUtil.getSql(sbtotal.toString());
//		Log.info("------------------>执行的sql:"+sb.toString());
        NativeHistoricProcessInstanceQuery countQuery = historyService.createNativeHistoricProcessInstanceQuery().sql(sql2);
        NativeHistoricProcessInstanceQuery query = historyService.createNativeHistoricProcessInstanceQuery().sql(sql);
        for (String parameterName : parameters.keySet()) {
            query.parameter(parameterName, parameters.get(parameterName));
            countQuery.parameter(parameterName, parameters.get(parameterName));
        }

        long count = countQuery.count();
		List<HistoricProcessInstance> processInstancesHistory = query.listPage(pageable.getPageNumber() * pageable.getPageSize(), pageable.getPageSize());
		List<ProcessModel> list = convertEntityToModel(processInstancesHistory);
		list = list.stream()
				.map(obj -> {
					Set<String> tasks = Optional.ofNullable(taskService.createTaskQuery().processInstanceId(obj.getProcessInstanceid()).list()).map(tks -> tks.stream().map(Task::getName).collect(Collectors.toSet())).orElse(new HashSet<String>());
					if (tasks.size() > 0)
						obj.setCurrentTaskName(StringUtils.join(tasks, ","));

					ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionId(obj.getProcessDefinitionId()).singleResult();
					obj.setProcessDefinitionKey(processDefinition.getKey());
					obj.setProcessDefinitionName(processDefinition.getName());
					return obj;
				})
				.collect(Collectors.toList());

        Page<ProcessModel> processPage = new PageImpl<ProcessModel>(list,
				pageable, count
		);
		return ResultUtil.success(processPage, ResponseCodeEnum.GET_SUCCESS);

	}

	@ApiOperation("获取要评分的流程列表")
    @GetMapping("/score/page")
    public Result getScoreProcessPage(@RequestParam(required = false) String isScore,
                                      @RequestParam(required = false) String processDefinitionKey,
                                      @PageableDefault(sort = {"startTime"},
                                              size = 10, direction = Direction.DESC) Pageable pageable) {
        StringBuffer sb = new StringBuffer();
        StringBuffer sbtotal = new StringBuffer();

        sb.append("select a.* from ACT_HI_PROCINST a inner join process_apply b on a.PROC_INST_ID_=b.process_instance_id where 1=1");
        sbtotal.append("select count(1) from ACT_HI_PROCINST a inner join process_apply b on a.PROC_INST_ID_=b.process_instance_id where 1=1");
        if (StringUtils.isNotBlank(isScore)) {

            if (ProcessConstant.UNSCORE.equals(isScore)) {
                sb.append(" and b.process_score is null");
                sbtotal.append(" and b.process_score is null");
            }

        }
        //只获取已结束
        sb.append(" and a.END_TIME_ is not null");
        sbtotal.append(" and a.END_TIME_ is not null");

        if (StringUtils.isNotBlank(processDefinitionKey)) {
            sb.append(" and substring_index(a.PROC_DEF_ID_, \":\", 1) = #{processDefinitionKey}");
            sbtotal.append(" and substring_index(a.PROC_DEF_ID_, \":\", 1) = #{processDefinitionKey}");

        }
        sb.append(" order by a.START_TIME_ DESC");
        List<ProcessModel> list = new ArrayList<ProcessModel>();
        List<HistoricProcessInstance> processInstancesHistory = historyService.createNativeHistoricProcessInstanceQuery()
                .sql(sb.toString()).parameter("processDefinitionKey",processDefinitionKey).listPage(pageable.getPageNumber() * pageable.getPageSize(), pageable.getPageSize());
        list = convertEntityToModel(processInstancesHistory);
        long count = historyService.createNativeHistoricProcessInstanceQuery().sql(sbtotal.toString())
                .parameter("processDefinitionKey",processDefinitionKey).count();
        list = list.stream()
                .map(obj -> {
                    Set<String> tasks = Optional.ofNullable(taskService.createTaskQuery().processInstanceId(obj.getProcessInstanceid()).list()).map(tks -> tks.stream().map(Task::getName).collect(Collectors.toSet())).orElse(new HashSet<String>());
                    if (tasks.size() > 0) {
                        obj.setCurrentTaskName(StringUtils.join(tasks, ","));
                    }
                    ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionId(obj.getProcessDefinitionId()).singleResult();
                    obj.setProcessDefinitionKey(processDefinition.getKey());
                    obj.setProcessDefinitionName(processDefinition.getName());
                    return obj;
                })
                .collect(Collectors.toList());
        Page<ProcessModel> processPage = new PageImpl<ProcessModel>(list, pageable, count);
        return ResultUtil.success(processPage, ResponseCodeEnum.GET_SUCCESS);
    }

    @OperLog(operModul = "流程管理-流程评分", operType = "流程评分", operDesc = "流程评分")
    @ApiOperation("流程评分")
    @PostMapping("/score")
    public Result scoreProcess(ProcessApplyEntity applyEntity) {
        Optional<UserEntity> user = this.getUser();
        if (!user.isPresent()) {
            return ResultUtil.error(ResponseCodeEnum.USER_NOT_FOUND_EXCEPTION_CODE);
        }
        if (StrUtil.isEmpty(applyEntity.getId())) {
            return ResultUtil.error(ResponseCodeEnum.FAIL);
        }
        if (applyEntity.getProcessScore() == null) {
            return ResultUtil.error(ResponseCodeEnum.FAIL);
        }
        ProcessApplyEntity updateApply =
                processApplyService.findById(applyEntity.getId());
        updateApply.setProcessScore(applyEntity.getProcessScore());
        updateApply.setScoreBy(user.get().getName());
        updateApply.setScoreBz(applyEntity.getScoreBz());
        processApplyService.update(updateApply);
        return ResultUtil.success(ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation("获取所有审批流程(新)")
    @GetMapping("/list/pageNew")
    public Result getAllProcessNew(@RequestParam(required = false) String finished,
                                   @RequestParam(required = false) String processInstanceId,
                                   @RequestParam(required = false) String processDefinitionKey,
                                   @RequestParam(required = false) String title,
                                   @RequestParam(required = false) String text,
                                   @RequestParam(required = false) String userName,
                                   @RequestParam(required = false) String involveUserName,
                                   @RequestParam(required = false) String startTime,
                                   @RequestParam(required = false) String endTime,
                                   @RequestParam(required = false) String detail,
                                   @RequestParam(required = false) String releaseType,
                                   @RequestParam(required = false) String operationType,
                                   @RequestParam(required = false) String environment,
                                   @RequestParam(required = false) String expectTimeFrom,
                                   @RequestParam(required = false) String expectTimeTo,
                                   @RequestParam(required = false) String isOverTime,
                                   @PageableDefault(sort = {"startTime"}, size = 10, direction = Direction.DESC) Pageable pageable) {
        StringBuffer sb = new StringBuffer();
        StringBuffer sbtotal = new StringBuffer();
        Map<String,Object> parameters = new HashMap<>();
        sb.append("select a.* from ACT_HI_PROCINST a inner join process_apply b on a.PROC_INST_ID_=b.process_instance_id where 1=1");
        sbtotal.append("select count(1) from ACT_HI_PROCINST a inner join process_apply b on a.PROC_INST_ID_=b.process_instance_id where 1=1");
        if (StringUtils.isNotBlank(finished)) {
            //露出进行中 "-1"
            if (ProcessStatusConstant.FINISH_PROCESS_DOING.equals(finished)) {
                sb.append(" and a.END_TIME_ is null");
                sbtotal.append(" and a.END_TIME_ is null");
            }
            //其他状态。-1-审批中,0-人工结束、1-自动结束、2-强制结束
            else {
                sb.append(" and a.END_TIME_ is not null and b.end_type = #{finished}");
                sbtotal.append(" and a.END_TIME_ is not null and b.end_type = #{finished}");
                parameters.put("finished", finished);
            }

        }
        if (StringUtils.isNotBlank(processInstanceId)) {
            sb.append(" and a.PROC_INST_ID_ like #{processInstanceId}");
            sbtotal.append(" and a.PROC_INST_ID_ like #{processInstanceId}");
            parameters.put("processInstanceId", "%"+processInstanceId+"%");
        }
        if (StringUtils.isNotBlank(processDefinitionKey)) {
            sb.append(" and substring_index(a.PROC_DEF_ID_, \":\", 1) = #{processDefinitionKey}");
            sbtotal.append(" and substring_index(a.PROC_DEF_ID_, \":\", 1) = #{processDefinitionKey}");
            parameters.put("processDefinitionKey", processDefinitionKey);

        }
        if (!ObjectUtils.isEmpty(startTime) && !ObjectUtils.isEmpty(endTime)) {
            sb.append(" and a.START_TIME_ >= #{startTime} and a.START_TIME_ < #{endTime}");
            sbtotal.append(" and a.START_TIME_ >= #{startTime} and a.START_TIME_ < #{endTime}");
            parameters.put("startTime", startTime);
            parameters.put("endTime", endTime);
        }
        if (StringUtils.isNotBlank(title)) {
            sb.append(" and b.title like #{title}");
            sbtotal.append(" and b.title like #{title}");
            parameters.put("title", "%"+title+"%");
        }
        //按表单内容查询流程
        if (StringUtils.isNotBlank(text)) {
            sb.append(" and b.detail like #{text}");
            sbtotal.append(" and b.detail like #{text}");
            parameters.put("text", "%"+text+"%");
        }

        if (StringUtils.isNotBlank(userName)) {
            sb.append(" and b.user_name like #{userName}");
            sbtotal.append(" and b.user_name like #{userName}");
            parameters.put("userName", "%"+userName+"%");
        }
        if (StringUtils.isNotBlank(operationType)) {
            sb.append(" and b.operation_type like #{operationType}");
            sbtotal.append(" and b.operation_type like #{operationType}");
            parameters.put("operationType", "%"+operationType+"%");
        }

        if (StringUtils.isNotBlank(releaseType)) {
            sb.append(" and b.release_type like #{releaseType}");
            sbtotal.append(" and b.release_type like #{releaseType}");
            parameters.put("releaseType", "%"+releaseType+"%");
        }
        if (StringUtils.isNotBlank(environment)) {
            sb.append(" and b.environment like #{environment}");
            sbtotal.append(" and b.environment like #{environment}");
            parameters.put("environment", "%"+environment+"%");
        }
        if (!ObjectUtils.isEmpty(expectTimeFrom) && !ObjectUtils.isEmpty(expectTimeTo)) {
            sb.append(" and b.expect_date >= #{expectTimeFrom} and b" +
                    ".expect_date < #{expectTimeTo}");
            sbtotal.append(" and b.expect_date >= #{expectTimeFrom} and " +
                    "b.expect_date < #{expectTimeTo}");
            parameters.put("expectTimeFrom", expectTimeFrom);
            parameters.put("expectTimeTo", expectTimeTo);
        }

        if (StringUtils.isNotBlank(isOverTime)) {

            if (ProcessConstant.OVERTIME.equals(isOverTime)) {
                sb.append(" and ((b.expect_date < now() and a.END_TIME_ " +
                        "is null)  or (b.expect_date > a.END_TIME_ and a.END_TIME_ is not null))");
                sbtotal.append(" and ((b.expect_date < now() and a.END_TIME_ " +
                        "is null)  or (b.expect_date > a.END_TIME_ and a.END_TIME_ is not null))");
            }
            else {
                sb.append(" and ((b.expect_date > now() and a.END_TIME_ is null)" +
                        " or (b.expect_date < a.END_TIME_ and a.END_TIME_ is not null) OR (b.expect_date IS null))");
                sbtotal.append(" and ((b.expect_date > now() and a.END_TIME_ is null)" +
                        " or (b.expect_date < a.END_TIME_ and a.END_TIME_ is not null) OR (b.expect_date IS null))");
            }

        }
        if (StringUtils.isNotBlank(detail)) {

            sb.append("  and (");
            sbtotal.append("  and (");
            String[] detailArr = detail.split(",");

            for (int i = 0; i < detailArr.length; i++) {
                if (i == 0) {
                    sb.append(" b.key_word like #{detail"+i+"} ");
                    sbtotal.append(" b.key_word like #{detail"+i+"} ");
                    parameters.put("detail"+i,"%"+detailArr[i]+"%");
                }else {
                    sb.append(" or b.key_word like #{detail"+i+"} ");
                    sbtotal.append(" or b.key_word like #{detail"+i+"} ");
                    parameters.put("detail"+i,"%"+detailArr[i]+"%");
                }
            }
            sb.append(" ) ");
            sbtotal.append(" ) ");
        }
        sb.append(" order by a.START_TIME_ desc");
        NativeHistoricProcessInstanceQuery query = historyService.createNativeHistoricProcessInstanceQuery().sql(sb.toString());
        NativeHistoricProcessInstanceQuery countQuery =historyService.createNativeHistoricProcessInstanceQuery().sql(sbtotal.toString());
        for (String parameterName : parameters.keySet()) {
            query.parameter(parameterName, parameters.get(parameterName));
            countQuery.parameter(parameterName, parameters.get(parameterName));
        }
        long count = countQuery.count();
        List<HistoricProcessInstance> processInstancesHistory = query.listPage(pageable.getPageNumber() * pageable.getPageSize(), pageable.getPageSize());
        List<ProcessModel> list = convertEntityToModel(processInstancesHistory);
        list = list.stream()
                .map(obj -> {
                    Set<String> tasks = Optional.ofNullable(taskService.createTaskQuery().processInstanceId(obj.getProcessInstanceid()).list()).map(tks -> tks.stream().map(Task::getName).collect(Collectors.toSet())).orElse(new HashSet<String>());
                    if (tasks.size() > 0)
                        obj.setCurrentTaskName(StringUtils.join(tasks, ","));

                    ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionId(obj.getProcessDefinitionId()).singleResult();
                    obj.setProcessDefinitionKey(processDefinition.getKey());
                    obj.setProcessDefinitionName(processDefinition.getName());
                    return obj;
                })
                .collect(Collectors.toList());
        Page<ProcessModel> processPage = new PageImpl<ProcessModel>(list,
                pageable, count
        );
        return ResultUtil.success(processPage, ResponseCodeEnum.GET_SUCCESS);
    }

    /**
     * 导出流程查询结果
     *
     * @param request
     * @param response
     * @param finished
     * @param processInstanceId
     * @param processDefinitionKey
     * @param title
     * @param text
     * @param userName
     * @param involveUserName
     * @param startTime
     * @param endTime
     * @param detail
     * @param releaseType
     * @param operationType
     * @param environment
     * @param expectTimeFrom
     * @param expectTimeTo
     */
    @RequestMapping(value = "/export/excel", method = RequestMethod.GET)
    public Result processExcel(HttpServletRequest request,
                             HttpServletResponse response, @RequestParam(required = false) String finished,
                             @RequestParam(required = false) String processInstanceId,
                             @RequestParam(required = true) String processDefinitionKey,
                             @RequestParam(required = false) String title,
                             @RequestParam(required = false) String text,
                             @RequestParam(required = false) String userName,
                             @RequestParam(required = false) String involveUserName,
                             @RequestParam(required = true) String startTime,
                             @RequestParam(required = true) String endTime,
                             @RequestParam(required = false) String detail,
                             @RequestParam(required = false) String releaseType,
                             @RequestParam(required = false) String operationType,
                             @RequestParam(required = false) String environment,
                             @RequestParam(required = false) String expectTimeFrom,
                             @RequestParam(required = false) String expectTimeTo,
                             @RequestParam(required = false) String isOverTime) {
        try {
            StringBuffer sb = new StringBuffer();
            Map<String,Object> parameters = new HashMap<>();
            sb.append("select a.* from ACT_HI_PROCINST a inner join process_apply b on a.PROC_INST_ID_=b.process_instance_id where 1=1");
            if (StringUtils.isNotBlank(finished)) {
                //进行中 "-1"
                if (ProcessStatusConstant.FINISH_PROCESS_DOING.equals(finished)) {
                    sb.append(" and a.END_TIME_ is null");
                }

                //其他状态。0-人工结束、1-自动结束、2-强制结束
                else {
                    //sb.append(" and a.END_TIME_ is not null and b.end_type=" + finished);
					sb.append(" and a.END_TIME_ is not null and b.end_type = #{finished}");
                    parameters.put("finished", finished);
                }
            }
            if (StringUtils.isNotBlank(processInstanceId)) {
                sb.append(" and a.PROC_INST_ID_ like #{processInstanceId}");
                parameters.put("processInstanceId", "%"+processInstanceId+"%");
            }
            if (StringUtils.isNotBlank(processDefinitionKey)) {
                sb.append(" and substring_index(a.PROC_DEF_ID_, \":\", 1) = #{processDefinitionKey}");
                parameters.put("processDefinitionKey", processDefinitionKey);
            }
            if (!ObjectUtils.isEmpty(startTime) && !ObjectUtils.isEmpty(endTime)) {
                sb.append(" and a.START_TIME_ >= #{startTime} and a.START_TIME_ < #{endTime}");
                parameters.put("startTime", startTime);
                parameters.put("endTime", endTime);
            }else if(StringUtils.isNotBlank(text)){
                LocalDateTime localDateTime = LocalDateTime.now();
                DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                endTime = df.format(localDateTime);
                startTime = df.format(localDateTime.minusMonths(3));
                sb.append(" and a.START_TIME_ >= #{startTime} and a.START_TIME_ < #{endTime}");
                parameters.put("startTime", startTime);
                parameters.put("endTime", endTime);
            }
            if (StringUtils.isNotBlank(title)) {
                sb.append(" and b.title like #{title}");
                parameters.put("title", "%"+title+"%");
            }
            //按表单内容查询流程
            if (StringUtils.isNotBlank(text)) {
                sb.append(" and b.detail like #{text}");
                parameters.put("text", "%"+text+"%");
            }

            if (StringUtils.isNotBlank(userName)) {
                sb.append(" and b.user_name like #{userName}");
                parameters.put("userName", "%"+userName+"%");
            }
            if (StringUtils.isNotBlank(operationType)) {
                sb.append(" and b.operation_type like #{operationType}");
                parameters.put("operationType", "%"+operationType+"%");
            }

            if (StringUtils.isNotBlank(releaseType)) {
                sb.append(" and b.release_type like #{releaseType}");
                parameters.put("releaseType", "%"+releaseType+"%");
            }
            if (StringUtils.isNotBlank(environment)) {
                sb.append(" and b.environment like #{environment}");
                parameters.put("environment", "%"+environment+"%");
            }
            if (!ObjectUtils.isEmpty(expectTimeFrom) && !ObjectUtils.isEmpty(expectTimeTo)) {
                sb.append(" and b.expect_date >= #{expectTimeFrom} and b" +
                        ".expect_date < #{expectTimeTo}");
                parameters.put("startTime", expectTimeFrom);
                parameters.put("endTime", expectTimeTo);
            }
            if (StringUtils.isNotBlank(isOverTime)) {
                if (ProcessConstant.OVERTIME.equals(isOverTime)) {
                    sb.append(" and ((b.expect_date < now() and a.END_TIME_ " +
                            "is null)  or (b.expect_date > a.END_TIME_ and a.END_TIME_ is not null))");
                }
                else {
                    sb.append(" and ((b.expect_date > now() and a.END_TIME_ is null)" +
                            " or (b.expect_date < a.END_TIME_ and a.END_TIME_ is not null))");
                }
            }
            if (StringUtils.isNotBlank(detail)) {
                sb.append("  and (");
                String[] detailArr = detail.split(",");
                for (int i = 0; i < detailArr.length; i++) {
                    if (i == 0) {
                        sb.append(" b.key_word like #{detail"+i+"} ");
                        parameters.put("detail"+i,"%"+detailArr[i]+"%");
                    } else {
                        sb.append(" or b.key_word like #{detail"+i+"} ");
                        parameters.put("detail"+i,"%"+detailArr[i]+"%");
                    }
                }
                sb.append(" ) ");
            }
            sb.append(" order by a.START_TIME_ desc");
            String sql = sb.toString();
//            String sql = SqlReplaceUtil.getSql(sb.toString());

            NativeHistoricProcessInstanceQuery query = historyService.createNativeHistoricProcessInstanceQuery().sql(sql);
            for (String parameterName : parameters.keySet()) {
                query.parameter(parameterName, parameters.get(parameterName));
            }
            List<HistoricProcessInstance> processInstancesHistory = query.list();
            List<ProcessModel> list = convertEntityToModel(processInstancesHistory);
            list = list.stream()
                    .map(obj -> {
                        Set<String> tasks = Optional.ofNullable(taskService.createTaskQuery().processInstanceId(obj.getProcessInstanceid()).list()).map(tks -> tks.stream().map(Task::getName).collect(Collectors.toSet())).orElse(new HashSet<String>());
                        if (tasks.size() > 0)
                            obj.setCurrentTaskName(StringUtils.join(tasks, ","));
                        ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionId(obj.getProcessDefinitionId()).singleResult();
                        obj.setProcessDefinitionKey(processDefinition.getKey());
                        obj.setProcessDefinitionName(processDefinition.getName());
                        return obj;
                    })
                    .collect(Collectors.toList());
            List<ProcessModelExportInfo> exportList =
                    list.stream().map(x -> {
                                ProcessModelExportInfo info =
                                        new ProcessModelExportInfo();
                                //编号
                                info.setProcessInstanceid(x.getProcessInstanceid());
                                info.setCurrentTaskName(x.getCurrentTaskName());
                                //上线环境
                                info.setEnvironment(x.getProcessApplyEntity().getEnvironment());
                                info.setStartTime(DateUtil.formatDateTime(x.getStartTime()));
                                //流程得分
                                info.setProcessScore(x.getProcessApplyEntity().getProcessScore());
                                //标题
                                info.setProcessTitle(x.getProcessTitle());
                                //当前节点
                                info.setCurrentTaskName(x.getCurrentTaskName());
                                info.setDelegateUser(x.getProcessApplyEntity().getUserName());
                                //操作类型
                                info.setOperationType(x.getProcessApplyEntity().getOperationType());
                                //申请类型
                                info.setProcessDefinitionName(x.getProcessDefinitionName());
                                //是否过期
                                info.setOverTime(x.getOverTime() ? "已超时" :
                                        "正常");
                                //项目
                                info.setProjectName(StrUtil.isEmpty(x.getProcessApplyEntity().getProjectName())?"":x.getProcessApplyEntity().getProjectName());
                                //发布类型
                                info.setReleaseType(x.getProcessApplyEntity().getReleaseType());
                                //紧急度
                                info.setUrgency(x.getProcessApplyEntity().getUrgency());
                                //期望时间（复用 expect_date）
                                info.setExpectDate(DateUtil.formatLocalDateTime(x.getProcessApplyEntity()
                                        .getExpectDate()));
                                //预计完成时间（接单人多段）
                                info.setNodeExpectTimeText(formatNodeExpectTimes(x.getNodeExpectTimes()));

                                if (x.getEndTime()==null) {
                                    info.setStatus("进行中");
                                }
                                else {
                                    info.setStatus(ProcessStatusEnum.fromCode(x.getProcessApplyEntity().getEndType())
                                            .getMsg());
                                }
                                return info;
                            }

                    ).collect(Collectors.toList());
            String[] columnNames = {"编号", "流程标题", "申请类型", "上线环境", "发布类型",
                    "操作类型", "项目", "开始时间", "紧急度", "期望时间", "预计完成时间", "审批节点", "申请人", "流程状态", "是否超时",
                    "评分值"};
            String fileName = "processInfo";
            ExportExcelWrapper<ProcessModelExportInfo> util = new ExportExcelWrapper<ProcessModelExportInfo>();
            util.exportExcel(fileName, fileName, columnNames, exportList, response, ExportExcelUtil.EXCEl_FILE_2007);
        }
        catch (Exception ex) {
            logger.error("export process model error for:" + ex.getMessage());
        }
		return  ResultUtil.success(ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation("获取我的流程")
    @GetMapping("/list/mine")
    public Result getMyProcess(@RequestParam(required = false) String finished,
                               @RequestParam(required = false) String processInstanceId,
                               @RequestParam(required = false) String processDefinitionKey,
                               @RequestParam(required = false) String title,
                               @RequestParam(required = false) String text,
                               @RequestParam(required = false) Date startTime,
                               @RequestParam(required = false) Date endTime,
                               @RequestParam(required = false) String detail,
                               @PageableDefault(sort = {"id"}, size = 10, direction = Direction.ASC) Pageable pageable) {
        Optional<UserEntity> user = getUser();
        StringBuffer sb = new StringBuffer();
        StringBuffer sbtotal = new StringBuffer();
        Map<String,Object> parameters = new HashMap<>();
        sb.append("select a.* from ACT_HI_PROCINST a inner join process_apply b on a.PROC_INST_ID_=b.process_instance_id where b.user_id=#{userId}");
        sbtotal.append("select count(1) from ACT_HI_PROCINST a inner join process_apply b on a.PROC_INST_ID_=b.process_instance_id where b.user_id=#{userId}");
        parameters.put("userId",user.get().getId());
        if (StringUtils.isNotBlank(finished)) {
            if (ProcessConstant.UNFINISHED.equals(finished)) {
                sb.append(" and a.END_TIME_ is null");
                sbtotal.append(" and a.END_TIME_ is null");
            }else {
                sb.append(" and a.END_TIME_ is not null");
                sbtotal.append(" and a.END_TIME_ is not null");
            }
        }
        if (StringUtils.isNotBlank(processInstanceId)) {
            sb.append(" and a.PROC_INST_ID_ like #{processInstanceId}");
            sbtotal.append(" and a.PROC_INST_ID_ like #{processInstanceId}");
            parameters.put("processInstanceId", "%"+processInstanceId+"%");
        }
        if (StringUtils.isNotBlank(processDefinitionKey)) {
            sb.append(" and substring_index(a.PROC_DEF_ID_, \":\", 1) = #{processDefinitionKey}");
            sbtotal.append(" and substring_index(a.PROC_DEF_ID_, \":\", 1) = #{processDefinitionKey}");
            parameters.put("processDefinitionKey",processDefinitionKey);
        }
        if (!ObjectUtils.isEmpty(startTime) && !ObjectUtils.isEmpty(endTime)) {
            String startTimeStr = DateFormateUtil.parseDateToStr(DateFormateUtil.YYYY_MM_DD_HH_MM_SS, startTime);
            String endTimeStr = DateFormateUtil.parseDateToStr(DateFormateUtil.YYYY_MM_DD_HH_MM_SS, endTime);
            sb.append(" and a.START_TIME_ >= #{startTime} and a.START_TIME_ < #{endTime}");
            sbtotal.append(" and a.START_TIME_ >= #{startTime} and a.START_TIME_ < #{endTime}");
            parameters.put("startTime",startTimeStr);
            parameters.put("endTime",endTimeStr);
        }
        if (StringUtils.isNotBlank(title)) {//按表单标题查询流程
            sb.append(" and b.title like #{title}");
            sbtotal.append(" and b.title like #{title}");
            parameters.put("title","%"+title+"%");
        }
        if (StringUtils.isNotBlank(text)) {//按表单内容查询流程
            sb.append(" and b.detail like #{text}");
            sbtotal.append(" and b.detail like #{text}");
            parameters.put("text","%"+text+"%");
            if(ObjectUtils.isEmpty(startTime) || ObjectUtils.isEmpty(endTime)){
                LocalDateTime localDateTime = LocalDateTime.now();
                DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                String end = df.format(localDateTime);
                String start = df.format(localDateTime.minusMonths(3));
                sb.append(" and a.START_TIME_ >= #{startTime} and a.START_TIME_ < #{endTime}");
                sbtotal.append(" and a.START_TIME_ >= #{startTime} and a.START_TIME_ < #{endTime}");
                parameters.put("startTime",start);
                parameters.put("endTime",end);
            }
        }
        if (StringUtils.isNotBlank(detail)) {
            sb.append("  and (");
            sbtotal.append("  and (");
            String[] detailArr = detail.split(",");
            for (int i = 0; i < detailArr.length; i++) {
                if (i == 0) {
                    sb.append(" b.key_word like #{detail"+i+"} ");
                    sbtotal.append(" b.key_word like #{detail"+i+"} ");
                    parameters.put("detail"+i,"%"+detailArr[i]+"%");
                }else {
                    sb.append(" or b.key_word like #{detail"+i+"} ");
                    sbtotal.append(" or b.key_word like #{detail"+i+"} ");
                    parameters.put("detail"+i,"%"+detailArr[i]+"%");
                }
            }
            sb.append(" ) ");
            sbtotal.append(" ) ");
        }
        sb.append(" order by a.START_TIME_ DESC");
        String sql = sb.toString();
        String sql2 = sbtotal.toString();

//        String sql = SqlReplaceUtil.getSql(sb.toString());
//        String sql2 = SqlReplaceUtil.getSql(sbtotal.toString());
        List<ProcessModel> list = new ArrayList<ProcessModel>();

        NativeHistoricProcessInstanceQuery query = historyService.createNativeHistoricProcessInstanceQuery().sql(sql);
        NativeHistoricProcessInstanceQuery countQuery =historyService.createNativeHistoricProcessInstanceQuery().sql(sql2);
        for (String parameterName : parameters.keySet()) {
            query.parameter(parameterName, parameters.get(parameterName));
            countQuery.parameter(parameterName, parameters.get(parameterName));
        }
        long count = countQuery.count();
        List<HistoricProcessInstance> processInstancesHistory = query.listPage(pageable.getPageNumber() * pageable.getPageSize(), pageable.getPageSize());
        list = convertEntityToModel(processInstancesHistory);

        list = list.stream().map(obj -> {
            Set<String> tasks = Optional.ofNullable(taskService.createTaskQuery().processInstanceId(obj.getProcessInstanceid()).list()).map(tks -> tks.stream().map(Task::getName).collect(Collectors.toSet())).orElse(new HashSet<String>());
            if (tasks.size() > 0)
                obj.setCurrentTaskName(StringUtils.join(tasks, ","));
            ProcessDelegateUserEntity processDelegateUserEntity = processDelegateUserService.findByProcessInstanceId(obj.getProcessInstanceid());
            if (processDelegateUserEntity != null) {
                obj.setDelegateUser(processDelegateUserEntity.getUserName());
            }
            ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionId(obj.getProcessDefinitionId()).singleResult();
            ProcessDefinitionEntity processDefinitionEntity = (ProcessDefinitionEntity) repositoryService.getProcessDefinition(processDefinition.getId());
            obj.setProcessDefinitionKey(processDefinition.getKey());
            obj.setProcessDefinitionName(processDefinition.getName());
            //新增formKey
            if (processDefinition.hasStartFormKey()) {
                DefaultStartFormHandler startFormHandler = (DefaultStartFormHandler) processDefinitionEntity.getStartFormHandler();
                String formKey = startFormHandler.getFormKey().getExpressionText();
                obj.setFormkey(formKey);
            }
            return obj;
        }).collect(Collectors.toList());
        Page<ProcessModel> processPage = new PageImpl<ProcessModel>(list, pageable, count);
        return ResultUtil.success(processPage, ResponseCodeEnum.GET_SUCCESS);
    }
    
    @ApiOperation("获取参与的流程")
    @GetMapping("/list/involved")
    public Result getInvolvedProcess(@RequestParam(required = false) String finished,
                                     @RequestParam(required = false) String processInstanceId,
                                     @RequestParam(required = false) String processDefinitionKey,
                                     @RequestParam(required = true, defaultValue = "") String title,
                                     @RequestParam(required = true, defaultValue = "") String text,
                                     @RequestParam(required = false) Date startTime,
                                     @RequestParam(required = false) Date endTime,
                                     @PageableDefault(sort = {"id"}, size = 10, direction = Direction.ASC) Pageable pageable) {
        Optional<UserEntity> user = getUser();

        List<ProcessModel> list = new ArrayList<ProcessModel>();

        //查找用户所在的所有审批用户组

        List<String> modelKeys = null;
            List<GroupEntity> groups = groupService.selectGroupUserId(user.get().getId());
            modelKeys = groups.parallelStream().map(GroupEntity::getModelKey).filter(key -> key != null).distinct().collect(Collectors.toList());

            //下面是获取用户发起的流程权限

            List<RoleProcessRelationEntity> roleProcessRelationEntitys = roleProcessRelationService.selectRoleProcessRelationUserId(user.get().getId());

            List<String> modelKeys1 = roleProcessRelationEntitys.parallelStream().map(RoleProcessRelationEntity::getProcessId).filter(key -> key != null).distinct().collect(Collectors.toList());

            modelKeys.addAll(modelKeys1);

        //结束

        List<HistoricProcessInstance> historicProcessInstances = new ArrayList<HistoricProcessInstance>();

        StringBuffer sbtotal = new StringBuffer();
        StringBuffer sqlStr = new StringBuffer();
        Map<String,Object> parameters = new HashMap<>();
        sqlStr.append("select ahp.*,arp.KEY_ as PROC_DEF_KEY_, arp.NAME_ as PROC_DEF_NAME_, arp.VERSION_ as PROC_DEF_VERSION_, arp.DEPLOYMENT_ID_ as DEPLOYMENT_ID_ from (select * from ACT_HI_PROCINST where 1=1");
        sbtotal.append("select count(1) from (select * from ACT_HI_PROCINST where 1=1");
        if (StringUtils.isNotBlank(processInstanceId)) {
            sqlStr.append(" and PROC_INST_ID_ like #{processInstanceId}");
            sbtotal.append(" and PROC_INST_ID_ like #{processInstanceId}");
            parameters.put("processInstanceId", "%"+processInstanceId+"%");
        }

        if (StringUtils.isNotBlank(processDefinitionKey)) {
            sqlStr.append(" and PROC_DEF_ID_ like #{processDefinitionKey}");
            sbtotal.append(" and PROC_DEF_ID_ like #{processDefinitionKey}");
            parameters.put("processDefinitionKey", "%"+processDefinitionKey+"%");
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S");
        if (!ObjectUtils.isEmpty(startTime) && !ObjectUtils.isEmpty(endTime)) {
            sqlStr.append(" and START_TIME_ > #{startTime}");
            sbtotal.append(" and START_TIME_ > #{startTime}");
            sqlStr.append(" and START_TIME_ <= #{endTime}");
            sbtotal.append(" and START_TIME_ <= #{endTime}");
            parameters.put("startTime", startTime);
            parameters.put("endTime", endTime);
        }else if(StringUtils.isNotBlank(title)){
            LocalDateTime localDateTime = LocalDateTime.now();
            endTime = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
            startTime = Date.from(localDateTime.minusMonths(3).atZone(ZoneId.systemDefault()).toInstant());
            sqlStr.append(" and START_TIME_ > #{startTime}");
            sbtotal.append(" and START_TIME_ > #{startTime}");
            sqlStr.append(" and START_TIME_ <= #{endTime}");
            sbtotal.append(" and START_TIME_ <= #{endTime}");
            parameters.put("startTime", startTime);
            parameters.put("endTime", endTime);
        }

        if (ProcessConstant.UNFINISHED.equals(finished)) {
            sqlStr.append(" and (END_TIME_ is null)");
            sbtotal.append(" and (END_TIME_ is null)");
        }

        if (ProcessConstant.FINISHED.equals(finished)) {
            sqlStr.append(" and END_TIME_ is not null");
            sbtotal.append(" and END_TIME_ is not null");
        }
        sqlStr.append(" ) ahp");
        sbtotal.append(" ) ahp");
        sqlStr.append(" inner join (select * from ACT_RE_PROCDEF where 1=1");
        sbtotal.append(" inner join (select * from ACT_RE_PROCDEF where 1=1");
        if (modelKeys.size() > 0) {
            sqlStr.append(" and KEY_ in ('" + StringUtils.join(modelKeys, "','"));
            sbtotal.append(" and KEY_ in ('" + StringUtils.join(modelKeys, "','"));
            sqlStr.append("')) arp on ahp.PROC_DEF_ID_=arp.ID_ ");
            sbtotal.append("')) arp on ahp.PROC_DEF_ID_=arp.ID_ ");
        }
        else {
            sqlStr.append(" and KEY_ in ('')");
            sbtotal.append(" and KEY_ in ('')");
            sqlStr.append(") arp on ahp.PROC_DEF_ID_=arp.ID_ ");
            sbtotal.append(") arp on ahp.PROC_DEF_ID_=arp.ID_ ");
        }
        sqlStr.append(" inner join (select * from process_apply where 1=1");
        sbtotal.append(" inner join (select * from process_apply where 1=1");
        if (StringUtils.isNotBlank(title)) {//按表单标题查询流程
            sqlStr.append(" and title like #{title}");
            sbtotal.append(" and title like #{title}");
            parameters.put("title", "%"+title+"%");
        }
        if (StringUtils.isNotBlank(text)) {//按表单内容查询流程
            sqlStr.append(" and detail like #{text}");
            sbtotal.append(" and detail like #{text}");
            parameters.put("text", "%"+text+"%");
        }
        sqlStr.append(") pa on ahp.PROC_INST_ID_=pa.process_instance_id");
        sbtotal.append(") pa on ahp.PROC_INST_ID_=pa.process_instance_id");

        sqlStr.append(" order by ahp.START_TIME_ desc");

//        logger.info("---------sqlstr:{}",sqlStr);

        String sql = sqlStr.toString();
        String sql2 = sbtotal.toString();
//        String sql = SqlReplaceUtil.getSql(sqlStr.toString());
//        String sql2 = SqlReplaceUtil.getSql(sbtotal.toString());

        NativeHistoricProcessInstanceQuery countQuery = historyService.createNativeHistoricProcessInstanceQuery().sql(sql2);
        NativeHistoricProcessInstanceQuery query = historyService.createNativeHistoricProcessInstanceQuery().sql(sql);
        for (String parameterName : parameters.keySet()) {
            query.parameter(parameterName, parameters.get(parameterName));
            countQuery.parameter(parameterName, parameters.get(parameterName));
        }

        long count = countQuery.count();

        historicProcessInstances = query.listPage(pageable.getPageNumber() * pageable.getPageSize(), pageable.getPageSize());


        list = convertEntityToModel(historicProcessInstances);

//    	count = list.size();
        list = list.stream().map(obj -> {
            Set<String> tasks = Optional.ofNullable(taskService.createTaskQuery().processInstanceId(obj.getProcessInstanceid()).list()).map(tks -> tks.stream().map(Task::getName).collect(Collectors.toSet())).orElse(new HashSet<String>());
            if (tasks.size() > 0)
                obj.setCurrentTaskName(StringUtils.join(tasks, ","));
            return obj;
        }).collect(Collectors.toList());
        Page<ProcessModel> processPage = new PageImpl<ProcessModel>(list, pageable, count);
        return ResultUtil.success(processPage, ResponseCodeEnum.GET_SUCCESS);
    }

    @ApiOperation("获取我的代理流程")
    @GetMapping("/delegate/list")
    public Result getMyDelegateProcess(@RequestParam(required = false) String processInstanceId, @PageableDefault(sort = {"processInstanceId"}, size = 10, direction = Direction.DESC) Pageable pageable) {
        Optional<UserEntity> user = getUser();
        Specification<ProcessDelegateUserEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("userId").as(String.class), user.get().getId()));
            if (StringUtils.isNotBlank(processInstanceId)) {
                predicates.add(criteriaBuilder.like(root.get("processInstanceId").as(String.class), "%" + processInstanceId + "%"));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
        Page<ProcessDelegateUserEntity> processDelegateUsers = processDelegateUserService.findAll(spec, pageable);
        if (processDelegateUsers.getTotalElements() == 0)
            return ResultUtil.success(Page.empty(), ResponseCodeEnum.GET_SUCCESS);
        Set<String> processInstanceIds = processDelegateUsers.getContent().parallelStream().map(ProcessDelegateUserEntity::getProcessInstanceId).collect(Collectors.toSet());
        List<HistoricProcessInstance> processInstancesHistory = historyService.createHistoricProcessInstanceQuery().processInstanceIds(processInstanceIds).list();
        List<ProcessModel> list = convertEntityToModel(processInstancesHistory);
        list = list.stream().map(obj -> {
            Set<String> tasks = Optional.ofNullable(taskService.createTaskQuery().processInstanceId(obj.getProcessInstanceid()).list()).map(tks -> tks.stream().map(Task::getName).collect(Collectors.toSet())).orElse(new HashSet<String>());
            if (tasks.size() > 0)
                obj.setCurrentTaskName(StringUtils.join(tasks, ","));
//            obj.setPng(DiagramUtil.generatePngByProcessInstanceId(obj.getProcessInstanceid()));
            return obj;
        })
                .collect(Collectors.toList());

        Page<ProcessModel> processPage = new PageImpl<ProcessModel>(list, pageable, processDelegateUsers.getTotalElements());
        return ResultUtil.success(processPage, ResponseCodeEnum.GET_SUCCESS);
    }

    @ApiOperation("获取总代理流程")
    @GetMapping("/delegate/all")
    public Result getMyTotalDelegateProcess(@RequestParam(required = false) String finished,
                                            @RequestParam(required = false) String processInstanceId,
                                            @RequestParam(required = false) String processDefinitionKey,
                                            @RequestParam(required = true, defaultValue = "") String title,
                                            @RequestParam(required = true, defaultValue = "") String text,
                                            @RequestParam(required = false) Date startTime,
                                            @RequestParam(required = false) Date endTime,
                                            @PageableDefault(sort = {"processInstanceId"}, size = 10, direction = Direction.DESC) Pageable pageable) {
        Optional<UserEntity> user = getUser();
        //我的代理
        LocalDateTime nowTime = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String now = nowTime.format(formatter);

        List<DelegateUserEntity> delegateUsers = delegateUserService.findByDelegateUserIdAndDelegateLastTimeAfter(user.get().getId(), now);

        Set<String> userIds = delegateUsers.stream().map(DelegateUserEntity::getTaskUserId).collect(Collectors.toSet());

        Set<GroupEntity> groups = userIds.stream().map(uid -> userGroupRelationService.findByUserId(uid)).flatMap(Set::stream).map(ur -> groupService.findById(ur.getGroupId())).filter(g -> g != null).collect(Collectors.toSet());

        List<ProcessModel> list = new ArrayList<ProcessModel>();

        //查找用户所在的所有审批用户组
        List<String> modelKeys = groups.parallelStream().map(GroupEntity::getModelKey).filter(key -> key != null).distinct().collect(Collectors.toList());

        List<HistoricProcessInstance> historicProcessInstances = new ArrayList<HistoricProcessInstance>();


        StringBuffer sbtotal = new StringBuffer();
        StringBuffer sqlStr = new StringBuffer();
        Map<String,Object> parameters = new HashMap<>();
        sqlStr.append("select ahp.*,arp.KEY_ as PROC_DEF_KEY_, arp.NAME_ as PROC_DEF_NAME_, arp.VERSION_ as PROC_DEF_VERSION_, arp.DEPLOYMENT_ID_ as DEPLOYMENT_ID_ from (select * from ACT_HI_PROCINST where 1=1");
        sbtotal.append("select count(1) from (select * from ACT_HI_PROCINST where 1=1");
        if (StringUtils.isNotBlank(processInstanceId)) {
            sqlStr.append(" and PROC_INST_ID_ like #{processInstanceId}");
            sbtotal.append(" and PROC_INST_ID_ like #{processInstanceId}");
            parameters.put("processInstanceId", "%"+processInstanceId+"%");
        }

        if (StringUtils.isNotBlank(processDefinitionKey)) {
            sqlStr.append(" and PROC_DEF_ID_ like #{processDefinitionKey}");
            sbtotal.append(" and PROC_DEF_ID_ like #{processDefinitionKey}");
            parameters.put("processDefinitionKey", "%"+processDefinitionKey+"%");
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S");
        if (!ObjectUtils.isEmpty(startTime) && !ObjectUtils.isEmpty(endTime)) {
            sqlStr.append(" and START_TIME_ > #{startTime}");
            sbtotal.append(" and START_TIME_ > #{startTime}");
            sqlStr.append(" and START_TIME_ <= #{endTime}");
            sbtotal.append(" and START_TIME_ <= #{endTime}");
            parameters.put("startTime", startTime);
            parameters.put("endTime", endTime);
        }

        if (ProcessConstant.UNFINISHED.equals(finished)) {
            sqlStr.append(" and (END_TIME_ is null or END_TIME_ = 'null')");
            sbtotal.append(" and (END_TIME_ is null or END_TIME_ = 'null')");
        }

        if (ProcessConstant.FINISHED.equals(finished)) {
            sqlStr.append(" and END_TIME_ is not null and END_TIME_ <> 'null'");
            sbtotal.append(" and END_TIME_ is not null and END_TIME_ <> 'null'");
        }
        sqlStr.append(" ) ahp");
        sbtotal.append(" ) ahp");
        sqlStr.append(" inner join (select * from ACT_RE_PROCDEF where 1=1");
        sbtotal.append(" inner join (select * from ACT_RE_PROCDEF where 1=1");
        if (modelKeys.size() > 0) {
            sqlStr.append(" and KEY_ in ('" + StringUtils.join(modelKeys, "','"));
            sbtotal.append(" and KEY_ in ('" + StringUtils.join(modelKeys, "','"));
            sqlStr.append("')) arp on ahp.PROC_DEF_ID_=arp.ID_ ");
            sbtotal.append("')) arp on ahp.PROC_DEF_ID_=arp.ID_ ");
        }
        else {
            sqlStr.append(" and KEY_ in ('')");
            sbtotal.append(" and KEY_ in ('')");
            sqlStr.append(") arp on ahp.PROC_DEF_ID_=arp.ID_ ");
            sbtotal.append(") arp on ahp.PROC_DEF_ID_=arp.ID_ ");
            //sqlStr.append(") arp on ahp.PROC_DEF_ID_=arp.ID_ ");
        }
        sqlStr.append(" inner join (select * from process_apply where 1=1");
        sbtotal.append(" inner join (select * from process_apply where 1=1");
        if (StringUtils.isNotBlank(title)) {//按表单标题查询流程
            sqlStr.append(" and title like #{title}");
            sbtotal.append(" and title like #{title}");
            parameters.put("title", "%"+title+"%");
        }
        if (StringUtils.isNotBlank(text)) {//按表单内容查询流程
            sqlStr.append(" and detail like #{text}");
            sbtotal.append(" and detail like #{text}");
            parameters.put("text", "%"+text+"%");
        }
        sqlStr.append(") pa on ahp.PROC_INST_ID_=pa.process_instance_id");
        sbtotal.append(") pa on ahp.PROC_INST_ID_=pa.process_instance_id");

        sqlStr.append(" order by ahp.START_TIME_ desc");

        NativeHistoricProcessInstanceQuery countQuery = historyService.createNativeHistoricProcessInstanceQuery().sql(sbtotal.toString());
        NativeHistoricProcessInstanceQuery query = historyService.createNativeHistoricProcessInstanceQuery().sql(sqlStr.toString());
        for (String parameterName : parameters.keySet()) {
            query.parameter(parameterName, parameters.get(parameterName));
            countQuery.parameter(parameterName, parameters.get(parameterName));
        }
        long count = countQuery.count();

        historicProcessInstances = query.listPage(pageable.getPageNumber() * pageable.getPageSize(), pageable.getPageSize());


        list = convertEntityToModel(historicProcessInstances);
        //count = list.size();
        list = list.stream().map(obj -> {
            Set<String> tasks = Optional.ofNullable(taskService.createTaskQuery().processInstanceId(obj.getProcessInstanceid()).list()).map(tks -> tks.stream().map(Task::getName).collect(Collectors.toSet())).orElse(new HashSet<String>());
            if (tasks.size() > 0)
                obj.setCurrentTaskName(StringUtils.join(tasks, ","));
            return obj;
        }).collect(Collectors.toList());
        Page<ProcessModel> processPage = new PageImpl<ProcessModel>(list, pageable, count);
        return ResultUtil.success(processPage, ResponseCodeEnum.GET_SUCCESS);
    }

    /**
     * 模型转换
     *
     * @param <T>
     * @param objList
     * @return
     */
    private <T> List<ProcessModel> convertEntityToModel(List<T> objList) {
        if (objList == null || objList.size() == 0)
            return new ArrayList<ProcessModel>();
        List<ProcessModel> list = objList.stream().map(obj -> {
            ProcessModel processModel = null;
            HistoricProcessInstance processInstance = (HistoricProcessInstance) obj;
            ProcessApplyEntity processApply = processApplyService.findByProcessInstanceId(processInstance.getId());
            if (processApply == null) {
                throw new RuntimeException("流程模型转换错误，流程ID为" + processInstance.getId() + "的记录不存在！");
            }
            processModel = new ProcessModel(processApply.getTitle(),
                    processInstance.getId(), processInstance.getId(),
                    processInstance.getProcessDefinitionId(),
                    processInstance.getProcessDefinitionKey(),
                    processInstance.getProcessDefinitionName(),
                    processInstance.getStartTime(), processInstance.getEndTime(),
                    processInstance.getBusinessKey(), "", processApply,
                    processInstance.getEndTime() != null
            );
            return processModel;
        }).collect(Collectors.toList());
        fillNodeExpectTimes(list);
        return list;
    }

    /**
     * 批量填充节点预期完成时间
     */
    private void fillNodeExpectTimes(List<ProcessModel> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Set<String> instanceIds = list.stream()
                .map(ProcessModel::getProcessInstanceid)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toSet());
        Map<String, List<ProcessNodeExpectTimeEntity>> grouped =
                processNodeExpectTimeService.groupByProcessInstanceId(instanceIds);
        for (ProcessModel model : list) {
            List<ProcessNodeExpectTimeEntity> times =
                    grouped.getOrDefault(model.getProcessInstanceid(), Collections.emptyList());
            model.setNodeExpectTimes(times);
        }
    }

    private String formatNodeExpectTimes(List<ProcessNodeExpectTimeEntity> times) {
        if (times == null || times.isEmpty()) {
            return "";
        }
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return times.stream().map(t -> {
            String user = StringUtils.defaultString(t.getUserName());
            String node = StringUtils.defaultString(t.getTaskName());
            String date = t.getExpectCompleteTime() == null ? "" : t.getExpectCompleteTime().format(fmt);
            return user + " · " + node + " · " + date;
        }).collect(Collectors.joining("；"));
    }
    /**
     * 模型转换v2
     *
     * @param <T>
     * @param objList
     * @return
     */
    private <T> List<ProcessModel> convertEntityToModelV2(List<T> objList) {
        if (objList == null || objList.size() == 0)
            return new ArrayList<ProcessModel>();
        List<ProcessModel> list = objList.stream().map(obj -> {
            ProcessModel processModel = null;
            ProcessAllocationHistory processInstance = (ProcessAllocationHistory) obj;
            ProcessApplyEntity processApply = processApplyService.findByProcessInstanceId(processInstance.getProcessInstanceId());
           
            if (processApply == null) {
                throw new RuntimeException("流程模型转换错误，流程ID为" + processInstance.getProcessInstanceId() + "的记录不存在！");
            }
            
            processModel = new ProcessModel(processApply.getTitle(),
                    "", processInstance.getProcessInstanceId(),
                    processApply.getType(),
                    processInstance.getTaskDefinitionKey(),
                    "",
                    null, null,
                    processApply.getType(), "", processApply,
                    false,
                    processInstance.getUserName(),
                    processInstance.getHandlerName(),
                    processInstance.getDefinitionKeyStatus(),
                    processInstance.getAllocateTime(),
                    processInstance.getHandlerTime(),
                    processInstance.getTaskDefinitionName()
                    
            );
            return processModel;
        }).collect(Collectors.toList());
        return list;
    }
    @ApiOperation("获取流程实例图片")
    @GetMapping("/highlight/{processInstanceId}")
    public Result getProcessInstancePng(@PathVariable(required = true) String processInstanceId) {
        return ResultUtil.success(DiagramUtil.generatePngByProcessInstanceId(processInstanceId), ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation("获取流程图片")
    @GetMapping("/png/{processDefinitionId}")
    public Result getProcessPng(@PathVariable(required = true) String processDefinitionId) {
        Map<String, Object> result = new HashMap<String, Object>();
        ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionId(processDefinitionId).singleResult();
        Model model = repositoryService.createModelQuery().modelKey(processDefinition.getKey()).singleResult();
        result.put("png", DiagramUtil.generatePngByModelId(model.getId()));
        return ResultUtil.success(result, ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation("流程操作详情")
    @GetMapping("/detail/{procInstId}")
    public Result showDetailByProcInstId(@PathVariable(required = true) String procInstId) {
        ActLogEntity ex = new ActLogEntity();
        ex.setProcessInstanceId(procInstId);
        Example<ActLogEntity> example = Example.of(ex);

        Sort sort = Sort.by("operateTime").ascending();
        List<ActLogEntity> actLogs = actLogService.findAll(example, sort);
        TimeSwitch.actLogUseTime(actLogs);
        return ResultUtil.success(actLogs, ResponseCodeEnum.SUCCESS);
    }

    @OperLog(operModul = "获取当前任务审批人列表", operType = "获取当前任务审批人列表", operDesc = "获取当前任务审批人列表", operFlag = false)
    @ApiOperation("获取当前任务审批人列表")
    @GetMapping("/undertake/{procInstId}")
    public Result getCurrentUndertake(@PathVariable(required = true) String procInstId) {
        List<Task> tasks = taskService.createTaskQuery().processInstanceId(procInstId).active().list();
        List<Map<String, Object>> datas = new ArrayList<Map<String, Object>>();
        for (Task task : tasks) {
            Map<String, Object> element = new HashMap<String, Object>();
            String taskName = task.getName();
            String assign = task.getAssignee();
            //获取当前任务可参与人
            Set<String> users = new HashSet<String>();
            logger.info("--------------------assign:{}",assign);
            logger.info("--------------------task:{}",task);
            if (StringUtils.isNotBlank(assign) && !StringUtils.equals("流程系统",assign)) {//任务被申领，只显示任务锁定人
                Optional<UserEntity> user = userService.findById(assign);
                logger.info("--------------------user:{}",user);
                if (!user.isPresent()) {
                    return ResultUtil.error(ResponseCodeEnum.CAN_NOT_GET_USER_INFO);
                }
                users.add(user.get().getName());
            }
            else {
                users.addAll(TaskUtil.findRunTaskUserNames(task));
            }

            element.put("content", taskName);
            element.put("users", users);
            datas.add(element);
        }

        return ResultUtil.success(datas, ResponseCodeEnum.GET_SUCCESS);
    }

    @OperLog(operModul = "流程管理-终止流程信息", operType = "终止流程", operDesc = "终止流程信息")
    @ApiOperation("结束流程")
    @PostMapping("/terminate/{procInstId}")
    @CacheEvict(value = "process", allEntries = true)
    public Result deleteProcess(@PathVariable(required = true) String procInstId, @RequestParam(required = false) String reason) {
        Optional<UserEntity> user = this.getUser();
        runtimeService.deleteProcessInstance(procInstId, StringUtils.isBlank(reason) ? "结束" : reason);
        Map<String, Object> ret = new HashMap<String, Object>();
        ret.put("userId", user.get().getId());
        //修改排班消息推送状态为终止
        ProcessUtil.deleteProcessAllocationHistory(user.get(),procInstId);
        return ResultUtil.success(ret, ResponseCodeEnum.TERMINATE_SUCCESS);
    }

    @OperLog(operModul = "流程管理-设置当前流程代理人信息", operType = "设置当前流程代理人", operDesc = "设置当前流程代理人信息")
    @ApiOperation("设置当前流程代理人")
    @PostMapping("/delegateUser/{procInstId}")
    public Result setProcessDelegateUser(@PathVariable(required = true) String procInstId, @RequestParam(required = true) String userId) {
        Optional<UserEntity> assignUser = userService.findById(userId);
        if (!assignUser.isPresent())
            return ResultUtil.error(ResponseCodeEnum.CAN_NOT_GET_DELEGATE_USER_INFO);

        ProcessDelegateUserEntity processDelegateUserEntity = processDelegateUserService.findByProcessInstanceId(procInstId);
        if (processDelegateUserEntity != null)
            ResultUtil.error(ResponseCodeEnum.DELEGATE_USER_EXIST);

        ProcessDelegateUserEntity delegateUser = new ProcessDelegateUserEntity(procInstId, userId, assignUser.get().getName(), getUser().get().getId(), LocalDateTime.now());
        processDelegateUserService.save(delegateUser);
        return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
    }

    @ApiOperation("查询所有流程key")
    @GetMapping("/listProcessKeys")
    public Result listProcessKeys() {
        Optional<UserEntity> user = getUser();
        Set<String> processKeys = getUserProcessPermissions(user.get());
        return ResultUtil.success(processKeys, ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation("根据条件查询流程")
    @GetMapping("/searchProcesses")
    public Result listProcessesByConditions(@RequestParam(name = "processKey", required = false) String processKey,
                                            @RequestParam(name = "keyWord", required = false) String keyWord,
//                                            @RequestParam(required = false) LocalDateTime startTime,
//                                            @RequestParam(required = false) LocalDateTime endTime,
                                            @PageableDefault(sort = {"applyTime"}, size = 10, direction = Direction.DESC) Pageable pageable) {
        Optional<UserEntity> user = getUser();
        // 获取当前用户 所有流程权限
        Set<String> processKeys = getUserProcessPermissions(user.get());

        if (processKeys.isEmpty()) {
            return ResultUtil.error(ResponseCodeEnum.ERROR, "您没有任何流程的权限!");
        }

        Page<ProcessApplyEntity> page = null;

        // 类型和关键字 都为空(类型传入为空时，实际默认为用户有权限的流程类型)
        if (StringUtils.isEmpty(processKey) && StringUtils.isEmpty(keyWord)) {
            page = processApplyService.listByTypeIn(processKeys, pageable);
        }

        // 类型和关键字 都不为空
        if (!StringUtils.isEmpty(processKey) && !StringUtils.isEmpty(keyWord)) {
            if (processKeys.contains(processKey)) {
                page = processApplyService.listByTypeAndKeyWord(processKey, "%" + keyWord + "%", pageable);
            }
            else {
                return ResultUtil.error(ResponseCodeEnum.ERROR, "您没有该流程的权限!");
            }
        }

        // 类型不空，关键字空
        if (!StringUtils.isEmpty(processKey) && StringUtils.isEmpty(keyWord)) {
            if (processKeys.contains(processKey)) {
                page = processApplyService.listByType(processKey, pageable);
            }
            else {
                return ResultUtil.error(ResponseCodeEnum.ERROR, "您没有该流程的权限!");
            }
        }

        // 类型空，关键字不空 (类型传入为空时，实际默认为用户有权限的流程类型)
        if (StringUtils.isEmpty(processKey) && !StringUtils.isEmpty(keyWord)) {
            page = processApplyService.listByDefaultTypeAndKeyWord(processKeys, "%" + keyWord + "%", pageable);
        }

        List<ProcessApplyModel> processApplyModels = new ArrayList<ProcessApplyModel>();
        page.getContent().forEach(processApplyEntity -> {
            ProcessApplyModel processApplyModel = new ProcessApplyModel();
            processApplyModel.setTitle(processApplyEntity.getTitle());
            processApplyModel.setUserName(processApplyEntity.getUserName());
            processApplyModel.setApplyTime(StringUtils.replace(processApplyEntity.getApplyTime().toString(), "T", " "));
            processApplyModel.setProcessInstanceId(processApplyEntity.getProcessInstanceId());

            // 查询流程名称
            ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionKey(processApplyEntity.getType()).latestVersion().singleResult();
            processApplyModel.setType(processDefinition.getName());

            // 查询activiti历史表,找到该流程状态
            HistoricProcessInstance historicProcessInstance =
                    historyService.createHistoricProcessInstanceQuery().processInstanceBusinessKey(processApplyEntity.getId()).singleResult();
            if (null != historicProcessInstance) {
                if (historicProcessInstance.getEndTime() == null) {
                    // 流程结束时间不为空，则正在进行中
                    processApplyModel.setProcessStatus(ProcessStatusConstant.PROCESSING);
                }
                else if (historicProcessInstance.getEndTime() != null && historicProcessInstance.getDeleteReason() == null) {
                    // 流程结束时间不为空，且删除理由为空，属于正常结束
                    processApplyModel.setProcessStatus(ProcessStatusConstant.FINISH_PROCESS);
                }
                else if (historicProcessInstance.getDeleteReason() != null) {
                    // 删除理由不为空，属于人为终止
                    processApplyModel.setProcessStatus(ProcessStatusConstant.TERMINATE_PROCESS);
                }
                else {
                }
                processApplyModels.add(processApplyModel);
            }
            else {
                // 找不到历史数据，列入终止状态
                processApplyModel.setProcessStatus(ProcessStatusConstant.TERMINATE_PROCESS);
            }
        });

        Map<String, Object> result = new HashMap<String, Object>();
        result.put("data", processApplyModels);
        result.put("total", page.getTotalElements());

        return ResultUtil.success(result, ResponseCodeEnum.SUCCESS);
    }
    
    @ApiOperation("是否有编辑权限")
    @GetMapping("/showEdit/{processInstanceid}")
    public Result showEditByProcInstId(@PathVariable(required = true) String processInstanceid) {
    	return ProcessUtil.processLock(processInstanceid,ProcessStatusConstant.EDIT);
    }
    
    @ApiOperation("审批时候锁流程，不让编辑")
    @GetMapping("/lockTask/{processInstanceid}")
    public Result lockTaskByProcInstId(@PathVariable(required = true) String processInstanceid) {
    	return ProcessUtil.processLock(processInstanceid,ProcessStatusConstant.APPLY);
    }
    
    @OperLog(operModul = "修改流程", operType = "修改流程", operDesc = "修改流程", operFlag = false)
    @ApiOperation(value = "修改流程")
    @PostMapping(value = "/edit")
    @Transactional
    public Result startProcess(ProcessApplyEntity processApplyEntity) {
    	ProcessApplyEntity processApply=processApplyService.findByProcessInstanceId(processApplyEntity.getProcessInstanceId());
    	processApply.setDetail(processApplyEntity.getDetail());
    	processApply.setTitle(processApplyEntity.getTitle());
    	processApply.setProcessStatus(ProcessStatusConstant.PROCESS_STATUS);
        processApplyService.save(processApply);
        List<ActLogEntity> actLogList=actLogService.findByProcessInstanceIdOrderByOperateTimeAsc(processApplyEntity.getProcessInstanceId());
        if(actLogList!=null&&actLogList.size()>0) {
        	ActLogEntity actLogEntity=actLogList.get(0);
        	actLogEntity.setDetail(processApplyEntity.getDetail().substring(1, processApplyEntity.getDetail().length()-1));
        	actLogService.save(actLogEntity);
        }
        return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
    }
    

    @ApiOperation("获取分配记录")
    @GetMapping("/list/allocateRecord")
    public Result allocateRecord(@RequestParam(required = false) String processInstanceId,
                               @RequestParam(required = false) String processDefinitionKey,
                               @RequestParam(required = false) String title,
                               @RequestParam(required = false) String userName,
                               @RequestParam(required = false) String handlerName,
                               @RequestParam(required = false) Date start,
                               @RequestParam(required = false) Date end,
                               @PageableDefault(sort = {"id"}, size = 10, direction = Direction.ASC) Pageable pageable) {
    	Page<ProcessAllocationHistory> page=processAllocationHistoryService.findAllByPageable(processInstanceId, processDefinitionKey, title, userName, handlerName, start,end,pageable);
        List<ProcessAllocationHistory> msgEntities = page.getContent();
        List<ProcessModel> list = new ArrayList<ProcessModel>();
        list=convertEntityToModelV2(msgEntities);
        list = list.stream().map(obj -> {
          ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionKey(obj.getProcessDefinitionId()).latestVersion().singleResult();
          if(null != processDefinition){
              obj.setProcessDefinitionKey(processDefinition.getKey());
              obj.setProcessDefinitionName(processDefinition.getName());
          }
          return obj;
      })
              .collect(Collectors.toList());
        Page<ProcessModel> processPage = new PageImpl<ProcessModel>(list, pageable, page.getTotalElements());
        return ResultUtil.success(processPage, ResponseCodeEnum.SUCCESS);
    }

    @SuppressWarnings("rawtypes")
   	@ApiOperation("获取分配统计")
       @GetMapping("/list/allocateReport")
       public Result allocateReport(@RequestParam(required = false) String dateTag) {
       	String start ;
       	String end;
       	if (dateTag.equals("M")) { //按时间统计
       		start = DateUtils.getMonthStartTime(System.currentTimeMillis());
       		end = DateUtils.getMonthEndTime(System.currentTimeMillis());
   		}else if(dateTag.equals("W")) {
   			start = DateUtils.getWeekStartTime(System.currentTimeMillis());
       		end = DateUtils.getWeekEndTime(System.currentTimeMillis());
   		}else {
   			start = DateUtils.getDailyStartTime(System.currentTimeMillis());
       		end = DateUtils.getDailyEndTime(System.currentTimeMillis());
   		}
       	List list = processAllocationHistoryService.findReport(start, end);
       	List<AllcateHistoryReprotModel> retList = new ArrayList<AllcateHistoryReprotModel>();
       	for (Iterator iterator = list.iterator(); iterator.hasNext();) {
   			Object[] o  = (Object[]) iterator.next();
   			AllcateHistoryReprotModel model = new AllcateHistoryReprotModel();
   			model.setUserName(String.valueOf(o[0]));
   			model.setAllcateNum(String.valueOf(o[1]));
   			model.setHandlerNum(String.valueOf(o[2]));
   			retList.add(model);
   		}
       	
       	 return ResultUtil.success(retList, ResponseCodeEnum.GET_SUCCESS);
       }
    
    @ApiOperation("导出分配记录")
    @GetMapping("/list/allocateRecordExcel")
    public void allocateRecordExcel(HttpServletRequest request,
            HttpServletResponse response,@RequestParam(required = false) String processInstanceId,
                               @RequestParam(required = false) String processDefinitionKey,
                               @RequestParam(required = false) String title,
                               @RequestParam(required = false) String userName,
                               @RequestParam(required = false) String handlerName,
                               @RequestParam(required = false) String start,
                               @RequestParam(required = false) String end
                               ) {
    	List<ProcessAllocationHistory> msgEntities =processAllocationHistoryService.findAllForExcel(processInstanceId, processDefinitionKey, title, userName, handlerName,start,end);
        List<ProcessModel> list = new ArrayList<ProcessModel>();
        list=convertEntityToModelV2(msgEntities);
        list = list.stream().map(obj -> {
          ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionKey(obj.getProcessDefinitionId()).latestVersion().singleResult();
          obj.setProcessDefinitionKey(processDefinition.getKey());
          obj.setProcessDefinitionName(processDefinition.getName());
          return obj;
      }).collect(Collectors.toList());
      
        try {
        	 List<AllocateModelExportInfo> exportList =
                     list.stream().map(x -> {
                    	 AllocateModelExportInfo info =
                                         new AllocateModelExportInfo();
                                 //编号
                                 info.setProcessInstanceid(x.getProcessInstanceid());
                                 //标题
                                 info.setProcessTitle(x.getProcessTitle());
                                 //申请类型
                                 info.setProcessDefinitionName(x.getProcessDefinitionName());
                                 //审批节点
                                 info.setCurrentTaskName(x.getCurrentTaskName());
                                 String status = ""; //0未处理,1已处理(驳回),2终止
                                 if (x.getDefinitionKeyStatus().equals(ProcessStatusConstant.ALLOCATE_STUTAS_ZERO)) {
                                	 status = "未处理";
								}else if (x.getDefinitionKeyStatus().equals(ProcessStatusConstant.ALLOCATE_STUTAS_ONE)) {
									status = "已处理";
								}else if(x.getDefinitionKeyStatus().equals(ProcessStatusConstant.ALLOCATE_STUTAS_TWO)) {
									status = "终止";
								}
                                 //节点状态
                                 info.setDefinitionKeyStatus(status);
                                 //分配人
                                 info.setUserName(x.getUserName());
                                 //分配时间
                                 info.setAllocateTime(DateUtil.formatLocalDateTime(x.getAllocateTime()));
                                 //操作人
                                 info.setHandlerName(x.getHandlerName());
                                 //操作时间
                                 info.setHandlerTime(DateUtil.formatLocalDateTime(x.getHandlerTime()));
                                 return info;
                             }

                     ).collect(Collectors.toList());
             String[] columnNames = {"编号", "流程标题", "申请类型", "审批节点", "分配人","操作人","节点状态",
                      "分配时间",  "操作时间"};
             String fileName = "allocateRecord";
             ExportExcelWrapper<AllocateModelExportInfo> util = new ExportExcelWrapper<AllocateModelExportInfo>();
             util.exportExcel(fileName, fileName, columnNames, exportList, response, ExportExcelUtil.EXCEl_FILE_2007);
		} catch (Exception e) {
			logger.error("export allocate record error for:" + e.getMessage());
		}
    }

    @ApiOperation("节点平均耗时")
    @GetMapping("/getAverageTimeByModelKey")
    public Result getAverageTimeByModelKey(@RequestParam(required = true) String modelKey,@RequestParam(required = false) String startTime,@RequestParam(required = false) String endTime) {
        if(StringUtils.isEmpty(modelKey)){
            return ResultUtil.error(ResponseCodeEnum.PARAMS_NOT_NULL);
        }
        if(StringUtils.isEmpty(startTime) || StringUtils.isEmpty(endTime)){ //没传时间，默认一周
            LocalDateTime localDateTime = LocalDateTime.now();
            DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            endTime = df.format(localDateTime);
            startTime = df.format(localDateTime.minusWeeks(1));
        }
        String node = JSON.toJSONString(getMainAndSubNodesByKey(modelKey));
        List<ActLogEntity> actLogs = actLogService.findByModelKey(modelKey,startTime,endTime);
        List<Object> logs = TimeSwitch.actLogAverageUseTime(actLogs,node);
        return ResultUtil.success(logs, ResponseCodeEnum.SUCCESS);
    }

    private Map<String, Object> getMainAndSubNodesByKey(String modelKey) {
        try {
            Model mode = repositoryService.createModelQuery().modelKey(modelKey).singleResult();
            ObjectNode modelNode = null;
            try {
                modelNode = (ObjectNode) new ObjectMapper()
                        .readTree(repositoryService.getModelEditorSource(mode.getId()));
            } catch (IOException e1) {
                e1.printStackTrace();
            }
            BpmnModel bpmnModel = new BpmnJsonConverter().convertToBpmnModel(modelNode);
            Map<String, Object> result = new HashMap<String, Object>();
            List<FlowElement> mainProcesses = new ArrayList<FlowElement>();
            List<Map<String, Object>> subProcesses = new ArrayList<Map<String, Object>>();
            if (bpmnModel != null) {
                Collection<FlowElement> flowElements = bpmnModel.getMainProcess().getFlowElements();
                for (FlowElement e : flowElements) {
                    if ((e instanceof StartEvent || e instanceof UserTask) && !mainProcesses.contains(e)) {
                        mainProcesses.add(e);
                    }
                    if (e instanceof SubProcess) {
                        Map<String, Object> map = new HashMap<String, Object>();
                        List<FlowElement> sub = new ArrayList<FlowElement>();
                        Collection<FlowElement> subFlowElements = ((SubProcess) e).getFlowElements();
                        for (FlowElement ele : subFlowElements) {
                            if ((ele instanceof UserTask) && !sub.contains(ele)) {
                                sub.add(ele);
                            }
                        }
                        sub.sort(Comparator.comparing(FlowElement::getId));
                        map.put("title", e.getName());
                        map.put("nodes", sub);
                        subProcesses.add(map);
                    }
                }
            }
            mainProcesses.sort(Comparator.comparing(FlowElement::getId));
            List<Map<String, Object>> mainNodes = new ArrayList<Map<String, Object>>();
            mainProcesses.forEach(process -> {
                logger.info("----------------------process{},{}",process,JSON.toJSONString(process));
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("config", false);
                FormEntity form = formService.findByModelKeyAndNodeId(modelKey, process.getId());
                if (form != null) {
                    map.put("config", true);
                }
                logger.info("----------------------id:{},name:{}",process.getId(),process.getName());
                Map<String,String> processMap = new HashMap<>();
                processMap.put("id",process.getId());
                processMap.put("name",process.getName());
                map.put("node", processMap);
                mainNodes.add(map);
            });
            List<Map<String, Object>> subNodes = new ArrayList<Map<String, Object>>();
            subProcesses.forEach(process -> {
                Map<String, Object> subMap = new HashMap<String, Object>();
                List<Map<String, Object>> subN = new ArrayList<Map<String, Object>>();
                subMap.put("title", process.get("title"));

                ((List<FlowElement>) process.get("nodes")).forEach(node -> {
                    Map<String, Object> map = new HashMap<String, Object>();
                    map.put("config", false);
                    FormEntity form = formService.findByModelKeyAndNodeId(modelKey, node.getId());
                    if (form != null) {
                        map.put("config", true);
                    }
                    map.put("node", node);
                    subN.add(map);
                });
                subMap.put("nodes", subN);
                subNodes.add(subMap);
            });
            result.put("main", mainNodes);
            result.put("sub", subNodes);
            logger.info("----------------result:{}", JSON.toJSONString(result));
            return result;
        } catch (Exception ex) {
            logger.error("=============获取模型节点信息失败:" + ex.getMessage());
        }
        throw new BusinessException(ResponseCodeEnum.EXCEPTION_CODE);
    }







    /**
     *  删除流程工单功能
     *  注：仅供 审批管理 - 活动任务 - 终止流程使用
     * @param procInstId
     * @param reason
     * @return
     */
    @OperLog(operModul = "审批管理-活动任务-终止流程信息", operType = "终止流程", operDesc = "终止流程信息")
    @ApiOperation("结束流程")
    @PostMapping("/delProcess/{procInstId}")
    @CacheEvict(value = "process", allEntries = true)
    public Result deleteProcess2(@PathVariable(required = true) String procInstId, @RequestParam(required = false) String reason) {
        Optional<UserEntity> user = this.getUser();
        runtimeService.deleteProcessInstance(procInstId, StringUtils.isBlank(reason) ? "结束" : reason);
        Map<String, Object> ret = new HashMap<String, Object>();
        ret.put("userId", user.get().getId());
        //修改排班消息推送状态为终止
        ProcessUtil.deleteProcessAllocationHistory(user.get(),procInstId);
        return ResultUtil.success(ret, ResponseCodeEnum.TERMINATE_SUCCESS);
    }

}
