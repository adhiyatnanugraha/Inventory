package com.sayurbox.backend.persistence.domain;

import com.sayurbox.backend.dto.InvInventorySummariesDto;
import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.Size;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity(name = "inv_inventory_summaries")
public class InvInventorySummaries extends BaseData {
	@Size(max = 100)
	@Column(name = "wms_po_sku_code", length = 100)
	private String wmsPoSkuCode;

	@Size(max = 100)
	@Column(name = "warehouse", length = 100)
	private String warehouse;

	@ManyToOne
	@JoinColumn(name = "area")
	private InvWarehouseArea area;

	@Size(max = 100)
	@Column(name = "sku_uuid", length = 100)
	private String skuUuid;

	@Size(max = 100)
	@Column(name = "supplier_uuid", length = 100)
	private String supplierUuid;

	@Size(max = 100)
	@Column(name = "supplier_name", length = 100)
	private String supplierName;

	@Size(max = 100)
	@Column(name = "code_grade", length = 100)
	private String codeGrade;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="expiry_date")
	private Date expiryDate;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="inbound_date")
	private Date inboundDate;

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

	@Column(name = "is_active")
	private Boolean isActive = Boolean.TRUE;

	@Transient
	private Long moveFromSummariesId;

	@Transient
	private String stockBalanceTempKey;

	public InvInventorySummariesDto toDto() {
		var dto = new InvInventorySummariesDto();
		dto.setArea(this.area != null ? this.area.getId() : null);
		dto.setCodeGrade(this.codeGrade);
		dto.setExpiryDate(this.expiryDate);
		dto.setInboundDate(this.inboundDate);
		dto.setIsUnpack(this.isUnpack);
		dto.setPack(this.pack);
		dto.setParentId(this.parentId);
		dto.setPhotos(this.photos);
		dto.setQty(this.qty);
		dto.setNote(this.note);
		dto.setSkuUuid(this.skuUuid);
		dto.setSupplierUuid(this.supplierUuid);
		dto.setSupplierName(this.supplierName);
		dto.setUom(this.uom);
		dto.setWarehouse(this.warehouse);
		dto.setWmsPoSkuCode(this.wmsPoSkuCode);

		return dto;
	}
}
