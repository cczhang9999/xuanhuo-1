package com.yabo.system.service.impl;



import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.CMDBUtil;


@Transactional(propagation=Propagation.REQUIRED,isolation=Isolation.DEFAULT,timeout=20)
@Service
public class UserServiceImpl implements UserService {
	@Value("${auth.local-demo.enabled:false}")
	private boolean localDemoAuthEnabled;
	@javax.annotation.Resource
	private Environment environment;
	
	/**
	 * 根据用户ID
	 */
	@Override
	public Optional<UserEntity> findById(String userId) {
		if (isLocalDemoAuthEnabled() && "local-demo".equals(userId)) {
			return Optional.of(createLocalDemoUser());
		}
		return CMDBUtil.getUserById(userId);
	}

	/**
	 * 根据用户名获取用户
	 */
	@Override
	public Optional<UserEntity> getUserByUsername(String username) {
		return CMDBUtil.getUserByUsername(username);
	}

	/**
	 * 获取用户列表
	 */
	@Override
	public List<UserEntity> getAll() {
		if (isLocalDemoAuthEnabled()) {
			return Collections.singletonList(createLocalDemoUser());
		}
		return CMDBUtil.getAllUser();
	}

	public List<UserEntity> searchUser(String search) {
		if (isLocalDemoAuthEnabled()) {
			String query = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
			String demoId = "local-demo";
			String demoName = "本地演示用户";
			if (query.isEmpty() || demoId.contains(query) || demoName.toLowerCase(Locale.ROOT).contains(query)) {
				return Collections.singletonList(createLocalDemoUser());
			}
			return Collections.emptyList();
		}
		return CMDBUtil.searchUser(search);
	}

	private UserEntity createLocalDemoUser() {
		UserEntity demoUser = new UserEntity();
		demoUser.setId("local-demo");
		demoUser.setName("本地演示用户");
        demoUser.setDepartmentId(999999);
        demoUser.setDepartmentName("本地测试部门");
		return demoUser;
	}

	private boolean isLocalDemoAuthEnabled() {
		if (!localDemoAuthEnabled) {
			return false;
		}
		for (String profile : environment.getActiveProfiles()) {
			if ("local".equals(profile)) {
				return true;
			}
		}
		return false;
	}
	
	@Override
	public Optional<UserEntity> findByNo(String no) {
		return CMDBUtil.findByNo(no);
	}

	@Override
	public String update(UserEntity user) {
		return CMDBUtil.update(user);
	}
	
	/**
	 * 根据用户ID
	 */
	@Override
	public Optional<UserEntity> findByStaffUid(String staffUid) {
		return CMDBUtil.findByStaffUid(staffUid);
	}
	
}
