package com.sayurbox.backend.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.sayurbox.backend.dto.JobSheetDto;
import com.sayurbox.backend.response.DataResponse;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@EqualsAndHashCode(callSuper = true)
public class JobPostResponse extends DataResponse {
	private Boolean isSuccess = Boolean.TRUE;
	private JobSheetDto jobPost;
	private Boolean isSubmitted = null;

	public JobPostResponse(Boolean isSuccess,JobSheetDto jobPost){
		this.isSuccess = isSuccess;
		this.jobPost = jobPost;
	}

}
