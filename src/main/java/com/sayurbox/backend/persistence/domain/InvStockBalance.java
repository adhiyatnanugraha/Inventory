package com.sayurbox.backend.persistence.domain;

import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity
@Table(name = "inv_stock_balance")
public class InvStockBalance extends BaseData {
	@ManyToOne
	@JoinColumn(name = "inv_history_id")
	private InvInventoryHistory history;

	@ManyToOne
	@JoinColumn(name = "inv_summary_id_source")
	private InvInventorySummaries summariesSource;

	@ManyToOne
	@JoinColumn(name = "inv_summary_id_destination")
	private InvInventorySummaries summariesDestination;

	@Column(name = "previous_qty_area_source")
	private Double previousQtyAreaSource;

	@Column(name = "after_qty_area_source")
	private Double afterQtyAreaSource;

	@Column(name = "previous_qty_area_destination")
	private Double previousQtyAreaDestination;

	@Column(name = "after_qty_area_destination")
	private Double afterQtyAreaDestination;

	@Column(name = "from_to_qty")
	private Double fromToQty;

	@Size(max = 100)
	@Column(name = "code_transaction", length = 100)
	private String codeTransaction;

	@Column(name = "is_active")
	private Boolean isActive = Boolean.TRUE;
}
