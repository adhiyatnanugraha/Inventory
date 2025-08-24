package com.sayurbox.backend.response;

import com.sayurbox.backend.dto.CategoryDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class CategoriesResponse extends WmsResponse {
	private List<CategoryDto> data;
}
