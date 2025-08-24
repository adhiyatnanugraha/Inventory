package com.sayurbox.backend.util;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class UserInfo implements Serializable {
	private static final long serialVersionUID = 2335870646217842160L;
	private String email;
	private String role;
	private String warehouseUuid;
	private String warehouseCode;
	private String warehouseName;
	private String warehouseTypeName;
	private String wmsSessionId;
	private List<String> categories;
	private List<String> modules;
}
