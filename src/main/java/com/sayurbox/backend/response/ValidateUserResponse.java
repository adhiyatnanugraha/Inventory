package com.sayurbox.backend.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class ValidateUserResponse extends GenericResponse {
	private static final Long serialVersionUID = -6770867602771212489L;
	private String email;
	private List<String> userRole;
	private String role;
	private String warehouseUuid;
	private String warehouseCode;
	private String warehouseName;
	private String warehouseTypeName;
	private String wmsSessionId;
	private boolean active;
	private List<String> categories;
	private List<String> modules;
}
