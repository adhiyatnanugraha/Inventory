package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.sayurbox.backend.persistence.domain.InvInventorySummaries;
import com.sayurbox.backend.persistence.domain.InvWarehouseArea;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SkuLocationDetailDto implements Serializable {
	private String id;
	private String skuNumber;
	private String skuDescription;
	private String uomCode;
	private String skuBarcode;
	private Double qty;
	private String imageSm;
	private String imageMd;
	private String imageLg;
	private String shelfCode;
	private String palletCode;
	private String containerCode;
	private String warehouseCode;
	private String area;
	private String expiryDate;

}
