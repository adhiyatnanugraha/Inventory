package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.sayurbox.backend.persistence.domain.InvInventoryHistory;
import com.sayurbox.backend.persistence.domain.InvStaging;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper=true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class InvInventoryHistoryDto extends BaseDomainDto {
	private String wmsPoSkuCode;
	private Long invStagingId;
	private String warehouseSource;
	private String warehouseDestination;
	private Long areaSource;
	private Long areaDestination;
	private String skuUuid;
	private String supplierUuid;
	private String supplierName;
	private String codeTransaction;
	private String codeGrade;
	private Integer ripenessLevel;
	private Double qty;
	private String uom;
	private Integer pack;
	private String note;
	private String reason;
	private Date expiryDate;
	private Date inboundDate;
	private String photos;
	private Integer parentId;
	private Boolean isUnpack = Boolean.FALSE;
	private String codeInbound;
	private String codeOutbound;
	private String wasteType;

	public InvInventoryHistory toDomain() {
		var domain = new InvInventoryHistory();
		domain.setAreaSource(this.areaSource);
		domain.setAreaDestination(this.areaDestination);
		domain.setCodeGrade(this.codeGrade);
		domain.setCodeTransaction(this.codeTransaction);
		domain.setCodeInbound(this.codeInbound);
		domain.setCodeOutbound(this.codeOutbound);
		domain.setExpiryDate(this.expiryDate);
		domain.setInboundDate(this.inboundDate);
		if(this.invStagingId != null) {
			domain.setInvStaging(new InvStaging(this.invStagingId));
		}
		domain.setIsUnpack(this.isUnpack);
		domain.setPack(this.pack);
		domain.setParentId(this.parentId);
		domain.setPhotos(this.photos);
		domain.setQty(this.qty);
		domain.setNote(this.note);
		domain.setReason(this.reason);
		domain.setRipenessLevel(this.ripenessLevel);
		domain.setSkuUuid(this.skuUuid);
		domain.setSupplierUuid(this.supplierUuid);
		domain.setSupplierName(this.supplierName);
		domain.setUom(this.uom);
		domain.setWarehouseSource(this.warehouseSource);
		domain.setWarehouseDestination(this.warehouseDestination);
		domain.setWmsPoSkuCode(this.wmsPoSkuCode);
		domain.setWasteType(this.wasteType);

		return domain;
	}
}
