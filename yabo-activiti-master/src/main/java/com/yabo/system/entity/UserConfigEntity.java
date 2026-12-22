package com.yabo.system.entity;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Column;

import com.yabo.base.entity.BaseEntity;

import io.swagger.annotations.ApiModel;

@Entity
@Table(name = "user_config")
@ApiModel("用户配置表")
public class UserConfigEntity extends BaseEntity{
	private String userId;
	@Column(columnDefinition = "LONGTEXT")
	private String configParam;	

	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getConfigParam() {
		return configParam;
	}
	public void setConfigParam(String configParam) {
		this.configParam = configParam;
	}
	
}
