package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvBrandType;
import com.sayurbox.backend.persistence.projection.Brand;
import com.sayurbox.backend.persistence.projection.BrandColor;
import com.sayurbox.backend.persistence.projection.BrandSize;
import com.sayurbox.backend.persistence.projection.BrandType;
import com.sayurbox.backend.persistence.repository.InvBrandTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class InvBrandTypeDao {

	@Autowired
	private InvBrandTypeRepository repository;

	public InvBrandType get(Long id) {
		Optional<InvBrandType> opt = repository.findById(id);
		return opt.orElse(null);
	}

	public InvBrandType save(InvBrandType obj) {
		return repository.save(obj);
	}

	public List<InvBrandType> findAll() {
		return repository.findAll();
	}

	public InvBrandType findByBrandCodeAndTypeCodeAndColorCodeAndSizeCode(String brandCode,String typeCode,String colorCode,String sizeCode) {
		return repository.findByBrandCodeAndTypeCodeAndColorCodeAndSizeCode(brandCode,typeCode,colorCode,sizeCode);
	}

	public List<Brand> findDistinctByBrandCodeOrderByBrandNameAsc(String storageType) {
		return repository.findDistinctBrandName(storageType);
	}

	public List<BrandType> findDistinctBrandTypeByBrandCode(String brandCode) {
		return repository.findDistinctByBrandCodeOrderByTypeNameAsc(brandCode);
	}

	public List<BrandColor> findDistinctByBrandCodeAndTypeCodeOrderByColorNameAsc(String brandCode, String typeCode) {
		return repository.findDistinctByBrandCodeAndTypeCodeOrderByColorAsc(brandCode,typeCode);
	}

	public List<BrandSize> findDistinctByBrandCodeAndTypeCodeAndColorCodeOrderBySizeAsc(String brandCode, String typeCode, String colorCode) {
		return repository.findDistinctByBrandCodeAndTypeCodeAndColorCodeOrderBySizeAsc(brandCode,typeCode,colorCode);
	}


	public List<BrandType> findDistinctByStorageType(String storageType){
		return repository.findDistinctByStorageType(storageType);
	}

	public InvBrandType findByTypeCodeAndStorageType(String typeCode, String storageType) {
		return repository.findByTypeCodeAndStorageType(typeCode, storageType);
	}

}
