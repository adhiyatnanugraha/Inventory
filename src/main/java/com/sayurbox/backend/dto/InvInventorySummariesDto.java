package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.sayurbox.backend.persistence.domain.InvInventorySummaries;
import com.sayurbox.backend.persistence.domain.InvWarehouseArea;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper=true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class InvInventorySummariesDto extends BaseDomainDto {
	private String wmsPoSkuCode;
	private String warehouse;
	private Long area;
	private String skuUuid;
	private String supplierUuid;
	private String supplierName;
	private String codeGrade;
	private Date expiryDate;
	private Date inboundDate;
	private Double qty;
	private String uom;
	private Integer pack;
	private String photos;
	private String uploadPhotos;
	private String note;
	private Integer parentId;
	private Boolean isUnpack = Boolean.FALSE;

	public InvInventorySummaries toDomain() {
		var summaries = new InvInventorySummaries();
		summaries.setArea(new InvWarehouseArea(this.area));
		summaries.setCodeGrade(this.codeGrade);
		summaries.setExpiryDate(this.expiryDate);
		summaries.setInboundDate(this.inboundDate);
		summaries.setIsUnpack(this.isUnpack);
		summaries.setPack(this.pack);
		summaries.setParentId(this.parentId);
		summaries.setPhotos(this.photos);
		summaries.setUploadPhotos(this.uploadPhotos);
		summaries.setQty(this.qty);
		summaries.setNote(this.note);
		summaries.setSkuUuid(this.skuUuid);
		summaries.setSupplierUuid(this.supplierUuid);
		summaries.setSupplierName(this.supplierName);
		summaries.setUom(this.uom);
		summaries.setWarehouse(this.warehouse);
		summaries.setWmsPoSkuCode(this.wmsPoSkuCode);

		return summaries;
	}
}
