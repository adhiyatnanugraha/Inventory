package com.sayurbox.backend.persistence.domain;

import com.sayurbox.backend.dto.InvStagingDto;
import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.Size;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity(name = "inv_staging")
public class InvStaging extends BaseData {
	@Size(max = 100)
	@Column(name = "wms_po_sku_code", length = 100)
	private String wmsPoSkuCode;

	@ManyToOne
	@JoinColumn(name = "inv_staging_job_id")
	private InvStagingJob invStagingJob;

	@Size(max = 100)
	@Column(name = "supplier_uuid", length = 100)
	private String supplierUuid;

	@Size(max = 100)
	@Column(name = "supplier_name", length = 100)
	private String supplierName;

	@Size(max = 100)
	@Column(name = "sku_uuid", length = 100)
	private String skuUuid;

	@Column(name = "qty")
	private Double qty;

	@Size(max = 10)
	@Column(name = "uom", length = 10)
	private String uom;

	@Column(name = "pack")
	private Integer pack;

	@Size(max = 100)
	@Column(name = "note", length = 100)
	private String note;

	@Size(max = 100)
	@Column(name = "reason", length = 100)
	private String reason;

	@Size(max = 100)
	@Column(name = "code_grade", length = 100)
	private String codeGrade;

	@Column(name = "ripeness_level")
	private Integer ripenessLevel;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="expiry_date")
	private Date expiryDate;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="inbound_date")
	private Date inboundDate;

	@Size(max = 255)
	@Column(name = "photos", length = 255)
	private String photos;

	@Size(max = 255)
	@Column(name = "upload_photos", length = 255)
	private String uploadPhotos;

	@Column(name = "parent_id")
	private Integer parentId;

	@Column(name = "is_unpack")
	private Boolean isUnpack = Boolean.FALSE;

	@Size(max = 100)
	@Column(name = "status", length = 100)
	private String status;

	@Size(max = 100)
	@Column(name = "code_inbound", length = 100)
	private String codeInbound;

	@Size(max = 100)
	@Column(name = "code_outbound", length = 100)
	private String codeOutbound;

	@Column(name = "is_edited")
	private Boolean isEdited;

	@Column(name = "sku_number")
	private Integer skuNumber;

	@Size(max = 100)
	@Column(name = "sku_name", length = 100)
	private String skuName;

	@Size(max = 20)
	@Column(name = "waste_type", length = 20)
	private String wasteType;

	@Column(name = "qty_uos")
	private Double qtyUos;

	@Column(name = "qty_pack_size")
	private Double qtyPackSize;

	public InvStaging(Long id) {
		super.setId(id);
	}

	public InvStagingDto toDto() {
		var dto = new InvStagingDto();
		dto.setId(this.getId());
		dto.setWmsPoSkuCode(this.wmsPoSkuCode);
		dto.setInvStagingJobId(this.invStagingJob.getId());
		dto.setSupplierUuid(this.supplierUuid);
		dto.setSupplierName(this.supplierName);
		dto.setSkuUuid(this.skuUuid);
		dto.setQty(this.qty);
		dto.setUom(this.uom);
		dto.setPack(this.pack);
		dto.setNote(this.note);
		dto.setReason(this.reason);
		dto.setCodeGrade(this.codeGrade);
		dto.setRipenessLevel(this.ripenessLevel);
		dto.setExpiryDate(this.expiryDate);
		dto.setInboundDate(this.inboundDate);
		dto.setPhotos(this.photos);
		dto.setParentId(this.parentId);
		dto.setIsUnpack(this.isUnpack);
		dto.setSkuUuid(this.skuUuid);
		dto.setStatus(this.status);
		dto.setCodeInbound(this.codeInbound);
		dto.setCodeOutbound(this.codeOutbound);
		dto.setIsEdited(this.isEdited);
		dto.setSkuName(this.skuName);
		dto.setSkuNumber(this.skuNumber);
		dto.setUploadPhotos(this.uploadPhotos);
		dto.setWasteType(this.wasteType);
		dto.setQtyUos(this.qtyUos);
		dto.setQtyPackSize(this.qtyPackSize);
		return dto;
	}
}
