package com.sayurbox.backend.response;

import com.sayurbox.backend.dto.CategoryDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class CategoryResponse extends WmsResponse {
	private CategoryDto data;
}
