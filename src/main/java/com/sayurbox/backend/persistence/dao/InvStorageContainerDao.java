package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvStorageContainer;
import com.sayurbox.backend.persistence.projection.ContainerBrand;
import com.sayurbox.backend.persistence.repository.InvStorageContainerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class InvStorageContainerDao {

	@Autowired
	private InvStorageContainerRepository repository;

	public InvStorageContainer get(Long id) {
		Optional<InvStorageContainer> opt = repository.findById(id);
		return opt.orElse(null);
	}

	public InvStorageContainer save(InvStorageContainer obj) {
		return repository.save(obj);
	}

	public List<InvStorageContainer> saveAll(List<InvStorageContainer> obj) {
		var listSaved = repository.saveAll(obj);
		for (InvStorageContainer item :listSaved) {
			repository.refresh(item);
		}
		return listSaved;
	}

	public List<InvStorageContainer> findAll() {
		return repository.findAll();
	}

	public InvStorageContainer findLastSequenceByBrandType(Long brandType)
	{
		return repository.findTopByBrandTypeAndActiveTrueOrderBySequenceNumberDesc(brandType);
	}

	public List<InvStorageContainer> findByContainerStatus(String status)
	{
		return repository.findByUsageStatus(status);
	}

	public ContainerBrand findOneContainerByContainerCode(String code)
	{
		return repository.findOneContainerByContainerCode(code);
	}

	public ContainerBrand findOneContainerByContainerCodeAndWarehouseUuid(String code, String warehouseUuid){
		return repository.findOneContainerByContainerCodeAndWarehouseUuid(code, warehouseUuid);
	}

	public List<InvStorageContainer> findByIdGreaterThanEqualAndIdLessThanEqual(Long firstId,Long lastId)
	{
		return repository.findByIdGreaterThanEqualAndIdLessThanEqual(firstId,lastId);
	}

	public List<ContainerBrand> findContainerByWarehouseUuidAndLikeContainerCodeJoinBrandType(
			String warehouseUuid,
			String containerCode,
			Integer limit,
			Integer offset) {
		return repository.findContainerByWarehouseUuidJoinBrandType(warehouseUuid, containerCode, limit, offset);
	}

	public Long countByWarehouseUuidAndContainerCodeContainingAndActiveTrue(String warehouseUuid, String containerCode){
		return repository.countByWarehouseUuidAndContainerCodeContainingAndActiveTrue(warehouseUuid, containerCode);
	}

	public void softDeleteByContainerCode(String containerCode) {
		repository.softDeleteByContainerCode(containerCode);
	}

	public Long countByWarehouseUuidAAndStorageConditionAndActiveTrue(String warehouseUuid, String storageCondition){
		return repository.countByWarehouseUuidAndStorageConditionAndActiveTrue(warehouseUuid, storageCondition);
	}
	public Long countByWarehouseUuidAndUsageStatusAndActiveTrue(String warehouseUuid, String usageStatus){
		return repository.countByWarehouseUuidAndUsageStatusAndActiveTrue(warehouseUuid, usageStatus);
	}

	public void updateUsageStatusByIdList(List<Long> idList, String usageStatus) {
		repository.updateUsageStatusByIdList(idList, usageStatus);
	}

	public List<InvStorageContainer> findByWarehouseUuidAndIdIn(String warehouseUuid, List<Long> idList){
		return repository.findByWarehouseUuidAndIdIn(warehouseUuid, idList);
	}

	public List<InvStorageContainer> findByContainerCodeIn(List<String> codes){
		return repository.findByContainerCodeIn(codes);
	}
}
