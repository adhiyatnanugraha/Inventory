package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.sayurbox.backend.persistence.domain.InvInventorySummaries;
import com.sayurbox.backend.persistence.domain.InvWarehouseArea;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.validation.constraints.Size;
import java.util.Date;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper=true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class InvLocationTaggingDto extends BaseDomainDto {

	private Double qty;
	private String uom;
	private String container;
	private String pallet;
	private String shelf;
	private Long summaries;
	private Long areaId;
}
