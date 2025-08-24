package com.sayurbox.backend.persistence.domain;

import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity(name = "inv_inventory_history")
public class InvInventoryHistory extends BaseData {

	@Size(max = 100)
	@Column(name = "wms_po_sku_code", length = 100)
	private String wmsPoSkuCode;

	@ManyToOne
	@JoinColumn(name="inv_staging_id")
	private InvStaging invStaging;

	@Size(max = 100)
	@Column(name = "warehouse_source", length = 100)
	private String warehouseSource;

	@Size(max = 100)
	@Column(name = "warehouse_destination", length = 100)
	private String warehouseDestination;

	@Column(name = "area_source")
	private Long areaSource;

	@Column(name = "area_destination")
	private Long areaDestination;

	@Size(max = 100)
	@Column(name = "note", length = 100)
	private String note;

	@Size(max = 100)
	@Column(name = "reason", length = 100)
	private String reason;

	@NotNull
	@Size(max = 100)
	@Column(name = "sku_uuid", length = 100, nullable = false)
	private String skuUuid;

	@Size(max = 100)
	@Column(name = "supplier_uuid", length = 100)
	private String supplierUuid;

	@Size(max = 100)
	@Column(name = "supplier_name", length = 100)
	private String supplierName;

	@Size(max = 20)
	@Column(name = "code_transaction", length = 20)
	private String codeTransaction;

	@Size(max = 100)
	@Column(name = "code_grade", length = 100)
	private String codeGrade;

	@Column(name = "ripeness_level")
	private Integer ripenessLevel;

	@Column(name = "qty")
	private Double qty;

	@Size(max = 10)
	@Column(name = "uom", length = 10)
	private String uom;

	@Column(name = "pack")
	private Integer pack;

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
	@Column(name = "code_inbound", length = 100)
	private String codeInbound;

	@Size(max = 100)
	@Column(name = "code_outbound", length = 100)
	private String codeOutbound;

	@Size(max = 20)
	@Column(name = "waste_type", length = 20)
	private String wasteType;

	@Column(name = "qty_uos")
	private Double qtyUos;

	@Column(name = "qty_pack_size")
	private Double qtyPackSize;

	@Transient
	private String keyStockBalanceTemp;

}
