package com.sayurbox.backend.persistence.domain;

import com.sayurbox.backend.dto.InvStagingJobDto;
import lombok.*;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.validation.constraints.Size;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity(name = "inv_staging_job")
public class InvStagingJob extends BaseData {
	@Size(max = 50)
	@Column(name = "code_transaction", length = 50)
	private String codeTransaction;

	@Size(max = 100)
	@Column(name = "warehouse_source", length = 100)
	private String warehouseSource;

	@Size(max = 100)
	@Column(name = "warehouse_destination", length = 100)
	private String warehouseDestination;

	@ManyToOne
	@JoinColumn(name = "area_source")
	private InvWarehouseArea areaSource;

	@ManyToOne
	@JoinColumn(name = "area_destination")
	private InvWarehouseArea areaDestination;

	@Column(name = "status")
	private Integer status;

	public InvStagingJobDto toDto() {
		var dto = new InvStagingJobDto();
		dto.setId(this.getId());
		dto.setCreatedAt(this.getCreatedAt());
		dto.setCodeTransaction(this.codeTransaction);
		dto.setStatus(this.status);
		dto.setWarehouseSource(this.warehouseSource);
		dto.setWarehouseDestination(this.warehouseDestination);
		if(this.areaSource != null) {
			dto.setAreaSource(this.areaSource.getId());
			dto.setAreaSourceName(this.areaSource.getAreaName());
		}
		if(this.areaDestination != null) {
			dto.setAreaDestination(this.areaDestination.getId());
			dto.setAreaDestinationName(this.areaDestination.getAreaName());
		}

		return dto;
	}
}
