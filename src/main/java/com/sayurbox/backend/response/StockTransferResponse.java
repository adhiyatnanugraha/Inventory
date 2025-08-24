package com.sayurbox.backend.response;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class StockTransferResponse extends DataResponse {

	private static final Long serialVersionUID = 8718039374744745563L;
	private String error;

}
